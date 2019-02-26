package jash.logic;

import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import javax.swing.JOptionPane;
import javax.swing.JTextField;

import com.fasterxml.jackson.databind.JsonNode;

import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import jash.api.AdminPages;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.helpers.JashException;
import jash.model.KeySet;
import jash.ui.MainUI;
import jash.ui.tables.PagesSearchTable;
import jash.ui.tables.PagesSearchTableModel;

public class Pages {
	
	private static Future<Object> callFuture;
	private static RequestListener requestListener;
	
	private static int resultCount = 0;
	
	private static int requestedPage = 1;
	private static int currentPage = 1;

	public static void reload() {
		load(1);
	}
	
	private static void load(int page) {

		if (KeySet.getActiveKeySet() == null) {
			MainUI.showMessage("Token", "Please select a token to use", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		
		setEnabled(false);
		requestedPage = page;
		PagesSearchTableModel model = ((PagesSearchTable) MainUI.getJComp("pagesSearchTable")).getModel();
		model.clear();
		
		
		HashMap<String, String> options = new HashMap<String, String>();
		options.put("fields", "id,title,handle,created_at,updated_at");
		options.put("title", "Phone+%26+Tablet+Cases");
		options.put("page", Integer.toString(requestedPage));
		
		AdminPages req = new AdminPages(ApiAction.PAGES_GETALL, options);
		req.addListener(getRequestListener());
		
		callFuture = BThread.addCompService(req);
	}
	
	public static void setEnabled(boolean enabled) {
		
		MainUI.getJComp("loadPagesButton").setEnabled(enabled);
		MainUI.getJComp("pagesSearchTable").setEnabled(enabled);
		
		
		if (enabled && currentPage > 1)
			MainUI.getJComp("pagesPreviousButton").setEnabled(enabled);
		else
			MainUI.getJComp("pagesPreviousButton").setEnabled(false);
		
		
		if (enabled && resultCount == BProp.getInt("pagesGetAllLimit"))
			MainUI.getJComp("pagesNextButton").setEnabled(enabled);
		else
			MainUI.getJComp("pagesNextButton").setEnabled(false);
			
	}
	
	public static void next() {
		load(currentPage + 1);
	}
	
	public static void previous() {
		load(currentPage - 1);
	}
	
	private static RequestListener getRequestListener() {
		
		if (requestListener == null) {
			
			requestListener = new RequestListener() {
				@Override
				public void response(Response response) {
					
					PagesSearchTableModel model = ((PagesSearchTable) MainUI.getJComp("pagesSearchTable")).getModel();
					
					JsonNode pages = response.getJsonNode().get("pages");
					Iterator<JsonNode> elems = pages.elements();
					
					resultCount = 0;
					
					while (elems.hasNext()) {
						JsonNode page = elems.next();
						
						Long id = page.get("id").asLong();
						String ttl = page.get("title").asText();
						String hdl = page.get("handle").asText();
						String crt = page.get("created_at").asText();
						String upt = page.get("updated_at").asText();
						
						model.addRecord(id, ttl, hdl, crt, upt);
						resultCount++;
					}
					
					model.fireTableDataChanged();
					
					BThread.addCompService(new Callable<Object>() {
			
						@Override
						public Object call() throws Exception {
							
							try {
								callFuture.get();
								currentPage = requestedPage;
								((JTextField) MainUI.getJComp("pagesPaginationTextField"))
									.setText(Integer.toString(currentPage));
							}
							catch (Exception exc) { JLog.printStackTrace(exc); };
							
							setEnabled(true);
							return null;
						}
					});
				}
			
				@Override
				public void statusUpdate(Object object, String status) {
					JLog.info("Status: " + status);
				}
			
				@Override
				public void requestError(JashException exc, Object parameter) {
					JLog.printStackTrace(exc);
					setEnabled(true);
				}
			}; // new RequestListener
		} // if requestListener == null
		
		return requestListener;
	}

}
