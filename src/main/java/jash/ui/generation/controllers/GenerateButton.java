package jash.ui.generation.controllers;

import java.awt.GridBagConstraints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JPanel;

import jash.api.AdminProducts;
import jash.api.AdminSmartCollection;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.api.entity.SProduct;
import jash.api.entity.SSmartCollection;
import jash.generation.ProcessListener;
import jash.helpers.Helper;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import jash.generation.Generator;
import jash.logging.JLog;
import jash.model.Lineup;
import jash.model.Product;
import jash.ui.generation.GenerationUI;
import jash.ui.helpers.GBCHelper;

public class GenerateButton extends JButton implements ActionListener, ProcessListener{

	public GenerateButton(JPanel panel, int x, int y) {
		
		super("Generate");

		GridBagConstraints c = GBCHelper.create(1, y);
		c.anchor = GridBagConstraints.LINE_END;
		GenerationUI.addJComp(panel, this, "testButton", c);
		
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		/*
		
		Map<String, String[]> titles = new HashMap<>();
		titles.put("REDMI2", new String[]{"XIAOMI REDMI 2", "REDMI 2"});
		titles.put("REDMI3", new String[]{"XIAOMI REDMI 3", "REDMI 3"});
		titles.put("REDMI4A", new String[]{"XIAOMI REDMI 4A", "REDMI 4A"});
		titles.put("REDNT2", new String[]{"XIAOMI REDMI NOTE 2", "REDMI NOTE 2"});
		titles.put("REDNT3", new String[]{"XIAOMI REDMI NOTE 3", "REDMI NOTE 3"});
		titles.put("RDNOTE4", new String[]{"XIAOMI REDMI NOTE 4", "REDMI NOTE 4"});
		titles.put("REDMIPRO", new String[]{"XIAOMI REDMI PRO", "REDMI PRO"});
		titles.put("AXN7MINI", new String[]{"ZTE AXON 7 MINI", "AXON 7 MINI"});
		titles.put("L3", new String[]{"ZTE BLADE L3", "BLADE L3"});
		titles.put("V6", new String[]{"ZTE BLADE V6 D6", "BLADE V6 D6"});
		
		int ctr = 0;
		for (Entry<String, String[]> entry : titles.entrySet()) {
			
			String code = entry.getKey();
			String[] tmp = entry.getValue();
			
			String title = tmp[0];
			String condition = tmp[1];
			
			SSmartCollection sSmartCol = new SSmartCollection(title);
			sSmartCol.addRule(SSmartCollection.RELATION_ENDS_WITH, condition);
			
			AdminSmartCollection req = new AdminSmartCollection(ApiAction.SMART_COLLECTION_CREATE, sSmartCol);
			JashThreading.service.submit(req);
			
			try {
				if (ctr == 0)
					TimeUnit.SECONDS.sleep(5);
				TimeUnit.SECONDS.sleep(1);
			} catch (InterruptedException e1) {
				// TODO Auto-generated catch block
				e1.printStackTrace();
			}
			
			ctr++;
		}
		
		if (true)
			return;
		
		//*/
		
		setEnabled(false);
		JLog.debug("Generate Button clicked");
		
		@SuppressWarnings("unchecked")
		JComboBox<Product> productCombo = (JComboBox<Product>) GenerationUI.getJComp("productComboBox");
		Product product = (Product) productCombo.getSelectedItem();
		
		@SuppressWarnings("unchecked")
		JComboBox<Lineup> lineupCombo = (JComboBox<Lineup>) GenerationUI.getJComp("lineupsComboBox");
		Lineup lineup = (Lineup) lineupCombo.getSelectedItem();
		
		Generator gen = new Generator(product.getId(), lineup.getId());
		gen.addListener(this);
		JashThreading.execService.submit(gen);
	}

	@Override
	public void processDone(Map<String, Object> result) {
		
		JLog.info("Generation Done!");
		setEnabled(true);
	}

	@Override
	public void processError(JashException e) {
		
		JLog.error("Generation Error: " + e.getMessage());
		setEnabled(true);
	}
}
