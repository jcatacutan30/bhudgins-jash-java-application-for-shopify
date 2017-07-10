package jash.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.concurrent.Callable;

import org.apache.http.ConnectionReuseStrategy;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.protocol.HttpContext;

import com.fasterxml.jackson.core.JsonParseException;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.List;
import jash.helpers.Helper;
import jash.helpers.JashException;
import jash.logging.JLog;

public abstract class AbstractRequest implements Callable<Object>{
	
	protected ApiAction action;
	
	protected String host;
	protected Object parameter;
	
	protected HttpUriRequest uriRequest;
	protected List<RequestListener> listeners = new ArrayList<>();
	
	protected ObjectNode jsonData = null;
	
	protected Response response;
	private String requestName;
	
	public static HttpClientBuilder httpClientBuilder = HttpClientBuilder.create();
	
	public AbstractRequest(ApiAction act, Object param) {
		
		action = act;
		parameter = param;
		
		host = Helper.P("apiUri") + action.api.category + Helper.SH + action.api;
	}
	
	public void addListener(RequestListener listener) {
		listeners.add(listener);
	}
	
	protected abstract void setUriRequest() throws JashException;
	
	protected abstract void setHost();
	
	protected abstract void setJsonData();
	
	protected abstract void setResponse(Response response);
	
	public Object call() {
		
		try {

			setHost();
			setUriRequest();
			setJsonData();
			
			while (true) {
				
				startRequest();
				
				JsonNode root = response.getJsonNode();
				JsonNode errorNode = root.path("errors");
				if (!errorNode.isMissingNode()) {
					
					for (RequestListener listener : listeners)
						listener.statusUpdate(parameter, errorNode.asText() + ". Retrying...");
					
					Helper.secondSleep(2);
					continue;
				}
				
				break;
			}
			
			setResponse(response);
			
			for (RequestListener listener : listeners)
				listener.response(response);
			
		} catch (JsonProcessingException e) {
			
			e.printStackTrace();
			
			for (RequestListener l : listeners) {
				l.statusUpdate(parameter, "Error processing response");
				l.error(new JashException("Error processing response", e), parameter);
			}
			
		}
		catch (IOException | JashException e) {
			
			e.printStackTrace();
		
			for (RequestListener l : listeners) {
				l.statusUpdate(parameter, "Error processing response");
				l.error(new JashException("Request Error: " + e.getMessage(), e), parameter);
			}
		}
		
		return null;
	}
	
	private String getAuthorization() {

		Key key = Throttle.getKey();
		
		String auth = key.getKey() + ":" + key.getPassword();
		Encoder encoder = Base64.getEncoder();
		return "Basic " + new String(encoder.encode(auth.getBytes()));
	}
	
	protected void startRequest() throws ClientProtocolException, JsonProcessingException, IOException {
		
		uriRequest.setHeader("Authorization", getAuthorization());
		
		if (uriRequest instanceof HttpPost || uriRequest instanceof HttpPut) {
			
			StringEntity entity = new StringEntity(jsonData.toString(), ContentType.APPLICATION_JSON);
			
			if (uriRequest instanceof HttpPost)
				((HttpPost) uriRequest).setEntity(entity);
			
			else if (uriRequest instanceof HttpPut)
				((HttpPut) uriRequest).setEntity(entity);
		}

		
		HttpClient httpClient = httpClientBuilder.build();
		
		
		HttpResponse httpResponse = null;
		Boolean requestOk = false;
		
		while (!requestOk) {
			
			try {
				
				httpResponse = httpClient.execute(uriRequest);
				requestOk = true;
				
			} catch (Exception e) {
				
				JLog.info("Request error. retrying...");
				Helper.secondSleep(3);
			}
		}
		
		
		BufferedReader rd = new BufferedReader(
	        new InputStreamReader(httpResponse.getEntity().getContent()));

		StringBuffer result = new StringBuffer();
		
		String line = "";
		while ((line = rd.readLine()) != null)
			result.append(line);
				
		String responseString = result.toString();
		
		try {
			
			response = new Response(action, responseString);
			
		} catch (JashException e) {
			
			if (e.getMessage().equals("Server: Something went wrong")) {
				
				Helper.millisecondSleep(500);
				startRequest();
				return;
			}
		}
		
		response.data.put("requestName", requestName);
		response.data.put("apiAction", action);
		response.data.put("parameter", parameter);
		response.data.put("errors", new ArrayList<String>());
	}
	
	public String getRequestName() {
		return requestName;
	}
	
	public void setRequestName(String name) {
		requestName = name;
	}
}
