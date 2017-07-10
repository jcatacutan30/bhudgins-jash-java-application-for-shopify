package jash.ui.generation.controllers;

import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JTextField;

import jash.logging.IStatusProgress;
import jash.ui.generation.GenerationUI;
import jash.ui.helpers.GBCHelper;

public class StatusProgressBar extends JProgressBar implements IStatusProgress{
	
	private JLabel percentage = new JLabel();
	
	public StatusProgressBar(JPanel panel, int x, int y) {
		
		super();
		setPreferredSize(new Dimension(100, 15));
		setMinimumSize(new Dimension(100, 15));

		GridBagConstraints c = GBCHelper.create(x, y);
		c.anchor = GridBagConstraints.LINE_START;
		c.fill = GridBagConstraints.HORIZONTAL;
		c.weightx = 0.4;
		c.weighty = 0.4;
		c.insets = new Insets(0, 10, 0, 0);
		
		GenerationUI.addJComp(panel, this, "statusProgressBar", c);
		
		c = GBCHelper.create(x + 1, y);
		c.anchor = GridBagConstraints.LINE_START;
		c.fill = GridBagConstraints.BOTH;
		c.weightx = 0.1;
		c.weighty = 0.1;
		c.insets = new Insets(0, 5, 0, 0);
		
		percentage.setBorder(BorderFactory.createEmptyBorder());
		GenerationUI.addJComp(panel,  percentage, "progressPercentage", c);
		
		updateStatus(0, 100);
	}

	@Override
	public synchronized void updateStatus(int value, int total) {
		
		setMaximum(total);
		setValue(value);
		percentage.setText( Math.round( (value/ (double) total) * 100) + " %" );
		
		if (value == 0 && total == 0)
			percentage.setText("");
	}
}
