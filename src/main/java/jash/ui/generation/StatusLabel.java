package jash.ui.generation;

import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.util.concurrent.Callable;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import jash.helpers.Helper;
import jash.helpers.JashThreading;
import jash.logging.IJLog;
import jash.logging.JLog;
import jash.ui.helpers.GBCHelper;

public class StatusLabel extends JLabel implements IJLog{
	
	public StatusLabel(JPanel panel, int x, int y) {
		
		setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
		setHorizontalAlignment(SwingConstants.RIGHT);
		
		setText("Hi! I'm Jash! short for Java for Shopify!");
		
		Callable<Object> newStatus = new Callable<Object>() {
			public Object call() {
				Helper.secondSleep(5);
				setText("Please select a product, brand, and lineup to start generation");
				return null;
			}
		};
		JashThreading.service.submit(newStatus);
		
		GridBagConstraints c = GBCHelper.create(x, y);
		c.anchor = GridBagConstraints.LINE_END;
		c.fill = GridBagConstraints.BOTH;
		c.weightx = 0.5;
		c.weighty = 0.5;
		c.insets = new Insets(0, 0, 0, 0);
		
		GenerationUI.addJComp(panel, this, "statusTextField", c);
		
		JLog.addListener(this);
	}

	@Override
	public synchronized void receiveLog(String log) {

		JLabel text = (JLabel) GenerationUI.getJComp("statusTextField");
		text.setText(log);
	}

}
