package jash.ui.containers;

import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.controllers.CreatePhoneCollectionsButton;
import jash.ui.controllers.InventoryDownloadButton;

public class OthersPanel extends JPanel{

	private static final long serialVersionUID = -6025455847349908020L;

	public OthersPanel (Container parent) {
		
		setLayout(new GridBagLayout());
	
		new InventoryDownloadButton(this);
		new CreatePhoneCollectionsButton(this);

		GBC c = new GBC(0, 1);
		c.weighty = 1;
		
		MainUI.addJComp(parent, this, "othersPanel", c);
	}
}
