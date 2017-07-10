package jash.generation;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import jash.api.Throttle;
import jash.entity.GenerationTableData;
import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;
import jash.helpers.Helper;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import jash.logging.JLog;
import jash.model.Database;
import jash.model.Product;
import jash.ui.generation.LogTable;
import jash.ui.generation.GenerationUI;

public class Generator implements ProcessListener, Callable<Object>{
	
	private int productId;
	private int lineupId;
	
	private List<ProcessListener> listeners = new ArrayList<>();
	
	private int productBuildersCount = 0;
	private Object builderCountLock = new Object();

	public Generator(int product, int lineup) {
		
		productId = product;
		lineupId = lineup;
	}
	
	public void addListener(ProcessListener l) {
		
		listeners.add(l);
	}
	
	public Object call() {
	
		try {
			
			Throttle.getKey();
			process();
			
		} catch (SQLException e) {
			
			for (ProcessListener l : listeners)
				l.processError(new JashException("Generation query error: " + e.getMessage(), e));
		}
		
		return null;
	}
	
	private void process() throws SQLException {
		
		JLog.info("Generating productId=" + productId + ", lineupId=" + lineupId + ". Please wait.");
		
		String query = Helper.P("itemsQuery")
				.replace("___PRODUCT_ID___", Integer.toString(productId))
				.replace("___LINEUP_ID___", Integer.toString(lineupId));
		
		Connection con = Database.connectReader();
		ResultSet rs = Database.query(con, query);
		
		if (!rs.next()) {
			
			Database.close(con, rs);
			JLog.info("No Result");

			for (ProcessListener l : listeners)
				l.processError(new JashException("Nothing to generate. No query result"));
			
			return;
			
		} else {
			
			rs.beforeFirst();
		}
		
		JashThreading.execService.submit(new ProductsBuilder());
		
		List<ShopifyVariant> variants = new ArrayList<>();
		List<String> images = new ArrayList<>();
		String variantLabel = "";
		String description = "";
		
		List<Product> products = Product.getAll();
		
		int ctr = 0;
		boolean isLast = false;
		
		while(rs.next()) {
			
			if (((!variantLabel.equals(rs.getString("VariantLabel"))) && ctr > 0) || isLast) {
				
				rs.previous();
				
				//****************** Create and send current product

				// Main lineup image
				images.add(Helper.P("atgImgPrefix") + rs.getString("LineupLabel") + "/"
						+ rs.getString("ProductCode") + "-" + rs.getString("ColorCode")
						+ "-" + rs.getString("MainUnitLabel") + "-2.jpg");
				
				// Strawberry image
				if (rs.getBoolean("HasStrawberryImage")) {
					images.add(Helper.P("atgImgPrefix") + rs.getString("LineupLabel") + "/"
							+ rs.getString("DesignLabel") + "/" + rs.getString("ProductCode")
							+ "-" + rs.getString("ColorCode") + "-" + rs.getString("StaticUnitLabel") + "-2-EN.jpg");
				}
				
				
				/*
				 * Feature images
				 * 
				 */
				int fps = 0;
				for (Product prod : products) {
					if (prod.getCode().equals(rs.getString("ProductCode"))) {
						fps = prod.getFeatureImagesCount();
						break;
					}
				}

				String brandFeatures = "headcase";
				if (rs.getInt("BrandFPID") != 2)
					brandFeatures = rs.getString("BrandLabel").toLowerCase();
				
				for (int fpCtr = 1; fpCtr <= fps; fpCtr++) {
					
					images.add(Helper.P("atgImgPrefix") + "staticimages/features/" + brandFeatures + "/"
							+ rs.getString("ProductCode") + "-" + rs.getString("ColorCode") + "-"
							+ rs.getString("StaticUnitLabel") + "-" + fpCtr + "-EN.jpg");
				}
				
				// Packaging
				images.add(Helper.P("atgImgPrefix") + "staticimages/features/" + brandFeatures + "/HC-CR-IPH6-5-EN.jpg");
				
				
				/*
				 * Generation
				 * 
				 */
				GenerationTableData dta = new GenerationTableData(variantLabel, variants.size());
				((LogTable) GenerationUI.getJComp("generationTable")).addRecord(dta);
				
				ShopifyProduct prodUp = new ShopifyProduct(
					variantLabel,
					rs.getString("VariantTitle").toUpperCase(),
					description,
					"Ecell Global",
					rs.getString("Keyword").replace(" FOR", "").replaceAll(" for", "").toUpperCase(),
					new ArrayList<>(variants),
					new ArrayList<>(images)
				);
				
				ProductsBuilder.addToQueue(prodUp);

				/*
				if (true) {
					Database.close(con, rs);
					return;
				}
				//*/
				
				if (isLast)
					break;
				
				//****************** Clear caches / product
				
				rs.next();
				variants = new ArrayList<>();
				images = new ArrayList<>();
				description = "";
			}

			variantLabel = rs.getString("VariantLabel");
			description = rs.getString("Description").replace("%0d%0a", "")
				.replace("%0d", "").replace("%0a", "")
				.replace("<span class=\"emphasize\">", "<b>").replace("</span>", "</b>");
			
			String designImg = Helper.P("atgImgPrefix") + rs.getString("LineupLabel") + "/"
					+ rs.getString("DesignLabel") + "/" + rs.getString("ProductCode") + "-"
					+ rs.getString("ColorCode") + "-" + rs.getString("UnitLabel") + "-1.jpg";
			
			// add variant
			// variants.add(new SVariant(rs.getString("DesignTitle"), rs.getDouble("Price"), rs.getString("CustomLabel"), designImg));
			variants.add(new ShopifyVariant(rs.getString("DesignTitle"), rs.getDouble("Price"), rs.getString("CustomLabel"), designImg));
			
			if (rs.isLast()) {
				rs.previous();
				isLast = true;
			}
			
			ctr++;
		}
		
		Database.close(con, rs);
	}

	@Override
	public void processDone(Map<String, Object> result) {
		
		synchronized(builderCountLock) {
			productBuildersCount--;
			
			if (productBuildersCount == 0) {
				
				JLog.info("Generation done");
				
				for (ProcessListener l : listeners)
					l.processDone(result);
			}
		}
	}

	@Override
	public void processError(JashException e) {
		
		synchronized(builderCountLock) {
			productBuildersCount--;
			
			if (productBuildersCount == 0) {
				
				JLog.info("Generation done but with errors");
				
				for (ProcessListener l : listeners)
					l.processError(e);;
			}
		}
		
	}
}
