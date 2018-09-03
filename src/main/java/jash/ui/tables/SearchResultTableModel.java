package jash.ui.tables;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.table.AbstractTableModel;

import hudgins.bobby.data.ISelectionChangeListener;
import hudgins.bobby.logging.JLog;

public class SearchResultTableModel extends AbstractTableModel {
	
	private static final long serialVersionUID = 3182627046742162276L;
	
	/*
	 * Map<SKU, Map<Key, Value>>
	 * 
	 * Keys:
	 * ShopifyID / Product ID
	 * SKU
	 * Title
	 * Handle
	 */
	private Map<String, Map<String, String>> data = new ConcurrentHashMap<>();
	private List<String> checkedData = new ArrayList<>();
	
	private static final Object dataLock = new Object();
	private List<ISelectionChangeListener> selectionListeners = new ArrayList<>();

	@Override
	public int getRowCount() {
		synchronized(dataLock) {
			return data.size();
		}
	}

	@Override
	public int getColumnCount() {
		return 3;
	}
	
	public synchronized void clear() {
		synchronized(dataLock) {
			data.clear();
			checkedData.clear();
		}
	}
	
	public void addRecord(long pid, String sku, String ttl, String hdl) {
		
		synchronized(dataLock) {
			
			Map<String, String> dta = new HashMap<>();
			dta.put("ShopifyId", Long.toString(pid));
			dta.put("Sku", sku);
			dta.put("Title", ttl);
			dta.put("Handle", hdl);
			
			data.put(sku, dta);
		}
	}
	
	public Map<String, String> getItemAt(int row) {
		return (new ArrayList<Map<String, String>>(data.values())).get(row);
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		
		Map<String, String> dta;
		
		synchronized(dataLock) {
			dta = (new ArrayList<Map<String, String>>(data.values())).get(rowIndex);
		}
		
		switch (columnIndex) {
		case 0:
			if (checkedData.contains(dta.get("Sku")))
				return true;
			return false;
		case 1:
			return dta.get("Sku");
		case 2:
			return dta.get("Title");
		default:
			throw new IndexOutOfBoundsException();	
		}
	}
	
	@Override
    public Class<?> getColumnClass(int columnIndex) {
		if (columnIndex == 0)
			return Boolean.class;
		else
			return String.class;
    }

	@Override
    public boolean isCellEditable(int rowIndex, int columnIndex) {
		
        if (columnIndex == 0)
    			return true;
        
        return false;
    }
	
	@Override
	public String getColumnName(int columnIndex) {

		switch (columnIndex) {
		case 0:
			return "";
		case 1:
			return "Sku";
		case 2:
			return "Title";
		default:
			throw new IndexOutOfBoundsException();	
		}
	}
	
	public void selectAll(boolean selected) {

		synchronized(dataLock) {
			checkedData.clear();
			
			if (selected) {
				for(String sku : data.keySet())
					checkedData.add(sku);
			}
		}
		
		fireSelectionChanged();
		fireTableDataChanged();
	}
	
	public void fireSelectionChanged() {

		for (ISelectionChangeListener iscl : selectionListeners) {			
			iscl.selectionChanged(checkedData.size(), data.size());
		}	
	}
	
	@Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
		
		if (columnIndex != 0) {
			return;
		}

		Map<String, String> dta;
		synchronized(dataLock) {
			dta = (new ArrayList<Map<String, String>>(data.values())).get(rowIndex);
			
			if ((Boolean) aValue)
				checkedData.add(dta.get("Sku"));
			else
				checkedData.remove(dta.get("Sku"));
		}

		fireSelectionChanged();
		fireTableDataChanged();
    }

	public void addCheckChangeListener(ISelectionChangeListener iscl) {
		selectionListeners.add(iscl);
	}

	public List<Map<String, String>> getSelectedItems() {
		
		List<Map<String, String>> selections = new ArrayList<>();

		synchronized(dataLock) {
			for (String sku : checkedData)
				selections.add(data.get(sku));
		}
		
		return selections;
	}

}
