package jash.api;

import java.util.Map;
import java.util.Map.Entry;

import org.apache.http.client.methods.HttpGet;
import org.apache.http.client.methods.HttpPut;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import hudgins.bobby.data.BProp;
import jash.helpers.JashException;
import jash.model.Page;

public class AdminPages extends AbstractRequest {

	public AdminPages(ApiAction act, Object param) {
		super(act, param);
	}

	@Override
	protected void setUriRequest(String domain) throws JashException {

		if (action.equals(ApiAction.PAGES_GETALL)) {
			uriRequest = new HttpGet(domain + host);
		}
		else if (action.equals(ApiAction.PAGES_UPDATE)) {
			uriRequest = new HttpPut(domain + host);
		}
		else {
			
			throw new JashException("HttpUriRequest is not set");
		}
		
	}

	@Override
	protected void setHost() {
		
		String q = "";
		
		if (action.equals(ApiAction.PAGES_GETALL)) {
			
			q = "?limit=" + BProp.get("pagesGetAllLimit");
			
			@SuppressWarnings("unchecked")
			Map<String, String> param = (Map<String, String>) parameter;
				
			if (param.containsKey("title"))
				q = q + "&title=" + param.get("title");
			
			if (param.containsKey("fields"))
				q = q + "&fields=" + param.get("fields");
			
			if (param.containsKey("page"))
				q = q + "&page=" + param.get("page");
		}
			
		host = host + ".json" + q;
	}

	@Override
	protected void setJsonData() {
		
		if (action.equals(ApiAction.PAGES_UPDATE)) {
			
			Page page = (Page) parameter;

			ObjectMapper mapper = new ObjectMapper();
			jsonData = mapper.createObjectNode();
			ObjectNode pageJson = jsonData.putObject("page");
			
			pageJson.put("id", page.getId());
			pageJson.put("template_suffix", "brand");
			pageJson.put("title", page.getTitle());
			pageJson.put("body_html", page.getBody());
			pageJson.put("author", "ShopMan");
			
			if (page.getMeta().size() > 0) {
				
				ArrayNode metafields = pageJson.putArray("metafields");
				
				for (Entry<String, Map<String, String>> ns : page.getMeta().entrySet()) {
					for (Entry<String, String> entry : ns.getValue().entrySet()) {
						
						ObjectNode meta = metafields.addObject();
						meta.put("namespace", ns.getKey());
						meta.put("key", entry.getKey());
						meta.put("value", entry.getValue());
						meta.put("value_type", "string");
					}
				}
			}
		}
	}

	@Override
	protected void setResponse(Response response) {}

}
