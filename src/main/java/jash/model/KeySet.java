package jash.model;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;
import jash.helpers.Helper;

public class KeySet extends Helper{
	
	private int id;
	private String name;
	private int country;
	private Store store;
	
	private static Map<Integer, KeySet> keySets = new HashMap<>();
	private static int activeKeysetId;
	
	public KeySet(int i, String n, String u, int c, int sid) {
		id = i;
		name = n;
		country = c;
		store = Store.getById(sid);
	}
	
	public int getId() {
		return id;
	}
	
	public int getStoreId() {
		return store.getId();
	}
	
	public int getCountryId() {
		return country;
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
	
	public static KeySet getActiveKeySet() {
		
		return keySets.get(activeKeysetId);
	}
	
	public static List<KeySet> getAll() throws SQLException {
		
		keySets.clear();
		
		String query = "SELECT" + 
					" sats.TokenSetID," + 
					" sats.Name," + 
					" ss.URL," + 
					" ss.CountryID," +
					" ss.StoreID" +
				" FROM shopify.api_token_sets AS sats" + 
				" LEFT JOIN shopify.stores AS ss USING (StoreID)";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		Connection con = Database.connect(mainDB[0], mainDB[1], mainDB[2]);
		
		rs = Database.query(con, query);
		
		while (rNext()) {
			keySets.put(
				rInt("TokenSetID"),
				new KeySet(
					rInt("TokenSetID"),
					rStr("Name"),
					rStr("URL"),
					rInt("CountryID"),
					rInt("StoreID")
				)
			);
		}
		
		Database.close(con, rs);
		
		return new ArrayList<>(keySets.values());
	}
}
