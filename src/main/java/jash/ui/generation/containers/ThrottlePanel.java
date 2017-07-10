package jash.ui.generation.containers;

import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

import jash.api.Key;
import jash.ui.generation.GenerationUI;
import jash.ui.helpers.GBCHelper;

public class ThrottlePanel extends JPanel{

	public ThrottlePanel (JPanel panel, int x, int y) {
		
		super();
		setLayout(new GridBagLayout());
		
		int row = 0;
		int length = Key.getAll().size();
		
		while (row < length) {
			
			JLabel lbl = new JLabel("Key " + (row+1) + " - ");
			GenerationUI.addJComp(this, lbl, "throttleLabel" + row, GBCHelper.create(0, row));
			
			JLabel lbl2 = new JLabel("0");
			
			GridBagConstraints c = GBCHelper.create(1, row);
			c.insets = new Insets(0, 5, 0, 0);
			GenerationUI.addJComp(this, lbl2, "throttleCount" + row, c);
			
			row++;
		}
		
		
		GridBagConstraints c = GBCHelper.create(0, y);
		c.gridwidth = 2;
		c.weightx = 1;
		
		GenerationUI.addJComp(panel, this, "throttlePanel", c);
	}
}
