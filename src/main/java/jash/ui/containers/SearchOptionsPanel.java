package jash.ui.containers;

import java.awt.Container;
import java.awt.GridBagLayout;
import javax.swing.JPanel;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.controllers.SearchButton;
import jash.ui.controllers.SearchTextField;
import jash.ui.controllers.SelectAllCheck;
import jash.ui.controllers.SelectAllResultCheck;

public class SearchOptionsPanel extends JPanel {
	
	private static final long serialVersionUID = -3437112267977668310L;

	public SearchOptionsPanel (Container parent) {
		
		setLayout(new GridBagLayout());

		new SelectAllCheck(this);
		new SelectAllResultCheck(this);
		
		new SearchTextField(this);
		new SearchButton(this);
		
		GBC c = new GBC();
		c.weightx = 1;
		
		MainUI.addJComp(parent, this, "searchOptionsPanel", c);
		
		new SearchPaginationPanel(MainUI.getJComp("logPanel"));
	}

}
