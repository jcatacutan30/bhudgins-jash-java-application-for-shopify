package jash.ui.tables;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.GridBagConstraints;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class ListingLogTable extends JTable {
	
	private static final long serialVersionUID = 6555963590305671765L;
	
	private ListingLogTableModel model;
	private JScrollPane scroller;
	
	public ListingLogTable (Container parent) {
		
		super();
		
		scroller = new JScrollPane(this);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

		model = new ListingLogTableModel();
		
		setModel(model);
		setFillsViewportHeight(true);
		setAutoCreateRowSorter(true);
		
		getColumn("Label").setMinWidth(200); // Min width
		getColumn("Label").setMaxWidth(200); // Max width 
		
		getColumn("ID").setMinWidth(80); // Min width
		getColumn("ID").setMaxWidth(80); // Max width 
		
		getColumn("Variants").setMinWidth(80); // Min width
		getColumn("Variants").setMaxWidth(80); // Max width 
		
		GridBagConstraints c = new GBC();
		c.gridwidth = 2;
		c.fill = GridBagConstraints.VERTICAL;
		
		MainUI.addJComp(parent, scroller, "listingLogTableScroller", BorderLayout.CENTER);
		MainUI.registerJComp(this, "listingLogTable");
	}
	
	/*
	@SuppressWarnings("unused")
	private synchronized void fireTableDataChanged() {
		
		if (getSelectedRowCount() > 0) {
			
			int selected = getSelectedRow();
			String sLabel = (String) model.getValueAt(selected, 0);
			
			model.fireTableDataChanged();
			
			for (int ctr = 0; ctr < getRowCount(); ctr++) {
				
				String label = (String) model.getValueAt(ctr, 0);
				
				if (label.equals(sLabel)) {
					setRowSelectionInterval(ctr, ctr);
				}
			}
			
		} else {

			model.fireTableDataChanged();
		}
		
	}
	*/
	
	public void clear() {
		model.clear();
	}
	
	public void addRecord(ListingLogTableData dta) {
		model.addRecord(dta);
	}
	
	public void incrementRevisedVariant(long prodId) {
		model.incrementAddedVariant(prodId);
	}
	
	public void updateRemarks(String label, String remarks) {
		model.setRemarks(label, remarks);
	}
	
	public void updateProductId(String label, long prodId) {
		model.setProductId(label, prodId);
	}
	
	public void fireTableChanged() {
		model.fireTableDataChanged();
	}
}
