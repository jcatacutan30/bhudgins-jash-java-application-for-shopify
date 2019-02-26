package jash.model;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;

public class Price {

	public static Map<Integer, Double> getPrices(int productColorId, int brandId, int deviceId, int designId) throws Exception {
		
		String sql = "SELECT `LanguageID`, `CountryCode`, `CurrencyID`, `Price`, `CurrencySeparator`"
				+ " FROM `cfxb2b_db`.`prices_v2` AS `prc`"
				+ " LEFT JOIN `cfxb2b_db`.`countries` AS `cty` USING (`CurrencyID`)"
				+ " WHERE `PriceCategoryID` = ("
					+ " SELECT `PriceCategoryID`"
					+ " FROM `cfxb2b_db`.`brands`"
					+ " WHERE `BrandID` = " + brandId
				+ " )"
				+ " AND `ProductColorID` = " + productColorId
				+ " AND `UnitDisplayCategoryID` = ("
					+ " SELECT `UnitDisplayCategoryID`"
					+ " FROM `units`"
					+ " WHERE `UnitID` = " + deviceId
				+ " )"
				+ " AND `IsCoupleCase` = 0"
				+ " AND `IsEOL` = 0"
				+ " AND `IsSpecialPrint` = ("
					+ " SELECT EXISTS ("
						+ " SELECT *"
						+ " FROM `elcell_co_uk_barcode`.`t_special_print_design`"
						+ " WHERE `f_DesignCode` = ("
							+ " SELECT CONCAT('-', `LineupLabel`, '-', `DesignLabel`)"
							+ " FROM `headcase`.`tblDesigns`"
							+ " LEFT JOIN `headcase`.`tblLineups` USING (`LineupID`)"
							+ " WHERE `DesignID` = " + designId
						+ " )"
					+ " )"
				+ " )"
				+ " AND `ChannelID` IN ("
					+ " SELECT `ChannelID`"
					+ " FROM `cfxb2b_db`.`channels`"
					+ " WHERE `Status` = 1"
					+ " OR `AccountID` = 15"
				+ " )"
				+ " GROUP BY `CountryCode`"
				+ " ORDER BY `CurrencyID`, `Price` DESC";
		
		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		Map<Integer, Double> prices = new HashMap<>();
		
		try {

			dq.query(sql);
			
			while (dq.next()) {
				prices.put(dq.getInt("CurrencyID"),
					dq.getDouble("Price"));
			}
			
			dq.close();
			
		} catch (SQLException exc) {

			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		if (prices.isEmpty()) {
			throw new Exception("No pricing available for productColor: " + productColorId
				+ ", deviceId: " + deviceId + ", designId:" + designId);
		}
		
		return prices;
	}

	
}
