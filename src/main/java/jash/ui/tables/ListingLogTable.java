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

import javax.swing.JMenuItem;
import javax.swing.JPopupMenu;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ScrollPaneConstants;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.logging.JLog;
import jash.entity.ShopifyProduct;
import jash.generation.ProductsBuilder;
import jash.ui.MainUI;

public class ListingLogTable extends JTable implements MouseListener {
	
	private static final long serialVersionUID = 6555963590305671765L;
	
	private ListingLogTableModel model;
	private JScrollPane scroller;
	
	private String rightClickedSelection;
	private ShopifyProduct rightClickedProduct;
	
	public ListingLogTable (Container parent) {
		
		super();
		
		scroller = new JScrollPane(this);
		scroller.setVerticalScrollBarPolicy(ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);

		model = new ListingLogTableModel();
		
		setModel(model);
		setFillsViewportHeight(true);
		setAutoCreateRowSorter(true);
		
		createPopUpMenu();
		
		/*
		getColumn("Label").setMinWidth(200); // Min width
		getColumn("Label").setMaxWidth(200); // Max width 
		
		getColumn("ID").setMinWidth(80); // Min width
		getColumn("ID").setMaxWidth(80); // Max width 
		
		getColumn("Variants").setMinWidth(80); // Min width
		getColumn("Variants").setMaxWidth(80); // Max width 
		*/
		
		GBC c = new GBC();
		c.gridwidth = 2;
		c.fill = GBC.VERTICAL;
		
		MainUI.addJComp(parent, scroller, "listingLogTableScroller", BorderLayout.CENTER);
		MainUI.registerJComp(this, "listingLogTable");
	}
	
	private void createPopUpMenu() {
		
		ActionListener atlsr = new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if (e.getActionCommand().equals("retry")) {
					
					JLog.debug("Retrying: " + rightClickedProduct.getVariantLabel());
					reset(rightClickedProduct.getProductId());
					ProductsBuilder.addToQueue(rightClickedProduct);
					
					// if (rightClickedProduct.getProductId() == 0L)
						// ProgressMonitor.incrementProgress((5 + rightClickedProduct.getVariants().size()));
				}
				else if (e.getActionCommand().equals("copyremarks")) {

					StringSelection selection = new StringSelection(rightClickedSelection);
				    Clipboard clipboard = Toolkit.getDefaultToolkit().getSystemClipboard();
				    clipboard.setContents(selection, null);
				}
			}
		};
		
		JPopupMenu popupMenu = new JPopupMenu();
		
		JMenuItem menuItemReupload = new JMenuItem("Retry");
		menuItemReupload.setActionCommand("retry");
		menuItemReupload.addActionListener(atlsr);
		popupMenu.add(menuItemReupload);
		
		JMenuItem menuItemCopyURL = new JMenuItem("Copy Remarks");
		menuItemCopyURL.setActionCommand("copyremarks");
		menuItemCopyURL.addActionListener(atlsr);
		popupMenu.add(menuItemCopyURL);
		
		setComponentPopupMenu(popupMenu);
		addMouseListener(this);
	}
	
	public void clear() {
		model.clear();
	}
	
	public void addRecord(ListingLogTableData dta) {
		model.addRecord(dta);
	}
	
	public void incrementRevisedVariant(long prodId) {
		model.incrementAddedVariant(prodId);
	}
	
	public void reset(long prodId) {
		model.reset(prodId);
	}
	
	public void updateRemarks(String label, String remarks) {
		model.setRemarks(label, remarks);
	}
	
	public void updateProductId(String label, long prodId) {
		model.setProductId(label, prodId);
	}

	@Override
	public void mouseClicked(MouseEvent e) {
		
		// Right click
		if (e.getButton() == 3) {

			int row = this.rowAtPoint(e.getPoint());
			row = getRowSorter().convertRowIndexToModel(row);
			setRowSelectionInterval(row, 0);
			
			rightClickedProduct = model.getShopProdAt(row);
			rightClickedSelection = (String) model.getValueAt(row, 3);
		}
	}

	@Override
	public void mousePressed(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseReleased(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseEntered(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}

	@Override
	public void mouseExited(MouseEvent e) {
		// TODO Auto-generated method stub
		
	}
}
