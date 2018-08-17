package jash.ui.tables;

import java.awt.BorderLayout;
import java.awt.Container;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import jash.ui.MainUI;

public class RevisionResultTable extends JTable {

	/**
	 * 
	 */
	private static final long serialVersionUID = 4930835414458087220L;
	
	private JScrollPane scroller;
	
	private RevisionResultTableModel model;

	public RevisionResultTable(Container parent) {

		scroller = new JScrollPane(this);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		
		model = new RevisionResultTableModel();
		setModel(model);
		
		// createPopUpMenu();
		
		setFillsViewportHeight(true);
		setAutoCreateRowSorter(true);
		
		getColumn("").setMinWidth(40); // Min width
		getColumn("").setMaxWidth(40); // Max width
		
		getColumn("Sku").setMinWidth(200); // Min width
		getColumn("Sku").setMaxWidth(200); // Max width

		MainUI.addJComp(parent, scroller, "revisionResultTableScroller", BorderLayout.CENTER);
		MainUI.registerJComp(this, "revisionResultTable");
	}
}
