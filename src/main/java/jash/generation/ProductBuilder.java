package jash.generation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.fasterxml.jackson.databind.JsonNode;

import jash.JashException;
import jash.api.AdminProducts;
import jash.api.AdminVariants;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.api.entity.SProduct;
import jash.logging.JLog;

public class ProductBuilder extends Thread implements RequestListener{
	
	private SProduct product;
	private String variantLabel;
	
	private int variantCount;
	private int updatedVariantCount;
	private final Object variantUpdateLock = new Object();
	
	private List<ProcessListener> listeners = new ArrayList<>();

	public ProductBuilder(SProduct prod, String vLabel) {
		
		product = prod;
		variantLabel = vLabel;
		
		variantCount = product.getVariants().size();
	}
	
	public void addListener(ProcessListener l) {
		
		listeners.add(l);
	}

	public void run() {
		
		JLog.info("Building " + variantLabel);
		
		AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_CREATE, product);
		req.setRequestName("Product creation: " + variantLabel);
		req.addListener(this);
		req.start();
	}

	@Override
	public void response(Response response) {

		ApiAction action = (ApiAction) response.data.get("apiAction");
		
		if (action.equals(ApiAction.PRODUCTS_CREATE)) {
			
			@SuppressWarnings("unchecked")
			Map<String, Long> variants = (Map<String, Long>) response.data.get("variants");
			
			@SuppressWarnings("unchecked")
			Map<Integer, Long> images = (Map<Integer, Long>) response.data.get("images");
			
			variantCount = variants.size();
			int imagePos = images.size() - variants.size() + 1;
			
			for (Entry<String, Long> v : variants.entrySet()) {
				
				Map<String, Long> params = new HashMap<>();
				params.put("variantId", v.getValue());
				params.put("imageId", images.get(imagePos));
				
				AdminVariants req = new AdminVariants(params);
				req.setRequestName("VariantUpdate: " + v.getValue() + " from " + response.data.get("requestName"));
				req.addListener(this);
				req.start();
				
				imagePos++;
			}
		}
		else if (action.equals(ApiAction.VARIANTS_UPDATE)) {
			
			Map<String, Object> data = new HashMap<>();
			JsonNode root = response.getJsonNode();

			if (root.has("errors"))
			{
				
				JsonNode errors = root.path("errors");
				JLog.error("Request error" + errors.asText());
				JLog.error("Retrying: " + response.data.get("requestName"));
				
				AdminVariants req = new AdminVariants(response.data.get("parameter"));
				req.setRequestName("VariantUpdate: Error and retried variant update");
				req.addListener(this);
				req.start();
			}
			else {
				
				synchronized(variantUpdateLock) {
					
					updatedVariantCount++;
					
					if (updatedVariantCount == variantCount) {
						
						JLog.info((String) response.data.get("requestName") + " - ok");
						
						for (ProcessListener l : listeners)
							l.processDone(new HashMap<>());
					}
				}
			}
		}
	}

	@Override
	public void error(JashException exc) {

		for (ProcessListener l : listeners)
			l.processError(exc);
	}
}
