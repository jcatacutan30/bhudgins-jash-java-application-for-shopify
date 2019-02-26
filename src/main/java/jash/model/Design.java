package jash.model;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;

public class Design {

	/*
	 * Static Properties / Methods
	 * 
	 */
	
	// Map <DesignID, Map <LanguageID, Longest Title>>
	private static Map<Integer, Map<Integer, String>> titlesCache = new ConcurrentHashMap<>();
	
	// Map <LanguageID, Longest Title>
	public static synchronized Map<Integer, String> getTitles(int designId) throws Exception {
		
		if (titlesCache.containsKey(designId))
			return titlesCache.get(designId);
		
		Map<Integer, String> titles = new HashMap<>();
		
		String query = "SELECT *"
				+ " FROM ("
					+ "	SELECT *"
					+ "	FROM `design_titles`" 
					+ "	WHERE `DesignID` = " + designId 
					+ "	ORDER BY LENGTH(Title) DESC" 
				+ " ) AS `tmp`"
				+ " GROUP BY LanguageID";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {

			dq.query(query);
			
			while (dq.next())
				titles.put(dq.getInt("LanguageID"), dq.getString("Title"));
			
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		if (titles.isEmpty())
			throw new Exception("No titles available for design: " + designId);
		
		titlesCache.put(designId, titles);
		
		return titles;
	}
	
	public static String getTitle(int designId, int languageId) throws Exception {
		
		Map<Integer, String> titles = getTitles(designId);
		
		if (!titles.containsKey(languageId))
			throw new Exception("Design Title for " + designId + " does not exist for language " + languageId);
		
		return titles.get(languageId);
	}

}
