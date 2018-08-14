package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import java.util.concurrent.Future;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import hudgins.bobby.UI.GBC;
import jash.generation.ProcessListener;
import jash.generation.ProgressMonitor;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import jash.generation.Generator;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import jash.model.Brand;
import jash.model.Device;
import jash.model.Lineup;
import jash.model.Product;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;

public class GenerateButton extends JButton implements ActionListener, ProcessListener{

	private static final long serialVersionUID = 1L;

	public GenerateButton(Container parent) {
		
		super("Generate");
		addActionListener(this);

		GBC c = new GBC(2, 0);
		c.anchor = GBC.EAST;
		c.weightx = 1;
		c.fill = GBC.NONE;
		
		MainUI.addJComp(parent, this, "generateButton", c);	
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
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
		
		ProgressMonitor.reset();
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		logTable.clear();
		
		KeySetComboBox kscb = (KeySetComboBox) MainUI.getJComp("keySetsComboBox");
		
		setEnabled(false);
		((ActionComboBox) MainUI.getJComp("actionComboBox")).setEnabled(false);
		productCombo.setEnabled(false);
		deviceCombo.setEnabled(false);
		lineupCombo.setEnabled(false);
		brandCombo.setEnabled(false);
		kscb.setEnabled(false);
		
		Generator gen = new Generator(product.getId(), device.getId(), lineup.getId(), brand.getId(), kscb.getSelectedKeySet().getCountryId());
		gen.addListener(this); 
		
		Future<Object> ftr = JashThreading.execService.submit(gen);
		BThread.checkFuture(ftr);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void processDone(Map<String, Object> result) {
		
		JLog.info("Generation Done!");
		JOptionPane.showMessageDialog(MainUI.frame, "Generation is done!", "ShopMan", JOptionPane.INFORMATION_MESSAGE);

		setEnabled(true);
		((ActionComboBox) MainUI.getJComp("actionComboBox")).setEnabled(true);
		((BrandsComboBox) MainUI.getJComp("brandsComboBox")).setEnabled(true);
		((JComboBox<Product>) MainUI.getJComp("productComboBox")).setEnabled(true);
		((DevicesComboBox) MainUI.getJComp("devicesComboBox")).setEnabled(true);
		((JComboBox<Lineup>) MainUI.getJComp("lineupsComboBox")).setEnabled(true);
		((KeySetComboBox) MainUI.getJComp("keySetsComboBox")).setEnabled(true);
	}

	@SuppressWarnings("unchecked")
	@Override
	public void processError(JashException e) {
		
		JLog.error("Generation Error: " + e.getMessage());
		JOptionPane.showMessageDialog(MainUI.frame, e.getMessage(), "ShopMan", JOptionPane.ERROR_MESSAGE);

		setEnabled(true);
		((ActionComboBox) MainUI.getJComp("actionComboBox")).setEnabled(true);
		((BrandsComboBox) MainUI.getJComp("brandsComboBox")).setEnabled(true);
		((JComboBox<Product>) MainUI.getJComp("productComboBox")).setEnabled(true);
		((DevicesComboBox) MainUI.getJComp("devicesComboBox")).setEnabled(true);
		((JComboBox<Lineup>) MainUI.getJComp("lineupsComboBox")).setEnabled(true);
		((KeySetComboBox) MainUI.getJComp("keySetsComboBox")).setEnabled(true);
	}
}
