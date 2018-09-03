package jash.ui.controllers;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import jash.logic.Search;
import jash.ui.MainUI;

public class SearchPreviousButton extends JButton implements ActionListener {

	private static final long serialVersionUID = 3232333315816097926L;

	public SearchPreviousButton (Container parent) {
		
		setText("<");
		setEnabled(false);
		
		addActionListener(this);
		
		GBC gbc = new GBC(1, 0);
		gbc.insets.right = 0;
		gbc.insets.bottom = 3;
		gbc.fill = GBC.VERTICAL;
		
		MainUI.addJComp(parent, this, "searchPreviousButton", gbc);

		setMargin(new Insets(2, 2, 2, 2));
		Dimension sze = new Dimension(20, getHeight());
		setPreferredSize(sze);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		Search.previousPage();
	}
}
