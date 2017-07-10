package jash.ui.generation;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.util.concurrent.Callable;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.ScrollPaneConstants;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import jash.api.Key;
import jash.entity.GenerationTableData;
import jash.helpers.Helper;
import jash.helpers.JashThreading;
import jash.logging.IJLog;
import jash.logging.JLog;
import jash.model.GenerationTableModel;
import jash.ui.generation.controllers.StatusProgressBar;
import jash.ui.helpers.GBCHelper;

@SuppressWarnings("serial")
public class LogTable extends JTable {
	
	private GenerationTableModel model;
	private JScrollPane scroller;
	
	public LogTable (JPanel parent, int x, int y) {
		
		super();
		
		scroller = new JScrollPane(this);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

		model = new GenerationTableModel();
		
		setModel(model);
		setFillsViewportHeight(true);
		setAutoCreateRowSorter(true);
		
		GridBagConstraints c = GBCHelper.create(x, y);
		c.gridwidth = 2;
		c.fill = GridBagConstraints.VERTICAL;
		
		GenerationUI.addJComp(parent, scroller, "generationTableScroller", BorderLayout.CENTER);
		GenerationUI.registerJComp(this, "generationTable");
		
		Callable<Object> updater = new Callable<Object>() {
			
			public Object call() {
				while (true) {
					
					fireTableDataChanged();
					
					int[] progs = model.getProgress();
					StatusProgressBar prog = (StatusProgressBar) GenerationUI.getJComp("statusProgressBar");
					prog.updateStatus(progs[1], progs[0]);
					
					Helper.secondSleep(1);
					
				}
			}
		};
		JashThreading.execService.submit(updater);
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
	
	public void clear() {
		model.clear();
	}
	
	public void addRecord(GenerationTableData dta) {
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
}
