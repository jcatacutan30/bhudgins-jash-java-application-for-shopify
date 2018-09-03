package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JCheckBox;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.ISelectionChangeListener;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.IBProgressMonitor;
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
		
		GBC gbc = new GBC(5, 0);
		gbc.weightx = 1;
		gbc.anchor = GBC.EAST;
		gbc.fill = GBC.VERTICAL;
		
		MainUI.addJComp(parent, this, "searchReviseButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		MainUI.getJComp("searchReviseButton").setEnabled(false);
		enableControls(false);
		
		JCheckBox jcbar = (JCheckBox) MainUI.getJComp("selectAllResultCheck");
		if (jcbar.isSelected()) {
			Search.getAll(this);
			return;
		}
		
		SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
		
		List<Map<String, String>> selections = srt.getModel().getSelectedItems();
		JLog.debug(Integer.toString(selections.size()));
		
		enableControls(true);
		srt.getModel().fireSelectionChanged();
	}

	@Override
	public void selectionChanged(int selectionCount, int totalItems) {
		if (selectionCount > 0)
			setEnabled(true);
		else
			setEnabled(false);
	}
	
	@Override
	public void done(Object data) {
		
		List<Map<String, String>> selections = (List<Map<String, String>>) data;
		JLog.debug(Integer.toString(selections.size()));

		enableControls(true);

		SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
		srt.getModel().fireSelectionChanged();
	}
	
	private void enableControls(Boolean enabled) {

		if (!enabled) {
			MainUI.getJComp("searchNextButton").setEnabled(enabled);
			MainUI.getJComp("searchPreviousButton").setEnabled(enabled);
			MainUI.getJComp("searchPageTextField").setEnabled(enabled);
			MainUI.getJComp("selectAllCheck").setEnabled(enabled);
			MainUI.getJComp("selectAllResultCheck").setEnabled(enabled);
		}
		else {
			Search.checkControls();
		}

		MainUI.getJComp("searchReviseButton").setEnabled(enabled);
		MainUI.getJComp("searchResultTable").setEnabled(enabled);
		MainUI.getJComp("searchButton").setEnabled(enabled);
		MainUI.getJComp("searchTextField").setEnabled(enabled);
		MainUI.getJComp("storeMenu").setEnabled(enabled);
		MainUI.getJComp("actionMenu").setEnabled(enabled);
		MainUI.getJComp("searchResultTable").setEnabled(enabled);
	}
}
