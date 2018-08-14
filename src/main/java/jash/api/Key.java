package jash.api;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.IntUnaryOperator;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;
import hudgins.bobby.process.BThread;
import jash.Jash;
import jash.helpers.JashThreading;
import jash.model.KeySet;

public class Key implements Callable<Object>{

	private static List<Key> keys = new ArrayList<>();
	private static final Object keysLock = new Object();

	private int id;
	private String key;
	private String password;
	private String storeURL;
	
	public static final int bucketLimit = 40;
	//public static final int leakRate = 2;
	 
	private AtomicInteger bucket =  new AtomicInteger(0);
	// private AtomicInteger reserved = new AtomicInteger(0);
	// private AtomicBoolean locked = new AtomicBoolean();
	
	public Key(int i, String k, String p, String s) {
		
		id = i;
		key = k;
		password = p;
		storeURL = s;
		
		JashThreading.service.submit(this);
	}

	
	public static Key getAvailableKey() {
		
		Key aKey = null;
				
		synchronized(keysLock) {
			
			while (aKey == null) {
				
				for (Key k : Key.getKeys()) {
					
					if (k.getAvailableThrottle() > 5)
						aKey = k;
				}
				
				BThread.sleepMilliseconds(200);
			}
		}
		
		aKey.use();
		return aKey;
	}

	// Leak
	public Object call() {
		
		IntUnaryOperator iuo = x -> (x > 0) ? (x > 1 ? x - 2 : x - 1) : x;

		while (true) {
			
			bucket.getAndUpdate(iuo);
			// JLog.debug(getId() + " - " + getAvailableThrottle());
			BThread.sleepMilliseconds(1100);
		}
	}
	
	/*
	public void throttle() {
		
		while (locked.get())
			Helper.millisecondSleep(100);

		while (true) {
	
			if (bucket.get() < bucketLimit) {
				
				int ctr = bucket.incrementAndGet();

				if (ctr + reserved.get() <= bucketLimit) {
					locked.set(true);
					return;
				}
			}
			
			Helper.millisecondSleep(1200);
		}
	}
	*/
	
	public synchronized void use() {
		bucket.incrementAndGet();
	}
	
	/*
	public synchronized Boolean isLocked() {
		return locked.get();
	}
	*/
	
	public int getAvailableThrottle() {

		return bucketLimit - bucket.get();
	}

	public int getId() {
		return id;
	}
	
	public String getKey() {
		return key;
	}

	public String getPassword() {
		return password;
	}
	
	public String getURL() {
		return storeURL;
	}
	
	public static List<Key> getKeys() {
		
		if (keys.isEmpty()) {
			try {
				loadKeys();
			} catch (SQLException e) {
				Jash.exit(e);
			}
		}
		
		return keys;
	}
	
	public static void loadKeys() throws SQLException {
		
		String query = BProp.get("keysQuery").replace("___token_set_id___", Integer.toString(KeySet.activeKeyset.getId()));
		
		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		
		Connection con = null;
		ResultSet rs = null;
		
		try {
			
			con = Database.connect(mainDB[0], mainDB[1], mainDB[2]);
			rs = Database.query(con, query);
			
		} catch (SQLException e) {
			
			Database.close(con, rs);
			throw e;
		}
		
		while (rs.next()) {
			
			keys.add(
				new Key(
					rs.getInt("KeyID"),
					rs.getString("Key"),
					rs.getString("Password"),
					rs.getString("StoreURL")
				)
			);
		}
			
		Database.close(con, rs);
		
		if (keys.isEmpty())
			Jash.exit(new Exception("No keys available"));
	}
}
