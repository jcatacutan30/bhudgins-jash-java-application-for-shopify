package jash.inventory;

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
import jash.generation.ProgressMonitor;
import jash.logic.ProductsGetter;
import hudgins.bobby.data.BProp;
import hudgins.bobby.logging.JLog;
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
	
	private List<IBProgressMonitor> listeners = new ArrayList<>();
	
	public InventoryDownload(int sid) {
		storeId = sid;
	}
	
	public void addListener (IBProgressMonitor ibpm) {
		
		listeners.add(ibpm);
	}
	
	private static synchronized void setTotalCount() {
		
		ProductsGetter pg = new ProductsGetter("", true);
		
		pg.addListener(new IBProgressMonitor() {
			@Override
			public void done(Object object) {
				double tmpPageCount = Integer.parseInt(object.toString()) / Integer.parseInt(BProp.get("productGetAllLimit"));
				totalPages = (int) Math.ceil(tmpPageCount);
				ProgressMonitor.incrementTotal(totalPages);
				for (int i = 1; i <= totalPages; i++)
					pagesQueue.add(i);
			}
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
		
		for (int i = 0; i < 10; i++) {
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
	
				Connection con = Database.connect(mainDB.get(0), mainDB.get(1), mainDB.get(2));
				Database.dataQuery(con, query, params);
				Database.close(con);
			}
			
		} catch (Exception e) {
			
			JLog.error(e.getMessage());
			JLog.printStackTrace(e);
		}
		
		totalProcessed.getAndIncrement();
		ProgressMonitor.incrementProgress(1);
	}
	
	public void deleteOld() throws SQLException {
		
		String query = "DELETE FROM `shopify`.`inventory`"
				+ " WHERE `StoreID` = " + Integer.toString(storeId)
				+ " AND `UpdateToken` != " + Long.toString(updateToken);

		String tmp = BProp.get("mainDatabase");
		List<String> mainDB = Arrays.asList(tmp.split(";", -1));
		
		if (mainDB.size() == 2)
			mainDB.add("");

		Connection con = Database.connect(mainDB.get(0), mainDB.get(1), mainDB.get(2));
		Database.dataQuery(con, query);
		Database.close(con);
;	}
	
	public Object call() {

		if (!isRunning.get()) {
			
			ProgressMonitor.reset();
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
			
			for (IBProgressMonitor ibpm : listeners)
				ibpm.done();
			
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
}
