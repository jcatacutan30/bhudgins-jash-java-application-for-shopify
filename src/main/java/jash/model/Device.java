package jash.model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;
import hudgins.bobby.logging.JLog;
import jash.helpers.Helper;

public class Device {
	
	private int id;
	private String sku;
	private String description;
	
	public Device(int i, String lbl, String desc) {
		
		id = i;
		sku = lbl;
		description = desc;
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
				+ " GROUP BY `UnitID`;";
		
		List<Device> devices = new ArrayList<>();
		
		Connection con = null;
		ResultSet rs = null;
		
		try {

			String tmp = BProp.get("mainDatabase");
			String[] mainDB = tmp.split(";");
			con = Database.connect(mainDB[0], mainDB[1], mainDB[2]);
			rs = Database.query(con, query);
			
			while (rs.next()) {
				devices.add(
					new Device(rs.getInt("UnitID"),
						rs.getString("UnitLabel"),
						rs.getString("Description"))
				);
			}
			
			Database.close(con, rs);
			
		} catch (SQLException e) {
			
			if (con != null && rs != null)
				Database.close(con, rs);
			else if (con != null)
				Database.close(con);
			
			JLog.printStackTrace(e);
			Helper.exit(e);
		}
		
		return devices;
	}
	
	public static Device getForAll() {
		return new Device(0, "ALL", "All");
	}
	
	public static Device getExceptBatchOne() {
		return new Device(-1, "NOT #1", "Except Batch 1");
	}
	
	public static Device getBatchOne() {
		return new Device(-2, "BATCH #1", "Batch 1 Devices");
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
