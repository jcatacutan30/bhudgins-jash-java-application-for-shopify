package jash.logic;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.swing.JCheckBox;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.api.AdminProducts;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.helpers.JashException;
import jash.ui.MainUI;
import jash.ui.tables.SearchResultTable;

public class ProductsDeletion implements Callable<Object>, RequestListener {
	
	private static ConcurrentLinkedQueue<Long> prodQueue = new ConcurrentLinkedQueue<>();
	private static AtomicBoolean isRunning = new AtomicBoolean(false);
	
	private static BProgressMonitor bpm;
	private static int maxThreads = 10;
	
	public ProductsDeletion() {
	}
	
	public static void setProgressMonitor(BProgressMonitor progress) {
		bpm = progress;
	}

	private void start() {
		
		JCheckBox jcbar = (JCheckBox) MainUI.getJComp("selectAllResultCheck");
		
		if (jcbar.isSelected()) {
			Search.getAll(new IBProgressMonitor() {
				@Override
				public void done(Object data) {
					
					@SuppressWarnings("unchecked")
					List<Map<String, String>> selections = (List<Map<String, String>>) data;

					for (Map<String, String> itm : selections)
						addToQueue(Long.parseLong(itm.get("ShopifyId")));
				}

				@Override
				public void progressed(int pro, int totPro) { }

				@Override
				public void done() { }
			});
		}
		else {
		
			SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
			List<Map<String, String>> selections = srt.getModel().getSelectedItems();
			
			for (Map<String, String> itm : selections)
				addToQueue(Long.parseLong(itm.get("ShopifyId")));
		}
	}
	
	public static synchronized void addToQueue(Long productId) {

		prodQueue.add(productId);
		bpm.incrementTotalProgress(2);
		
		/*
		 *  Start threads
		 *  if not yet started
		 *  
		 */
		if (!isRunning.get()) {
			
			isRunning.set(true);
			for (int ctr = 0; ctr < (maxThreads); ctr++)
				BThread.addCompService(new ProductsDeletion());
		}
	}
	

	@Override
	public Object call() throws Exception {
		
		if (!isRunning.get())
			start();

		int trials = 0;

		while (trials < 3) {
			
			Long itm = null;
			
			try {
				
				itm = prodQueue.remove();
				
			} catch (NoSuchElementException e) {
				
				trials++;
				BThread.sleepSeconds(1);
				continue;
			}
			
			delete(itm);
		}

		checkIfDone();
		return null;
	}
	
	private synchronized void checkIfDone() {
		
		if (!isRunning.get())
			return;
		
		if (prodQueue.size() > 0)
			return;
		
		isRunning.set(false);
	}
	
	private void delete(Long shopifyId) {
		
		JLog.debug("Deleting " + shopifyId);

		try {
			
			AdminProducts req = new AdminProducts(ApiAction.PRODUCT_DELETE, shopifyId);
			req.addListener(this);
			req.call();
			
		} catch (Exception exc) {
			
			if (exc.getMessage().equals("Error: 404 - Not Found")) {
				
				JLog.info("Product " + shopifyId + " not found ");
				bpm.incrementProgress(1);
				deleteData(shopifyId);
			}
			else {
				
				JLog.error("Error deleting - " + shopifyId);
				JLog.printStackTrace(exc);
				
				bpm.incrementProgress(2);
			}
		}
	}

	@Override
	public void response(Response response) {
		
		Long shopifyId = Long.parseLong(response.data.get("parameter").toString());
		
		bpm.incrementProgress(1);
		deleteData(shopifyId);
	}
	
	private static synchronized void deleteData(Long productId) {
		
		JLog.debug("Data Delete: " + productId);
		
		String query = "DELETE FROM `shopify`.`inventory` WHERE `ShopifyID` = "
					+ productId + " OR `ParentID` = " + productId;

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {
			
			dq.dataQuery(query);
			dq.close();
			
		} catch (SQLException exc) {
			
			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		bpm.incrementProgress(1);
	}

	@Override
	public void statusUpdate(Object object, String status) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void requestError(JashException exc, Object parameter) {
		bpm.incrementProgress(2);
	}
}
