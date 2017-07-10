package jash.api;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import jash.helpers.JashException;
import jash.logging.JLog;

public class Response {

	private ApiAction action;
	private String responseString;
	private JsonNode responseNode;
	public Map<String, Object> data = new HashMap<>();
	
	public Response(ApiAction act, String response) throws JsonProcessingException, IOException, JashException {
		
		action = act;
		responseString = response;
		ObjectMapper mapper = new ObjectMapper();
		
		try {
			
			responseNode = mapper.readTree(response);
		}
		catch (JsonParseException e) {
			
			if (response.contains("Something went wrong"))
				throw new JashException("Server: Something went wrong");
			
			throw e;
		}
	}
	
	public String getResponseString() {
		return responseString;
	}
	
	public JsonNode getJsonNode() {
		return responseNode;
	}
	
	public ApiAction getApiAction() {
		return action;
	}
}
