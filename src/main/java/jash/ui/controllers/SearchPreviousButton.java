package jash.ui.controllers;

import java.awt.Container;

import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class SearchPreviousButton extends JButton {

	private static final long serialVersionUID = 3232333315816097926L;

	public SearchPreviousButton (Container parent) {
		
		setText("< Previous");
		setEnabled(false);
		
		GBC gbc = new GBC();
		gbc.weightx = 1;
		gbc.anchor = GBC.EAST;
		gbc.fill = GBC.VERTICAL;
		
		MainUI.addJComp(parent, this, "searchPreviousButton", gbc);
	}
}
