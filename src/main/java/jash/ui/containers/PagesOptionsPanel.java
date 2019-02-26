package jash.ui.containers;

import java.awt.Color;
import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.BorderFactory;
import javax.swing.JPanel;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.controllers.LoadPagesButton;

public class PagesOptionsPanel extends JPanel {

	private static final long serialVersionUID = 6972517967663024717L;

	public PagesOptionsPanel(Container parent) {

		setLayout(new GridBagLayout());
		
		new LoadPagesButton(this);

		GBC c = new GBC(0, 0)
			.setWeight(1, 0);
		
		MainUI.addJComp(parent, this, "pagesOptionsPanel", c);
		
		new PagesPaginationPanel(MainUI.getJComp("logPanel"));
	}
}
