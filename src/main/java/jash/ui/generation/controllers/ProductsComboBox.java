package jash.ui.generation.controllers;

import java.awt.GridBagConstraints;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import jash.model.Product;
import jash.ui.generation.GenerationUI;
import jash.ui.helpers.GBCHelper;

public class ProductsComboBox extends JComboBox<Product>{

	public ProductsComboBox(JPanel panel, int x, int y) {
		
		super();
		
		for (Product prod : Product.getAll())
			addItem(prod);
		
		JLabel label = new JLabel("Product");
		
		GridBagConstraints c = GBCHelper.create(0, y);
		c.insets.right = 5;
		GenerationUI.addJComp(panel, label, "productLabel", c);

		setPrototypeDisplayValue(new Product(0, "BOB", "Bobby Hudgins", false, 0));
		
		c = GBCHelper.create(1, y);
		GenerationUI.addJComp(panel, this, "productComboBox", c);
	}
}
