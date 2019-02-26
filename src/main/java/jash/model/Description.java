package jash.model;

import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;

public class Description {

	/*
	 * Static Properties / Methods
	 * 
	 */
	
	// Map <BrandID, Map <ProductColorID, Map <LanguageID, Description>>>
	private static Map<Integer, Map<Integer, Map<Integer, Description>>> descriptionCache = new ConcurrentHashMap<>();
	
	// Map <LanguageID, Description>
	public static synchronized Map<Integer, Description> get(int brandId, int productColorId) throws Exception {
		
		if (descriptionCache.containsKey(brandId)) {
			if (descriptionCache.get(brandId).containsKey(productColorId))
				return descriptionCache.get(brandId).get(productColorId);
		}
		
		Map<Integer, Description> descriptions = new HashMap<>();
		
		String query = "SELECT *" 
				+ " FROM `cfxb2b_db`.`description_template_content`" 
				+ " WHERE `BrandID` = " + brandId
				+ " AND `ProductColorID` = " + productColorId;
		

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {

			dq.query(query);
			
			while (dq.next()) {
				descriptions.put(
					dq.getInt("LanguageID"),
					new Description(
						dq.getString("Description"), dq.getString("Features"),
						dq.getString("Supplied"), dq.getString("Save")
					)
				);
			}
			
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		if (descriptions.isEmpty()) {
			throw new Exception("No descriptions available for brand "
					+ brandId + " with productColorId " + productColorId);
		}
		
		if (!descriptionCache.containsKey(brandId))
			descriptionCache.put(brandId, new HashMap<>());
		
		descriptionCache.get(brandId).put(productColorId, descriptions);
		
		return descriptions;
	}
	
	public static Description get(int brandId, int productColorId, int languageId) throws Exception {
		
		Map<Integer, Description> descriptions = get(brandId, productColorId);
		
		if (!descriptions.containsKey(languageId)) {
			throw new Exception("Description for brand " + brandId 
					+ " with productColorId " + productColorId + " does not exist for language " + languageId);
		}
		
		return descriptions.get(languageId);
	}


	/*
	 * Non-Static Properties / Methods
	 * 
	 */	
	
	private String description;
	private List<String> features;
	private String supplied;
	private String save;
	
	public Description(String desc, String ftrs, String spld, String sve) {
		
		description = desc;
		supplied = spld;
		save = sve;
		
		features = Arrays.asList(ftrs.split(";"));
		cleanDescription();
	}
	
	private void cleanDescription() {
		
		description = description.replaceAll("%0d", "");
		description = description.replaceAll("%0a", "");
		description = description.replaceAll("<span class=\"emphasize\">", "<b>");
		description = description.replaceAll("</span>", "</b>");
	}
	
	public String getDescription() {
		return description;
	}
	
	public List<String> getFeatures() {
		return features;
	}
	
	public String getSupplied() {
		return supplied;
	}
	
	public String getSave() {
		return save;
	}
}
