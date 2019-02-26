package jash.logic;

import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import jash.api.AdminPages;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.helpers.JashException;
import jash.model.Page;
import jash.ui.MainUI;
import jash.ui.tables.PagesSearchTable;

public class PagesRevision {

	private static RequestListener requestListener;
	private static ConcurrentLinkedQueue<Page> pagesQueue = new ConcurrentLinkedQueue<>();
	
	private static int maxRunning = 3;
	private static AtomicInteger running = new AtomicInteger();
	
	public static void revise() {
		
		PagesSearchTable pst = (PagesSearchTable) MainUI.getJComp("pagesSearchTable");
		List<Map<String, String>> selections = pst.getModel().getSelectedItems();
		
		Pages.setEnabled(false);

		for(Map<String, String> selection : selections) {

			Page page = null;
			
			try {
				page = Page.generate(Integer.parseInt(selection.get("BrandID")));
				page.setPageId(Long.parseLong(selection.get("PageID")));
			} catch (Exception exc) {
				JLog.printStackTrace(exc);
				return;
			}
			
			pagesQueue.add(page);
		}
		
		start();
	}
	
	private static void start() {

		BThread.addCompService(new Callable<Object>() {

			@Override
			public Object call() throws Exception {
				
				while (pagesQueue.size() > 0) {
					
					Page pg = pagesQueue.remove();
					
					while (running.get() >= maxRunning)
						TimeUnit.MILLISECONDS.sleep(500);
					
					running.incrementAndGet();
					
					AdminPages req = new AdminPages(ApiAction.PAGES_UPDATE, pg);
					req.addListener(getRequestListener());
					BThread.addCompService(req);
				}
				
				Pages.setEnabled(true);
				
				return null;
			}
			
		});
	}
	
	private static RequestListener getRequestListener() {
		
		if (requestListener == null) {
			
			requestListener = new RequestListener() {
				@Override
				public void response(Response response) {
					JLog.debug("Response: " + response.getResponseString());
					running.decrementAndGet();
				}
			
				@Override
				public void statusUpdate(Object object, String status) {
					JLog.info("Status: " + status);
				}
			
				@Override
				public void requestError(JashException exc, Object parameter) {
					JLog.printStackTrace(exc);
					running.decrementAndGet();
				}
			}; // new RequestListener
			
		} // if requestListener == null
		
		return requestListener;
	}
}
