package jash.generation;

import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;
import hudgins.bobby.logging.JLog;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;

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
	
	public static List<String> check(ShopifyProduct shopProd) {
		
		List<String> errors = new ArrayList<>();

		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		logTable.updateRemarks(shopProd.getVariantLabel(), "Checking images");
		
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
}
