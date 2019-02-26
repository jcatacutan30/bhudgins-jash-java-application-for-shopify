package jash.logic;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.JCheckBox;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.api.AdminProducts;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.api.entity.SProduct;
import jash.api.entity.SVariant;
import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;
import jash.helpers.JashException;
import jash.model.Image;
import jash.model.KeySet;
import jash.model.Sku;
import jash.ui.MainUI;
import jash.ui.tables.SearchResultTable;

public class ProductsRevision implements Callable<Object>, RequestListener {
	
	private static ConcurrentLinkedQueue<Map<String, String>> prodQueue = new ConcurrentLinkedQueue<>();
	private static AtomicBoolean isRunning = new AtomicBoolean(false);
	
	private static BProgressMonitor bpm;
	private static int maxThreads = 1;
	
	public ProductsRevision() {}
	
	public static void setProgressMonitor(BProgressMonitor progress) {
		bpm = progress;
		VariantsRevision.setProgressMonitor(progress);
	}

	private void start() {
		
		JCheckBox jcbar = (JCheckBox) MainUI.getJComp("selectAllResultCheck");
		if (jcbar.isSelected()) {
			Search.getAll(new IBProgressMonitor() {
				@Override
				public void done(Object data) {
					
					@SuppressWarnings("unchecked")
					List<Map<String, String>> selections = (List<Map<String, String>>) data;
					addToQueue(selections);
				}

				@Override
				public void progressed(int pro, int totPro) { }

				@Override
				public void done() { }
			});
		}
		else {
		
			SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
			List<Map<String, String>> selections = srt.getModel().getSelectedItems();
			addToQueue(selections);
		}
	}
	
	private static synchronized void addToQueue(List<Map<String, String>> selections) {

		for (Map<String, String> itm : selections) {
			
			prodQueue.add(itm);
			bpm.incrementTotalProgress(5);
		}
		
		/*
		 *  Start threads
		 *  if not yet started
		 *  
		 */
		if (!isRunning.get()) {
			
			isRunning.set(true);
			for (int ctr = 0; ctr < maxThreads; ctr++) {
				BThread.addCompService(new ProductsRevision());
			}
		}
	}
	
	@Override
	public Object call() throws Exception {
		
		if (!isRunning.get())
			start();

		int trials = 0;

		while (trials < 3) {
			
			Map<String, String> itm = new HashMap<>();
			
			try {
				
				itm = prodQueue.remove();
				
			} catch (NoSuchElementException e) {

				trials++;
				BThread.sleepSeconds(1);
				continue;
			}

			/*
			 * Map<SKU, Map<Key, Value>>
			 * 
			 * Keys:
			 * ShopifyID / Product ID
			 * Sku
			 * Title
			 * Handle
			 */

			fetchDetails(itm.get("Sku"), Long.parseLong(itm.get("ShopifyId")));
		}
		
		checkIfDone();
		return null;
	}
	
	private synchronized void checkIfDone() {
		
		if (!isRunning.get())
			return;
		
		if (prodQueue.size() > 0)
			return;
		
		isRunning.set(false);
	}
	
	private void fetchDetails(String s, long shopifyId) {
		
		Sku sku = null;
		
		try {
			sku = new Sku(s);
		} catch (Exception exc) {
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
			return;
		}

		Generator gen = new Generator(sku, shopifyId, KeySet.getActiveKeySet().getCurrencyId());
		
		gen.addListener(new IBProgressMonitor() {
			
			@Override
			public void done(Object result) {
				
				@SuppressWarnings("unchecked")
				Collection<ShopifyProduct> prods = (Collection<ShopifyProduct>) result;
				
				for (ShopifyProduct sp : prods)
					revise(sp);
			}
			
			@Override
			public void error(Exception exc) {
				
				JLog.error(exc.getMessage());
				JLog.printStackTrace(exc);
			}

			@Override
			public void progressed(int pro, int totPro) { }

			@Override
			public void done() { }
			
		});
		
		BThread.addCompService(gen);
	}
	
	private void revise(ShopifyProduct sp) {
		
		bpm.incrementTotalProgress(sp.getVariants().size());

		try {
			
			AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_UPDATE, sp);
			req.addListener(this);
			req.call();
			
		} catch (Exception exc) {
			
			if (exc.getMessage().contains("Too Many Requests")) {
				BThread.sleepSeconds(1);
				revise(sp);
			}
			else {
				bpm.incrementProgress(5 + sp.getVariants().size());
				JLog.error("Error revising - " + sp.getVariantLabel() + " (" + sp.getProductId() + ")");
				JLog.error(exc.getMessage());
				JLog.printStackTrace(exc);
			}
		}
	}

	@Override
	public void response(Response response) {
		
		ShopifyProduct shopProd = (ShopifyProduct) response.data.get("parameter");

		@SuppressWarnings("unchecked")
		List<String> errors = (ArrayList<String>) response.data.get("errors");
		
		if (errors.size() > 0) {
			
			if (errors.contains("Incomplete images")) {
				
				List<String> missingImages = Image.check(shopProd);
				
				if (missingImages.size() > 0) {
					
					String report = "Missing images:\n";
					for (String img : missingImages) {
						img = img.substring(0, img.indexOf('?'));
						report = report + img.replace("https://elcellonline.com/atg/", "") + "\n";
						
					}
				
				}
				else {
					
					List<String> allImages = new ArrayList<>();
					for (String url : shopProd.getImages())
						allImages.add(url);
					for (ShopifyVariant shopVar : shopProd.getVariants())
						allImages.add(shopVar.getImageUrl());
					
					Map<String, String> itm = new HashMap<>();
					itm.put("ShopifyId", Long.toString(shopProd.getProductId()));
					itm.put("Sku", shopProd.getVariantLabel());
					itm.put("Title", shopProd.getTitle());
					itm.put("Handle", shopProd.getHandle());
					
					List<Map<String, String>> dta = new ArrayList<>();
					dta.add(itm);
					
					addToQueue(dta);
				}
				
			} // if (errors.contains("Incomplete images"))

			bpm.incrementProgress(5 + shopProd.getVariants().size());
			return;
			
		} // if (errors.size() > 0)
		
		try {
			
			addData(SProduct.fromShopifyProduct(shopProd));
			
		} catch (Exception exc) {
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		JLog.debug("Revised " + shopProd.getVariantLabel() + "-");
		
		for (ShopifyVariant shopVar : shopProd.getVariants()) {
			
			shopVar.setProduct(shopProd);
			VariantsRevision.addToQueue(shopVar);
		}
		
		bpm.incrementProgress(5);
	}
	
	private void addData(SProduct product) throws SQLException {

		List<String> params = new ArrayList<>();
		String query = "(?, ?, ?, ?, ?, NULL, NULL)";
		int storeId = KeySet.getActiveKeySet().getStoreId();
		
		params.add(Long.toString(product.getId()));
		params.add(product.getParentSku());
		params.add(product.getTitle());
		params.add(product.getHandle());
		params.add(Integer.toString(storeId));
		
		for (SVariant variant : product.getVariants()) {
		
			query = query + ", (?, ?, ?, NULL, ?, NULL, ?)";
			
			params.add(Long.toString(variant.getId()));
			params.add(variant.getSku());
			params.add(variant.getName());
			params.add(Integer.toString(storeId));
			params.add(Long.toString(product.getId()));
		}

		query = "INSERT INTO `shopify`.`inventory` (`ShopifyID`, `SKU`, `Title`, `Handle`, `StoreID`, `UpdateToken`, `ParentID`) VALUES"
					+ query + " ON DUPLICATE KEY UPDATE `SKU` = VALUES(`SKU`),"
					+ " `Title` = VALUES(`Title`), `Handle` = VALUES(`Handle`),"
					+ " `UpdateToken` = VALUES(`UpdateToken`), `ParentID` = VALUES(`ParentID`);";

		String tmp = BProp.get("mainDatabase");
		List<String> mainDB = Arrays.asList(tmp.split(";", -1));
		
		DataQuery dq = new DataQuery(mainDB.get(0), mainDB.get(1), mainDB.get(2));
		dq.dataQuery(query, params);
		dq.close();
	}

	@Override
	public void statusUpdate(Object object, String status) {
		
		bpm.incrementProgress(5);
		JLog.debug("RequestStatus: " + status);
	}

	@Override
	public void requestError(JashException exc, Object parameter) {
		
		bpm.incrementProgress(5);
		JLog.debug("RequestError: " + exc.getMessage());
		JLog.printStackTrace(exc);
	}
}
