package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JMenuItem;
import javax.swing.JTextField;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.process.IBProgressMonitor;
import jash.logic.Search;
import jash.ui.MainUI;

public class SearchButton extends JButton implements ActionListener, IBProgressMonitor {
	
	private static final long serialVersionUID = 2616972406855328296L;

	public SearchButton(Container parent) {
		
		super("Search");
		
		addActionListener(this);
		
		MainUI.addJComp(parent, this, "searchButton", new GBC(3, 0));
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		
		String query = ((JTextField) MainUI.getJComp("searchTextField")).getText();
		int storeId = Integer.parseInt(((JMenuItem) MainUI.getJComp("selectedRadioMenuStore")).getActionCommand());
		
		Search.set(storeId, query);
	}

}
