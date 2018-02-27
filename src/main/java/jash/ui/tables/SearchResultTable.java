package jash.ui.tables;

import java.awt.BorderLayout;
import java.awt.Container;

import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;

import jash.ui.MainUI;

public class SearchResultTable extends JTable {

	private static final long serialVersionUID = 6545584247355327528L;
	
	private SearchResultTableModel model;
	private JScrollPane scroller;

	public SearchResultTable(Container parent) {

		scroller = new JScrollPane(this);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		
		model = new SearchResultTableModel();
		setModel(model);
		
		setFillsViewportHeight(true);
		setAutoCreateRowSorter(true);
		
		getColumn("").setMinWidth(40); // Min width
		getColumn("").setMaxWidth(40); // Max width
		
		getColumn("Label").setMinWidth(200); // Min width
		getColumn("Label").setMaxWidth(200); // Max width

		MainUI.addJComp(parent, scroller, "searchResultTableScroller", BorderLayout.CENTER);
		MainUI.registerJComp(this, "searchResultTable");
	}
	
	public void clear() {
		model.clear();
	}
	
	public void addRecord(SearchResultTableItem itm) {
		model.addRecord(itm);
	}
	
	public void fireTableChanged() {
		model.fireTableDataChanged();
	}
}
