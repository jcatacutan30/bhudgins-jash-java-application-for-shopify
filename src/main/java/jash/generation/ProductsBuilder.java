package jash.generation;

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
import jash.logging.JLog;
import jash.ui.generation.LogTable;
import jash.ui.generation.GenerationUI;

public class ProductsBuilder implements RequestListener, Callable<Object> {
	
	private static ConcurrentLinkedQueue<ShopifyProduct> prodQueue = new ConcurrentLinkedQueue<>();
	private static AtomicBoolean isRunning = new AtomicBoolean(false);
	
	private static int maxThreads = 1;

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
			JLog.info("Product builders running");
		}
		
		/* 
		 *  Add to queue to process
		 *  
		 */
		prodQueue.add(prod);
	}
	
	public Object call() {
		
		LogTable logTable = (LogTable) GenerationUI.getJComp("generationTable");
		
		while (true) {
			
			/*
			 *  Check if queue is not empty
			 *  
			 */
			ShopifyProduct shopProd = null;
			
			try {
				
				shopProd = prodQueue.remove();
				
			} catch (NoSuchElementException e) {
				
				Helper.secondSleep(1);
				continue;
			}

			
			/*
			 *  Product creation
			 *  
			 */
			JLog.info("Product " + shopProd.getVariantLabel() + " building");
			
			shopProd.setStatus(ShopifyProduct.STATUS_ONGOING);
			logTable.updateRemarks(shopProd.getVariantLabel(), "Sending request");
			
			AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_CREATE, shopProd);
			req.addListener(this);
			JashThreading.service.submit(req);
			
			Helper.secondSleep(2);
		}
	}

	@Override
	public void response(Response response) {
		
		ApiAction action = (ApiAction) response.data.get("apiAction");
		
		if (action.equals(ApiAction.PRODUCTS_CREATE)) {

			LogTable logTable = (LogTable) GenerationUI.getJComp("generationTable");
			ShopifyProduct shopProd = (ShopifyProduct) response.data.get("parameter");
			
			@SuppressWarnings("unchecked")
			List<String> errors = (List<String>) response.data.get("errors");
			if (errors.size() > 0) {
				
				logTable.updateRemarks(shopProd.getVariantLabel(), Joiner.on(", ").join(errors));
				
				if (shopProd.getProductId() == null)
					return;
				
				AdminProducts req = new AdminProducts(ApiAction.PRODUCT_DELETE, shopProd.getProductId());
				req.addListener(this);
				JashThreading.service.submit(req);
				
				return;
			}
	
			logTable.updateProductId(shopProd.getVariantLabel(), shopProd.getProductId());
			logTable.updateRemarks(shopProd.getVariantLabel(), "Updating variants");
			JLog.info("Product " + shopProd.getVariantLabel() + " created");
			
			for (ShopifyVariant shopVar : shopProd.getVariants()) {
				shopVar.setProduct(shopProd);
				VariantsBuilder.addToQueue(shopVar);
			}
		}
	}
	
	@Override
	public void statusUpdate(Object obj, String status) {

		ShopifyProduct shopProd = (ShopifyProduct) obj;
		LogTable logTable = (LogTable) GenerationUI.getJComp("generationTable");
		
		logTable.updateRemarks(shopProd.getVariantLabel(), status);
	}

	@Override
	public void error(JashException exc, Object parameter) {

		JLog.error("Request error: " + exc.getMessage());
	}
}
