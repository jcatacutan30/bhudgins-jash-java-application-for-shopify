package jash.logic;

import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;

import jash.api.AdminVariants;
import jash.api.RequestListener;
import jash.api.Response;
import jash.entity.ShopifyVariant;
import jash.helpers.JashException;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;

public class VariantsCreation implements RequestListener, Callable<Object> {
	
	protected static ConcurrentLinkedQueue<ShopifyVariant> variantQueue = new ConcurrentLinkedQueue<>();
	protected static AtomicBoolean isRunning = new AtomicBoolean(false);

	protected static BProgressMonitor bpm;
	protected static int maxThreads = 30;
	
	protected static List<Future<Object>> variantsCreationFutures = new ArrayList<>();
	
	public static void setProgressMonitor(BProgressMonitor progress) {
		bpm = progress;
	}
	
	public static synchronized void addToQueue(ShopifyVariant shopVar) {
		
		variantQueue.add(shopVar);
		
		if (!isRunning.get()) {
			
			isRunning.set(true);
			for (int ctr = 0; ctr < maxThreads; ctr++) {
				variantsCreationFutures.add(
					BThread.addCompService(new VariantsCreation())
				);
			}
		}
	}

	@Override
	public Object call() throws Exception {

		int trials = 0;
		
		while (trials < 3) {
			
			ShopifyVariant shopVar = null;
			try {
				shopVar = variantQueue.remove();
			} catch (NoSuchElementException e) {
				trials++;
				BThread.sleepSeconds(1);
				continue;
			}
			
				
			try {
				
				JLog.info("Revising " + shopVar.getLabel());
				AdminVariants req = new AdminVariants(shopVar);
				req.addListener(this);
				req.call();

			} catch (Exception e) {

				ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
				logTable.updateRemarks(shopVar.getProduct().getVariantLabel(), "Error - " + e.getMessage());
				
				JLog.error(shopVar.getProduct().getVariantLabel() + " - " + e.getMessage());
				JLog.printStackTrace(e);
				
				bpm.incrementProgress(1);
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
		bpm.incrementProgress(1);
		
		JLog.info("Revised " + shopVar.getLabel());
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
	public void requestError(JashException exc, Object parameter) {

		JLog.error(exc.getMessage());
		bpm.incrementProgress(1);
		
		if (exc.getMessage().equals("Error processing response")) {
			variantQueue.add((ShopifyVariant) parameter);
		}
	}


}
