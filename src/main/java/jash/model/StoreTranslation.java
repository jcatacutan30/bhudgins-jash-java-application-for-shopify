package jash.model;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;
import jash.entity.MetafieldProperty;

public class StoreTranslation {
	
	private static boolean isLoaded = false;

	private static MetafieldProperty metas = new MetafieldProperty() {

		private Map<String, Map<String, String>> m = new HashMap<>();
		
		@Override
		public Map<String, Map<String, String>> getMeta() {
			return m;
		}
		
	};
	
	public static synchronized Map<String, Map<String, String>> getMeta() {
		
		if (!isLoaded) load();
		return metas.getMeta();
	}
	
	private static void load() {
		
		String sql = "SELECT * FROM `shopify`.`store_translations`";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {

			dq.query(sql);
			
			while (dq.next()) {
				metas.addMeta("translations-uk", dq.getString("Key"), dq.getString("UK"));
				metas.addMeta("translations-us", dq.getString("Key"), dq.getString("US"));
				metas.addMeta("translations-de", dq.getString("Key"), dq.getString("DE"));
				metas.addMeta("translations-it", dq.getString("Key"), dq.getString("IT"));
				metas.addMeta("translations-jp", dq.getString("Key"), dq.getString("JP"));
			}
			
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			JLog.printStackTrace(exc);
		}
		
		isLoaded = true;
	}

}
