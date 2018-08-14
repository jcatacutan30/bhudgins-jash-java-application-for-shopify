package jash.api;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Base64.Encoder;
import java.util.concurrent.Callable;

import org.apache.http.HttpResponse;
import org.apache.http.client.ClientProtocolException;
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

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.List;
import jash.helpers.Helper;
import jash.helpers.JashException;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;

public abstract class AbstractRequest implements Callable<Object>{
	
	protected ApiAction action;
	
	protected String host;
	protected Integer storeId;
	protected Object parameter;
	private Key key;
	
	protected HttpUriRequest uriRequest;
	protected List<RequestListener> listeners = new ArrayList<>();
	
	protected ObjectNode jsonData = null;
	
	protected Response response;
	private String requestName;
	
	public static HttpClientBuilder httpClientBuilder = HttpClientBuilder.create();
	
	public AbstractRequest(ApiAction act, int sId, Object param) {
		
		action = act;
		parameter = param;
		storeId = sId;
		// key = Throttle.getKey();
		
		try {
			// host = key.getURL() + action.api.category + Helper.SH + action.api;
			host = action.api.category + Helper.SH + action.api;
		}
		catch (Exception e){
			
			JLog.error("Unable to fetch Store URL");
		}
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
			setJsonData();
			
			while (true) {

				startRequest();
				

				// setStatus("Checking errors");
				
				JsonNode root = response.getJsonNode();
				JsonNode errorNode = root.path("errors");
				if (!errorNode.isMissingNode()) {
					
					setStatus(errorNode.asText() + ". Retrying...");
					BThread.sleepSeconds(1);
					continue;
				}

				// setStatus("Call Loop Done");
				break;
			}

			// setStatus("Setting response");
			setResponse(response);

			// setStatus("Returning response to listeners");
			for (RequestListener listener : listeners)
				listener.response(response);
			// setStatus("Response returned to listeners");
			
		} catch (IOException | JashException | SQLException e) {
			

			// setStatus("Json error: " + e.getMessage());
			// JLog.debug(response.getResponseString());
			
			e.printStackTrace();
			
			for (RequestListener l : listeners) {
				l.statusUpdate(parameter, "Error processing response: " + response.getResponseString());
				l.error(new JashException("Error processing response: " + response.getResponseString(), e), parameter);
			}
			
		}

		// setStatus("AbstractRequest call end");
		return null;
	}
	
	private String getAuthorization(Key key) throws SQLException, JashException {
		
		String auth = key.getKey() + ":" + key.getPassword();
		Encoder encoder = Base64.getEncoder();
		
		return "Basic " + new String(encoder.encode(auth.getBytes()));
	}
	
	protected void startRequest() throws ClientProtocolException, JsonProcessingException, IOException, SQLException, JashException {

		key = Key.getAvailableKey();
		host = key.getURL() + host;
		setUriRequest();
		
		String auth = getAuthorization(key);
		uriRequest.setHeader("Authorization", auth);
		
		if (uriRequest instanceof HttpPost || uriRequest instanceof HttpPut) {
			
			StringEntity entity = new StringEntity(jsonData.toString(), ContentType.APPLICATION_JSON);
			
			if (uriRequest instanceof HttpPost)
				((HttpPost) uriRequest).setEntity(entity);
			
			else if (uriRequest instanceof HttpPut)
				((HttpPut) uriRequest).setEntity(entity);
		}

		
		// HttpClient httpClient = httpClientBuilder.build();
		HttpClient httpClient = HttpClients.custom()
		        .setDefaultRequestConfig(RequestConfig.custom()
		            .setCookieSpec(CookieSpecs.STANDARD).build())
		        .build();
		
		
		HttpResponse httpResponse = null;
		Boolean requestOk = false;
		
		while (!requestOk) {
			
			try {
				
				httpResponse = httpClient.execute(uriRequest);
				requestOk = true;
				
			} catch (IOException e) {

				setStatus("Retry after 3s");
				BThread.sleepSeconds(3);
			}
		}

		// setStatus("Parsing response");
		
		BufferedReader rd = new BufferedReader(
	        new InputStreamReader(httpResponse.getEntity().getContent()));

		StringBuffer result = new StringBuffer();
		
		String line = "";
		while ((line = rd.readLine()) != null)
			result.append(line);
				
		String responseString = result.toString();
		
		try {

			// setStatus("Response object");
			response = new Response(action, responseString);
			// setStatus("Response objectdone");
			
		} catch (JashException e) {
			
			setStatus("Error " + e.getMessage());
			
			if (e.getMessage().equals("Server: Something went wrong")) {
				
				BThread.sleepMilliseconds(100);
				startRequest();
				return;
			}
			
			JLog.error(e.getMessage());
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
