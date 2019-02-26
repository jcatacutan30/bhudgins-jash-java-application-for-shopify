package jash.model;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;

public class Brand {
	
	/*
	 * Static properties / methods
	 * 
	 */
	
	// Map <BrandID,  Map<LanguageID, Longest Title>>
	private static Map<Integer, Map<Integer, String>> titlesCache = new ConcurrentHashMap<>();
	
	// Map <LanguageID, Longest Title>
	public static synchronized Map<Integer, String> getTitles(int brandId) throws Exception {
		
		if (titlesCache.containsKey(brandId))
			return titlesCache.get(brandId);
		
		Map<Integer, String> titles = new HashMap<>();
		
		String query = "SELECT *"
				+ " FROM ("
					+ " SELECT *"
					+ " FROM `cfxb2b_db`.`brand_titles`"
					+ " WHERE `BrandID` = " + brandId
					+ " ORDER BY LENGTH(`Title`) DESC"
				+ " ) AS `tmp`"
				+ " GROUP BY LanguageID";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {

			dq.query(query);
			
			String[] officials = {
				"Official", "Ufficiale", "Offizielle", "Officiel", "Oficial", "オフィシャル"
			};
			
			while (dq.next()) {
				
				String ttl = dq.getString("Title");
				for (int ctr = 0; ctr < officials.length; ctr++) {
					ttl = ttl.replace(officials[ctr] + " ", "")
						.replace(officials[ctr].toUpperCase() + " ", "");
				}
				
				titles.put(dq.getInt("LanguageID"), ttl);
			}
			
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		if (titles.isEmpty())
			throw new Exception("No titles available for brand: " + brandId);
		
		titlesCache.put(brandId, titles);
		
		return titles;
	}
	
	public static String getTitle(int brandId, int languageId) throws Exception {
		
		Map<Integer, String> titles = getTitles(brandId);
		
		if (!titles.containsKey(languageId))
			throw new Exception("Brand Title for " + brandId + " does not exist for language " + languageId);
		
		return titles.get(languageId);
	}
	
	public static Brand getBySku(Sku sku) {
		
		String query = "SELECT * FROM headcase.tblLineups"
					+ " LEFT JOIN cfxb2b_db.lineups_brand USING (LineupID)"
					+ " LEFT JOIN cfxb2b_db.brands USING (BrandID)"
					+ " WHERE tblLineups.LineupLabel = '" + sku.getLineupCode() + "'";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		Brand brn = null;
		
		try {
			
			dq.query(query);
			
			dq.next();
			brn = new Brand(
				dq.getInt("BrandID"),
				dq.getString("Name"),
				dq.getString("Label"),
				dq.getBoolean("HasPackaging"),
				dq.getBoolean("HasMaxSizePackaging"),
				dq.getBoolean("IsCustom")
			);
			
			dq.close();
			
		} catch (Exception exc) {
			
			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		return brn;
	}
	
	public static List<Brand> getAll() throws SQLException {
		
		String query = "SELECT * FROM cfxb2b_db.brands ORDER BY Label";

		List<Brand> brands = new ArrayList<>();
		
		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {
			
			dq.query(query);
			

			while (dq.next()) {
				brands.add(
					new Brand(
						dq.getInt("BrandID"),
						dq.getString("Name"),
						dq.getString("Label"),
						dq.getBoolean("HasPackaging"),
						dq.getBoolean("HasMaxSizePackaging"),
						dq.getBoolean("IsCustom")
					)
				);
			}
			
			dq.close();
			
		} catch (Exception exc) {
			
			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		return brands;
	}
	
	public static String getName(String brandTitle) {
		return brandTitle.replace("OFFICIAL ", "");
	}

	
	/*
	 * Non-Static properties / methods
	 * 
	 */
	
	private Integer id;
	private String name;
	private String label;
	private Boolean hasPackaging;
	private Boolean hasMaxPackaging;
	private Boolean isCustom;
	
	public Brand(int i, String nme, String lbl, boolean packaging, boolean maxPackage, boolean custom) {
		
		id = i;
		name = nme;
		label = lbl;
		hasPackaging = packaging;
		hasMaxPackaging = maxPackage;
		isCustom = custom;		
	}
	
	public Integer getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getLabel() {
		return label;
	}

	public Boolean getHasPackaging() {
		return hasPackaging;
	}

	public Boolean getHasMaxPackaging() {
		return hasMaxPackaging;
	}

	public Boolean getIsCustom() {
		return isCustom;
	}
	
	public String toString() {
		
		String lbl = getLabel() + " - ";
		if (getLabel().length() == 0)
			lbl = "";
		
		return lbl + getName().replace("Bravado", "BV");
	}
}
