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
import jash.helpers.Helper;
import jash.helpers.JashException;
import hudgins.bobby.logging.JLog;
import jash.model.Database;
import jash.model.Product;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTableData;
import jash.ui.tables.ListingLogTable;

public class Generator implements Callable<Object>{
	
	private int productId;
	private int lineupId;
	
	private List<ProcessListener> listeners = new ArrayList<>();

	public Generator(int product, int lineup) {
		
		productId = product;
		lineupId = lineup;
	}
	
	public void addListener(ProcessListener l) {
		
		listeners.add(l);
	}
	
	public Object call() {
	
		try {
			
			processItems();
			
			while (!ProgressMonitor.isDone()) {
				
				((ListingLogTable) MainUI.getJComp("listingLogTable")).fireTableChanged();
				Helper.secondSleep(2);
			}
			
			for (ProcessListener l : listeners)
				l.processDone(new HashMap<>());
			
		} catch (SQLException e) {
			
			for (ProcessListener l : listeners)
				l.processError(new JashException("Generation query error: " + e.getMessage(), e));
		}
		
		return null;
	}
	
	private void processItems() throws SQLException {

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

			ListingLogTableData dta = new ListingLogTableData(shopProd.getVariantLabel(), shopProd.getVariants().size());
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
		
		String query = Helper.P("itemsQuery")
				.replace("___PRODUCT_ID___", Integer.toString(productId))
				.replace("___LINEUP_ID___", Integer.toString(lineupId));
		
		Connection con = Database.connectReader();
		ResultSet rs = Database.query(con, query);
		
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
			
			if (!shopProds.containsKey(variantLabel)) {
				/*
				 * Create Shopify product object
				 * 
				 */
				String description = rs.getString("Description").replace("%0d%0a", "")
					.replace("%0d", "").replace("%0a", "")
					.replace("<span class=\"emphasize\">", "<b>").replace("</span>", "</b>");
				
				String productType = rs.getString("Keyword").replace(" FOR", "").replaceAll(" for", "").toUpperCase();

				String variantTitle = "";
				try {
					
					variantTitle = rs.getString("VariantTitle").toUpperCase();
					
				} catch (Exception e) {
					
					String errorMsg = "Incomplete titles for " + variantLabel + "\nBrand = " + rs.getString("BrandTitle") +"\nLineup = " + rs.getString("LineupTitle")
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
				ProgressMonitor.incrementTotal(5);
				
				/*
				 * Set Shopify product object images
				 * 
				 */
				
				/*
				 * Main image
				 * 
				 */
				String mainLineupImg = Helper.P("atgImgPrefix") + rs.getString("LineupLabel") + "/"
						+ rs.getString("ProductCode") + "-" + rs.getString("ColorCode") + "-" + rs.getString("MainUnitLabel") + "-2.jpg";
				shopProd.addImage(mainLineupImg + "?_=" + System.currentTimeMillis());
				
				
				/*
				 *  Strawberry image
				 *  
				 */
				if (rs.getBoolean("HasStrawberryImage")) {
					String strawberryImg = Helper.P("atgImgPrefix") + rs.getString("LineupLabel") + "/" + rs.getString("DesignLabel") + "/" + rs.getString("ProductCode")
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
					
					String featureImg = Helper.P("atgImgPrefix") + "staticimages/features/" + brandFeatures + "/"
							+ rs.getString("ProductCode") + "-" + rs.getString("ColorCode") + "-" + rs.getString("StaticUnitLabel") + "-" + fpCtr + "-EN.jpg";
					shopProd.addImage(featureImg + "?_=" + System.currentTimeMillis());
				}
				
				// Packaging
				String packagingImg = Helper.P("atgImgPrefix") + "staticimages/features/" + brandFeatures + "/HC-CR-IPH6-5-EN.jpg";
				shopProd.addImage(packagingImg + "?_=" + System.currentTimeMillis());
				
				shopProds.put(variantLabel, shopProd);				
				
			} // !shopProds.containsKey(variantLabel)
			
			String designImg = Helper.P("atgImgPrefix") + rs.getString("LineupLabel") + "/" + rs.getString("DesignLabel") + "/"
					+ rs.getString("ProductCode") + "-" + rs.getString("ColorCode") + "-" + rs.getString("UnitLabel") + "-1.jpg";
			
			ShopifyVariant shopVar = new ShopifyVariant(
					rs.getString("DesignTitle"), rs.getDouble("Price"), rs.getString("CustomLabel"), designImg + "?_=" + System.currentTimeMillis());
			
			shopProds.get(variantLabel).addVariant(shopVar);
			ProgressMonitor.incrementTotal(1);
		}

		Database.close(con, rs);
		return shopProds.values();
	}
	
}
