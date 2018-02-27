package jash.api;

import java.sql.SQLException;
import java.util.concurrent.atomic.AtomicBoolean;

import jash.helpers.JashException;

public class Throttle{
	
	private static final Object keysLock = new Object();
	private static AtomicBoolean running = new AtomicBoolean();
	
	private static void keyLogger() {
		
		/*
		
		Callable<Object> updater = new Callable<Object>() {

			public Object call() {
				
				while (true) {
					
					int ctr = 0;
					
					for (Key k : Key.getAll()) {
						
						JLabel lbl = (JLabel) GenerationUI.getJComp("throttleCount" + ctr);
						lbl.setText(Integer.toString(k.getAvailableThrottle()));
						ctr++;
					}
					
					Helper.secondSleep(1);
				}
			}
		};
		
		JashThreading.execService.submit(updater);
		*/
	}
	
	public static Key getKey() throws SQLException, JashException {
		
		Key key = null;
				
		synchronized(keysLock) {
			
			if (!running.get()) {
				keyLogger();
				running.set(true);;
			}
			
			while (key == null) {
					
				for (Key k : Key.getByStoreId()) {
					
					int at = k.getAvailableThrottle();
					
					if (at > 5 && !k.isLocked()) {
						key = k;
						break;
					}
				}
			}
			
			key.reserve();
		}
		
		return key;
	}
}
