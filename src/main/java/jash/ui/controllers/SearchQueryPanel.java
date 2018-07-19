package jash.ui.controllers;

import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class SearchQueryPanel extends JPanel {
	
	private static final long serialVersionUID = -2481975902019193023L;

	public SearchQueryPanel(Container parent) {
		
		setLayout(new GridBagLayout());
		
		new SearchTextField(this);
		new SearchButton(this);
		
		GBC gbc = new GBC();
		gbc.anchor = GBC.EAST;
		gbc.gridwidth = 2;
		gbc.weightx = 1;
		gbc.insets.bottom = 15;
		
		MainUI.addJComp(parent, this, "searchQueryPanel", gbc);
	}
}
