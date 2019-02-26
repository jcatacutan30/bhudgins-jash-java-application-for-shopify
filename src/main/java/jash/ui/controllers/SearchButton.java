package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.JTextField;

import hudgins.bobby.UI.GBC;
import jash.logic.Search;
import jash.model.KeySet;
import jash.ui.MainUI;

public class SearchButton extends JButton implements ActionListener {
	
	private static final long serialVersionUID = 2616972406855328296L;

	public SearchButton(Container parent) {
		
		super("Search");
		
		addActionListener(this);
		
		MainUI.addJComp(parent, this, "searchButton", new GBC(3, 0));
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		
		if (!KeySet.hasActive()) {
			MainUI.showMessage("Token not set", "Please select a token to use", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		String query = ((JTextField) MainUI.getJComp("searchTextField")).getText();
		
		if (!isEnabled())
			return;
		
		Search.set(KeySet.getActiveKeySet().getStoreId(), query);
	}

}
