package jash.ui.containers;

import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.controllers.SearchNextButton;
import jash.ui.controllers.SearchPreviousButton;

public class SearchPaginationPanel extends JPanel {

	private static final long serialVersionUID = 5210887593982458401L;

	public SearchPaginationPanel (Container parent) {
		
		setLayout(new GridBagLayout());
		
		new SearchPreviousButton(this);
		new SearchNextButton(this);
		
		GBC gbc = new GBC(1, 1);
		gbc.weightx = 1;
		
		MainUI.addJComp(parent, this, "searchPaginationPanel", gbc);
	}
}
