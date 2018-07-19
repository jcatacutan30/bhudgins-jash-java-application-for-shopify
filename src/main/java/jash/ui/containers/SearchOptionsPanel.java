package jash.ui.containers;

import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.controllers.SearchQueryPanel;

public class SearchOptionsPanel extends JPanel {
	
	private static final long serialVersionUID = -3437112267977668310L;

	public SearchOptionsPanel (Container parent) {
		
		setLayout(new GridBagLayout());
		
		new SearchQueryPanel(this);
		new SearchSelectionPanel(this);
		new SearchPaginationPanel(this);

		GBC c = new GBC();
		c.weightx = 1;
		
		MainUI.addJComp(parent, this, "searchOptionsPanel", c);
	}

}
