package jash.ui.containers;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import jash.ui.MainUI;
import jash.ui.controllers.ActionComboBox;
import jash.ui.controllers.KeySetComboBox; 

public class ControlPanel extends JPanel {
	
	private static final long serialVersionUID = 5398296456506249309L;

	public ControlPanel(Container parent) {
		
		setLayout(new GridBagLayout());
		setBorder(new EmptyBorder(5, 5, 5, 5));
		
		new ActionComboBox(this);
		new KeySetComboBox(this);
		new OptionsPanel(this);
		
		MainUI.addJComp(parent, this, "controlPanel", BorderLayout.NORTH);

	}
}
