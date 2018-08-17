package jash.logic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;

import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.api.AdminProducts;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.api.entity.SProduct;
import jash.helpers.JashException;

public class ProductsGetter implements Callable<Object>, RequestListener {

	private String q;
	private Boolean countAll = false;
	
	private Map<String, SProduct> products = new HashMap<>();
	private int count = 0;
	
	private int currentPage = 1;
	private int lastNonZeroPage;
	private int lastZeroPage = 0;
	
	private AtomicBoolean isDone = new AtomicBoolean();
	private List<IBProgressMonitor> listeners = new ArrayList<>();
	
	
	
	public ProductsGetter(String query) {
		this(query, 1);
	}
	
	public ProductsGetter(String query, Boolean countInventory) {
		
		this(query);
		countAll = countInventory;
	}
	
	public ProductsGetter(String query, int page) {

		q = query;
		currentPage = page;
	}
	
	public void addListener(IBProgressMonitor ibpm) {
		
		listeners.add(ibpm);
	}
	
	private int getNextPage() {
		
		if (lastZeroPage == 0)
			return currentPage * 2;
		
		return lastNonZeroPage + ((lastZeroPage - lastNonZeroPage) / 2);
	}

	private void requestPage(int page) {
		
		currentPage = page;
		
		Map<String, String> params = new HashMap<>();
		params.put("title", q);
		params.put("page", Integer.toString(currentPage));
		
		JLog.debug("Fetching products \"" + q + "\" at page " + currentPage);
		AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_GETALL, 1, params);
		req.addListener(this);
		BThread.addExecService(req);
	}
	
	@Override 
	public Object call() throws Exception {

		requestPage(currentPage);

		while (!isDone.get())
			BThread.sleepMilliseconds(500);
		
		for (IBProgressMonitor l : listeners) {
			if (countAll)
				l.done(count);
			else
				l.done(products);
		}
		
		return null;
	}

	@SuppressWarnings("unchecked")
	@Override
	public void response(Response response) {
		
		products = (Map<String, SProduct>) response.data.get("products");
		
		if (!countAll) {
			
			isDone.set(true);
		}
		else {

			if (products.size() > 0) {
				
				lastNonZeroPage = currentPage;
				
				if (lastZeroPage - lastNonZeroPage == 1 // last Page is equal to page limit
					|| products.size() < Integer.parseInt(BProp.get("productGetAllLimit"))) {
					
					count = ((currentPage - 1) * Integer.parseInt(BProp.get("productGetAllLimit"))) + products.size();
					isDone.set(true);
				}
				else
					requestPage(getNextPage());
			}
			else {
				
				lastZeroPage = currentPage;
				requestPage(getNextPage());
			}
		}
	}

	@Override
	public void statusUpdate(Object object, String status) {}

	@Override
	public void error(JashException exc, Object parameter) {}
}
