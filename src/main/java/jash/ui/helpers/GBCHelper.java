package jash.ui.helpers;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.Insets;

import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

public class GBCHelper extends GridBagConstraints{
	
	public static GridBagConstraints create() {
		return create(0, 0);
	}
	
	public static GridBagConstraints create(int x, int y) {

		GridBagConstraints c = new GridBagConstraints();
		c.anchor = LINE_START;
		c.gridx = x;
		c.gridy = y;
		
		c.insets = new Insets(0, 0, 5, 0);
		
		return c;
	}
	
	public static void addSpacer(JComponent comp, int x, int y) {
		
		addSpacer(comp, x, y, 1, 1);
	}
	
	public static void addSpacer(JComponent comp, int x, int y, double weightx, double weighty) {
		
		GridBagConstraints c = create(x, y);
		c.weightx = weightx;
		c.weighty = weighty;
		
		JPanel panel = new JPanel();
		comp.add(panel, c);
	}
}
