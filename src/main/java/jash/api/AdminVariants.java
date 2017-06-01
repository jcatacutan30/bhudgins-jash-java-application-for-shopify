package jash.api;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

import org.apache.http.client.methods.HttpPut;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jash.Helper;
import jash.JashException;
import jash.api.entity.SProduct;
import jash.api.entity.SProductVariant;
import jash.logging.JLog;

public class AdminVariants extends AbstractRequest{

	public AdminVariants(Object param) {
		super(ApiAction.VARIANTS_UPDATE, param);
	}

	@Override
	protected void setUriRequest() throws JashException {
		
		uriRequest = new HttpPut(host);
	}

	@Override
	protected void setHost() {
		
		@SuppressWarnings("unchecked")
		Map<String, Long> param = (Map<String, Long>) parameter;
		host = host + Helper.SH + param.get("variantId") + ".json";
	}

	@Override
	protected void setJsonData() {

		@SuppressWarnings("unchecked")
		Map<String, Long> param = (Map<String, Long>) parameter;
		
		ObjectMapper mapper = new ObjectMapper();
		jsonData = mapper.createObjectNode();
		
		ObjectNode variant = jsonData.putObject("variant");
		variant.put("id", param.get("variantId"));
		variant.put("image_id", param.get("imageId"));
	}

	@Override
	protected void setResponse(Response response) {
		
	
	}

}
