package jash.ui.tables;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.table.AbstractTableModel;

import hudgins.bobby.data.ISelectionChangeListener;

public class PagesSearchTableModel extends AbstractTableModel {

	private static final long serialVersionUID = 4356354808238568507L;
	
	private Map<Long, Map<String, String>> data = new ConcurrentHashMap<>();
	private List<Long> checkedData = new ArrayList<>();
	
	private static final Object dataLock = new Object();
	private List<ISelectionChangeListener> selectionListeners = new ArrayList<>();
	
	@Override
	public int getRowCount() {
		return data.size();
	}

	@Override
	public int getColumnCount() {
		return 4;
	}
	
	public void clear() {
		synchronized(dataLock) {
			data.clear();
			checkedData.clear();
			fireSelectionChanged();
			fireTableDataChanged();
		}
	}
	
	public void addRecord(long pid, String title, String handle, String createdAt, String updatedAt, int brand) {
		
		synchronized(dataLock) {
			
			Map<String, String> dta = new HashMap<>();
			dta.put("PageID", Long.toString(pid));
			dta.put("Title", title);
			dta.put("Handle", handle);
			dta.put("CreatedAt", createdAt);
			dta.put("UpdatedAt", updatedAt);
			dta.put("BrandID", Integer.toString(brand));
			
			data.put(pid, dta);
		}

		fireSelectionChanged();
	}
	
	public Map<String, String> getItemAt(int row) {
		return (new ArrayList<Map<String, String>>(data.values())).get(row);
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		
		Map<String, String> dta;
		
		synchronized(dataLock) {
			dta = getItemAt(rowIndex);
		}
		
		switch (columnIndex) {
		case 0:
			if (checkedData.contains(Long.parseLong(dta.get("PageID"))))
				return true;
			return false;
		case 1:
			return dta.get("Title").replace(" Phone & Tablet Cases", "  ...");
		case 2:
			return dta.get("CreatedAt").split("T")[0];
		case 3:
			return dta.get("UpdatedAt").split("T")[0];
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
			return "Page Name";
		case 2:
			return "Created At";
		case 3:
			return "Updated At";
		default:
			throw new IndexOutOfBoundsException();	
		}
	}
	
	public void selectAll(boolean selected) {

		synchronized(dataLock) {
			checkedData.clear();
			
			if (selected) {
				for(Long id : data.keySet())
					checkedData.add(id);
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
				checkedData.add(Long.parseLong(dta.get("PageID")));
			else
				checkedData.remove(Long.parseLong(dta.get("PageID")));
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
			for (Long id : checkedData)
				selections.add(data.get(id));
		}
		
		return selections;
	}

}
