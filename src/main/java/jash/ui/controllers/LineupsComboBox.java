package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JComboBox;
import hudgins.bobby.UI.GBC;
import hudgins.bobby.logging.JLog;
import jash.model.Brand;
import jash.model.Lineup;
import jash.ui.MainUI;

@SuppressWarnings("serial")
public class LineupsComboBox extends JComboBox<Lineup> implements ActionListener{
	
	public LineupsComboBox(Container parent) {
		
		super();
		
		setPrototypeDisplayValue(new Lineup(0, "BOB", "Bobby Dyguazo Hudgins"));
		
		JComboBox<?> brands = (JComboBox<?>) MainUI.getJComp("brandsComboBox");
		brands.addActionListener(this);
		
		MainUI.addJComp(parent, this, "lineupsComboBox", new GBC(1, 1));
		
		actionPerformed(new ActionEvent(this, ActionEvent.ACTION_FIRST, "Empty"));
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		
		@SuppressWarnings("unchecked")
		JComboBox<Brand> brands = (JComboBox<Brand>) MainUI.getJComp("brandsComboBox");
		brands.setEnabled(false);
		setEnabled(false);
		
		Brand brand = (Brand) brands.getSelectedItem();

		removeAllItems();
		List<Lineup> lineups = new ArrayList<Lineup>();
		lineups.add(Lineup.getForAll());
		lineups.addAll(Lineup.getByBrandId(brand.getId()));
		
		if (lineups.size() == 1)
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
