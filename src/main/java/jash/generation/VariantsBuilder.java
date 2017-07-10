package jash.generation;

import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import jash.api.AdminVariants;
import jash.api.RequestListener;
import jash.api.Response;
import jash.entity.ShopifyVariant;
import jash.helpers.Helper;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import jash.logging.JLog;
import jash.ui.generation.GenerationUI;
import jash.ui.generation.LogTable;

public class VariantsBuilder implements RequestListener, Callable<Object> {
	
	private static ConcurrentLinkedQueue<ShopifyVariant> variantQueue = new ConcurrentLinkedQueue<>();
	private static AtomicBoolean isRunning = new AtomicBoolean(false);
	
	private static int maxThreads = 1;
	
	public static void addToQueue(ShopifyVariant shopVar) {
		
		if (!isRunning.get()) {
			
			for (int ctr = 0; ctr < maxThreads; ctr++)
				JashThreading.service.submit(new VariantsBuilder());
			
			isRunning.set(true);
			JLog.info("Variants builder running");
		}
		
		variantQueue.add(shopVar);
	}

	@Override
	public Object call() throws Exception {

		while (true) {
			
			/*
			 *  Check if queue is not empty
			 *  
			 */
			ShopifyVariant shopVar = null;
			
			try {
				
				shopVar = variantQueue.remove();
				
			} catch (NoSuchElementException e) {
				
				Helper.secondSleep(1);
				continue;
			}

			/*
			 *  Variant update
			 *  
			 */

			JLog.info("Variant " + shopVar.getLabel() + " updating");
			
			shopVar.setStatus(ShopifyVariant.STATUS_ONGOING);
			
			AdminVariants req = new AdminVariants(shopVar);
			req.addListener(this);
			JashThreading.service.submit(req);
		}
	}

	@Override
	public void response(Response response) {

		LogTable logTable = (LogTable) GenerationUI.getJComp("generationTable");
		ShopifyVariant shopVar = (ShopifyVariant) response.data.get("parameter");
		logTable.incrementRevisedVariant(shopVar.getProductId());
	}
	
	@Override
	public void statusUpdate(Object obj, String status) {
		
		ShopifyVariant shopVar = (ShopifyVariant) obj;
		LogTable logTable = (LogTable) GenerationUI.getJComp("generationTable");
		logTable.updateRemarks(shopVar.getProduct().getVariantLabel(), status);
	}

	@Override
	public void error(JashException exc, Object parameter) {

		JLog.error(exc.getMessage());
	}


}
