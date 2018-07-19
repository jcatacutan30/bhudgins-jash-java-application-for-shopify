package jash.ui.containers;

import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.controllers.SelectAllCheck;
import jash.ui.controllers.SelectAllResultCheck;

public class SearchSelectionPanel extends JPanel{

	private static final long serialVersionUID = 7583753988696408045L;

	public SearchSelectionPanel(Container parent) {

		setLayout(new GridBagLayout());
		
		new SelectAllCheck(this);
		new SelectAllResultCheck(this);
		
		GBC gbc = new GBC(0, 1);
		gbc.weightx = 1;
		
		MainUI.addJComp(parent, this, "searchSelectionPanel", gbc);
	}
}
