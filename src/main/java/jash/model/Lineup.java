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

public class Lineup {
	
	/*
	 * Static Properties / Methods
	 * 
	 */
	
	// Map <LineupID, Map <LanguageID, Longest Title>>
	private static Map<Integer, Map<Integer, String>> titlesCache = new ConcurrentHashMap<>();

	// Map <LanguageID, Longest Title>
	public static synchronized Map<Integer, String> getTitles(int lineupId) throws Exception {
		
		if (titlesCache.containsKey(lineupId))
			return titlesCache.get(lineupId);
		
		Map<Integer, String> titles = new HashMap<>();
		
		String query = "SELECT *"
				+ " FROM ("
					+ "	SELECT *"
					+ "	FROM `lineup_titles`" 
					+ "	WHERE `LineupID` = " + lineupId 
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
			throw new Exception("No titles available for lineup: " + lineupId);
		
		titlesCache.put(lineupId, titles);
		
		return titles;
	}
	
	public static String getTitle(int lineupId, int languageId) throws Exception {
		
		Map<Integer, String> titles = getTitles(lineupId);
		
		if (!titles.containsKey(languageId))
			throw new Exception("Lineup Title for " + lineupId + " does not exist for language " + languageId);
		
		return titles.get(languageId);
	}
	
	public static Lineup getBySku(Sku sku) {

		String query = "SELECT * FROM headcase.tblLineups"
				+ " WHERE LineupLabel = '" + sku.getLineupCode() + "'";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		Lineup lnp = null;
		
		try {

			dq.query(query);
			
			dq.next();
			lnp = new Lineup(
				dq.getInt("LineupID"),
				dq.getString("LineupLabel"),
				dq.getString("Lineup")
			);
			
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		return lnp;
	}
	
	public static Lineup getForAll() {
		return new Lineup(0, "ALL", "All");
	}
	
	public static List<Lineup> getByBrandId(int bid) {

		String query = "SELECT * FROM headcase.tblLineups"
				+ " LEFT JOIN cfxb2b_db.lineups_brand USING(LineupID)"
				+ " WHERE BrandID = " + bid
				+ " ORDER BY LineupLabel";
		
		List<Lineup> lineups = new ArrayList<>();

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {

			dq.query(query);
			
			while (dq.next()) {
				
				lineups.add(new Lineup(dq.getInt("LineupID"),
					dq.getString("LineupLabel"), dq.getString("Lineup")));
			}
			
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		return lineups;
	}

	
	/*
	 *  Non-Static Properties / Methods
	 *  
	 */

	private int id;
	private String label;
	private String name;
	
	public Lineup (int i, String lbl, String nme) {
		
		id = i;
		label = lbl;
		name = nme;
	}

	public int getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public String getName() {
		return name;
	}
	
	public String toString() {
		return label + " - " + name;
	}
	
}
