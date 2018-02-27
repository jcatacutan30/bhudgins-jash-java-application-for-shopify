package jash.ui.controllers;

import java.awt.Container;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JComboBox;
import hudgins.bobby.UI.GBC;
import hudgins.bobby.logging.JLog;
import jash.model.Brand;
import jash.ui.MainUI;

public class BrandsComboBox extends JComboBox<Brand>{

	private static final long serialVersionUID = -2492462947529862518L;

	public BrandsComboBox(Container parent) {
		
		super();
		
		try {
			loadBrands();
		} catch (SQLException e) {
			JLog.error("Unable to load brands");
		}
		
		MainUI.addJComp(parent, this, "brandsComboBox", new GBC(0, 1));
	}
	
	private void loadBrands() throws SQLException {
		
		setPrototypeDisplayValue(new Brand(0, "Bobby Dyguazo Hudgins", "BOB", false, false, false));

		List<Brand> brands = Brand.getAll();
		
		for (Brand brand : brands) {
			
			addItem(new Brand(brand.getId(), brand.getName(), brand.getLabel(),
					brand.getHasPackaging(), brand.getHasMaxPackaging(), brand.getIsCustom()));
		}
	}
}
