 package jash.ui.controllers;

import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.MatteBorder;

import hudgins.bobby.UI.BTextField;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class SearchTextField extends BTextField implements KeyListener{

	private static final long serialVersionUID = 4507241631180751563L;

	public SearchTextField (Container parent) {

		super("Enter Search Here");
		setBorder(new CompoundBorder(
			new LineBorder(Color.LIGHT_GRAY),
			new MatteBorder(0, 5, 0, 5, Color.WHITE))
		);

		setPreferredSize(new Dimension(200, getHeight()));
		addKeyListener(this);
		
		GBC gbc = new GBC(2, 0);
		gbc.anchor = GBC.EAST;
		gbc.weightx = 1;
		gbc.fill = GBC.VERTICAL;
		
		MainUI.addJComp(parent, this, "searchTextField", gbc);
	}

	@Override
	public void keyTyped(KeyEvent e) {}

	@Override
	public void keyPressed(KeyEvent e) {}

	@Override
	public void keyReleased(KeyEvent e) {
		
		SearchButton sbtn = (SearchButton) MainUI.getJComp("searchButton");
		
		if (getText().trim().length() > 0)
			sbtn.setEnabled(true);
		else
			sbtn.setEnabled(false);
		
		if (e.getKeyCode() == 10 && sbtn.isEnabled())
			((SearchButton) MainUI.getJComp("searchButton")).doClick();
		}
}
