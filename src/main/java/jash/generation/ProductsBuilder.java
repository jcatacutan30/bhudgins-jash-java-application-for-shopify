package jash.generation;

// import java.text.DateFormat;
// import java.text.SimpleDateFormat;
import java.util.ArrayList;
// import java.util.Date;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import com.google.common.base.Joiner;

import jash.api.AdminProducts;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;
import jash.helpers.Helper;
// import jash.helpers.Helper;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import hudgins.bobby.logging.JLog;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;

public class ProductsBuilder implements RequestListener, Callable<Object> {
	
	private static ConcurrentLinkedQueue<ShopifyProduct> prodQueue = new ConcurrentLinkedQueue<>();
	private static AtomicBoolean isRunning = new AtomicBoolean(false);
	
	private static int maxThreads = 20;
	
	public static void removeFromQueue(String variationLabel) {
		for (ShopifyProduct shopProd : prodQueue) {
			if (shopProd.getVariantLabel().equals(variationLabel)) {
				prodQueue.remove(shopProd);
				return;
			}
		}
	}

	public static void addToQueue(ShopifyProduct prod) {
		
		/* 
		 *  Add to queue to process
		 *  
		 */
		prodQueue.add(prod);
		ProgressMonitor.incrementTotal((5 + prod.getVariants().size()));
		
		/*
		 *  Start builder threads
		 *  if not yet started
		 *  
		 */
		if (!isRunning.get()) {
			
			JLog.debug("Starting " + maxThreads + " ProductBuilder");
			
			isRunning.set(true);
			
			for (int ctr = 0; ctr < maxThreads; ctr++)
				JashThreading.service.submit(new ProductsBuilder());
		}
	}
	
	public Object call() {
		
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		
		while (!ProgressMonitor.isDone()) {
			
			// DateFormat df = new SimpleDateFormat("dd/MM/yy HH:mm:ss");
			// Date dateobj = new Date();
			
			// JLog.debug("ProductBuilder running... " + df.format(dateobj));
			
			/*
			 *  Check if queue is not empty
			 *  
			 */
			ShopifyProduct shopProd = null;
			
			try {
				
				shopProd = prodQueue.remove();

				String retry = "";
				if (shopProd.getRetries() > 0)
					retry = "Retry (" + shopProd.getRetries() + ") ";
				
				logTable.updateRemarks(shopProd.getVariantLabel(), retry + "Creating Shopify product");
				
				AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_CREATE, shopProd.getStoreId(), shopProd);
				req.addListener(this);
				req.call();
				// JashThreading.service.submit(req);
				// Helper.secondSleep(1);
				
			} catch (NoSuchElementException e) {
				
				Helper.secondSleep(2);
				continue;
			}
		}
		
		isRunning.set(false);
		return null;
	}

	@Override
	public void response(Response response) {

		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		ShopifyProduct shopProd = (ShopifyProduct) response.data.get("parameter");

		// logTable.updateRemarks(shopProd.getVariantLabel(), "Response received");
		
		@SuppressWarnings("unchecked")
		List<String> errors = (ArrayList<String>) response.data.get("errors");


		// logTable.updateRemarks(shopProd.getVariantLabel(), "Errors fetched: " + errors.size());
		
		if (errors.size() > 0) {

			// logTable.updateRemarks(shopProd.getVariantLabel(), "Error, Deleting");
			AdminProducts req = new AdminProducts(ApiAction.PRODUCT_DELETE, shopProd.getStoreId(), shopProd.getProductId());
			req.call();
			// logTable.updateRemarks(shopProd.getVariantLabel(), "Error, Deleted");
			// JashThreading.service.submit(req);
			
			if (errors.contains("Incomplete images")) {
				// logTable.updateRemarks(shopProd.getVariantLabel(), "Error, Incomplete Images");
				
				ProgressMonitor.incrementProgress((5 + shopProd.getVariants().size()));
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
					
					// JLog.debug("Unable to load some image/s");
					// for (String uri : allImages)
					//	JLog.debug(uri);
					
					logTable.updateRemarks(shopProd.getVariantLabel(), "Retrying. Shopify's unable to load some image/s. " + Joiner.on(",").join(allImages));
					// Helper.secondSleep(1);
					
					addToQueue(shopProd);
				}

				return;
			}
			
			logTable.updateRemarks(shopProd.getVariantLabel(), "Errors: " + Joiner.on(", ").join(errors));
			ProgressMonitor.incrementProgress(5);
			
			return;
		}

		logTable.updateProductId(shopProd.getVariantLabel(), shopProd.getProductId());
		logTable.updateRemarks(shopProd.getVariantLabel(), "Updating variants");
		
		for (ShopifyVariant shopVar : shopProd.getVariants()) {
			shopVar.setProduct(shopProd);
			VariantsBuilder.addToQueue(shopVar);
		}
		
		ProgressMonitor.incrementProgress(5);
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
	public void error(JashException exc, Object parameter) {

		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		ShopifyProduct shopProd = (ShopifyProduct) parameter;

		ProductsBuilder.removeFromQueue(shopProd.getVariantLabel());
		ProgressMonitor.incrementProgress((5 + shopProd.getVariants().size()));
		
		try {
			AdminProducts req = new AdminProducts(ApiAction.PRODUCT_DELETE, shopProd.getStoreId(), shopProd.getProductId());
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
