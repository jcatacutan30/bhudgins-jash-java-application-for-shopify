package jash.generation;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jash.Helper;
import jash.JashException;
import jash.api.entity.SProduct;
import jash.api.entity.SProductVariant;
import jash.entity.GenerationTableData;
import jash.entity.Product;
import jash.logging.JLog;
import jash.model.Database;
import jash.ui.LogTable;
import jash.ui.MainUI;

public class Generator extends Thread implements ProcessListener{
	
	private int productId;
	private int lineupId;
	
	private List<ProcessListener> listeners = new ArrayList<>();
	private Map<String, Object> result = new HashMap<>();
	
	private int productBuildersCount = 0;
	private Object builderCountLock = new Object();

	public Generator(int product, int lineup) {
		
		productId = product;
		lineupId = lineup;
	}
	
	public void addListener(ProcessListener l) {
		
		listeners.add(l);
	}
	
	public void run() {
	
		try {
			
			process();
			
		} catch (SQLException e) {
			
			JLog.error("Query error");
			JLog.error(e.getMessage());
			
			for (ProcessListener l : listeners)
				l.processError(new JashException("Generation error", e));
		}
	}
	
	private void process() throws SQLException {
		
		JLog.info("Generating productId=" + productId + ", lineupId=" + lineupId);
		
		String query = Helper.P("itemsQuery")
				.replace("___PRODUCT_ID___", Integer.toString(productId))
				.replace("___LINEUP_ID___", Integer.toString(lineupId));
		
		Connection con = Database.connectLive();
		ResultSet rs = Database.query(con, query);
		
		List<SProductVariant> variants = new ArrayList<>();
		List<String> images = new ArrayList<>();
		String variantLabel = "";
		String description = "";
		
		int ctr = 0;
		
		while(rs.next()) {
			
			if ((!variantLabel.equals(rs.getString("VariantLabel"))) && ctr > 0) {
				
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
				
				// Feature images
				int fps = Product.getAll().get(rs.getString("ProductCode")).getFeatureImagesCount();
				for (int fpCtr = 1; fpCtr <= fps; fpCtr++) {
					
					images.add(Helper.P("atgImgPrefix") + "staticimages/features/headcase/"
							+ rs.getString("ProductCode") + "-" + rs.getString("ColorCode") + "-"
							+ rs.getString("StaticUnitLabel") + "-" + fpCtr + "-EN.jpg");
				}
				
				// Packaging image
				String brandPackaging = "headcase";
				if (rs.getInt("BrandFPID") != 2)
					brandPackaging = rs.getString("BrandLabel").toLowerCase();
				
				String packagingUnit = "IPH6";
				if (rs.getString("ProductCode").equals("11"))
					packagingUnit = "IPH5";
				else if (rs.getString("ProductCode").equals("12") || rs.getString("ProductCode").equals("14"))
					packagingUnit = "NOTE5";
				
				images.add(Helper.P("atgImgPrefix") + "staticimages/features/" + brandPackaging + "/" + rs.getString("ProductCode")
						+ "-" + rs.getString("ColorCode") + "-" + packagingUnit + "-5-EN.jpg");
				

				SProduct prod = new SProduct(
						0, rs.getString("VariantTitle").toUpperCase(), description, "Ecell Global",
						rs.getString("Keyword").replace(" FOR", "").replaceAll(" for", "").toUpperCase(),
						new ArrayList<>(variants), new ArrayList<>(images)
					);
				
				GenerationTableData dta = new GenerationTableData(variantLabel, variants.size());
				((LogTable) MainUI.getJComp("generationTable")).addRecord(dta);
				
				
				ProductBuilder builder = new ProductBuilder(prod, variantLabel);

				synchronized(builderCountLock) {
					productBuildersCount++;
				}
				
				builder.addListener(this);
				Helper.startThread(builder);				
				Helper.sleep(2000);
				
				
				//****************** Clear caches / product
				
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
			variants.add(new SProductVariant(rs.getString("DesignTitle"), rs.getDouble("Price"), rs.getString("CustomLabel"), designImg));
			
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
