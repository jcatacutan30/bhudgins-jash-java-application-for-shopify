package jash.ui.generation.controllers;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;

import jash.logging.JLog;
import jash.model.Brand;
import jash.model.Lineup;
import jash.ui.generation.GenerationUI;
import jash.ui.helpers.GBCHelper;

@SuppressWarnings("serial")
public class LineupsComboBox extends JComboBox<Lineup> implements ActionListener{
	
	public LineupsComboBox(JPanel panel, int x, int y) {
		
		super();
		JLabel label = new JLabel("Lineup");
		GenerationUI.addJComp(panel, label, "lineupLabel", GBCHelper.create(0, y));
		
		setPrototypeDisplayValue(new Lineup(0, "BOB", "Bobby Dyguazo Hudgins"));
		
		JComboBox<?> brands = (JComboBox<?>) GenerationUI.getJComp("brandsComboBox");
		
		brands.addActionListener(this);
		
		GenerationUI.addJComp(panel, this, "lineupsComboBox", GBCHelper.create(1, y));
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
				
		@SuppressWarnings("unchecked")
		JComboBox<Brand> brands = (JComboBox<Brand>) GenerationUI.getJComp("brandsComboBox");
		brands.setEnabled(false);
		setEnabled(false);
		
		Brand brand = (Brand) brands.getSelectedItem();

		removeAllItems();
		List<Lineup> lineups = Lineup.getByBrandId(brand.getId());
		
		if (lineups.size() == 0)
			JLog.error("Selected brand has no lineups");
		
		else {
			
			for (Lineup lineup : lineups) {
				addItem(lineup);
			}
			
			brands.requestFocus();
			setSelectedIndex(0);
		}
		
		brands.setEnabled(true);
		setEnabled(true);
	}
}
