package jash.model;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import hudgins.bobby.data.BProp;
import jash.helpers.Helper;
import jash.helpers.JashException;

public class Image extends Helper{

	private String Main;
	private List<String> Features;
	
	public Image(String lineupCode, String designCode, String productCode,
			String colorCode, String unitCode, String brandCode, String staticUnitCode, String mainUnitCode) {
		
		Main = BProp.get("imageURLStart") + lineupCode + "_" + designCode
				+ "_" + productCode + "-" + colorCode + "-" + unitCode + "-1.jpg";
		
		Features = new ArrayList<>();

		ObjectMapper mapper = new ObjectMapper();
		JsonNode productImages = null;
		
		try {

			productImages = mapper.readTree(BProp.get("productImages"));
			
		} catch (JsonProcessingException e) {
			
			exit(new JashException("Unable to parse productImages in config.properties", e));
			
		} catch (IOException e) {
			
			exit(new JashException("Unable to parse productImages in config.properties", e));
		}
		
		JsonNode products = productImages.get("products");
		if (!products.has(productCode)) {
			
			exit(new JashException("Product code " + productCode + " does not have a predefined image configuration"));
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
