package jash.model;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;

public class KeySet {
	
	private int id;
	private String name;
	private int currency;
	private Store store;
	
	private static Map<Integer, KeySet> keySets = new HashMap<>();
	private static int activeKeysetId = -1;
	
	public KeySet(int i, String n, String u, int c, int sid) {
		id = i;
		name = n;
		currency = c;
		store = Store.getById(sid);
	}
	
	public int getId() {
		return id;
	}
	
	public int getStoreId() {
		return store.getId();
	}
	
	public int getCurrencyId() {
		return currency;
	}
	
	public String getName() {
		return store.getDescription() + " - " + name;
	}
	
	public Store getStore() {
		return store;
	}
	
	public String toString() {
		return getName();
	}
	
	public static void setActiveKeySet(int id) {
		
		if (keySets.containsKey(id))
			activeKeysetId = id;
	}
	
	public static boolean hasActive() {
		return (activeKeysetId > -1);
	}
	
	public static KeySet getActiveKeySet() {
		
		if (activeKeysetId == -1)
			return null;
		
		return keySets.get(activeKeysetId);
	}
	
	public static List<KeySet> getAll() throws SQLException {
		
		keySets.clear();
		
		String query = "SELECT" + 
					" sats.TokenSetID," + 
					" sats.Name," + 
					" ss.URL," + 
					" ss.CurrencyID," +
					" ss.StoreID" +
				" FROM shopify.api_token_sets AS sats" + 
				" LEFT JOIN shopify.stores AS ss USING (StoreID)";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		dq.query(query);
		
		while (dq.next()) {
			keySets.put(
				dq.getInt("TokenSetID"),
				new KeySet(
					dq.getInt("TokenSetID"),
					dq.getString("Name"),
					dq.getString("URL"),
					dq.getInt("CurrencyID"),
					dq.getInt("StoreID")
				)
			);
		}
		
		dq.close();
		
		return new ArrayList<>(keySets.values());
	}
}
