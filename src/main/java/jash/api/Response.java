package jash.api;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

public class Response {

	private ApiAction action;
	private String responseString;
	private JsonNode responseNode;
	public Map<String, Object> data = new HashMap<>();
	
	public Response(ApiAction act, String response) throws JsonProcessingException, IOException {
		
		action = act;
		responseString = response;
		ObjectMapper mapper = new ObjectMapper();
		responseNode = mapper.readTree(response);
	}
	
	public String getResponseString() {
		return responseString;
	}
	
	public JsonNode getJsonNode() {
		return responseNode;
	}
}
