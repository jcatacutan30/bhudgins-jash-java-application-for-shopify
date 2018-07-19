package jash.ui.controllers;

import java.awt.Container;
import javax.swing.JComboBox;
import hudgins.bobby.UI.GBC;
import jash.model.Product;
import jash.ui.MainUI;

public class ProductsComboBox extends JComboBox<Product>{

	private static final long serialVersionUID = -3917090992403895111L;

	public ProductsComboBox(Container parent) {
		
		super();
		setPrototypeDisplayValue(new Product(0, "BOB", "Bobby Hudgins", false, 0));
		
		for (Product prod : Product.getAll())
			addItem(prod);
		
		GBC gbc = new GBC();
		gbc.weightx = 1;
		gbc.fill = GBC.VERTICAL;
		gbc.anchor = GBC.EAST;
		
		MainUI.addJComp(parent, this, "productComboBox", gbc);
	}
}
