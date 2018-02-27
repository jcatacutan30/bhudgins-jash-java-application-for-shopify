package jash.ui.containers;

import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JPanel;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.controllers.BrandsComboBox;
import jash.ui.controllers.GenerateButton;
import jash.ui.controllers.LineupsComboBox;
import jash.ui.controllers.ProductsComboBox;

public class ListingPanel extends JPanel{
	
	private static final long serialVersionUID = -1769783916069763455L;

	public ListingPanel(Container parent) {
		
		setLayout(new GridBagLayout());
		
		new ProductsComboBox(this);
		new BrandsComboBox(this);
		new LineupsComboBox(this);
		// new ThrottlePanel(this);
		new GenerateButton(this);
		
		GBC c = new GBC(0, 1);
		c.weighty = 1;
		
		MainUI.addJComp(parent, this, "listingPanel", c);
	}
}
