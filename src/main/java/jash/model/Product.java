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

public class Product {
	
	/*
	 * Static Properties / Methods
	 * 
	 */

	// Map <ProductColorID,  Map<LanguageID, Longest Title>>
	private static Map<Integer, Map<Integer, String>> titlesCache = new ConcurrentHashMap<>();
	
	// Map <LanguageID, Longest Title>
	public static synchronized Map<Integer, String> getTitles(int productColorId) throws Exception {
		
		if (titlesCache.containsKey(productColorId))
			return titlesCache.get(productColorId);
		
		Map<Integer, String> titles = new HashMap<>();
		
		String query = "SELECT *"
				+ " FROM ("
					+ " SELECT *"
					+ " FROM `cfxb2b_db`.`keywords`"
					+ " WHERE ProductColorID = " + productColorId
					+ " ORDER BY LENGTH(Keyword) DESC"
				+ " ) AS `tmp`"
				+ " GROUP BY LanguageID";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {

			dq.query(query);
			
			while (dq.next())
				titles.put(dq.getInt("LanguageID"), dq.getString("Keyword"));
			
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		if (titles.isEmpty())
			throw new Exception("No titles available for productColor: " + productColorId);
		
		titlesCache.put(productColorId, titles);
		
		return titles;
	}
	
	public static String getTitle(int productColorId, int languageId) throws Exception {
		
		Map<Integer, String> titles = getTitles(productColorId);
		
		if (!titles.containsKey(languageId))
			throw new Exception("ProductColor Title for " + productColorId + " does not exist for language " + languageId);
		
		return titles.get(languageId);
	}
	
	public static Product getBySku(Sku sku) {

		String query = "SELECT * FROM cfxb2b_db.products"
					+ " WHERE `ProductCode` = '" + sku.getProductCode() + "'";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		Product prd = null;
		
		try {

			dq.query(query);
			
			dq.next();
			
			prd = new Product(
				dq.getInt("ProductID"),
				dq.getString("ProductCode"),
				dq.getString("Description"),
				dq.getBoolean("HasStrawberryImage"),
				dq.getInt("FeatureImageCount")
			);
			
			dq.close();
			
		} catch (SQLException exc) {
			
			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		return prd;
	}

	public static List<Product> getAll() {

		String query = "SELECT * FROM cfxb2b_db.products";
		List<Product> products = new ArrayList<>();

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {
			
			dq.query(query);
			
			while (dq.next()) {
				products.add(new Product(dq.getInt("ProductID"), dq.getString("ProductCode"),
					dq.getString("Description"), dq.getBoolean("HasStrawberryImage"),
					dq.getInt("FeatureImageCount")));
			}
			
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		return products;
	}
	

	/*
	 * Non-Static Properties / Methods
	 * 
	 */
	
	private int id;
	private String code;
	private String description;
	private Boolean strawberry;
	private Integer featureImagesCount;
	
	public Product(int i, String cde, String desc, boolean straw, int feat) {
		
		id = i;
		code = cde;
		description = desc;
		strawberry = straw;
		featureImagesCount = feat;
	}
	
	public int getId() {
		return id;
	}

	public String getCode() {
		return code;
	}
	
	public String getDescription() {
		return description;
	}

	public Boolean hasStrawberry() {
		return strawberry;
	}

	public Integer getFeatureImagesCount(int unitTypeId) {
		
		int count = featureImagesCount;
		if ((unitTypeId == 4 || unitTypeId == 2) && code.equals("LB"))
			count = count - 1;
		
		return count;
	}
	
	public String toString() {
		return code + " - " + description;
	}
}
