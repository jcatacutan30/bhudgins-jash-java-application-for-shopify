package jash.ui.tables;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.datatransfer.Clipboard;
import java.awt.datatransfer.StringSelection;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.IOException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Map;

import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.ISelectionChangeListener;
import hudgins.bobby.logging.JLog;
import jash.model.KeySet;
import jash.ui.MainUI;

public class PagesSearchTable extends JTable {

	private static final long serialVersionUID = 1840550668125743501L;
	
	private PagesSearchTableModel model;
	private JScrollPane scroller;
	
	private Map<String, String> rcItem = null;
	private ISelectionChangeListener selectionListener;
	
	public PagesSearchTable(Container parent) {
		
		model = new PagesSearchTableModel();
		setModel(model);
		model.addCheckChangeListener(getSelectionListener());
		
		createPopUpMenu();

		setFillsViewportHeight(true);
		setAutoCreateRowSorter(true);
		
		getColumn("").setMinWidth(40); // Min width
		getColumn("").setMaxWidth(40); // Max width


		scroller = new JScrollPane(this);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);
		scroller.setPreferredSize(new Dimension(100, 100));


		MainUI.addJComp(parent, scroller, "pagesSearchTableScroller", BorderLayout.CENTER);
		MainUI.registerJComp(this, "pagesSearchTable");
	}
	
	private ISelectionChangeListener getSelectionListener() {
		
		if (selectionListener == null) {
			
			selectionListener = new ISelectionChangeListener() {

				@Override
				public void selectionChanged(int selectionCount, int totalItems) {
					if (selectionCount > 0)
						MainUI.getJComp("pagesReviseButton").setEnabled(true);
					else
						MainUI.getJComp("pagesReviseButton").setEnabled(false);
				}
				
			};
		}
		
		return selectionListener;
	}
	
	private void createPopUpMenu() {
		
		ActionListener atlsr = new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				String url = KeySet.getActiveKeySet().getStore().getUrl() + "pages/" + rcItem.get("Handle");
				
				if (e.getActionCommand().equals("openbrowser")) {
					
					try {
						Desktop.getDesktop().browse(new URI(url));
					} catch (IOException | URISyntaxException exc) {
						JLog.error("Open in Browser - not supported");
						JLog.printStackTrace(exc);
					}
				}
				else if (e.getActionCommand().equals("copyurl")) {

					StringSelection selection = new StringSelection(url);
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

		addMouseListener(new MouseAdapter() {
			
			@Override
			public void mouseClicked(MouseEvent e) {
	        	processRightClicked(e);
			}

	        @Override
	        public void mousePressed(MouseEvent e) {
	        	processRightClicked(e);
	        }
	        
	        private synchronized void processRightClicked(MouseEvent e) {
	        	
	    		if (SwingUtilities.isRightMouseButton(e)) {
	    			
	    			int row = rowAtPoint(e.getPoint());
	    			row = convertRowIndexToModel(row);
	    			
	    			setRowSelectionInterval(row, row);
	    			rcItem = model.getItemAt(row);
	    		}
	        }
		});
		
		setComponentPopupMenu(popupMenu);
	}
	
	public PagesSearchTableModel getModel() {
		return model;
	}
}
