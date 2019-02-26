package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import jash.logic.PagesRevision;
import jash.ui.MainUI;

public class PagesReviseButton extends JButton implements ActionListener {

	private static final long serialVersionUID = 1928299766680168074L;

	public PagesReviseButton(Container parent) {
		
		super("Revise");
		
		setEnabled(false);
		addActionListener(this);
		
		GBC gbc = new GBC(4, 0);
		MainUI.addJComp(parent, this, "pagesReviseButton", gbc);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		PagesRevision.revise();
	}
}
