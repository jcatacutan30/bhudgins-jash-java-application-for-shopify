package jash.ui;

import java.awt.GridBagConstraints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JButton;
import javax.swing.JPanel;

import jash.Helper;
import jash.JashException;
import jash.api.AdminProducts;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.api.entity.SProduct;
import jash.generation.ProcessListener;
import jash.generation.Generator;
import jash.logging.JLog;

public class TestButton extends JButton implements ActionListener, ProcessListener{

	public TestButton(JPanel panel, int x, int y) {
		
		super("Test Button!");

		GridBagConstraints c = GBCHelper.create(x, y);
		MainUI.addJComp(panel, this, "testButton", c);
		
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		JLog.debug("Test Button clicked");
		
		// Map<String, String> params = new HashMap<>();
		// AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_CREATE, params);
		// req.addListener(this);
		// req.start();
		
		Generator gen = new Generator(1, 18);
		gen.addListener(this);
		gen.start();
	}

	@Override
	public void processDone(Map<String, Object> result) {
		
		JLog.info("Generation done");
	}

	@Override
	public void processError(JashException e) {
		
		JLog.error("Generation Listener Error: " + e.getMessage());
	}
}
