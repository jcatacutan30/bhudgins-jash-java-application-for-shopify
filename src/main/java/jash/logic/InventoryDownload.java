package jash.logic;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import jash.api.entity.SProduct;
import jash.api.entity.SVariant;
import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import hudgins.bobby.data.Database;

public class InventoryDownload implements IBProgressMonitor, Callable<Object> {

	private static int storeId = 0;
	private static long updateToken = 0L;
	
	private static int totalPages = 0;
	private static AtomicInteger totalProcessed = new AtomicInteger(0);
	
	private static List<Future<Object>> futures = new ArrayList<>();
	private static ConcurrentLinkedQueue<Integer> pagesQueue = new ConcurrentLinkedQueue<>();
	private static AtomicBoolean isRunning = new AtomicBoolean();
	private static BProgressMonitor bpm;
	
	public InventoryDownload(int sid) {
		storeId = sid;
	}
	
	public static void setProgressMonitor (BProgressMonitor progress) {
		bpm = progress;
	}
	
	private static synchronized void setTotalCount() {
		
		ProductsGetter pg = new ProductsGetter("", true);
		
		pg.addListener(new IBProgressMonitor() {
			@Override
			public void done(Object object) {
				double tmpPageCount = Integer.parseInt(object.toString()) / Integer.parseInt(BProp.get("productGetAllLimit"));
				totalPages = (int) Math.ceil(tmpPageCount);
				bpm.incrementProgress(totalPages);
				for (int i = 1; i <= totalPages; i++)
					pagesQueue.add(i);
			}

			@Override
			public void progressed(int pro, int totPro) { }

			@Override
			public void done() { }
		});
		
		Future<Object> ftr = BThread.addExecService(pg);
		
		try {
			ftr.get();
		} catch (Exception exc) {
			JLog.error("Unable to get total inventory count");
			JLog.printStackTrace(exc);
		}
	}
	
	private static synchronized void startDownloaders() {

		isRunning.set(true);
		
		for (int i = 0; i < 5; i++) {
			InventoryDownload id = new InventoryDownload(storeId);
			futures.add(BThread.addCompService(id));
		}
	}
	
	public synchronized void done(Object object) {
		
		@SuppressWarnings("unchecked")
		Map<String, SProduct> products = (Map<String, SProduct>) object;
		
		try {
			
			String tmp = BProp.get("mainDatabase");
			List<String> mainDB = Arrays.asList(tmp.split(";", -1));
			
			if (mainDB.size() == 2)
				mainDB.add("");

			String query = "";
			List<String> params = new ArrayList<>();
			
			if (products.values().size() > 0) {
			
				for (SProduct product : products.values()) {
	
					query = query + ", (?, ?, ?, ?, ?, ?, NULL)";
					
					params.add(Long.toString(product.getId()));
					params.add(product.getParentSku());
					params.add(product.getTitle());
					params.add(product.getHandle());
					params.add(Integer.toString(storeId));
					params.add(Long.toString(updateToken));
					
					for (SVariant variant : product.getVariants()) {
					
						query = query + ", (?, ?, ?, NULL, ?, ?, ?)";
						
						params.add(Long.toString(variant.getId()));
						params.add(variant.getSku());
						params.add(variant.getName());
						params.add(Integer.toString(storeId));
						params.add(Long.toString(updateToken));
						params.add(Long.toString(product.getId()));
					}
				}
				
				query = "INSERT INTO `shopify`.`inventory` (`ShopifyID`, `SKU`, `Title`, `Handle`, `StoreID`, `UpdateToken`, `ParentID`) VALUES"
							+ query.substring(2) + " ON DUPLICATE KEY UPDATE `SKU` = VALUES(`SKU`),"
							+ " `Title` = VALUES(`Title`), `Handle` = VALUES(`Handle`),"
							+ " `UpdateToken` = VALUES(`UpdateToken`), `ParentID` = VALUES(`ParentID`);";
	
				Connection con = null;
				boolean saveDone = false;
				
				while (!saveDone) {
					try {
						DataQuery dq = new DataQuery(mainDB.get(0), mainDB.get(1), mainDB.get(2));
						dq.dataQuery(query, params);
						dq.close();
						saveDone = true;
					} catch (Exception exc) {
						JLog.printStackTrace(exc);
						JLog.error("Retrying save...");
						Database.close(con);
						BThread.sleepSeconds(3);
					}
				}
			}
			
		} catch (Exception e) {
			
			JLog.error(e.getMessage());
			JLog.printStackTrace(e);
		}
		
		totalProcessed.getAndIncrement();
		bpm.incrementProgress(1);
	}
	
	public void deleteOld() throws SQLException {
		
		String query = "DELETE FROM `shopify`.`inventory`"
				+ " WHERE `StoreID` = " + Integer.toString(storeId)
				+ " AND `UpdateToken` != " + Long.toString(updateToken);

		String tmp = BProp.get("mainDatabase");
		List<String> mainDB = Arrays.asList(tmp.split(";", -1));
		
		if (mainDB.size() == 2)
			mainDB.add("");

		DataQuery dq = new DataQuery(mainDB.get(0), mainDB.get(1), mainDB.get(2));
		dq.dataQuery(query);
		dq.close();
;	}
	
	public Object call() {

		if (!isRunning.get()) {

			bpm = new BProgressMonitor();
			updateToken = System.currentTimeMillis() / 1000L;

			JLog.info("Fetching total inventory");
			setTotalCount();
			
			JLog.info("Downloading inventory");
			startDownloaders();
			
			// Wait for main threads
			boolean isDone = false;
			while (!isDone) {
				isDone = true;
				for (Future<Object> ftr : futures) {
					if (!ftr.isDone()) {
						isDone = false;
						BThread.sleepSeconds(1);
						break;
					}
				}
			}
			
			BThread.checkFutures(futures);
			
			try {
				deleteOld();
			} catch (Exception exc) {
				JLog.error("Unable to delete outdated inventory");
				JLog.printStackTrace(exc);
			}
			
			return null;
		}
		
		
		// Downloaders
		while (true) {
			
			int page;
			
			try {
				page = pagesQueue.remove();
			} catch (NoSuchElementException exc) {
				return null;
			}
			
			ProductsGetter pg = new ProductsGetter("", page);
			pg.addListener(this);
			
			Future<Object> ftr = BThread.addExecService(pg);
			BThread.checkFuture(ftr);
		}
	}

	@Override
	public void progressed(int pro, int totPro) { }

	@Override
	public void done() { }
}
