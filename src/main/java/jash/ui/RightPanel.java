package jash.ui;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.JPanel;
import javax.swing.border.LineBorder;

public class RightPanel extends JPanel{

	public RightPanel(MainUI mainUi) {
		
		super(new BorderLayout());
		setBorder(new LineBorder(Color.BLUE));
		
		MainUI.addJComp(this, "rightPanel", BorderLayout.CENTER);
		
		new MainLogArea(this, 0, 0);
	}
}
