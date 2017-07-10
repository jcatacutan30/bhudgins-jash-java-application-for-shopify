package jash.ui.generation.controllers;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import jash.helpers.Helper;
import jash.model.Brand;
import jash.model.Database;
import jash.ui.generation.GenerationUI;
import jash.ui.helpers.GBCHelper;

public class BrandsComboBox extends JComboBox<Brand>{

	public BrandsComboBox(JPanel panel, int x, int y) {
		
		super();
		
		JLabel label = new JLabel("Brand");
		GenerationUI.addJComp(panel, label, "brandsLabel", GBCHelper.create(0, y));
		
		try {
			loadBrands();
		} catch (SQLException e) {
			
			Helper.exit(e);
		}
		
		GenerationUI.addJComp(panel, this, "brandsComboBox", GBCHelper.create(1, y));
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
