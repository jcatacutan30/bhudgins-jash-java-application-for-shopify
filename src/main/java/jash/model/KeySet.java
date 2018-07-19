package jash.model;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;
import jash.helpers.Helper;

public class KeySet extends Helper{
	
	private int id;
	private String name;
	private String url;
	private int country;
	
	public static KeySet activeKeyset;
	
	public KeySet(int i, String n, String u, int c) {
		id = i;
		name = n;
		url = u;
		country = c;
	}
	
	public int getId() {
		return id;
	}
	
	public int getCountryId() {
		return country;
	}
	
	public String getName() {
		return name;
	}
	
	public String getStoreURL() {
		return url;
	}
	
	public String toString() {
		return getName();
	}
	
	public static List<KeySet> getAll() throws SQLException {
		
		List<KeySet> keySets = new ArrayList<>();
		
		String query = "SELECT * FROM shopify.api_token_sets";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		Connection con = Database.connect(mainDB[0], mainDB[1], mainDB[2]);
		
		rs = Database.query(con, query);
		
		while (rNext()) {
			keySets.add(
				new KeySet(
					rInt("TokenSetID"),
					rStr("Name"),
					rStr("StoreURL"),
					rInt("CountryID")
				)
			);
		}
		
		Database.close(con, rs);
		
		return keySets;
	}
}
