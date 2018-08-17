package jash.model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;
import hudgins.bobby.logging.JLog;

public class Store {
	
	private static Map<Integer, Store> stores = new HashMap<>();

	public static Store getById(int sid) {
		
		if (stores.isEmpty()) {
			try {
				loadStores();
			} catch (Exception exc) {
				JLog.error(exc.getMessage());
				JLog.printStackTrace(exc);
				return null;
			}
		}
		
		return stores.get(sid);
	}
	
	private static void loadStores() throws SQLException {
		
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
		ResultSet rs = Database.query(con, query);
		
		while (rs.next()) {
			stores.put(
				rs.getInt("StoreID"),
				new Store(
					rs.getInt("StoreID"),
					rs.getString("URL"),
					rs.getString("Description"),
					rs.getInt("CountryID")
				)
			);
		}
		
		Database.close(con, rs);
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
		return url;
	}
	
	public String getDescription() {
		return description;
	}
	
	public int getCountryId() {
		return countryId;
	}
}
