package jash.logic;

import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.atomic.AtomicInteger;

import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import jash.api.AdminMetafields;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.helpers.JashException;
import jash.model.StoreTranslation;

public class StoreMetafieldsCreation implements RequestListener {
	
	private static BProgressMonitor bpm;
	private static AtomicInteger activeRequests = new AtomicInteger();

	public static void update() {				
		
		Map<String, Map<String, String>> metas = StoreTranslation.getMeta();
		
		
		int total = 0;
		for (Entry<String, Map<String, String>> entry1 : metas.entrySet())
			total += entry1.getValue().size();
		
		if (bpm != null)
			bpm.setTotalProgress(total);
		
		
		for (Entry<String, Map<String, String>> entry1 : metas.entrySet()) {
			
			String ns = entry1.getKey();
			for (Entry<String, String> entry2 : entry1.getValue().entrySet()) {
				
				String val = entry2.getValue();
				if (val == null || val.trim().length() == 0)
					val = "null";

				Map<String, String> opts2 = new HashMap<>();
				opts2.put("namespace", ns);
				opts2.put("key", entry2.getKey());
				opts2.put("value", val);
				opts2.put("value_type", "string");

				while (activeRequests.get() >= 3)
					BThread.sleepMilliseconds(500);
				
				activeRequests.incrementAndGet();
				
				AdminMetafields req2 = new AdminMetafields(ApiAction.METAFIELDS_CREATE, opts2);
				req2.addListener(new StoreMetafieldsCreation());
				BThread.addCompService(req2);
			}
		}
	}

	public static void setProgressMonitor(BProgressMonitor bpm) {
		StoreMetafieldsCreation.bpm = bpm;
		StoreMetafieldsCreation.bpm.reset();
	}
	
	public static void progressed() {

		bpm.incrementProgress();
		bpm.updateMainStatus("Updated " + bpm.getProgress()
			+ " of " + bpm.getTotalProgress() + " metafields");
		activeRequests.decrementAndGet();
	}

	@Override
	public void response(Response response) {
		// TODO Auto-generated method stub
		progressed();
	}

	@Override
	public void requestError(JashException exc, Object parameter) {
		// TODO Auto-generated method stub
		progressed();
	}

	@Override
	public void statusUpdate(Object object, String status) {}
}
