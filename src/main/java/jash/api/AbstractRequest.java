package jash.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UnsupportedEncodingException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Base64.Encoder;

import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
import org.apache.http.client.HttpClient;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.ByteArrayEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jash.Helper;
import jash.JashException;
import jash.logging.JLog;

public abstract class AbstractRequest extends Thread {
	
	protected ApiAction action;
	
	protected String host;
	protected Object parameter;
	
	protected HttpUriRequest uriRequest;
	protected List<RequestListener> listeners = new ArrayList<>();
	
	protected ObjectNode jsonData = null;
	
	protected Response response;
	private String requestName;
	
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
	
	public void run() {
		
		try {

			setHost();
			setUriRequest();
			setJsonData();
			startRequest();
			setResponse(response);
			
			for (RequestListener listener : listeners)
				listener.response(response);
			
		} catch (JsonProcessingException e) {
			
			e.printStackTrace();
			
			for (RequestListener l : listeners)
				l.error(new JashException("Error processing response", e));
			
		}
		catch (IOException | JashException e) {
			
			e.printStackTrace();
		
			for (RequestListener l : listeners)
				l.error(new JashException("Request Error: " + e.getMessage(), e));
		}
	}
	
	private String getAuthorization() {
		
		String auth = Helper.P("apiKey") + ":" + Helper.P("password");
		Encoder encoder = Base64.getEncoder();
		return "Basic " + new String(encoder.encode(auth.getBytes()));
	}
	
	private void startRequest() throws ClientProtocolException, JsonProcessingException, IOException {
		
		Throttle.throttle();

		uriRequest.setHeader("Authorization", getAuthorization());
		
		if (uriRequest instanceof HttpPost || uriRequest instanceof HttpPut) {
			
			StringEntity entity = new StringEntity(jsonData.toString(), ContentType.APPLICATION_JSON);
			
			if (uriRequest instanceof HttpPost)
				((HttpPost) uriRequest).setEntity(entity);
			
			else if (uriRequest instanceof HttpPut)
				((HttpPut) uriRequest).setEntity(entity);
		}

		HttpClient httpClient = HttpClientBuilder.create().build();
		HttpResponse httpResponse = httpClient.execute(uriRequest);
		
		
		BufferedReader rd = new BufferedReader(
	        new InputStreamReader(httpResponse.getEntity().getContent()));

		StringBuffer result = new StringBuffer();
		
		String line = "";
		while ((line = rd.readLine()) != null)
			result.append(line);
				
		String responseString = result.toString();
		response = new Response(action, responseString);
		
		response.data.put("requestName", requestName);
		response.data.put("apiAction", action);
		response.data.put("parameter", parameter);
	}
	
	public String getRequestName() {
		return requestName;
	}
	
	public void setRequestName(String name) {
		requestName = name;
	}
}
