package jash.logic;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import com.google.common.base.Joiner;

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
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;
import jash.ui.tables.ListingLogTableData;

public class ProductsCreation implements RequestListener, Callable<Object> {
	
	private static ConcurrentLinkedQueue<ShopifyProduct> prodQueue = new ConcurrentLinkedQueue<>();
	private static AtomicBoolean isRunning = new AtomicBoolean(false);

	private static BProgressMonitor bpm;
	private static int maxThreads = 20;
	
	private static List<Future<Object>> productsCreationFutures = new ArrayList<>();
	
	
	public static void create(int product, int device, int lineup, int brand, int currencyId) {
		
		Generator gen = new Generator(product, device, lineup, brand, currencyId);
		
		gen.addListener(new IBProgressMonitor() {
			
			@Override
			public void done(Object result) {
				
				@SuppressWarnings("unchecked")
				Collection<ShopifyProduct> prods = (Collection<ShopifyProduct>) result;
				ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
				
				for (ShopifyProduct sp : prods) {
					
					ListingLogTableData dta = new ListingLogTableData(sp);
					logTable.addRecord(dta);
					addToQueue(sp);
				}
				
			}
			
			@Override
			public void error(Exception exc) {
				
				bpm.error(exc);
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
	
	public static void setProgressMonitor(BProgressMonitor progress) {
		bpm = progress;
		VariantsCreation.setProgressMonitor(progress);
	}
	
	public static void removeFromQueue(String variationLabel) {
		for (ShopifyProduct shopProd : prodQueue) {
			if (shopProd.getVariantLabel().equals(variationLabel)) {
				prodQueue.remove(shopProd);
				return;
			}
		}
	}

	public static synchronized void addToQueue(ShopifyProduct prod) {
		
		prodQueue.add(prod);
		bpm.incrementTotalProgress(5 + prod.getVariants().size());
		
		/*
		 *  Start builder threads
		 *  if not yet started
		 *  
		 */
		if (!isRunning.get()) {
			
			isRunning.set(true);
			for (int ctr = 0; ctr < maxThreads; ctr++) {
				productsCreationFutures.add(
					BThread.addCompService(new ProductsCreation())
				);
			}
		}
	}
	
	public Object call() {
		
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		
		int trials = 0;
		
		while (trials < 3) {
			
			ShopifyProduct shopProd = null;
			
			try {
				
				shopProd = prodQueue.remove();
				
			} catch (NoSuchElementException e) {
				
				trials++;
				BThread.sleepSeconds(1);
				continue;
			}
			
			
			try {

				String retry = "";
				if (shopProd.getRetries() > 0)
					retry = " (" + shopProd.getRetries() + ") ";
				
				logTable.updateRemarks(shopProd.getVariantLabel(), "Creating Shopify product" + retry);
				
				AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_CREATE, shopProd);
				req.addListener(this);
				req.call();
				
			} catch (Exception e) {
				
				logTable.updateRemarks(shopProd.getVariantLabel(), "Error - " + e.getMessage());
				JLog.error(shopProd.getVariantLabel() + " - " + e.getMessage());
				JLog.printStackTrace(e);
				continue;
			}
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

	@Override
	public void response(Response response) {

		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		ShopifyProduct shopProd = (ShopifyProduct) response.data.get("parameter");

		
		@SuppressWarnings("unchecked")
		List<String> errors = (ArrayList<String>) response.data.get("errors");
		
		if (errors.size() > 0) {

			ProductsDeletion.setProgressMonitor(new BProgressMonitor());
			ProductsDeletion.addToQueue(shopProd.getProductId());
			
			if (errors.contains("Incomplete images")) {
				
				bpm.incrementProgress(5 + shopProd.getVariants().size());
				List<String> missingImages = Image.check(shopProd);
				
				if (missingImages.size() > 0) {
					
					String report = "Missing images:\n";
					for (String img : missingImages) {
						img = img.substring(0, img.indexOf('?'));
						report = report + img.replace("https://elcellonline.com/atg/", "") + "\n";
						
					}
					
					logTable.updateRemarks(shopProd.getVariantLabel(), report);
				}
				else {
					
					List<String> allImages = new ArrayList<>();
					for (String url : shopProd.getImages())
						allImages.add(url);
					for (ShopifyVariant shopVar : shopProd.getVariants())
						allImages.add(shopVar.getImageUrl());
					
					
					logTable.updateRemarks(shopProd.getVariantLabel(),
							"Retrying. Shopify's unable to load some image/s. " + Joiner.on(",").join(allImages));
					
					addToQueue(shopProd);
				}

				return;
			}
			
			logTable.updateRemarks(shopProd.getVariantLabel(), "Errors: " + Joiner.on(", ").join(errors));
			bpm.incrementProgress(5);
			
			return;
		}
		
		try {
			addData(SProduct.fromShopifyProduct(shopProd));
		} catch (Exception exc) {
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}

		logTable.updateProductId(shopProd.getVariantLabel(), shopProd.getProductId());
		logTable.updateRemarks(shopProd.getVariantLabel(), "Updating variants");
		
		for (ShopifyVariant shopVar : shopProd.getVariants()) {
			shopVar.setProduct(shopProd);
			VariantsCreation.addToQueue(shopVar);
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
	public void statusUpdate(Object obj, String status) {

		ShopifyProduct shopProd = (ShopifyProduct) obj;
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");

		if (status.equals("Error processing response"))
			status = "Retrying. " + status;
		
		logTable.updateRemarks(shopProd.getVariantLabel(), status);
	}

	@Override
	public void requestError(JashException exc, Object parameter) {

		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		ShopifyProduct shopProd = (ShopifyProduct) parameter;

		ProductsCreation.removeFromQueue(shopProd.getVariantLabel());
		bpm.incrementProgress(5 + shopProd.getVariants().size());
		
		try {
			AdminProducts req = new AdminProducts(ApiAction.PRODUCT_DELETE, shopProd.getProductId());
			req.call();
		}
		catch (Exception e) {
			
		}
		
		String errorMsg = exc.getMessage();
		
		if (errorMsg.equals("Error processing response")) {
			errorMsg = "Retrying. " + errorMsg;
			addToQueue(shopProd);
		}

		logTable.updateRemarks(shopProd.getVariantLabel(), errorMsg);
	}
}
