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

public class Device {
	
	/*
	 *  Static properties / methods
	 * 
	 */
	
	// Map <DeviceID,  Map<LanguageID, Longest Title>>
	private static Map<Integer, Map<Integer, String>> titlesCache = new ConcurrentHashMap<>();
	
	// Map <LanguageID, Longest Title>
	public static synchronized Map<Integer, String> getTitles(int deviceId) throws Exception {
		
		if (titlesCache.containsKey(deviceId))
			return titlesCache.get(deviceId);
		
		Map<Integer, String> titles = new HashMap<>();
		
		String query = "SELECT *"
				+ " FROM ("
					+ " SELECT *"
					+ " FROM `cfxb2b_db`.`unit_titles`"
					+ " WHERE `UnitID` = " + deviceId
					+ " ORDER BY LENGTH(`Title`) DESC"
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
			throw new Exception("No titles available for device: " + deviceId);
		
		titlesCache.put(deviceId, titles);
		
		return titles;
	}
	
	public static String getTitle(int deviceId, int languageId) throws Exception {
		
		Map<Integer, String> titles = getTitles(deviceId);
		
		if (!titles.containsKey(languageId))
			throw new Exception("Device Title for " + deviceId + " does not exist for language " + languageId);
		
		return titles.get(languageId);
	}
	
	public static Device getBySku(Sku sku) {

		String query = "SELECT"
					+ " `UnitID`,"
					+ " `UnitLabel`,"
					+ " `Description`" 
				+ " FROM `cfxb2b_db`.`units`" 
				+ " WHERE `UnitLabel` = '" + sku.getDeviceCode() + "'";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		Device device = null;
		
		try {

			dq.query(query);
			
			dq.next();
			device = new Device(dq.getInt("UnitID"),
				dq.getString("UnitLabel"),
				dq.getString("Description")
			);
			
			dq.close();
			
		} catch (SQLException e) {

			dq.close();
			JLog.error(e.getMessage());
			JLog.printStackTrace(e);
		}
		
		return device;
	}

	public static List<Device> getByProductId(int prodId) {
		
		String query = "SELECT"
					+ " `unt`.`UnitID`,"
					+ " `unt`.`UnitLabel`,"
					+ " `unt`.`Description`" 
				+ " FROM `cfxb2b_db`.`unit_groupings`" 
				+ " LEFT JOIN `cfxb2b_db`.`units` AS `unt` USING (`UnitID`)" 
				+ " LEFT JOIN `cfxb2b_db`.`unit_groups` USING (`GroupID`)"
				+ " LEFT JOIN `cfxb2b_db`.`uv_product_colors` USING (`ProductColorID`)" 
				+ " WHERE `UnitStatusID` = 1"
				+ " AND `ProductID` = " + prodId
				+ " GROUP BY `UnitID`"
				+ " ORDER BY `unt`.`UnitLabel`;";
		
		List<Device> devices = new ArrayList<>();

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {

			dq.query(query);
			
			while (dq.next()) {
				devices.add(
					new Device(dq.getInt("UnitID"),
						dq.getString("UnitLabel"),
						dq.getString("Description"))
				);
			}
			
			dq.close();
			
		} catch (SQLException e) {

			dq.close();
			JLog.printStackTrace(e);
		}
		
		return devices;
	}
	
	public static Device getForAll() {
		return new Device(0, "ALL", "All");
	}
	
	public static Device getBatchOne() {
		return new Device(-1, "BATCH #1", "Batch 1 Devices");
	}
	
	public static Device getBatchTwo() {
		return new Device(-2, "BATCH #2", "Batch 2 Devices");
	}
	
	public static Device getBatchTwoTablets() {
		return new Device (-4, "BATCH #T2", "Batch 2 Tablets");
	}
	
	public static Device getBatchThree() {
		return new Device(-3, "BATCH #3", "Batch 3 Devices");
	}
	
	public static Device getBatchFour() {
		return new Device(-5, "BATCH #4", "Batch 4 Devices");
	}
	
	
	/*
	 *  Non-Static properties / methods
	 * 
	 */
	
	private int id;
	private String sku;
	private String description;
	
	public Device(int i, String lbl, String desc) {
		
		id = i;
		sku = lbl;
		description = desc;
	}

	public int getId() {
		return id;
	}
	
	public String getSku() {
		return sku;
	}
	
	public String getDescription() {
		return description;
	}
	
	@Override
	public String toString() {
		return getSku() + " - " + getDescription();
	}
}
