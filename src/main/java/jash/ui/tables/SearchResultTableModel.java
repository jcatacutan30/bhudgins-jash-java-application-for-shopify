package jash.ui.tables;

import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.table.AbstractTableModel;

import hudgins.bobby.logging.JLog;

public class SearchResultTableModel extends AbstractTableModel {
	
	private static final long serialVersionUID = 3182627046742162276L;
	
	private Map<String, SearchResultTableItem> data = new ConcurrentHashMap<>();
	private Map<String, Boolean> checkedData = new ConcurrentHashMap<>();
	private static final Object dataLock = new Object();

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
	
	public void addRecord(SearchResultTableItem itm) {
		synchronized(dataLock) {
			data.put(itm.getLabel(), itm);
			checkedData.put(itm.getLabel(), false);
		}
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		
		SearchResultTableItem dta;
		
		synchronized(dataLock) {
			
			dta = (new ArrayList<SearchResultTableItem>(data.values())).get(rowIndex);
		}
		
		switch (columnIndex) {
		case 0:
			return checkedData.get(dta.getLabel());
		case 1:
			return dta.getLabel();
		case 2:
			return dta.getTitle();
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
			return "Label";
		case 2:
			return "Title";
		default:
			throw new IndexOutOfBoundsException();	
		}
	}
	
	@Override
    public void setValueAt(Object aValue, int rowIndex, int columnIndex) {
		
		if (columnIndex != 0) {
			JLog.debug("return");
			return;
		}
		
		JLog.debug("Value changed to " + (Boolean) aValue); 

		SearchResultTableItem dta;
		synchronized(dataLock) {
			dta = (new ArrayList<SearchResultTableItem>(data.values())).get(rowIndex);
			checkedData.put(dta.getLabel(), (Boolean) aValue);
		}
		
		fireTableDataChanged();
    }

}
