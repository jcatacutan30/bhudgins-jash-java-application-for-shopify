package jash.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import jash.Helper;
import jash.entity.GenerationTableData;
import jash.logging.IJLog;

public class LogTable extends JTable{
	
	private GenerationTableModel model;
	private JScrollPane scroller;
	
	public LogTable (JPanel parent, int x, int y) {
		
		super();
		
		scroller = new JScrollPane(this);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		scroller.setPreferredSize(new Dimension(250, 300));

		model = new GenerationTableModel();
		
		setModel(model);
		setFillsViewportHeight(true);
		setAutoCreateRowSorter(true);
		
		GridBagConstraints c = GBCHelper.create(x, y);
		c.gridwidth = 2;
		c.fill = GridBagConstraints.VERTICAL;
		
		MainUI.addJComp(parent, scroller, "generationTableScroller", BorderLayout.CENTER);
		MainUI.registerJComp(this, "generationTable");
		
		Thread updater = new Thread() {
			
			public void run() {
				while (true) {
					fireTableDataChanged();
					Helper.sleep(3000);
				}
			}
		};
		
		updater.start();

		// addSampleRecords();
	}
	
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
	
	public void addRecord(GenerationTableData dta) {
		model.addRecord(dta);
	}
	
	public void incrementRevisedVariant(long prodId) {
		model.incrementAddedVariant(prodId);
	}
	
	public void updateProductId(String label, long prodId) {
		model.setProductId(label, prodId);
	}
	
	public void addSampleRecords() {
		model.addRecord(new GenerationTableData("BOB", 5));
		model.addRecord(new GenerationTableData("DEE", 3));
		model.addRecord(new GenerationTableData("DKE", 6));
		model.addRecord(new GenerationTableData("HTH", 2));
	}
}
