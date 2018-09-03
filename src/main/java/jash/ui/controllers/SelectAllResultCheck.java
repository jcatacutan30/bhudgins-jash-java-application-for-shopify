package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JCheckBox;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.ISelectionChangeListener;
import jash.ui.MainUI;
import jash.ui.tables.SearchResultTable;

public class SelectAllResultCheck extends JCheckBox implements ActionListener, ISelectionChangeListener {

	private static final long serialVersionUID = -4148346117701919557L;

	public SelectAllResultCheck(Container parent) {
		
		setText("All");
		setEnabled(false);
		
		addActionListener(this);
		((SearchResultTable) MainUI.getJComp("searchResultTable")).getModel().addCheckChangeListener(this);
		
		GBC gbc = new GBC(1, 0);
		gbc.fill = GBC.VERTICAL;
		
		MainUI.addJComp(parent, this, "selectAllResultCheck", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		JCheckBox jcb = (JCheckBox) e.getSource();
		SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");

		if (jcb.isSelected()) {
			srt.getModel().selectAll(true);
			((JCheckBox) MainUI.getJComp("selectAllCheck")).setEnabled(false);
		}
		else {
			srt.getModel().selectAll(false);
			((JCheckBox) MainUI.getJComp("selectAllCheck")).setEnabled(true);
		}
	}

	@Override
	public void selectionChanged(int selectionCount, int totalItems) {
		if (selectionCount != totalItems)
			setSelected(false);
	}
}
