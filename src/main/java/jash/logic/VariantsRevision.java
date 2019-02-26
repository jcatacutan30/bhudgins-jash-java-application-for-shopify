package jash.logic;

import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import jash.api.Response;
import jash.entity.ShopifyVariant;
import jash.helpers.JashException;

public class VariantsRevision extends VariantsCreation {

	public static synchronized void addToQueue(ShopifyVariant shopVar) {
		
		variantQueue.add(shopVar);
		
		if (!isRunning.get()) {
			
			isRunning.set(true);
			for (int ctr = 0; ctr < maxThreads; ctr++) {
				variantsCreationFutures.add(
					BThread.addCompService(new VariantsRevision())
				);
			}
		}
	}

	@Override
	public void response(Response response) {

		ShopifyVariant shopVar = (ShopifyVariant) response.data.get("parameter");
		JLog.debug("Revised " + shopVar.getLabel());
		bpm.incrementProgress(1);
	}
	
	@Override
	public void statusUpdate(Object obj, String status) {
		
	}

	@Override
	public void requestError(JashException exc, Object parameter) {

		ShopifyVariant shopVar = (ShopifyVariant) parameter;
		
		if (exc.getMessage().equals("Error processing response")) {
			variantQueue.add(shopVar);
		}
		else {
			JLog.error(shopVar.getLabel() + " - " + exc.getMessage());
			bpm.incrementProgress(1);
		}
	}
}
