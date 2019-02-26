package jash.logic;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hudgins.bobby.logging.JLog;
import jash.entity.Local;
import jash.entity.MetafieldProperty;
import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;
import jash.model.Brand;
import jash.model.Description;
import jash.model.Design;
import jash.model.Device;
import jash.model.Lineup;
import jash.model.Price;
import jash.model.Product;

public class Localization {
	
	private static List<Local> locales;
	
	
	static {
		
		try { locales = Local.get(new String[]{ "UK", "DE", "IT", "AU", "JP" }); }
		catch (Exception exc) { JLog.printStackTrace(exc); }
	}
	
	public static MetafieldProperty setStore() {
		
		MetafieldProperty mp = new MetafieldProperty() {
			
			private Map<String, Map<String, String>> metas = new HashMap<>();

			@Override
			public Map<String, Map<String, String>> getMeta() {
				return metas;
			}
		
		};
		
		return mp;
	}

	public static void setProduct(ShopifyProduct shopProd) throws Exception {

		 List<Exception> errors = new ArrayList<>();
		 
		 Map<Integer, String> titles = new HashMap<>();
		 Map<Integer, String> brandTitles = new HashMap<>();
		 Map<Integer, String> lineupTitles = new HashMap<>();
		 Map<Integer, String> productColorTitles = new HashMap<>();
		 Map<Integer, String> deviceTitles = new HashMap<>();
		 Map<Integer, Description> descriptions = new HashMap<>();
		 
		 try {
			 brandTitles = Brand.getTitles(shopProd.getBrandId());
		 } catch (Exception exc) {
			 JLog.error(exc.getMessage());
			 JLog.printStackTrace(exc);
			 errors.add(exc);
		 }
		 
		 try {
		 	lineupTitles = Lineup.getTitles(shopProd.getLineupId());
		 } catch (Exception exc) {
			 errors.add(exc);
		 }
		 
		 try {
		 	productColorTitles = Product.getTitles(shopProd.getProductColorId());
		 } catch (Exception exc) {
			 errors.add(exc);
		 }
		 
		 try {
			 deviceTitles = Device.getTitles(shopProd.getDeviceId());
		 } catch (Exception exc) {
			 errors.add(exc);
		 }
		 
		 try {
			 descriptions = Description.get(shopProd.getBrandId(), shopProd.getProductColorId());
		 } catch (Exception exc) {
			 errors.add(exc);
		 }

		 Map<Integer, Map<Integer, String>> designsTitle = new HashMap<>();
		 Map<Integer, Map<Integer, Double>> designsPrice = new HashMap<>();

		 for (ShopifyVariant shopVar : shopProd.getVariants()) {
			
			 Map<Integer, String> designTitles = new HashMap<>();
			 Map<Integer, Double> designPrices = new HashMap<>();
			 
			 try {
				 
				 designTitles = Design.getTitles(shopVar.getDesignId());
				 designPrices = Price.getPrices(shopProd.getProductColorId(),
					 shopProd.getBrandId(), shopProd.getDeviceId(), shopVar.getDesignId());
				 
			 } catch (Exception exc) {
				 errors.add(exc);
				 continue;
			 }
			 
			 designsTitle.put(shopVar.getDesignId(), designTitles);
			 designsPrice.put(shopVar.getDesignId(), designPrices);
			 shopVar.setName(designTitles.get(1));
		 }
		 
		 
		 if (!errors.isEmpty()) {
			 
			 List<String> msgs = new ArrayList<>();
			 for (Exception exc : errors)
				 msgs.add(exc.getMessage());
			 
			 throw new Exception("Missing Title(s): " + String.join(", ", msgs));
		 }
		 
		 
		 for (Local local : locales) {
			 
			 String title = brandTitles.get(local.getLanguageId()) + " "
					 + lineupTitles.get(local.getLanguageId()) + " "
					 + productColorTitles.get(local.getLanguageId());
			 
			 if (deviceTitles.containsKey(local.getLanguageId()))
				 title = title + " " + deviceTitles.get(local.getLanguageId());
			 else
				 title = title + " " + deviceTitles.get(1);
				 
			 
			 titles.put(local.getLanguageId(), title);
		 }
		 
		 shopProd.setTitle(titles.get(1));
		 shopProd.setProductType(productColorTitles.get(1)
				 .replace(" FOR", "").replace(" For", "").replace(" for", ""));
		 
		 for (Local local : locales) {
			 
			 String cc = local.getCountryCode();
			 int langId = local.getLanguageId();

			 shopProd.addMeta("translations", cc + "-brand",
					 brandTitles.get(langId));
			 
			 shopProd.addMeta("translations", cc + "-lineup",
					 lineupTitles.get(langId));

			 shopProd.addMeta("translations", cc + "-product",
					 productColorTitles.get(langId));
			 
			 if (deviceTitles.containsKey(langId)) {
				 shopProd.addMeta("translations", cc + "-device",
					 deviceTitles.get(langId));
			 } else {
				 shopProd.addMeta("translations", cc + "-device",
				 	deviceTitles.get(1));
			 }

			 shopProd.addMeta("translations", cc + "-description",
					 descriptions.get(langId).getDescription());
		 }
		 
		 shopProd.addMeta("translations", "supported", "1");
		 
		 for (ShopifyVariant variant : shopProd.getVariants()) {
			 
			 int did = variant.getDesignId();

			 for (Local local : locales) {
				 
				 String cc = local.getCountryCode();

				 variant.addMeta("translations", cc + "-designname",
						 designsTitle.get(did).get(local.getLanguageId()));

				 variant.addMeta("translations", cc + "-price",
						 String.valueOf(designsPrice.get(did).get(local.getCurrencyId())));
			 }
			 
			 variant.addMeta("translations", "supported", "1");
		 }
		 
		 shopProd.setBodyHtml(descriptions.get(1).getDescription());
	}
	
}
