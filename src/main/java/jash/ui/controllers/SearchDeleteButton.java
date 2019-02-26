package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JOptionPane;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.ISelectionChangeListener;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.logic.ProductsDeletion;
import jash.logic.Search;
import jash.ui.MainUI;
import jash.ui.tables.SearchResultTable;

public class SearchDeleteButton extends JButton implements ActionListener, ISelectionChangeListener, IBProgressMonitor {

	private static final long serialVersionUID = 6725015310342635249L;

	public SearchDeleteButton(Container parent) {

		setText("Delete");
		setEnabled(false);
		
		addActionListener(this);
		((SearchResultTable) MainUI.getJComp("searchResultTable")).getModel().addCheckChangeListener(this);
		
		GBC gbc = new GBC(5, 0);
		gbc.weightx = 1;
		gbc.anchor = GBC.EAST;
		gbc.fill = GBC.VERTICAL;
		
		MainUI.addJComp(parent, this, "searchDeleteButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		String delete = JOptionPane.showInputDialog(
				this, "Please type DELETE to confirm deletion", "Confirm Delete", JOptionPane.WARNING_MESSAGE);
		
		if (delete == null || !delete.equals("DELETE")) {
			
			JOptionPane.showMessageDialog(this,
					"Deletion Cancelled", "Deletion Cancelled", JOptionPane.INFORMATION_MESSAGE);
			return;
		}
		
		Search.enableControls(false);
		
		BProgressMonitor bpm = new BProgressMonitor();
		bpm.addListener(this);
		bpm.addListener((StatusProgressBar) MainUI.getJComp("statusProgressBar"));

		ProductsDeletion.setProgressMonitor(bpm);
		ProductsDeletion pd = new ProductsDeletion();
		
		BThread.addCompService(pd);
	}

	@Override
	public void selectionChanged(int selectionCount, int totalItems) {
		if (selectionCount > 0)
			setEnabled(true);
		else
			setEnabled(false);
	}
	
	@Override
	public void done() {
		
		Search.setPage(1);
	}

	@Override
	public void progressed(int pro, int totPro) { }
}
