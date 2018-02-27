package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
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
import jash.model.Lineup;
import jash.model.Product;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;

public class GenerateButton extends JButton implements ActionListener, ProcessListener{

	private static final long serialVersionUID = 1L;

	public GenerateButton(Container parent) {
		
		super("Generate");

		GBC c = new GBC(0, 3);
		c.anchor = GBC.LINE_END;
		
		MainUI.addJComp(parent, this, "generateButton", c);
		
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		@SuppressWarnings("unchecked")
		JComboBox<Product> productCombo = (JComboBox<Product>) MainUI.getJComp("productComboBox");
		Product product = (Product) productCombo.getSelectedItem();
		
		@SuppressWarnings("unchecked")
		JComboBox<Lineup> lineupCombo = (JComboBox<Lineup>) MainUI.getJComp("lineupsComboBox");
		Lineup lineup = (Lineup) lineupCombo.getSelectedItem();
		
		ProgressMonitor.reset();
		ListingLogTable logTable = (ListingLogTable) MainUI.getJComp("listingLogTable");
		logTable.clear();
		
		setEnabled(false);
		((ActionComboBox) MainUI.getJComp("actionComboBox")).setEnabled(false);
		((BrandsComboBox) MainUI.getJComp("brandsComboBox")).setEnabled(false);
		productCombo.setEnabled(false);
		lineupCombo.setEnabled(false);
		
		Generator gen = new Generator(product.getId(), lineup.getId());
		gen.addListener(this);
		JashThreading.execService.submit(gen);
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
		((JComboBox<Lineup>) MainUI.getJComp("lineupsComboBox")).setEnabled(true);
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
		((JComboBox<Lineup>) MainUI.getJComp("lineupsComboBox")).setEnabled(true);
	}
}
