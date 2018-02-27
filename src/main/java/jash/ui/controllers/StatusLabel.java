package jash.ui.controllers;

import java.awt.Container;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.SwingConstants;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import hudgins.bobby.logging.IJLog;
import hudgins.bobby.logging.JLog;

public class StatusLabel extends JLabel implements IJLog{
	
	private static final long serialVersionUID = -7516389066728450599L;

	public StatusLabel(Container parent) {
		
		setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
		setHorizontalAlignment(SwingConstants.RIGHT);
		
		setText("Shopify");
		
		/*
		Callable<Object> newStatus = new Callable<Object>() {
			public Object call() {
				Helper.secondSleep(10);
				// setText("Please select a product, brand, and lineup to start generation");
				return null;
			}
		};
		JashThreading.service.submit(newStatus);
		*/
		
		GBC c = new GBC(2, 0);
		c.anchor = GBC.LINE_END;
		c.fill = GBC.BOTH;
		c.weightx = 0.5;
		c.weighty = 0.5;
		c.insets = new Insets(0, 0, 0, 0);
		
		MainUI.addJComp(parent, this, "statusLabel", c);
		
		JLog.addListener(this);
	}

	@Override
	public synchronized void receiveLog(String log) {

		JLabel text = (JLabel) MainUI.getJComp("statusLabel");
		text.setText(log);
	}

}
