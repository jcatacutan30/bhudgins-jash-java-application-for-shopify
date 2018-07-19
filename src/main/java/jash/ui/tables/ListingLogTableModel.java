package jash.ui.tables;

import java.util.ArrayList;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;

import javax.swing.table.AbstractTableModel;

import jash.entity.ShopifyProduct;

public class ListingLogTableModel extends AbstractTableModel{
	
	private static final long serialVersionUID = -8239043611000513003L;
	
	private Map<String, ListingLogTableData> data = new ConcurrentHashMap<>();
	private static final Object dataLock = new Object();
	
	public synchronized void addRecord(ListingLogTableData dta) {
		
		synchronized(dataLock) {
			data.put(dta.getLabel(), dta);
			fireTableRowsInserted(0, data.size() - 1);
		}
	}

	@Override
	public int getRowCount() {
		
		synchronized(dataLock) {
			return data.size();
		}
	}

	@Override
	public int getColumnCount() {
		return 4;
	}
	
	public synchronized void setProductId(String label, long prodId) {
		
		synchronized(dataLock) {
			
			data.get(label).setProductId(prodId);
			
			ArrayList<String> dta = new ArrayList<String>(data.keySet());
			fireTableCellUpdated(dta.indexOf(label), 1);
		}
	}
	
	public synchronized void clear() {
		synchronized(dataLock) {
			data.clear();
			fireTableDataChanged();
		}
	}
	
	public void setRemarks(String label, String remarks) {

		synchronized(dataLock) {
			
			data.get(label).setRemark(remarks);
			
			ArrayList<String> dta = new ArrayList<String>(data.keySet());
			fireTableCellUpdated(dta.indexOf(label), 3);
		}
	}
	
	public synchronized void incrementAddedVariant(long prodId) {
		
		synchronized(dataLock) {
			
			int ctr = 0;
			for (Entry<String, ListingLogTableData> entry : data.entrySet()) {
				
				if (entry.getValue().getProductId().equals(prodId)) {
					
					data.get(entry.getKey()).variantUpdated();
				
					if (data.get(entry.getKey()).getRevisedVariants() == data.get(entry.getKey()).getTotalVariants())
						data.get(entry.getKey()).setRemark("Ok");
						
					fireTableCellUpdated(ctr, 2);						
					fireTableCellUpdated(ctr, 3);
				}
				
				ctr++;
			}
		}
	}
	
	public ShopifyProduct getShopProdAt(int rowIndex) {

		ListingLogTableData dta;
		
		synchronized(dataLock) {
			
			dta = (new ArrayList<ListingLogTableData>(data.values())).get(rowIndex);
		}
		
		return dta.getShopProd();
	}

	@Override
	public Object getValueAt(int rowIndex, int columnIndex) {
		
		ListingLogTableData dta;
		
		synchronized(dataLock) {
			
			dta = (new ArrayList<ListingLogTableData>(data.values())).get(rowIndex);
		}
		
		switch (columnIndex) {
		case 0:
			return dta.getLabel();
		case 1:
			return dta.getProductId();
		case 2:
			return dta.getRevisedVariants() + " / " + dta.getTotalVariants();
		case 3:
			return dta.getRemark();
		default:
			throw new IndexOutOfBoundsException();	
		}
	}
	
	@Override
	public String getColumnName(int columnIndex) {

		switch (columnIndex) {
		case 0:
			return "Label";
		case 1:
			return "ID";
		case 2:
			return "Variants";
		case 3:
			return "Remark";
		default:
			throw new IndexOutOfBoundsException();	
		}
	}
	
	public String[] getColumnNames() {
		
		return new String[] {"Label", "Product ID", "Total Variants", "Revised Variants", "Remark"};
	}

	public void reset(long prodId) {

		synchronized(dataLock) {
			
			int ctr = 0;
			for (Entry<String, ListingLogTableData> entry : data.entrySet()) {
				
				if (entry.getValue().getProductId().equals(prodId)) {
					
					data.get(entry.getKey()).reset();
				
					if (data.get(entry.getKey()).getRevisedVariants() == data.get(entry.getKey()).getTotalVariants())
						data.get(entry.getKey()).setRemark("Ok");
						
					fireTableCellUpdated(ctr, 2);						
					fireTableCellUpdated(ctr, 3);
				}
				
				ctr++;
			}
		}
		
	}
}
