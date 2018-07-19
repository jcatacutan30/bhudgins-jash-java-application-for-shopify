package jash.ui.controllers;

import java.awt.Container;

import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class SearchNextButton extends JButton {

	private static final long serialVersionUID = -5606117314998535668L;

	public SearchNextButton(Container parent) {
		
		setText("Next >");
		setEnabled(false);
		
		GBC gbc = new GBC(1, 0);
		
		MainUI.addJComp(parent, this, "searchNextButton", gbc);
	}
}
