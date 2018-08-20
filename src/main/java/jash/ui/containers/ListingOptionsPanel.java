package jash.ui.containers;

import java.awt.Container;
import java.awt.GridBagLayout;

import javax.swing.JLabel;
import javax.swing.JPanel;
import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.controllers.BrandsComboBox;
import jash.ui.controllers.DevicesComboBox;
import jash.ui.controllers.GenerateButton;
import jash.ui.controllers.LineupsComboBox;
import jash.ui.controllers.ProductsComboBox;

public class ListingOptionsPanel extends JPanel{
	
	private static final long serialVersionUID = -1769783916069763455L;

	public ListingOptionsPanel(Container parent) {
		
		setLayout(new GridBagLayout());
		
		new ProductsComboBox(this);
		new DevicesComboBox(this);
		new BrandsComboBox(this);
		new LineupsComboBox(this);
		
		tokenStatusLabel();
		
		new GenerateButton(this);
		
		GBC gbc = new GBC();
		gbc.weightx = 1;
		// gbc.anchor = GBC.LINE_END;
		
		MainUI.addJComp(parent, this, "listingOptionsPanel", gbc);
	}
	
	private void tokenStatusLabel() {
		
		JLabel ts = new JLabel("Token: None");
		GBC c = new GBC(2, 0);
		c.anchor = GBC.LINE_END;
		MainUI.addJComp(this, ts, "tokenDetails", c);
	}
}
