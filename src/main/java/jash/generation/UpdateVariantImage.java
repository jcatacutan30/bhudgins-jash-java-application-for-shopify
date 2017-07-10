package jash.generation;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import jash.api.RequestListener;
import jash.api.Response;
import jash.helpers.JashException;

public class UpdateVariantImage implements ProcessListener, Runnable{

	private List<ProcessListener> listeners = new ArrayList<>();
	
	private int variantId;
	private int imageId;
	
	public void _UpdateVariantImage(int vId, int iId) {
		
		variantId = vId;
		imageId = iId;
	}
	
	public void run() {
		
		
	}
	
	public void addListener(ProcessListener l) {
		listeners.add(l);
	}

	@Override
	public void processDone(Map<String, Object> result) {
		
		for (ProcessListener l : listeners)
			l.processDone(result);
	}

	@Override
	public void processError(JashException e) {
		
		for (ProcessListener l : listeners)
			l.processError(e);
	}
}
