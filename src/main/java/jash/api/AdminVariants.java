package jash.api;

import org.apache.http.client.methods.HttpPut;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jash.entity.ShopifyVariant;
import jash.helpers.JashException;

public class AdminVariants extends AbstractRequest{

	public AdminVariants(Object param) {
		super(ApiAction.VARIANTS_UPDATE, param);
	}

	@Override
	protected void setUriRequest(String domain) throws JashException {
		
		uriRequest = new HttpPut(domain + host);
	}

	@Override
	protected void setHost() {
		
		ShopifyVariant shopVar = (ShopifyVariant) parameter;
		host = host + "/" + shopVar.getVariantId() + ".json";
	}

	@Override
	protected void setJsonData() {

		ShopifyVariant shopVar = (ShopifyVariant) parameter;
		
		ObjectMapper mapper = new ObjectMapper();
		jsonData = mapper.createObjectNode();
		
		ObjectNode variant = jsonData.putObject("variant");
		variant.put("id", shopVar.getVariantId());
		variant.put("image_id", shopVar.getImageId());
		variant.put("inventory_policy", "continue");
	}

	@Override
	protected void setResponse(Response response) {
		
	}

}
