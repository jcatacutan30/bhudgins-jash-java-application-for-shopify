package jash.logic;

import java.awt.Cursor;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JTextField;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.ui.MainUI;
import jash.ui.tables.SearchResultTable;

public class Search {
	
	private static int storeId;
	private static String term;
	
	private static int totalResult = 0;
	private static int limit = 300;
	
	private static int page = 1;
	
	public static int getTotalPages() {
		return (int) Math.ceil((double) totalResult / (double) limit);
	}

	public static void set(int sid, String q) {
		
		storeId = sid;
		term = q;

		((JCheckBox) MainUI.getJComp("selectAllCheck")).setSelected(false);
		((JCheckBox) MainUI.getJComp("selectAllResultCheck")).setSelected(false);
		
		start();
	}
	
	public static void getAll(IBProgressMonitor listener) {

		BThread.addCompService(new Callable<Object>() {
			
			@Override
			public Object call() throws Exception {
				
				String query = "SELECT"
						+ " DISTINCT `pt`.`ShopifyID`,"
						+ " `pt`.`SKU`,"
						+ " `pt`.`Title`,"
						+ " `pt`.`Handle`"
						+ " FROM `shopify`.`inventory` AS `st`"
						+ " LEFT JOIN `shopify`.`inventory` AS `pt`"
							+ " ON (`st`.`ParentID` = `pt`.`ShopifyID` AND `st`.`StoreID` = `pt`.`StoreID`)"
						+ getQueryConditions();

				String tmp = BProp.get("mainDatabase");
				String[] mainDB = tmp.split(";");
				DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
				
				List<Map<String, String>> data = new ArrayList<>();
				
				try {
		
					dq.query(query);
		
					while (dq.next()) {
						
						Map<String, String> record = new HashMap<>();
						record.put("ShopifyId", Long.toString(dq.getLong("ShopifyID")));
						record.put("Sku", dq.getString("SKU"));
						record.put("Title", dq.getString("Title"));
						record.put("Handle", dq.getString("Handle"));
						data.add(record);
					}
					
					dq.close();
					
				} catch (SQLException exc) {
					
					dq.close();
					JLog.error(exc.getMessage());
					JLog.printStackTrace(exc);
				}
				
				listener.done(data);
				return null;
			}
			
		});
		
	}
	
	private static void start() {

		JLog.info("Searching...");
		enableControls(false);

		BThread.addCompService(new Callable<Object>() {

			@Override
			public Object call() throws Exception {

				((SearchResultTable) MainUI.getJComp("searchResultTable")).getModel().clear();
				
				setTotal();
				
				if (totalResult > 0) {
					getResult();
					JLog.info(totalResult + " items found");
				}
				else
					JLog.info("Nothing found");

				enableControls(true);
				
				return null;
			}
			
		});
	}
	
	private static String getQueryConditions() {
		return " WHERE (`st`.`SKU` LIKE '" + term + "'"
				+ " OR `st`.`Title` LIKE '" + term + "'"
				+ " OR `st`.`Title` COLLATE UTF8_GENERAL_CI LIKE '" + term + "')"
				+ " AND `st`.`StoreID` = " + storeId
				+ " AND `pt`.`ShopifyID` IS NOT NULL";
	}
	
	public static void setPage(int pg) {
		
		page = pg;
		start();
	}

	public static void nextPage() {
		setPage(page + 1);
	}

	public static void previousPage() {
		setPage(page - 1);
	}
	
	private static void setTotal() {
		
		String query = "SELECT COUNT(DISTINCT `pt`.`ShopifyID`) AS `ListingsCount`"
				+ " FROM `shopify`.`inventory` AS `st`"
				+ " LEFT JOIN `shopify`.`inventory` AS `pt`"
				+ " ON (`st`.`ParentID` = `pt`.`ShopifyID` AND `st`.`StoreID` = `pt`.`StoreID`)"
				+ getQueryConditions();

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {

			dq.query(query);
			
			dq.next();
			totalResult = dq.getInt("ListingsCount");
			
			dq.close();
			
		} catch (SQLException exc) {
			
			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
	}
	
	private static void getResult() {
		
		SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
		

		String query = "SELECT"
				+ " DISTINCT `pt`.`ShopifyID`,"
				+ " `pt`.`SKU`,"
				+ " `pt`.`Title`,"
				+ " `pt`.`Handle`"
				+ " FROM `shopify`.`inventory` AS `st`"
				+ " LEFT JOIN `shopify`.`inventory` AS `pt`"
					+ " ON (`st`.`ParentID` = `pt`.`ShopifyID` AND `st`.`StoreID` = `pt`.`StoreID`)"
				+ getQueryConditions()
				+ " LIMIT " + limit
				+ " OFFSET " + limit * (page - 1);

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		try {

			dq.query(query);
			
			while (dq.next()) {
				srt.getModel().addRecord(
						dq.getLong("ShopifyID"),
						dq.getString("SKU"),
						dq.getString("Title"),
						dq.getString("Handle")
				);
			}
			srt.getModel().fireTableDataChanged();
			
			dq.close();
			
		} catch (SQLException exc) {
			
			dq.close();
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
	}
	
	private static void checkControls() {
		
		if (totalResult > 0) {
			
			MainUI.getJComp("selectAllCheck").setEnabled(true);
			MainUI.getJComp("selectAllResultCheck").setEnabled(true);
			
			((JCheckBox) MainUI.getJComp("selectAllCheck")).setSelected(false);
			
			((JCheckBox) MainUI.getJComp("selectAllResultCheck"))
				.setText("All (" + String.format("%,d", totalResult) + ")");
			
			int pgResult = limit;
			if (totalResult < limit)
				pgResult = totalResult;
			
			((JCheckBox) MainUI.getJComp("selectAllCheck"))
				.setText("Page (" + String.format("%,d", pgResult) + ")");
		}
		
		else {
			
			MainUI.getJComp("selectAllCheck").setEnabled(false);
			MainUI.getJComp("selectAllResultCheck").setEnabled(false);
			
			((JCheckBox) MainUI.getJComp("selectAllResultCheck"))
				.setText("All (0)");
			
			((JCheckBox) MainUI.getJComp("selectAllCheck"))
				.setText("Page (0)");
		}
		
		int pages = getTotalPages();
		((JTextField) MainUI.getJComp("searchPageTextField")).setText(Integer.toString(page));
		
		if (pages > 1) {
			
			((JLabel) MainUI.getJComp("searchTotalPageLabel")).setText("of " + pages);
			((JTextField) MainUI.getJComp("searchPageTextField")).setEnabled(true);
			
			if (page < pages)
				MainUI.getJComp("searchNextButton").setEnabled(true);
			else
				MainUI.getJComp("searchNextButton").setEnabled(false);
			
			if (page > 1)
				MainUI.getJComp("searchPreviousButton").setEnabled(true);
		}
		
		else {
			
			((JLabel) MainUI.getJComp("searchTotalPageLabel")).setText("of 1");
			((JTextField) MainUI.getJComp("searchPageTextField")).setEnabled(false);
			MainUI.getJComp("searchNextButton").setEnabled(false);
			MainUI.getJComp("searchPreviousButton").setEnabled(false);
		}
		
		if (((JCheckBox) MainUI.getJComp("selectAllResultCheck")).isSelected()) {
			((SearchResultTable) MainUI.getJComp("searchResultTable")).getModel().selectAll(true);
			((JCheckBox) MainUI.getJComp("selectAllCheck")).setEnabled(false);
		}
	}
	
	public static void clear() {
		
		if (totalResult == 0)
			return;
		
		enableControls(false);

		SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
		srt.getModel().clear();
		totalResult = 0;

		enableControls(true);
	}
	
	public static void enableControls(Boolean enabled) {

		MainUI.getJComp("searchResultTable").setEnabled(enabled);
		MainUI.getJComp("searchButton").setEnabled(enabled);
		MainUI.getJComp("searchTextField").setEnabled(enabled);
		MainUI.getJComp("tokenMenu").setEnabled(enabled);
		MainUI.getJComp("actionMenu").setEnabled(enabled);

		if (!enabled) {
			
			MainUI.getJComp("searchNextButton").setEnabled(enabled);
			MainUI.getJComp("searchPreviousButton").setEnabled(enabled);
			MainUI.getJComp("searchPageTextField").setEnabled(enabled);
			MainUI.getJComp("selectAllCheck").setEnabled(enabled);
			MainUI.getJComp("selectAllResultCheck").setEnabled(enabled);
			MainUI.getJComp("searchReviseButton").setEnabled(enabled);
			MainUI.getJComp("searchDeleteButton").setEnabled(enabled);
			
			MainUI.frame.setCursor(new Cursor(Cursor.WAIT_CURSOR));
		}
		else {

			MainUI.frame.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
			checkControls();
		}
	}

}
