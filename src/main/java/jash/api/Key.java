package jash.api;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;

import jash.helpers.Helper;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import jash.model.Database;

public class Key implements Callable<Object>{

	private static Map<Integer, List<Key>> keys = new HashMap<>();

	private String key;
	private String password;
	private String storeURL;
	
	public static final int bucketLimit = 10;
	 
	private AtomicInteger bucket =  new AtomicInteger(0);
	private AtomicInteger reserved = new AtomicInteger(0);
	
	private AtomicBoolean locked = new AtomicBoolean();;
	
	public Key(String k, String p, String s) {
		
		key = k;
		password = p;
		storeURL = s;
		
		JashThreading.service.submit(this);
	}
	
	public Object call() {

		// Leak
		
		while (true) {
			
			IntUnaryOperator iuo = x -> (x > 0) ? (x > 1 ? x - 2 : x - 1) : x;
			bucket.getAndUpdate(iuo);

			Helper.millisecondSleep(1500);
		}
	}
	
	public void reserve() {
		
		reserved.incrementAndGet();
	}
	
	public void throttle() {
		
		while (locked.get())
			Helper.millisecondSleep(300);

		while (true) {
	
			if (bucket.get() < bucketLimit) {
				
				int ctr = bucket.incrementAndGet();

				if (ctr <= bucketLimit) {
					reserved.decrementAndGet();
					locked.set(true);
					return;
				}
			}
			
			Helper.millisecondSleep(1200);
		}
	}
	
	public synchronized void release() {
		locked.set(false);
	}
	
	public synchronized Boolean isLocked() {
		return locked.get();
	}
	
	public int getAvailableThrottle() {

		return bucketLimit - bucket.get() - reserved.get();
	}

	public String getKey() {
		return key;
	}

	public String getPassword() {
		return password;
	}
	
	public static List<Key> getByStoreId() throws SQLException, JashException {
		
		if (keys.isEmpty())
			Key.loadKeys();
		
		if (!keys.containsKey(1))
			throw new JashException("No keys found for store with ID: " + Integer.toString(1));
		
		return keys.get(1);
	}
	
	static String getUrlByStoreId(int storeId) throws SQLException, JashException {
		
		if (keys.isEmpty())
			Key.loadKeys();
		
		if (!keys.containsKey(storeId))
			throw new JashException("No keys found for store with ID: " + Integer.toString(storeId));
		
		return keys.get(storeId).get(0).storeURL;
	}
	
	private static void loadKeys() throws SQLException {
		
		String query = Helper.P("keysQuery");
		
		Connection con = Database.connectReader();
		ResultSet rs = Database.query(con, query);
		
		while (rs.next()) {
			
			int storeId = rs.getInt("StoreID");
			
			if (!keys.containsKey(storeId))
				keys.put(storeId, new ArrayList<Key>());
			
			Key key = new Key(rs.getString("Key"), rs.getString("Password"), rs.getString("URL"));
			keys.get(storeId).add(key);
		}
			
		Database.close(con, rs); 
	}
}
