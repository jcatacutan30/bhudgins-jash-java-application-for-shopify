package jash.api;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;

import jash.helpers.Helper;
import jash.helpers.JashThreading;
import jash.logging.JLog;

public class Key implements Callable<Object>{

	private final Object counterLock = new Object();
	
	private final int bucketLimit = 10;
	private final int perSecondLeak = 2;
	private int counter = 0;
	
	private static List<Key> keys = new ArrayList<>();

	private String key;
	private String password;
	
	static {

		keys.add(new Key("3989f6ea227eb3ed5a68eccfdaaef857", "f8e659928bba071918454539078d2a61"));
		keys.add(new Key("2b61ac8799daf9c1e94b7438f15f6ce2", "9821c0f042f4078b706d0a74af14e6df"));
		keys.add(new Key("c951f68fd707d661a49dc445535f3146", "beeecbc288319e8e1d9ee0cc66d69c5c"));
		keys.add(new Key("a530a458e9ef97579053016f0a462416", "b0fcbfb0697ab91cc873df003b436e0d"));		
		keys.add(new Key("692e091b735269ce836ab7f3698d6edb", "bad4ea9c4bf2ea15d8fe23eb5e6048f7"));
		keys.add(new Key("cc1d9a157c73050a787ea54f0d183371", "2c6e2c98bbd531b0f574fdb21fa6efe8"));
		keys.add(new Key("23c03e5cb3e18380eb31b41443932ab2", "9bdbcf3c091d2cbb492579931699c89a"));
		keys.add(new Key("8f512b0755d94939c0ac27a73190fc4a", "fd12e5875d5714363b7368b806f1d92f"));
		
	}
	
	public Key(String k, String p) {
		
		key = k;
		password = p;
		
		JashThreading.service.submit(this);
	}
	
	public Object call() {

		while (true) {
			
			synchronized(counterLock) {
				
				counter -= perSecondLeak;
				if (counter < 0)
					counter = 0;
			}

			Helper.secondSleep(1);
		}
	}
	
	public void throttle() {

		while (true) {
			
			synchronized(counterLock) {
	
				if (counter <= bucketLimit) {
					counter++;
					break;
				}
			}
			
			Helper.secondSleep(1);
		}
	}
	
	public synchronized int getAvailableThrottle() {

		synchronized(counterLock) {
			return (bucketLimit - counter);
		}
	}

	public String getKey() {
		return key;
	}

	public String getPassword() {
		return password;
	}
	
	public static List<Key> getAll() {
		return keys;
	}
}
