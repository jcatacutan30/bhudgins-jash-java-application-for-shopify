package jash.ui.containers;

import java.awt.Color;
import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;
import javax.swing.border.LineBorder;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class RevisionOptionsPanel extends JPanel {

	/**
	 * 
	 */
	private static final long serialVersionUID = -3635097618742580643L;

	public RevisionOptionsPanel(Container parent) {

		setLayout(new GridBagLayout());
		setBorder(new LineBorder(Color.RED));
		
		GBC gbc = new GBC();
		gbc.weightx = 1;
		
		MainUI.addJComp(parent, this, "revisionOptionsPanel", gbc);
	}
}
