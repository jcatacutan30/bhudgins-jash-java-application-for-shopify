package jash.api;

import java.util.List;

import org.apache.http.client.methods.HttpPost;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jash.api.entity.SSmartCollection;
import jash.helpers.JashException;
import hudgins.bobby.logging.JLog;

public class AdminSmartCollection extends AbstractRequest {

	public AdminSmartCollection(ApiAction act, Object param) {
		
		super(ApiAction.SMART_COLLECTION_CREATE, param);
	}

	@Override
	protected void setUriRequest(String domain) throws JashException {
		
		if (action.equals(ApiAction.SMART_COLLECTION_CREATE))
			uriRequest = new HttpPost(domain + host);
	}

	@Override
	protected void setHost() {
		
		host = host + ".json";
	}

	@Override
	protected void setJsonData() {

		if (action.equals(ApiAction.SMART_COLLECTION_CREATE)) {

			ObjectMapper mapper = new ObjectMapper();
			jsonData = mapper.createObjectNode();
			
			SSmartCollection sSmartCol = (SSmartCollection) parameter;
			
			ObjectNode smartCollection = jsonData.putObject("smart_collection");
			smartCollection.put("title", sSmartCol.getTitle());
			smartCollection.put("body_html", sSmartCol.getBody());
			smartCollection.put("published", "true");
			
			List<String[]> sRules = sSmartCol.getRules();
			if (sRules.size() > 0) {
				
				ArrayNode rules = smartCollection.putArray("rules");
				for (String[] sRule : sRules) {
					ObjectNode rule = rules.addObject();
					rule.put("column", "title");
					rule.put("relation", sRule[0]);
					rule.put("condition", sRule[1]);
				}
			}
		}
	}

	@Override
	protected void setResponse(Response response) {
		
		JLog.debug(response.getResponseString());
	}

}
