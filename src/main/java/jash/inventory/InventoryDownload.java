package jash.inventory;

import java.sql.Connection;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import jash.api.entity.SProduct;
import jash.api.entity.SVariant;
import jash.logic.ProductsGetter;
import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import hudgins.bobby.data.Database;

public class InventoryDownload implements IBProgressMonitor, Callable<Object> {

	private int currentPage;
	private int totalPages = 0;
	
	private AtomicBoolean isDone = new AtomicBoolean();
	
	private List<IBProgressMonitor> listeners = new ArrayList<>();
	
	public InventoryDownload(int startPage) {
		currentPage = startPage;
	}
	
	public void addListener (IBProgressMonitor ibpm) {
		
		listeners.add(ibpm);
	}
	
	private void setTotalCount() {
		
		ProductsGetter pg = new ProductsGetter("", true);
		pg.addListener(new IBProgressMonitor() {
			@Override
			public void done(Object object) {
				double tmpPageCount = Integer.parseInt(object.toString()) / Integer.parseInt(BProp.get("productGetAllLimit"));
				totalPages = (int) Math.ceil(tmpPageCount);
			}
		});
		Future<Object> ftr = BThread.addExecService(pg);
		
		try {
			ftr.get();
		} catch (Exception exc) {
			JLog.error("Unable to get total inventory count");
			JLog.printStackTrace(exc);
		}
	}
	
	@Override
	public void done(Object object) {
		
		@SuppressWarnings("unchecked")
		Map<String, SProduct> products = (Map<String, SProduct>) object;
		
		try {
			
			String tmp = BProp.get("tempDatabase");
			List<String> mainDB = Arrays.asList(tmp.split(";", -1));
			
			if (mainDB.size() == 2)
				mainDB.add("");

			String query = "";
			List<String> params = new ArrayList<>();
			
			for (SProduct product : products.values()) {

				query = query + ", (?, ?, ?, ?)";
				
				params.add(Long.toString(product.getId()));
				params.add(product.getParentSku());
				params.add(product.getParentSku());
				params.add(product.getTitle());
				
				for (SVariant variant : product.getVariants()) {
				
					query = query + ", (?, ?, ?, ?)";
					
					params.add(Long.toString(product.getId()));
					params.add(product.getParentSku());
					params.add(variant.getSku());
					params.add(variant.getName());
				}
			}
			
			query = "INSERT INTO `inventories`.`shopify` (`ProductId`, `ParentSKU`, `SKU`, `Title`) VALUES"
						+ query.substring(2) + " ON DUPLICATE KEY UPDATE `ParentSKU` = VALUES(`ParentSKU`),"
						+ "`Title` = VALUES(`Title`);";

			Connection con = Database.connect(mainDB.get(0), mainDB.get(1), mainDB.get(2));
			Database.dataQuery(con, query, params);
			Database.close(con);
			
		} catch (Exception e) {
			
			e.printStackTrace();
			
			JLog.error(e.getMessage());
			JLog.error("Retrying in 2 seconds");
			BThread.sleepSeconds(2);
		}

		if (totalPages > 0) {
			JLog.debug(currentPage + " of " + totalPages);
			for (IBProgressMonitor l : listeners)
				l.progressed(currentPage, totalPages);
		}
		
		if (currentPage <= totalPages) {
			
			currentPage++;
			request();
		}
		else {
			isDone.set(true);
		}
	}
	
	public Object call() {

		JLog.info("Fetching total inventory");
		setTotalCount();
		
		JLog.info("Downloading Inventory");
		
		if (currentPage == 0)
			currentPage = 1;
		
		request();
		
		while (!isDone.get())
			BThread.sleepSeconds(2);
		
		for (IBProgressMonitor ibpm : listeners)
			ibpm.done();
		
		return null;
	}
	
	private void request() {
		
		ProductsGetter pg = new ProductsGetter("", currentPage);
		pg.addListener(this);
		BThread.addExecService(pg);
	}
}
