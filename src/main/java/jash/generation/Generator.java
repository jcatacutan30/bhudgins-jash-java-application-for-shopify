package jash.generation;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import javax.swing.JOptionPane;

import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;
import jash.helpers.JashException;
import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import hudgins.bobby.data.Database;
import jash.model.Lineup;
import jash.model.Product;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTableData;
import jash.ui.tables.ListingLogTable;

public class Generator implements Callable<Object> {
	
	private int productId;
	private int deviceId;
	private int lineupId;
	private int brandId;
	private int languageId;
	private int currencyId;
	
	private List<ProcessListener> listeners = new ArrayList<>();

	public Generator(int product, int device, int lineup, int brand, int country) {
		
		productId = product;
		deviceId = device;
		lineupId = lineup;
		brandId = brand;
		
		try {
			setCountry(country);
		} catch (SQLException e) {
			errorPrompt(e.getMessage());
		}
	}
	
	public Generator(int product, int device, int lineup, int country) {
		this(product, device, lineup, 0, country);
	}
	
	private void setCountry(int cid) throws SQLException {
		
		String query = "SELECT * FROM `cfxb2b_db`.`countries` WHERE `CountryID` = " + cid;
		
		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		
		Connection con = Database.connect(mainDB[0], mainDB[1], mainDB[2]);
		ResultSet rs = Database.query(con, query);
		
		rs.next();
		
		languageId = rs.getInt("LanguageID");
		currencyId = rs.getInt("CurrencyID");
		
		Database.close(con, rs);
	}
	
	public void addListener(ProcessListener l) {
		
		listeners.add(l);
	}
	
	public Object call() {
	
		try {
			
			processItems();
			
			while (!ProgressMonitor.isDone()) {
				BThread.sleepSeconds(1);
			}
			
			for (ProcessListener l : listeners)
				l.processDone(new HashMap<>());
			
		} catch (Exception e) {
			
			for (ProcessListener l : listeners)
				l.processError(new JashException("Generation query error: " + e.getMessage(), e));
		}
		
		return null;
	}
	
	private void processItems() throws Exception {

		JLog.info("Generation started");
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		Collection<ShopifyProduct> shopProds = Collections.emptyList();
		
		try {
			
			shopProds = fetchItems();
			
		} catch (JashException e) {
			
			errorPrompt(e.getMessage());
			return;
		}
			
		
		for (ShopifyProduct shopProd : shopProds ) {

			ListingLogTableData dta = new ListingLogTableData(shopProd);
			logTable.addRecord(dta);
			ProductsBuilder.addToQueue(shopProd);
		}
		
		JLog.info("Please wait.");
	}
	
	private void errorPrompt(String err) {
		
		JOptionPane.showMessageDialog(MainUI.frame, err, "Error", JOptionPane.ERROR_MESSAGE);
	}
	
	private Collection<ShopifyProduct> fetchItems() throws SQLException, JashException {

		JLog.info("Fetching data. Please wait.");
		Map<String, ShopifyProduct> shopProds = new HashMap<>();
		
		String lId = Integer.toString(lineupId);
		if (lineupId == 0) {
			lId = "";
			List<Lineup> ls = Lineup.getByBrandId(brandId);
			for (Lineup l : ls) {
				lId = lId + ", " + Integer.toString(l.getId());
			}
			lId = lId.substring(2);
		}
		
		String did = "";
		if (deviceId > 0)
			did = " AND `unt`.`UnitID` = " + deviceId;
		else if (deviceId == -1) {
			did = " AND NOT (`unt`.`UnitLabel` IN('IPH6', 'IPH7', 'IPH5',"
				+ " 'G9300', 'G9500', 'IPH7P', 'A52017', 'G9350', 'IPHX',"
				+ " 'IPH6P', 'G9200', 'G9550', 'S5', 'A32017', 'NOTE8',"
				+ " 'LGG6', 'P10LITE', 'J300', 'P8LITE', 'P10', 'J52016')"
				+ " AND prdcol.ProductCode IN ('HC', 'TP', 'LB'))";
		}
		else if (deviceId == -2) {
			did = " AND (`unt`.`UnitLabel` IN('IPH6', 'IPH7', 'IPH5',"
					+ " 'G9300', 'G9500', 'IPH7P', 'A52017', 'G9350', 'IPHX',"
					+ " 'IPH6P', 'G9200', 'G9550', 'S5', 'A32017', 'NOTE8',"
					+ " 'LGG6', 'P10LITE', 'J300', 'P8LITE', 'P10', 'J52016')"
					+ " AND prdcol.ProductCode IN ('HC', 'TP', 'LB'))";
		}
		
		String langId = "= " + Integer.toString(languageId);
		if (languageId == 1 || languageId == 2)
			langId = "IN (1, 2)";
		
		String query = BProp.get("itemsQuery")
				.replaceAll("___PRODUCT_ID___", Integer.toString(productId))
				.replaceAll("___DEVICE_ID___", did)
				.replaceAll("___LINEUP_ID___", lId)
				.replaceAll("___LANGUAGE_ID___", langId)
				.replaceAll("___CURRENCY_ID___", Integer.toString(currencyId));

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		
		Connection con = null;
		ResultSet rs = null;
		
		try {
			
			con = Database.connect(mainDB[0], mainDB[1], mainDB[2]);
			rs = Database.query(con, query);
			
		} catch (Exception e) {
			
			JLog.debug("Exception");
			
			if (con !=null && rs != null)
				Database.close(con, rs);
			else if (con != null)
				Database.close(con);
			
			JLog.error(e.getMessage());
			JLog.printStackTrace(e);
			throw e;
		}
		
		JLog.info("Data fetched");
		
		
		if (!rs.next()) {
			
			Database.close(con, rs);
			JLog.info("No Result");

			for (ProcessListener l : listeners)
				l.processError(new JashException("Nothing to generate. No result"));
			
			return shopProds.values();
			
		} else {
			
			rs.beforeFirst();
		}
		
		while(rs.next()) {
			
			String variantLabel = rs.getString("VariantLabel");
			String customLabel = rs.getString("CustomLabel");
			
			if (!shopProds.containsKey(variantLabel)) {
				/*
				 * Create Shopify product object
				 * 
				 */
				String description = rs.getString("Description").replace("%0d%0a", "")
					.replace("%0d", "").replace("%0a", "")
					.replace("<span class=\"emphasize\">", "<b>").replace("</span>", "</b>");
				
				String productType = rs.getString("Keyword").replace(" FOR", "").replaceAll(" for", "").replaceAll(" For", "");

				String variantTitle = rs.getString("VariantTitle");
					
				if (rs.getString("BrandTitle").length() == 0
						|| rs.getString("LineupTitle").length() == 0
						|| rs.getString("DesignTitle").length() == 0
						|| rs.getString("UnitTitle").length() == 0){
					
					String errorMsg = "Incomplete titles for " + customLabel + "\nBrand = " + rs.getString("BrandTitle") +"\nLineup = " + rs.getString("LineupTitle")
					+ "\nDesign = " + rs.getString("DesignTitle") + "\nUnit = " + rs.getString("UnitTitle");
					
					throw new JashException(errorMsg);
				}
				
				int sId = 1;
				
				/*
				try {
					sId = rs.getInt("StoreID");
				} catch (Exception e) {
					sId = 1;
				}
				*/

				ShopifyProduct shopProd = new ShopifyProduct(variantLabel, variantTitle, description, productType, sId);
				shopProd.addMeta("BrandTitle", rs.getString("BrandTitle"));
				shopProd.addMeta("LineupTitle", rs.getString("LineupTitle"));
				shopProd.addMeta("ProductTitle", rs.getString("Keyword"));
				shopProd.addMeta("UnitTitle", rs.getString("UnitTitle"));
				
				// ProgressMonitor.incrementTotal(5);
				
				/*
				 * Set Shopify product object images
				 * 
				 */
				
				/*
				 * Main image
				 * 
				 */
				String mainLineupImg = BProp.get("atgImgPrefix") + rs.getString("LineupLabel") + "/"
						+ rs.getString("ProductCode") + "-" + rs.getString("ColorCode") + "-" + rs.getString("MainUnitLabel") + "-2.jpg";
				shopProd.addImage(mainLineupImg + "?_=" + System.currentTimeMillis());
				
				
				/*
				 *  Strawberry image
				 *  
				 */
				if (rs.getBoolean("HasStrawberryImage")) {
					String strawberryImg = BProp.get("atgImgPrefix") + rs.getString("LineupLabel") + "/" + rs.getString("DesignLabel") + "/" + rs.getString("ProductCode")
							+ "-" + rs.getString("ColorCode") + "-" + rs.getString("StaticUnitLabel") + "-2-EN.jpg";
					shopProd.addImage(strawberryImg + "?_=" + System.currentTimeMillis());
				}
				
				
				/*
				 * Feature images
				 * 
				 */
				int fps = 0;
				for (Product prod : Product.getAll()) {
					
					if (prod.getCode().equals(rs.getString("ProductCode"))) {
						
						fps = prod.getFeatureImagesCount(rs.getInt("UnitTypeID"));
						break;
					}
				}

				String brandFeatures = "headcase";
				if (rs.getInt("BrandFPID") != 2)
					brandFeatures = rs.getString("BrandLabel").toLowerCase();
				
				for (int fpCtr = 1; fpCtr <= fps; fpCtr++) {
					
					String featureImg = BProp.get("atgImgPrefix") + "staticimages/features/" + brandFeatures + "/"
							+ rs.getString("ProductCode") + "-" + rs.getString("ColorCode") + "-" + rs.getString("StaticUnitLabel") + "-" + fpCtr + "-EN.jpg";
					shopProd.addImage(featureImg + "?_=" + System.currentTimeMillis());
				}
				
				// Packaging
				String packagingImg = BProp.get("atgImgPrefix") + "staticimages/features/" + brandFeatures + "/HC-CR-IPH6-5-EN.jpg";
				shopProd.addImage(packagingImg + "?_=" + System.currentTimeMillis());
				
				shopProds.put(variantLabel, shopProd);				
				
			} // !shopProds.containsKey(variantLabel)
			
			String designImg = BProp.get("atgImgPrefix") + rs.getString("LineupLabel") + "/" + rs.getString("DesignLabel") + "/"
					+ rs.getString("ProductCode") + "-" + rs.getString("ColorCode") + "-" + rs.getString("UnitLabel") + "-1.jpg";
			
			ShopifyVariant shopVar = new ShopifyVariant(
					rs.getString("DesignTitle"), rs.getDouble("Price"), rs.getString("CustomLabel"), designImg + "?_=" + System.currentTimeMillis());
			
			shopProds.get(variantLabel).addVariant(shopVar);
			// ProgressMonitor.incrementTotal(1);
		}

		Database.close(con, rs);
		return shopProds.values();
	}
	
}
