package jash.api;

import java.util.HashMap;
import java.util.Map;

import org.apache.http.client.methods.HttpDelete;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPost;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import hudgins.bobby.data.BProp;
import jash.helpers.JashException;

public class AdminMetafields extends AbstractRequest {
	
	public AdminMetafields(ApiAction action, Object param) {
		
		super(action, param);
	}

	public AdminMetafields(ApiAction action) {
		
		super(action, new HashMap<String, String>());
	}
	
	@Override
	protected void setUriRequest(String domain) throws JashException {

		if (action.equals(ApiAction.METAFIELDS_CREATE)) {
			uriRequest = new HttpPost(domain + host);
		}
		else if (action.equals(ApiAction.METAFIELDS_GETALL)) {
			uriRequest = new HttpGet(domain + host);
		}
		else if (action.equals(ApiAction.METAFIELDS_DELETE)) {
			uriRequest = new HttpDelete(domain + host);
		}
		else {
			
			throw new JashException("HttpUriRequest is not set");
		}
	}

	@Override
	protected void setHost() {
		
		String q = "";
		
		if (action.equals(ApiAction.METAFIELDS_GETALL)) {
			
			q = "?limit=" + BProp.get("metafieldGetAllLimit");
			
			@SuppressWarnings("unchecked")
			Map<String, String> param = (Map<String, String>) parameter;
				
			if (param.containsKey("namespace"))
				q = q + "&namespace=" + param.get("namespace");
		}
		
		else if (action.equals(ApiAction.METAFIELDS_CREATE)) {
			
		}
			
		host = host + ".json" + q;
	}

	@Override
	protected void setJsonData() {
		
		if (action.equals(ApiAction.METAFIELDS_CREATE)) {
			
			@SuppressWarnings("unchecked")
			Map<String, String> meta = (Map<String, String>) parameter;
			
			ObjectMapper mapper = new ObjectMapper();
			jsonData = mapper.createObjectNode();
			
			ObjectNode node = jsonData.putObject("metafield");
			node.put("namespace", meta.get("namespace"));
			node.put("key", meta.get("key"));
			node.put("value", meta.get("value"));
			node.put("value_type", meta.get("value_type"));
		}
	}

	@Override
	protected void setResponse(Response response) {
		
		// TODO Auto-generated method stub
		
	}
}
