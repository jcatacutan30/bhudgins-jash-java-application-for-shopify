package jash.generation;

import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import jash.api.AdminVariants;
import jash.api.RequestListener;
import jash.api.Response;
import jash.entity.ShopifyVariant;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;

public class VariantsBuilder implements RequestListener, Callable<Object> {
	
	private static ConcurrentLinkedQueue<ShopifyVariant> variantQueue = new ConcurrentLinkedQueue<>();
	private static AtomicBoolean isRunning = new AtomicBoolean(false);
	
	private static int maxThreads = 30;
	
	public static synchronized void addToQueue(ShopifyVariant shopVar) {
		
		if (!isRunning.get()) {
			
			isRunning.set(true);
			
			for (int ctr = 0; ctr < maxThreads; ctr++)
				JashThreading.service.submit(new VariantsBuilder());
		}
		
		variantQueue.add(shopVar);
	}

	@Override
	public Object call() throws Exception {

		while (!ProgressMonitor.isDone()) {
			
			ShopifyVariant shopVar = null;
			try {
				shopVar = variantQueue.remove();
			} catch (NoSuchElementException e) {
				BThread.sleepSeconds(1);
				continue;
			}
			
				
			try {
				
				AdminVariants req = new AdminVariants(shopVar, shopVar.getProduct().getStoreId());
				req.addListener(this);
				req.call();

			} catch (Exception e) {

				ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
				logTable.updateRemarks(shopVar.getProduct().getVariantLabel(), "Error - " + e.getMessage());
				JLog.printStackTrace(e);
			}
		}
		
		isRunning.set(false);
		return null;
	}

	@Override
	public void response(Response response) {

		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		ShopifyVariant shopVar = (ShopifyVariant) response.data.get("parameter");
		logTable.incrementRevisedVariant(shopVar.getProductId());
		ProgressMonitor.incrementProgress(1);
	}
	
	@Override
	public void statusUpdate(Object obj, String status) {
		
		if (status.equals("Error processing response")) {
			// return;
		}
		
		ShopifyVariant shopVar = (ShopifyVariant) obj;
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
			
		logTable.updateRemarks(shopVar.getProduct().getVariantLabel(), status);
	}

	@Override
	public void error(JashException exc, Object parameter) {

		JLog.error(exc.getMessage());
		ProgressMonitor.incrementProgress(1);
		
		if (exc.getMessage().equals("Error processing response")) {
			variantQueue.add((ShopifyVariant) parameter);
		}
	}


}
