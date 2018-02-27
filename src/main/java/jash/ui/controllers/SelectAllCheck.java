package jash.ui.controllers;

import java.awt.Container;

import javax.swing.JCheckBox;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class SelectAllCheck extends JCheckBox {

	private static final long serialVersionUID = 6342580736950169919L;

	public SelectAllCheck(Container parent) {
		
		setText("Select All");
		GBC gbc = new GBC(0, 0);
		
		MainUI.addJComp(parent, this, "selectAllCheck", gbc);
	}
}
