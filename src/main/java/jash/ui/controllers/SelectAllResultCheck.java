package jash.ui.controllers;

import java.awt.Container;

import javax.swing.JCheckBox;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class SelectAllResultCheck extends JCheckBox {

	private static final long serialVersionUID = -4148346117701919557L;

	public SelectAllResultCheck(Container parent) {
		
		setText("Select All Result");
		GBC gbc = new GBC(1, 0);
		gbc.weightx = 1;
		
		MainUI.addJComp(parent, this, "selectAllResultCheck", gbc);
	}
}
