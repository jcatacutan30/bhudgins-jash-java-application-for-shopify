package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JCheckBox;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.ISelectionChangeListener;
import jash.ui.MainUI;
import jash.ui.tables.SearchResultTable;

public class SelectAllCheck extends JCheckBox implements ActionListener, ISelectionChangeListener {

	private static final long serialVersionUID = 6342580736950169919L;

	public SelectAllCheck(Container parent) {
		
		setText("Page");
		setEnabled(false);
		
		addActionListener(this);
		((SearchResultTable) MainUI.getJComp("searchResultTable")).getModel().addCheckChangeListener(this);
		
		GBC gbc = new GBC();
		
		MainUI.addJComp(parent, this, "selectAllCheck", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		JCheckBox jcb = (JCheckBox) e.getSource();
		SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
		
		if (jcb.isSelected()) {
			srt.getModel().selectAll(true);
			((JCheckBox) MainUI.getJComp("selectAllResultCheck")).setSelected(false);
		}
		else
			srt.getModel().selectAll(false);
	}

	@Override
	public void selectionChanged(int selectionCount, int totalItems) {
		if (selectionCount == totalItems)
			setSelected(true);
		else
			setSelected(false);
	}
}
