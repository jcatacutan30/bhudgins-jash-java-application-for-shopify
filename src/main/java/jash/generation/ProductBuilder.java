package jash.generation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import com.fasterxml.jackson.databind.JsonNode;

import jash.Helper;
import jash.JashException;
import jash.api.AdminProducts;
import jash.api.AdminVariants;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.api.entity.SProduct;
import jash.logging.JLog;
import jash.ui.GenerationTableModel;
import jash.ui.LogTable;
import jash.ui.MainUI;

public class ProductBuilder extends Thread implements RequestListener{
	
	private SProduct product;
	private String variantLabel;
	
	private Long productId;
	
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

		Helper.startThread(req);
	}

	@Override
	public void response(Response response) {

		ApiAction action = (ApiAction) response.data.get("apiAction");
		
		if (action.equals(ApiAction.PRODUCTS_CREATE)) {
			
			productId = response.getJsonNode().path("product").path("id").asLong();
			
			@SuppressWarnings("unchecked")
			List<Long> variants = (List<Long>) response.data.get("variants");
			
			@SuppressWarnings("unchecked")
			Map<Integer, Long> images = (Map<Integer, Long>) response.data.get("images");
			
			((LogTable) MainUI.getJComp("generationTable")).updateProductId(variantLabel, productId);
			JLog.info((String) response.data.get("requestName") + " - ok - " + productId);
			
			variantCount = variants.size();
			int imagePos = images.size() - variants.size() + 1;
			int ctr = 1;
			
			for (Long vId : variants) {
				
				Map<String, Long> params = new HashMap<>();
				params.put("variantId", vId);
				params.put("imageId", images.get(imagePos));
				
				AdminVariants req = new AdminVariants(params);
				req.setRequestName(productId + " variant " + ctr + " of " + variants.size() + " update: " + vId);
				req.addListener(this);
				
				Helper.startThread(req);
				
				imagePos++;
			}
		}
		else if (action.equals(ApiAction.VARIANTS_UPDATE)) {
			
			Map<String, Object> data = new HashMap<>();
			JsonNode root = response.getJsonNode();

			if (root.has("errors"))
			{	
				AdminVariants req = new AdminVariants(response.data.get("parameter"));
				req.setRequestName("Retried: " + response.data.get("requestName"));
				req.addListener(this);

				Helper.startThread(req);
			}
			else {
				
				synchronized(variantUpdateLock) {
					
					updatedVariantCount++;
					((LogTable) MainUI.getJComp("generationTable")).incrementRevisedVariant(productId);
					
					LogTable logTable = (LogTable) MainUI.getJComp("generationTable");
					GenerationTableModel model = (GenerationTableModel) logTable.getModel();
					model.setProductId(variantLabel, productId);
					
					if (updatedVariantCount == variantCount) {
						
						JLog.info("Updated: " + productId);
						
						Map<String, Object> result = new HashMap<>();
						result.put("processName", variantLabel);
						
						for (ProcessListener l : listeners)
							l.processDone(result);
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
