package jash.api;

import java.util.concurrent.Callable;

import javax.swing.JLabel;

import jash.helpers.Helper;
import jash.helpers.JashThreading;
import jash.logging.JLog;
import jash.ui.generation.GenerationUI;

public class Throttle{
	
	private static final Object keysLock = new Object();
	private static Boolean running = false;
	
	private static void keyLogger() {
		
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
	}
	
	public static Key getKey() {

		synchronized(keysLock) {
			
			if (!running) {
				keyLogger();
				running = true;
			}
		}
		
		Key key = null;
				
			while (key == null) {
				
				synchronized(keysLock) {
				
					int availableThrottle = 0;
						
					for (Key k : Key.getAll()) {
						
						int at = k.getAvailableThrottle();
						
						if (at > 7) {
							key = k;
							break;
						}
						
						if (at >= availableThrottle) {
							key = k;
							availableThrottle = at;
						}
					}
				}
				
				Helper.millisecondSleep(200);
			}
		
		key.throttle();
		
		return key;
	}
}
