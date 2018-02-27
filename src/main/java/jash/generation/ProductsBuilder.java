package jash.generation;

import java.util.ArrayList;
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
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import hudgins.bobby.logging.JLog;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;

public class ProductsBuilder implements RequestListener, Callable<Object> {
	
	private static ConcurrentLinkedQueue<ShopifyProduct> prodQueue = new ConcurrentLinkedQueue<>();
	private static AtomicBoolean isRunning = new AtomicBoolean(false);
	
	private static int maxThreads = 2;

	public static void addToQueue(ShopifyProduct prod) {
		
		/*
		 *  Start builder threads
		 *  if not yet started
		 *  
		 */
		if (!isRunning.get()) {
			for (int ctr = 0; ctr < maxThreads; ctr++)
				JashThreading.service.submit(new ProductsBuilder());
			
			isRunning.set(true);
		}
		
		/* 
		 *  Add to queue to process
		 *  
		 */
		prodQueue.add(prod);
	}
	
	public Object call() {
		
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		
		while (!ProgressMonitor.isDone()) {
			
			/*
			 *  Check if queue is not empty
			 *  
			 */
			ShopifyProduct shopProd = null;
			
			try {
				
				shopProd = prodQueue.remove();

				
				/*
				 *  Product creation
				 *  
				 */
				String retry = "";
				if (shopProd.getRetries() > 0)
					retry = "Retry (" + shopProd.getRetries() + ") ";
				
				logTable.updateRemarks(shopProd.getVariantLabel(), retry + "Creating Shopify product");
				
				AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_CREATE, shopProd.getStoreId(), shopProd);
				req.addListener(this);
				JashThreading.service.submit(req);
				
				Helper.secondSleep(1);
				
			} catch (NoSuchElementException e) {
				
				Helper.secondSleep(1);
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
		
		@SuppressWarnings("unchecked")
		List<String> errors = (ArrayList<String>) response.data.get("errors");
		if (errors.size() > 0) {
			
			AdminProducts req = new AdminProducts(ApiAction.PRODUCT_DELETE, shopProd.getStoreId(), shopProd.getProductId());
			req.addListener(this);
			JashThreading.service.submit(req);
			
			if (errors.contains("Incomplete images")) {
				
				List<String> missingImages = Image.check(shopProd);
				
				if (missingImages.size() > 0) {
					
					logTable.updateRemarks(shopProd.getVariantLabel(), "Missing image/s: " + Joiner.on(", ").join(missingImages));
					ProgressMonitor.incrementProgress(5);
				}
				else {
					
					List<String> allImages = new ArrayList<>();
					for (String url : shopProd.getImages())
						allImages.add(url);
					for (ShopifyVariant shopVar : shopProd.getVariants())
						allImages.add(shopVar.getImageUrl());
					
					JLog.debug("Unable to load some image/s");
					for (String uri : allImages)
						JLog.debug(uri);
					
					logTable.updateRemarks(shopProd.getVariantLabel(), "Retrying. Shopify's unable to load some image/s. " + Joiner.on(",").join(allImages));
					Helper.secondSleep(1);
					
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
		
		ProgressMonitor.incrementProgress(5);
		
		for (ShopifyVariant shopVar : shopProd.getVariants()) {
			shopVar.setProduct(shopProd);
			VariantsBuilder.addToQueue(shopVar);
		}
	}
	
	@Override
	public void statusUpdate(Object obj, String status) {

		ShopifyProduct shopProd = (ShopifyProduct) obj;
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		
		logTable.updateRemarks(shopProd.getVariantLabel(), status);
	}

	@Override
	public void error(JashException exc, Object parameter) {

		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		ShopifyProduct shopProd = (ShopifyProduct) parameter;
		
		logTable.updateRemarks(shopProd.getVariantLabel(), exc.getMessage());
		ProgressMonitor.incrementProgress(5);
	}
}
