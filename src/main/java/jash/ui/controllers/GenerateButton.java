package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import hudgins.bobby.UI.GBC;
import jash.logic.ProductsCreation;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.IBProgressMonitor;
import jash.model.Brand;
import jash.model.Device;
import jash.model.KeySet;
import jash.model.Lineup;
import jash.model.Product;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;

public class GenerateButton extends JButton implements ActionListener, IBProgressMonitor{

	private static final long serialVersionUID = 1L;

	public GenerateButton(Container parent) {
		
		super("Generate");
		addActionListener(this);

		GBC c = new GBC(2, 0);
		c.anchor = GBC.EAST;
		c.weightx = 1;
		c.fill = GBC.NONE;
		c.gridheight = 2;
		
		MainUI.addJComp(parent, this, "generateButton", c);	
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		if (!KeySet.hasActive()) {
			MainUI.showMessage("Token not set", "Please select a token to use", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		ProductsComboBox productCombo = (ProductsComboBox) MainUI.getJComp("productComboBox");
		Product product = (Product) productCombo.getSelectedItem();
		
		DevicesComboBox deviceCombo = (DevicesComboBox) MainUI.getJComp("devicesComboBox");
		Device device = (Device) deviceCombo.getSelectedItem();
		
		@SuppressWarnings("unchecked")
		JComboBox<Lineup> lineupCombo = (JComboBox<Lineup>) MainUI.getJComp("lineupsComboBox");
		Lineup lineup = (Lineup) lineupCombo.getSelectedItem();
		
		@SuppressWarnings("unchecked")
		JComboBox<Brand> brandCombo = (JComboBox<Brand>) MainUI.getJComp("brandsComboBox");
		Brand brand = (Brand) brandCombo.getSelectedItem();
		
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		logTable.clear();
		
		setEnabled(false);
		MainUI.getJComp("tokenMenu").setEnabled(false);
		MainUI.getJComp("actionMenu").setEnabled(false);
		productCombo.setEnabled(false);
		deviceCombo.setEnabled(false);
		lineupCombo.setEnabled(false);
		brandCombo.setEnabled(false);

		BProgressMonitor bpm = new BProgressMonitor();
		bpm.addListener(this);
		bpm.addListener((StatusProgressBar) MainUI.getJComp("statusProgressBar"));
		
		ProductsCreation.setProgressMonitor(bpm);
		ProductsCreation.create(
			product.getId(), device.getId(),
			lineup.getId(), brand.getId(),
			KeySet.getActiveKeySet().getCurrencyId()
		);
	}

	@Override
	public void done() {
		
		JLog.info("Generation Done!");
		JOptionPane.showMessageDialog(MainUI.frame, "Generation is done!", "ShopMan", JOptionPane.INFORMATION_MESSAGE);

		setEnabled(true);
		MainUI.getJComp("brandsComboBox").setEnabled(true);
		MainUI.getJComp("productComboBox").setEnabled(true);
		MainUI.getJComp("devicesComboBox").setEnabled(true);
		MainUI.getJComp("lineupsComboBox").setEnabled(true);
		MainUI.getJComp("tokenMenu").setEnabled(true);
		MainUI.getJComp("actionMenu").setEnabled(true);
	}

	@Override
	public void error(Exception e) {
		
		JLog.error("Generation Error: " + e.getMessage());
		JOptionPane.showMessageDialog(MainUI.frame, e.getMessage(), "ShopMan", JOptionPane.ERROR_MESSAGE);

		setEnabled(true);
		MainUI.getJComp("brandsComboBox").setEnabled(true);
		MainUI.getJComp("productComboBox").setEnabled(true);
		MainUI.getJComp("devicesComboBox").setEnabled(true);
		MainUI.getJComp("lineupsComboBox").setEnabled(true);
		MainUI.getJComp("tokenMenu").setEnabled(true);
		MainUI.getJComp("actionMenu").setEnabled(true);
	}

	@Override
	public void progressed(int pro, int totPro) { }
}
