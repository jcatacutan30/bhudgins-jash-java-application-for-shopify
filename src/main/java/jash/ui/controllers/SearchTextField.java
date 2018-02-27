 package jash.ui.controllers;

import java.awt.Container;
import java.awt.Dimension;

import hudgins.bobby.UI.BTextField;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class SearchTextField extends BTextField {

	private static final long serialVersionUID = 4507241631180751563L;

	public SearchTextField (Container parent) {

		super("Enter Search Here");
		setPreferredSize(new Dimension(200, getHeight()));
		
		MainUI.addJComp(parent, this, "searchTextField", new GBC(2, 0));
	}
}
