package jash.ui.controllers;

import java.awt.Container;
import java.awt.Dimension;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JProgressBar;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.process.IBProgressMonitor;
import jash.ui.MainUI;

public class StatusProgressBar extends JProgressBar implements IBProgressMonitor{

	private static final long serialVersionUID = 1L;
	
	private JLabel percentage = new JLabel();
	
	public StatusProgressBar(Container parent) {
		
		super();
		
		Dimension size = new Dimension(200, 15);
		
		setPreferredSize(size);
		setMinimumSize(size);
		setMaximumSize(size);

		GBC c = new GBC();
		c.anchor = GBC.LINE_START;
		c.fill = GBC.HORIZONTAL;
		// c.weightx = 0.4;
		// c.weighty = 0.4;
		c.insets = new Insets(0, 10, 0, 0);
		
		MainUI.addJComp(parent, this, "statusProgressBar", c);
		
		c = new GBC(1, 0);
		c.anchor = GBC.LINE_START;
		c.fill = GBC.BOTH;
		// c.weightx = 0.1;
		// c.weighty = 0.1;
		c.insets = new Insets(0, 5, 0, 0);
		
		percentage.setBorder(BorderFactory.createEmptyBorder());
		MainUI.addJComp(parent,  percentage, "progressPercentage", c);
		
		progressed(0, 1);
	}

	@Override
	public synchronized void progressed(int value, int total) {
		
		setMaximum(total);
		setValue(value);
		percentage.setText( Math.round( (value/ (double) total) * 100) + " %" );
		
		if (value == 0 && total == 0)
			percentage.setText("");
	}

	@Override
	public void done() {
		setValue(getMaximum());
		percentage.setText("100 %");
	}
}
