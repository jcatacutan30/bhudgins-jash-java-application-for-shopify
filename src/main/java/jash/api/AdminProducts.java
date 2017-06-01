package jash.api;

import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.http.HttpEntity;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.entity.ByteArrayEntity;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jash.Helper;
import jash.JashException;
import jash.api.entity.SProduct;
import jash.api.entity.SProductVariant;
import jash.logging.JLog;

public class AdminProducts extends AbstractRequest{

	public AdminProducts(ApiAction action, Object param) {
		
		super(action, param);
	}
	
	public AdminProducts(ApiAction action) {
		
		this(action, new HashMap<>());
	}

	@Override
	public void setHost() {
		
		String q = "";
		
		if (action == ApiAction.PRODUCTS_GETALL) {
			
			q = "?limit=" + Helper.P("productGetAllLimit");
			
			@SuppressWarnings("unchecked")
			Map<String, String> param = (Map<String, String>) parameter;
				
			if (param.containsKey("fields"))
				q = q + "&fields=" + param.get("fields");
			
			if (param.containsKey("page"))
				q = q + "&page=" + param.get("page");
			
			if (param.containsKey("productType"))
				q = q + "&product_type=" + param.get("productType");
			
			if (param.containsKey("publishStatus"))
				q = q + "&published_status=" + param.get("publishedStatus");
		}
			
		host = host + ".json" + q;
	}
	
	protected void setJsonData() {
		
		if (action == ApiAction.PRODUCTS_CREATE) {

			ObjectMapper mapper = new ObjectMapper();
			jsonData = mapper.createObjectNode();
			
			SProduct sProd = (SProduct) parameter;
			
			ObjectNode product = jsonData.putObject("product");
			product.put("title", sProd.getTitle());
			product.put("body_html", sProd.getBodyHtml());
			product.put("vendor", sProd.getVendor());
			product.put("product_type", sProd.getProductType());
			
			List<String> variantImages = new ArrayList<>();
			
			if (sProd.getVariants().size() > 0) {
				
				ArrayNode variants = product.putArray("variants");				
				for (SProductVariant sVar : sProd.getVariants()) {
					
					ObjectNode variant = variants.addObject();
					variant.put("option1", sVar.getName());
					variant.put("price", Double.toString(sVar.getPrice()));
					variant.put("sku", sVar.getSku());
					
					variantImages.add(sVar.getImageUrl());
				}
			}
			
			if (sProd.getImages().size() > 0 || variantImages.size() > 0) {

				ArrayNode images = product.putArray("images");	
				
				if (sProd.getImages().size() > 0) {
							
					for (String url : sProd.getImages()) {
						
						ObjectNode image = images.addObject();
						image.put("src", url);
					}
				}
				
				if (variantImages.size() > 0) {
					
					for (String url : variantImages) {
						
						ObjectNode image = images.addObject();
						image.put("src", url);
					}
				}
			}
		}
	}

	@Override
	protected void setUriRequest() throws JashException {

		if (action == ApiAction.PRODUCTS_GETALL) {
			uriRequest = new HttpGet(host);
		}
		else if (action == ApiAction.PRODUCTS_CREATE) {
			uriRequest = new HttpPost(host);
		}
		else {
			
			throw new JashException("HttpUriRequest is not set");
		}
	}

	@Override
	protected void setResponse(Response response) {
		
		Map<String, Object> data = new HashMap<>();
		JsonNode root = response.getJsonNode();
		
		
		if (action == ApiAction.PRODUCTS_CREATE) {
			
			JsonNode product = root.path("product");
			
			JsonNode variants = product.path("variants");
			Iterator<JsonNode> vElems = variants.elements();
			
			Map<String, Long> pVars = new HashMap<>();
			while (vElems.hasNext()) {
				
				JsonNode variant = vElems.next();
				pVars.put(variant.path("sku").asText(), variant.path("id").asLong());
			}
			
			JsonNode images = product.path("images");
			Iterator<JsonNode> iElems = images.elements();
					
			Map<Integer, Long> pImgs = new HashMap<>();
			while (iElems.hasNext()) {
				
				JsonNode image = iElems.next();
				pImgs.put(image.path("position").asInt(), image.path("id").asLong());
			}
			
			data.put("productId", product.path("id").asLong());
			data.put("handle", product.path("handle").asText());
			data.put("variants", pVars);
			data.put("images", pImgs);
		}
		else if (action == ApiAction.PRODUCTS_GETALL) {
			
			JsonNode products = root.path("products");
			
			Iterator<JsonNode> elements = products.elements();
			
			while (elements.hasNext()) {
				
				JsonNode prod = elements.next();
				
				List<SProductVariant> variants = new ArrayList<>();
				ArrayNode var = (ArrayNode) prod.path("variants");
				Iterator<JsonNode> vElements = var.elements();
				while (vElements.hasNext()) {
					
					JsonNode vNode = elements.next();
					
					variants.add(new SProductVariant(
							vNode.path("title").asText(),
							vNode.path("price").asDouble(),
							vNode.path("sku").asText(),
							""
					));
				}
				
				List<String> images = new ArrayList<>();
				ArrayNode img = (ArrayNode) prod.path("images");
				Iterator<JsonNode> iElements = img.elements();
				while (iElements.hasNext()) {
					
					JsonNode iNode = elements.next();
					images.add(iNode.path("src").asText());
				}
				
				SProduct product = new SProduct(
					prod.path("id").asLong(),
					prod.path("title").asText(),
					prod.path("body_html").asText(),
					prod.path("vendor").asText(),
					prod.path("product_type").asText(),
					variants, images);
								
				data.put(prod.path("id").asText(), product);
			}
		}
		
		response.data.putAll(data);
	}

}
