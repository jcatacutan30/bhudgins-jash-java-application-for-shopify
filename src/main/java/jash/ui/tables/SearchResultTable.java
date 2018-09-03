package jash.ui.tables;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.Map;

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;

import hudgins.bobby.logging.JLog;
import jash.ui.MainUI;

public class SearchResultTable extends JTable implements MouseListener {

	private static final long serialVersionUID = 6545584247355327528L;
	
	private SearchResultTableModel model;
	private JScrollPane scroller;
	
	private Map<String, String> rcItem = null;

	public SearchResultTable(Container parent) {

		scroller = new JScrollPane(this);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		
		model = new SearchResultTableModel();
		setModel(model);
		
		createPopUpMenu();
		
		setFillsViewportHeight(true);
		setAutoCreateRowSorter(true);
		
		getColumn("").setMinWidth(40); // Min width
		getColumn("").setMaxWidth(40); // Max width
		
		getColumn("Sku").setMinWidth(200); // Min width
		getColumn("Sku").setMaxWidth(200); // Max width

		MainUI.addJComp(parent, scroller, "searchResultTableScroller", BorderLayout.CENTER);
		MainUI.registerJComp(this, "searchResultTable");
	}
	
	public SearchResultTableModel getModel() {
		return model;
	}
	
	private void createPopUpMenu() {
		
		ActionListener atlsr = new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if (e.getActionCommand().equals("openbrowser")) {
					
					JLog.debug("Opening in browser " + rcItem.get("Sku"));
				}
				else if (e.getActionCommand().equals("copyurl")) {

					StringSelection selection = new StringSelection(rcItem.get("Handle"));
				    Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
				    clipboard.setContents(selection, null);
				}
			}
		};
		
		JPopupMenu popupMenu = new JPopupMenu();
		
		JMenuItem menuItemReupload = new JMenuItem("Open in browser");
		menuItemReupload.setActionCommand("openbrowser");
		menuItemReupload.addActionListener(atlsr);
		popupMenu.add(menuItemReupload);
		
		JMenuItem menuItemCopyURL = new JMenuItem("Copy URL");
		menuItemCopyURL.setActionCommand("copyurl");
		menuItemCopyURL.addActionListener(atlsr);
		popupMenu.add(menuItemCopyURL);
		
		setComponentPopupMenu(popupMenu);
		addMouseListener(this);
	}

	@Override
	public void mouseClicked(MouseEvent e) {
		
		// Right click
		if (e.getButton() == 3) {
			
			int row = this.rowAtPoint(e.getPoint());
			setRowSelectionInterval(row, row);
			
			rcItem = model.getItemAt(row);
		}
	}

	@Override
	public void mousePressed(MouseEvent e) {
	}

	@Override
	public void mouseReleased(MouseEvent e) {
	}

	@Override
	public void mouseEntered(MouseEvent e) {
	}

	@Override
	public void mouseExited(MouseEvent e) {
	}
}
