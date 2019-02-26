package jash.api;

import java.io.UnsupportedEncodingException;
import java.net.URLEncoder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import jash.api.entity.SProduct;
import jash.api.entity.SVariant;
import jash.helpers.JashException;
import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;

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
		
		if (action.equals(ApiAction.PRODUCTS_GETALL)) {
			
			q = "?limit=" + BProp.get("productGetAllLimit");
			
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
			
			if (param.containsKey("title")) {
				try {
					q = q + "&title=" + URLEncoder.encode(param.get("title"), "utf-8");
				} catch (UnsupportedEncodingException e) {
					JLog.error("Unable to url encode title");
					JLog.error(e.getMessage());
				}
			}
		}
		else if (action.equals(ApiAction.PRODUCT_DELETE)) {
			
			host = host + "/" + (Long) parameter;
		}
		else if (action.equals(ApiAction.PRODUCTS_UPDATE)) {

			ShopifyProduct shopProd = (ShopifyProduct) parameter;
			host = host + "/" + shopProd.getProductId();
		}
		else if (action.equals(ApiAction.PRODUCT_METAFIELDS_GETALL)) {
			
			host = host + "/" + (Long) parameter + "/metafields";
		}
		else if (action.equals(ApiAction.PRODUCT_METAFIELDS_DELETE)) {
			
			Long[] ids = (Long[]) parameter;
			host = host + "/" + ids[0] + "/metafields/" + ids[1];
		}
			
		host = host + ".json" + q;
	}
	
	private List<Long> getMetafields(Long productId) {
		
		List<Long> metaIds = new ArrayList<>();
		
		AdminProducts req = new AdminProducts(ApiAction.PRODUCT_METAFIELDS_GETALL, productId);
		req.addListener(new RequestListener() {

			@Override
			public void response(Response response) {
				
				JsonNode node = response.getJsonNode();
				node = node.get("metafields");
				
				Iterator<JsonNode> elements = node.elements();
				while (elements.hasNext()) {
					JsonNode meta = elements.next();
					metaIds.add(meta.get("id").asLong());
				}
			}

			@Override
			public void statusUpdate(Object object, String status) { }

			@Override
			public void requestError(JashException exc, Object parameter) {
				JLog.printStackTrace(exc);
			}
			
		});
		
		try { req.call(); }
		catch (Exception exc) { JLog.printStackTrace(exc); }
		
		return metaIds;
	}
	
	private void deleteMetafields(Long productId, List<Long> metaIds) {
		
		if (metaIds.size() == 0)
			return;
		
		for (Long metaId : metaIds) {
			
			Long[] ids = new Long[] { productId, metaId };
			AdminProducts req = new AdminProducts(ApiAction.PRODUCT_METAFIELDS_DELETE, ids);
			
			try { req.call(); }
			catch (Exception exc) { JLog.printStackTrace(exc); }
		}
	}

	@Override
	protected void setJsonData() {
		
		if (action.equals(ApiAction.PRODUCTS_CREATE) || action.equals(ApiAction.PRODUCTS_UPDATE)) {

			ObjectMapper mapper = new ObjectMapper();
			jsonData = mapper.createObjectNode();
			
			ShopifyProduct shopProd = (ShopifyProduct) parameter;
			
			ObjectNode product = jsonData.putObject("product");
			
			if (action == ApiAction.PRODUCTS_UPDATE) {
				product.put("id", shopProd.getProductId());
				product.put("handle", "");
				
				List<Long> metaIds = getMetafields(shopProd.getProductId());
				deleteMetafields(shopProd.getProductId(), metaIds);
			}
			
			product.put("title", shopProd.getTitle());
			product.put("body_html", shopProd.getBodyHtml());
			product.put("vendor", shopProd.getVendor());
			product.put("product_type", shopProd.getProductType());
		
			if (shopProd.getMeta().size() > 0) {
				ArrayNode metafields = product.putArray("metafields");
				
				for (Entry<String, Map<String, String>> ns : shopProd.getMeta().entrySet()) {
					for (Entry<String, String> meta : ns.getValue().entrySet()) {
						
						ObjectNode metafield = metafields.addObject();
						metafield.put("namespace", ns.getKey());
						metafield.put("key", meta.getKey());
						metafield.put("value", meta.getValue());
						metafield.put("value_type", "string");
						
//						HTPCR-IPHX-NFLSB2L-%
					}
				}
			}
			
			
			List<String> variantImages = new ArrayList<>();
			
			if (shopProd.getVariants().size() > 0) {
				ArrayNode variants = product.putArray("variants");
				for (ShopifyVariant shopVar : shopProd.getVariants()) {
					
					ObjectNode variant = variants.addObject();
					variant.put("option1", shopVar.getName());
					variant.put("price", Double.toString(shopVar.getPrice()));
					variant.put("sku", shopVar.getLabel());
					

					if (shopVar.getMeta().size() > 0) {
						ArrayNode metafields = variant.putArray("metafields");
						
						for (Entry<String, Map<String, String>> ns : shopVar.getMeta().entrySet()) {
							for (Entry<String, String> meta : ns.getValue().entrySet()) {
								
								ObjectNode metafield = metafields.addObject();
								metafield.put("namespace", ns.getKey());
								metafield.put("key", meta.getKey());
								metafield.put("value", meta.getValue());
								metafield.put("value_type", "string");
							}
						}
					}

					variantImages.add(shopVar.getImageUrl());
				}
			}
			
			if (shopProd.getImages().size() > 0 || variantImages.size() > 0) {
				
				ArrayNode images = product.putArray("images");	
				
				if (shopProd.getImages().size() > 0) {
							
					for (String url : shopProd.getImages()) {
						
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
			
		} // IF Create / Update
	}

	@Override
	protected void setUriRequest(String domain) throws JashException {

		if (action.equals(ApiAction.PRODUCTS_GETALL)) {
			uriRequest = new HttpGet(domain + host);
		}
		else if (action.equals(ApiAction.PRODUCTS_CREATE)) {
			uriRequest = new HttpPost(domain + host);
		}
		else if (action.equals(ApiAction.PRODUCTS_UPDATE)) {
			uriRequest = new HttpPut(domain + host);
		}
		else if (action.equals(ApiAction.PRODUCT_DELETE)) {
			uriRequest = new HttpDelete(domain + host);
		}
		else if (action.equals(ApiAction.PRODUCT_METAFIELDS_GETALL)) {
			uriRequest = new HttpGet(domain + host);
		}
		else if (action.equals(ApiAction.PRODUCT_METAFIELDS_DELETE)) {
			uriRequest = new HttpDelete(domain + host);
		}
		else {
			
			throw new JashException("HttpUriRequest is not set");
		}
	}

	@Override
	protected void setResponse(Response response) {
		
		Map<String, Object> data = new HashMap<>();
		JsonNode root = response.getJsonNode();
		
		if (action.equals(ApiAction.PRODUCTS_CREATE) || action.equals(ApiAction.PRODUCTS_UPDATE)) {

			ShopifyProduct shopProd = (ShopifyProduct) response.data.get("parameter");
			JsonNode product = root.path("product");
			List<String> errors = new ArrayList<>();

			int variantsCount = shopProd.getVariants().size();
			Iterator<JsonNode> iElems = product.path("images").elements();
			
			Map<Integer, Long> images = new HashMap<>();
			while (iElems.hasNext()) {
				JsonNode image = iElems.next();
				images.put(images.size(), image.path("id").asLong());
			}
			
			if ((shopProd.getImages().size() + shopProd.getVariants().size()) != images.size()) {
				errors.add("Incomplete images");
			}
			
			Iterator<JsonNode> vElems = product.path("variants").elements();
			for (int imagesCtr = images.size() - variantsCount; vElems.hasNext(); imagesCtr++) {
				
				JsonNode variant = vElems.next();
				shopProd.setVariantImageId(variant.path("sku").asText(), variant.path("id").asLong(), images.get(imagesCtr));
			}
			
			shopProd.setProductId(product.path("id").asLong());
			shopProd.setHandle(product.path("handle").asText());
			
			data.put("parameter", shopProd);
			data.put("errors", errors);
		}
		else if (action == ApiAction.PRODUCT_DELETE) {
			
			data.put("parameter", response.data.get("parameter"));
		}
		else if (action == ApiAction.PRODUCTS_GETALL) {
			
			data.put("products", new HashMap<String, Object>());
			
			JsonNode products = root.path("products");
			Iterator<JsonNode> elements = products.elements();
			
			while (elements.hasNext()) {
				
				JsonNode prod = elements.next();
				
				List<SVariant> variants = new ArrayList<>();
				ArrayNode var = (ArrayNode) prod.path("variants");
				Iterator<JsonNode> vElements = var.elements();
				
				while (vElements.hasNext()) {
					
					JsonNode vNode = vElements.next();
					
					variants.add(new SVariant(
							vNode.path("id").asLong(),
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
					
					JsonNode iNode = iElements.next();
					images.add(iNode.path("src").asText());
				}
				
				SProduct product = new SProduct(
					prod.path("id").asLong(),
					prod.path("title").asText(),
					prod.path("body_html").asText(),
					prod.path("vendor").asText(),
					prod.path("product_type").asText(),
					prod.path("handle").asText(),
					variants, images);
								
				@SuppressWarnings("unchecked")
				Map<String, Object> prodData = (Map<String, Object>) data.get("products");
				prodData.put(prod.path("id").asText(), product);
				// data.put("products", prodData);
			}
		}
		
		response.data.putAll(data);
	}

}
