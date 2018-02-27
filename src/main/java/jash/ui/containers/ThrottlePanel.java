package jash.ui.containers;

import java.awt.GridBagLayout;
import javax.swing.JPanel;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;

public class ThrottlePanel extends JPanel{

	private static final long serialVersionUID = 6775730316586437689L;

	public ThrottlePanel (JPanel panel, int x, int y) {
		
		super();
		setLayout(new GridBagLayout());
		
		/*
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
		*/
		
		
		GBC c = new GBC(0, y);
		c.gridwidth = 2;
		c.weightx = 1;
		
		MainUI.addJComp(panel, this, "throttlePanel", c);
	}
}
