package jash.ui.containers;

import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class OptionsPanel extends JPanel {
	
	private static final long serialVersionUID = -8594747899447682437L;

	public OptionsPanel(Container parent) {
		
		setLayout(new GridBagLayout());
		
		GBC gbc = new GBC(2, 0);
		gbc.weightx = 1;
		gbc.gridheight = 2;
		
		MainUI.addJComp(parent, this, "optionsPanel", gbc);
	}

}
