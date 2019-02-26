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
import jash.logic.ProductsRevision;
import jash.logic.Search;
import jash.ui.MainUI;
import jash.ui.tables.SearchResultTable;

public class SearchReviseButton extends JButton implements ActionListener, ISelectionChangeListener, IBProgressMonitor {

	private static final long serialVersionUID = 6725015310342635249L;

	public SearchReviseButton(Container parent) {

		setText("Revise");
		setEnabled(false);
		
		addActionListener(this);
		((SearchResultTable) MainUI.getJComp("searchResultTable")).getModel().addCheckChangeListener(this);
		
		GBC gbc = new GBC(6, 0);
		gbc.fill = GBC.VERTICAL;
		
		MainUI.addJComp(parent, this, "searchReviseButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		Search.enableControls(false);
		
		BProgressMonitor bpm = new BProgressMonitor();
		bpm.addListener(this);
		bpm.addListener((StatusProgressBar) MainUI.getJComp("statusProgressBar"));

		ProductsRevision.setProgressMonitor(bpm);
		ProductsRevision pr = new ProductsRevision();
		
		BThread.addCompService(pr);
	}
	
	@Override
	public void done() {

		JOptionPane.showMessageDialog(this, "Revision Completed", "Revision", JOptionPane.INFORMATION_MESSAGE);
		Search.enableControls(true);
	}

	@Override
	public void selectionChanged(int selectionCount, int totalItems) {
		if (selectionCount > 0)
			setEnabled(true);
		else
			setEnabled(false);
	}

	@Override
	public void progressed(int pro, int totPro) { }
}
