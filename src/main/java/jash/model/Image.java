package jash.model;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;

public class Image {
	
	public static Map<String, String> errors = new HashMap<>();

	public static Boolean exists(String url) {
		
		try {
			
	      HttpURLConnection.setFollowRedirects(true);
	      
	      HttpURLConnection con =  (HttpURLConnection) new URL(url).openConnection();
	      
	      con.setUseCaches(false);
	      con.setRequestMethod("HEAD");
	      
	      
	      if (con.getResponseCode() == HttpURLConnection.HTTP_OK)
	    	  	return true;
	      
	      else {
	    	  
	    	  	errors.put(url, con.getURL().toString());
	    	  	JLog.error(con.getURL().toString());
	    	  	
	    	  	return false;
	      }
	      
	    }
	    catch (Exception e) {

	    	  
	    	  	errors.put(url, "");
	    	  	JLog.error(url);
	    	  	
	       return false;
	    }
	}


	private String Main;
	private List<String> Features;
	
	public static List<String> check(ShopifyProduct shopProd) {
		
		List<String> errors = new ArrayList<>();

		
		// ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		// logTable.updateRemarks(shopProd.getVariantLabel(), "Checking images");
		
		for (String url : shopProd.getImages()) {
			if (!Image.exists(url))
				errors.add(url);
		}
		
		for (ShopifyVariant shopVar : shopProd.getVariants()) {
			if (!Image.exists(shopVar.getImageUrl()))
				errors.add(shopVar.getImageUrl());
		}
		
		return errors;
	}
	
	public Image(String lineupCode, String designCode, String productCode,
			String colorCode, String unitCode, String brandCode, String staticUnitCode, String mainUnitCode) {
		
		Main = BProp.get("imageURLStart") + lineupCode + "_" + designCode
				+ "_" + productCode + "-" + colorCode + "-" + unitCode + "-1.jpg";
		
		Features = new ArrayList<>();

		ObjectMapper mapper = new ObjectMapper();
		JsonNode productImages = null;
		
		try {

			productImages = mapper.readTree(BProp.get("productImages"));
			
		} catch (JsonProcessingException exc) {
			
			JLog.error("Unable to parse productImages in config.properties");
			JLog.printStackTrace(exc);
			
		} catch (IOException exc) {

			JLog.error("Unable to parse productImages in config.properties");
			JLog.printStackTrace(exc);
		}
		
		JsonNode products = productImages.get("products");
		if (!products.has(productCode)) {

			JLog.error("Product code " + productCode + " does not have a predefined image configuration");
			JLog.printStackTrace(new Exception("Product code " + productCode + " does not have a predefined image configuration"));
		}
		
		JsonNode imageConfig = products.get(productCode);
		
		if (imageConfig.get("Strawberry").asBoolean()) {
			Features.add(BProp.get("imageURLStart") + lineupCode + "_" + designCode
					+ "_" + productCode + "-" + colorCode + "-" + mainUnitCode + "-2-EN.jpg");
		}
		
		int fpCount = imageConfig.get("Features").asInt();
		if (fpCount > 0) {
			for (int ctr = 1; ctr <= fpCount; ctr++) {
				Features.add(BProp.get("featureImageURLStart") + brandCode.toLowerCase() + "_"
						+ productCode + "-" + colorCode + "-" + staticUnitCode + "-" + ctr + "-EN.jpg");
			}
		}
		
	}

	public String getMain() {
		return Main;
	}

	public List<String> getFeatures() {
		return Features;
	}
}
