package jash.ui.controllers;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import jash.logic.Pages;
import jash.ui.MainUI;

public class PagesPreviousButton extends JButton implements ActionListener {

	private static final long serialVersionUID = 4659523704050866740L;

	public PagesPreviousButton(Container parent) {
		
		super("<");
		
		GBC gbc = new GBC(1,0);
		gbc.insets.right = 5;
		gbc.insets.left = 5;
		gbc.insets.top = 5;
		gbc.insets.bottom = 2;
		gbc.fill = GBC.VERTICAL;
		
		MainUI.addJComp(parent, this, "pagesPreviousButton", gbc);

		setMargin(new Insets(2, 2, 2, 2));
		Dimension sze = new Dimension(25, 25);
		setPreferredSize(sze);
		
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		Pages.previous();
	}
}
