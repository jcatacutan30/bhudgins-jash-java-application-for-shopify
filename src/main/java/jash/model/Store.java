package jash.model;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;

public class Store {
	
	private static Map<Integer, Store> stores = new HashMap<>();

	public static Store getById(int sid) {
		
		loadStores();
		return stores.get(sid);
	}
	
	public static Collection<Store> getAll() {
		
		loadStores();
		return stores.values();
	}
	
	private static void loadStores() {
		
		if (!stores.isEmpty())
			return;
		
		try {
		
			String query = "SELECT" + 
					" sats.TokenSetID," + 
					" sats.Name," +
					" ss.Description," +
					" ss.URL," + 
					" ss.CountryID," +
					" ss.StoreID" +
				" FROM shopify.api_token_sets AS sats" + 
				" LEFT JOIN shopify.stores AS ss USING (StoreID)";

			String tmp = BProp.get("mainDatabase");
			String[] mainDB = tmp.split(";");
			DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
			
			dq.query(query);
			
			while (dq.next()) {
				stores.put(
					dq.getInt("StoreID"),
					new Store(
						dq.getInt("StoreID"),
						dq.getString("URL"),
						dq.getString("Description"),
						dq.getInt("CountryID")
					)
				);
			}
			
			dq.close();
			
		} catch (Exception exc) {
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
	}
	
	private int id;
	private String url;
	private String description;
	private int countryId;
	
	Store(int i, String u, String d, int c) {
		
		id = i;
		url = u;
		description = d;
		countryId = c;
	}
	
	public int getId() {
		return id;
	}
	
	public String getUrl() {
		return url.replace("headcasedesigns.myshopify.com", "goheadcase.com");
	}
	
	public String getDescription() {
		return description;
	}
	
	public int getCountryId() {
		return countryId;
	}
}
