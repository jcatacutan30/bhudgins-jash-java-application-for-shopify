package jash.api;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.concurrent.Callable;

import org.apache.http.HttpException;
import org.apache.http.HttpResponse;
import org.apache.http.client.HttpClient;
import org.apache.http.client.config.CookieSpecs;
import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.client.methods.HttpPut;
import org.apache.http.client.methods.HttpUriRequest;
import org.apache.http.entity.ContentType;
import org.apache.http.entity.StringEntity;
import org.apache.http.impl.client.HttpClientBuilder;
import org.apache.http.impl.client.HttpClients;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.List;
import jash.helpers.JashException;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;

public abstract class AbstractRequest implements Callable<Object>{
	
	protected ApiAction action;
	
	protected String host;
	protected Object parameter;
	private Key key;
	
	protected HttpUriRequest uriRequest;
	protected List<RequestListener> listeners = new ArrayList<>();
	
	protected ObjectNode jsonData = null;
	
	protected Response response;
	private String requestName;
	
	public static HttpClientBuilder httpClientBuilder = HttpClientBuilder.create();
	
	public AbstractRequest(ApiAction act, Object param) {
		
		action = act;
		parameter = param;
		
		try {
			host = action.api.category + "/" + action.api;
		}
		catch (Exception e){
			
			JLog.error("Unable to fetch Store URL");
		}
	}
	
	public void addListener(RequestListener listener) {
		listeners.add(listener);
	}
	
	protected abstract void setUriRequest(String domain) throws JashException;
	
	protected abstract void setHost();
	
	protected abstract void setJsonData();
	
	protected abstract void setResponse(Response response);
	
	public Object call() throws Exception {
		
		setHost();
		setJsonData();
		
		while (true) {

			try {
				
				startRequest();
				
			} catch (Exception exc) {
				
				if (exc instanceof NullPointerException)
					throw exc;
				
				if (exc.getMessage().contains("Error: 404"))
					throw new Exception("Item does not exist");
				
				else {
					
					setStatus(exc.getMessage() + " Retrying...");
					BThread.sleepSeconds(2);
					continue;
				}
				
			}
			
			if (response.getResponseString().length() < 1) {
				Exception exc = new Exception("Empty Response");
				JLog.printStackTrace(exc);
				throw exc;
			}

			JsonNode root = response.getJsonNode();
			JsonNode errorNode = root.path("errors");
			
			if (!errorNode.isMissingNode()) {
				setStatus(errorNode.asText() + ". Retrying...");
				BThread.sleepSeconds(1);
				continue;
			}

			try {
				setResponse(response);
			}
			catch (Exception exc) {
				JLog.error(exc.getMessage());
				JLog.printStackTrace(exc);
				setStatus(exc.getMessage() + " Retrying...");
				BThread.sleepSeconds(1);
				continue;
			}

			break;
		}

		for (RequestListener listener : listeners)
			listener.response(response);
			
		return null;
	}
	
	private String getAuthorization(Key key) throws SQLException, JashException {
		
		String auth = key.getKey() + ":" + key.getPassword();
		Encoder encoder = Base64.getEncoder();
		
		return "Basic " + new String(encoder.encode(auth.getBytes()));
	}
	
	protected void startRequest() throws Exception {

		key = Key.getAvailableKey();
		setUriRequest(key.getURL());
		
		String auth = getAuthorization(key);
		uriRequest.setHeader("Authorization", auth);
		
		if (uriRequest instanceof HttpPost || uriRequest instanceof HttpPut) {
			
			StringEntity entity = new StringEntity(jsonData.toString(), ContentType.APPLICATION_JSON);
			
			if (uriRequest instanceof HttpPost)
				((HttpPost) uriRequest).setEntity(entity);
			
			else if (uriRequest instanceof HttpPut)
				((HttpPut) uriRequest).setEntity(entity);
		}
		
		
		HttpResponse httpResponse = null;
		Boolean requestOk = false;
		int retries = 0;
		
		while (!requestOk) {
			
			try {

				HttpClient httpClient = HttpClients.custom()
				        .setDefaultRequestConfig(RequestConfig.custom()
				            .setCookieSpec(CookieSpecs.STANDARD).build())
				        .build();
				
				httpResponse = httpClient.execute(uriRequest);

				
				if (httpResponse.getStatusLine().getStatusCode() > 303)
					throw new HttpException("Error: " + httpResponse.getStatusLine().getStatusCode()
							+ " - " + httpResponse.getStatusLine().getReasonPhrase());
				
				requestOk = true;
				
			} catch (Exception e) {
				
				if (retries == 2)
					throw e;
				
				retries++;

				JLog.error(e.getMessage() + " - Retrying...");
				setStatus("Retrying...");
				BThread.sleepSeconds(3);
			}
		}
		
		StringBuffer result = new StringBuffer();
		
		try {
			
			InputStreamReader isr = new InputStreamReader(httpResponse.getEntity().getContent());
			BufferedReader rd = new BufferedReader(isr);
			
			String line;
			while ((line = rd.readLine()) != null)
				result.append(line);
			
			line = null;
			rd.close();
			isr.close();
			
		} catch (Exception exc) {
			
			JLog.printStackTrace(exc);
			JLog.debug("Retrying...");
			BThread.sleepSeconds(3);
			startRequest();
			return;
		}
		
		try {

			response = new Response(action, result.toString());
			result = null;
			
		} catch (Exception e) {
			
			if (e.getMessage().equals("Server: Something went wrong")) {
				
				BThread.sleepMilliseconds(100);
				startRequest();
			}

			JLog.error(e.getMessage());
			JLog.printStackTrace(e);
			
			setStatus("Error " + e.getMessage());
			
			return;
		}
		
		response.data.put("requestName", requestName);
		response.data.put("apiAction", action);
		response.data.put("parameter", parameter);
		response.data.put("errors", new ArrayList<String>());
		
		// setStatus("Request done");
	}
	
	private void setStatus(String status) {

		for (RequestListener listener : listeners)
			listener.statusUpdate(parameter, status);
	}
	
	public String getRequestName() {
		return requestName;
	}
	
	public void setRequestName(String name) {
		requestName = name;
	}
}
