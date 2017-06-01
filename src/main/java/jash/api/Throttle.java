package jash.api;

import jash.Helper;
import jash.logging.JLog;

public class Throttle extends Thread{

	private static final Object throttleLock = new Object();
	private static final Object counterLock = new Object();
	
	private static final int bucketLimit = 10;
	private static final int perSecondLeak = 2;
	private static int counter = 0;
	
	private static Throttle leak = null;
	
	public void run() {
		
		while (true) {
			
			Helper.sleep(1200);
			synchronized(counterLock) {
				
				counter -= perSecondLeak;
				if (counter < 0)
					counter = 0;
			}
			
		}
	}
	
	public static synchronized void throttle() {
		
		if (leak == null) {
			leak = new Throttle();
			leak.start();
		}
			
		while (true) {
			
			synchronized(counterLock) {

				if (counter <= bucketLimit) {
					counter++;
					break;
				}
			}
		}
	}
}
