package jash.ui;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;

public class RightPanel extends JPanel{

	public RightPanel(MainUI mainUi) {
		
		super(new BorderLayout());
		
		MainUI.addJComp(this, "rightPanel", BorderLayout.CENTER);
		
		new LogTable(this, 0, 0);
	}
}
