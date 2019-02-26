package jash.logic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.process.IBProgressMonitor;
import hudgins.bobby.logging.JLog;
import jash.model.Brand;
import jash.model.Device;
import jash.model.KeySet;
import jash.model.Lineup;
import jash.model.Product;
import jash.model.Sku;

public class Generator implements Callable<Object> {
	
	private long shopifyId = 0;
	private int productId;
	private int deviceId;
	private int lineupId;
	private int brandId;
	private int currencyId;
	// private int countryId;
	
	private List<IBProgressMonitor> listeners = new ArrayList<>();
	
	public Generator(Sku sku, long sId, int cId) {
		
		shopifyId = sId;
		productId = Product.getBySku(sku).getId();
		deviceId = Device.getBySku(sku).getId();
		lineupId = Lineup.getBySku(sku).getId();
		brandId = Brand.getBySku(sku).getId();
		currencyId = cId;
	}

	public Generator(int product, int device, int lineup, int brand, int cId) {
		
		productId = product;
		deviceId = device;
		lineupId = lineup;
		brandId = brand;
		currencyId = cId;
	}
	
	public void addListener(IBProgressMonitor ibpm) {
		listeners.add(ibpm);
	}
	
	public Object call() {

		for (IBProgressMonitor ibpm : listeners)
			ibpm.updateMainStatus("Fetching Data");
		
		try {
			
			fetchItems();
			
		} catch (Exception exc) {
			
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);

			for (IBProgressMonitor ibpm : listeners)
				ibpm.error(exc);
		}
		
		return null;
	}
	
	private void fetchItems() throws Exception {
		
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
		
		else if (deviceId == -5) {
			did = " AND (`unt`.`UnitLabel` IN('PASSPORT', 'P2A42', 'XPLAY', 'D530',"
					+ " 'Y62017', 'N630', 'K82017', 'HONOR6A', 'U11', 'Y6IICPT', 'MIA1',"
					+ " 'TOUCH4G', '7505', 'D626', 'MOTOC', 'P8', 'P20LITE', 'G550', 'N535',"
					+ " 'L650', 'J12016', 'HONOR9', 'T810', 'A82018', 'G890', 'I9100', 'M5AQUA',"
					+ " 'G8RIO', 'LGK7', 'G850', 'N830', 'XZ1CPT', 'MOTOG5SP', 'N929', 'ONEMINI2',"
					+ " 'LGK4', 'P10PLUS', '950XL', 'MATE9', 'PLUS2', 'LGQ6', 'N640XL', 'UPLAY',"
					+ " 'XCAM', 'AXN7MINI', 'N730', 'N550', 'MOTOG5S', 'XSTYLE', 'XT1254',"
					+ " 'HTC620', 'ZE520KL', 'ONEA9S', 'REDMI4A', 'S50H', 'F8132', 'MATES',"
					+ " 'T350', 'IPADPRO', 'Y6', 'D722K', 'Q20', 'Z4', 'HTC820', 'NEXUS6',"
					+ " 'ONEPLUS5', 'N7100', 'XT1505', 'F8342', 'UULTRA', 'P9PLUS', 'STYLUS2',"
					+ " 'P20PRO', 'ENJOY7P', 'K42017', 'MOTOE3', 'MOTOX4', 'SHINELITE',"
					+ " 'IPDPRO212', 'N3310')"
					+ " AND prdcol.ProductCode IN ('HC', 'TP', 'LB'))";
		}
		
		else if (deviceId == -1) {
			did = " AND (`unt`.`UnitLabel` IN('IPH6', 'IPH7', 'IPH5',"
					+ " 'G9300', 'G9500', 'IPH7P', 'A52017', 'G9350', 'IPHX',"
					+ " 'IPH6P', 'G9200', 'G9550', 'S5', 'A32017', 'NOTE8',"
					+ " 'LGG6', 'P10LITE', 'J300', 'P8LITE', 'P10', 'J52016', 'IPHXR', 'IPHXSMAX')"
					+ " AND prdcol.ProductCode IN ('HC', 'TP', 'LB'))";
		}
		
		else if (deviceId == -2) {
			did = " AND (`unt`.`UnitLabel` IN('TOUCH5G', 'P9LITE', 'IPH5C',"
				+ " 'G9250', 'IPADMINI', 'S5MINI', 'P8LITE17', 'A52016', 'IPADAIR2',"
				+ " 'J72016', 'A32016', 'TOUCH6G', 'IPH4', 'MOTOG4', 'J52017',"
				+ " 'IPADMINI4', 'NOTE4', 'G9600', 'G5308W', 'S4MINI', 'J32017',"
				+ " 'G9650', 'I9500', 'G360', 'NEXUS5X', 'IPADPRO97', 'P9', 'D5803',"
				+ " 'PIXEL2', 'XA', 'J72017', 'F3311')"
				+ " AND prdcol.ProductCode IN ('HC', 'TP', 'LB'))";
		}
		
		else if (deviceId == -4) {
			did = " AND (`unt`.`UnitLabel` IN('IPADMINI', 'IPADAIR2', 'IPADMINI4',"
					+ " 'IPADPRO97')"
					+ " AND prdcol.ProductCode IN ('HC', 'TP', 'LB'))";
		}
		
		else if (deviceId == -3) {
			did = " AND (`unt`.`UnitLabel` IN('P10', 'J500', 'E5803', 'M8', 'NOTE5',"
				+ " 'DTURBO2', 'IPADMINI2', 'G5', 'G928', 'LGV20', 'G5PLUS', 'G4',"
				+ " 'PIXELXL2', 'IPAD5', 'XPOWER', 'D855', 'MOTOG5', 'M10', 'ZPLAY',"
				+ " 'Z5', 'G3313', 'K102017', 'G8142', 'F5122', 'ONEPLUS3', 'MOTOE4',"
				+ " 'Z2PLAY', 'J7', 'I8190', 'A3000', 'C6603', 'NOTE3', 'F8332', 'G3116',"
				+ " 'Z3', 'G4PLAY', 'ZFORCE', 'MOTOE4P', 'J3EMERGE', 'G3223', 'D650',"
				+ " 'F3212', 'F5321', 'I9300', 'KEYONE', 'HC', 'N640', 'G388F', 'NOKIA5',"
				+ " 'D821', 'A0001', 'LGK8', 'LGV10', 'PIXEL', 'M4AQUA', 'NOKIA3',"
				+ " 'MATE10LT', 'IPDPRO297', 'NEXUS6P', 'Z1MINI', 'PSMART', 'A5000',"
				+ " 'ONEA9', 'M9', 'T580', 'IPDPRO210', 'D802', 'MOTOG3', 'RDNOTE4', 'M7',"
				+ " 'NOKIA6', 'HONOR7', 'PIXELXL', 'Z5PREM', 'Z2', 'LGK10', 'MOTOG',"
				+ " 'LGV30', 'HONOR5X', 'G7L01')"
				+ " AND prdcol.ProductCode IN ('HC', 'TP', 'LB'))";
		}
		
		String query = BProp.get("itemsQuery")
				.replaceAll("___PRODUCT_ID___", Integer.toString(productId))
				.replaceAll("___DEVICE_ID___", did)
				.replaceAll("___LINEUP_ID___", lId)
				.replaceAll("___CURRENCY_ID___", Integer.toString(currencyId));
		
		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		dq.query(query);
			
		
		if (!dq.next()) {
			
			dq.close();
			throw new Exception("Nothing to generate. No Result.");
		}
		
		int storeId = KeySet.getActiveKeySet().getStore().getId();
			
		dq.beforeFirst();
		
		while(dq.next()) {
			
			String variantLabel = dq.getString("VariantLabel");
			String customLabel = dq.getString("CustomLabel");

			int productColorId = dq.getInt("ProductColorID");
			int deviceId = dq.getInt("UnitID");
			int brandId = dq.getInt("BrandID");
			int lineupId = dq.getInt("LineupID");
			int designId = dq.getInt("DesignID");
			
			String unitLabel = dq.getString("UnitLabel");
			
			if (unitLabel.equals("MOTOE4") || unitLabel.equals("MOTOE4P")) {
				if (storeId == 2)
					continue;
			}
			else if (unitLabel.equals("MOTOE5PY")) {
				if (storeId == 1 || storeId == 3)
					continue;
			}
			
			if (!shopProds.containsKey(variantLabel)) {
				
				/*
				 * Create Shopify product object
				 * 
				 */
				
				ShopifyProduct shopProd = new ShopifyProduct(variantLabel);
				
				shopProd.setProductColorId(productColorId);
				shopProd.setDeviceId(deviceId);
				shopProd.setBrandId(brandId);
				shopProd.setLineupId(lineupId);
				
				if (shopifyId != 0)
					shopProd.setProductId(shopifyId);
								
				/*
				 * Set Shopify product object images
				 * 
				 */

				
				String staticUnitLabel = dq.getString("StaticUnitLabel");
				String mainUnitLabel = dq.getString("MainUnitLabel");
				if (!dq.getBoolean("HasMaxSizePackaging") && staticUnitLabel.equals("IPADPRO"))
					staticUnitLabel = "IPADAIR2";
				if (!dq.getBoolean("HasMaxSizePackaging") && mainUnitLabel.equals("IPADPRO"))
					mainUnitLabel = "IPADAIR2";
				
				/*
				 * Main image
				 * 
				 */
				String mainLineupImg = BProp.get("atgImgPrefix") + dq.getString("LineupLabel") + "/"
						+ dq.getString("ProductCode") + "-" + dq.getString("ColorCode") + "-" + mainUnitLabel + "-2.jpg";
				shopProd.addImage(mainLineupImg + "?_=" + System.currentTimeMillis());
				
				
				/*
				 *  Strawberry image
				 *  
				 */
				if (dq.getBoolean("HasStrawberryImage")) {
					
					String strawberryImg = BProp.get("atgImgPrefix") + dq.getString("LineupLabel") + "/" + dq.getString("DesignLabel") + "/" + dq.getString("ProductCode")
					+ "-" + dq.getString("ColorCode") + "-" + staticUnitLabel + "-2-EN.jpg";
					
					shopProd.addImage(strawberryImg + "?_=" + System.currentTimeMillis());
				}
				
				
				/*
				 * Feature images
				 * 
				 */
				int fps = 0;
				for (Product prod : Product.getAll()) {
					
					if (prod.getCode().equals(dq.getString("ProductCode"))) {
						
						fps = prod.getFeatureImagesCount(dq.getInt("UnitTypeID"));
						break;
					}
				}

				String brandFeatures = "headcase";
				if (dq.getInt("BrandFPID") != 2)
					brandFeatures = dq.getString("BrandLabel").toLowerCase();
				
				for (int fpCtr = 1; fpCtr <= fps; fpCtr++) {
					
					String featureImg = BProp.get("atgImgPrefix") + "staticimages/features/" + brandFeatures + "/"
							+ dq.getString("ProductCode") + "-" + dq.getString("ColorCode") + "-" + dq.getString("StaticUnitLabel") + "-" + fpCtr + "-EN.jpg";
					shopProd.addImage(featureImg + "?_=" + System.currentTimeMillis());
				}
				
				// Packaging
				String packagingImg = BProp.get("atgImgPrefix") + "staticimages/features/" + brandFeatures + "/HC-CR-IPH6-5-EN.jpg";
				shopProd.addImage(packagingImg + "?_=" + System.currentTimeMillis());
				
				shopProds.put(variantLabel, shopProd);	
				
			} // !shopProds.containsKey(variantLabel)
			
			String designImg = BProp.get("atgImgPrefix") + dq.getString("LineupLabel") + "/" + dq.getString("DesignLabel") + "/"
					+ dq.getString("ProductCode") + "-" + dq.getString("ColorCode") + "-" + unitLabel + "-1.jpg";
			
			ShopifyVariant shopVar = new ShopifyVariant(designId, dq.getDouble("Price"),
					customLabel, designImg + "?_=" + System.currentTimeMillis());
			
			shopProds.get(variantLabel).addVariant(shopVar);
		}

		dq.close();
		
		setLocalizations(shopProds); 

		for (IBProgressMonitor ibpm : listeners)
			ibpm.done(shopProds.values());
	}
	
	private Map<String, ShopifyProduct> setLocalizations(Map<String, ShopifyProduct> shopProds) {
		
		for (ShopifyProduct sp : shopProds.values()) {
			try {
				Localization.setProduct(sp);
			} catch (Exception exc) {
				JLog.error(exc.getMessage());
				JLog.printStackTrace(exc);
			}
		}
			
		return shopProds;
	}
}
