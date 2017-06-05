package jash.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.LineBorder;

public class LeftPanel extends JPanel{
	
	public LeftPanel(MainUI mainUi) {
		
		super(new GridBagLayout());
		setBorder(new LineBorder(Color.RED));
		
		MainUI.addJComp(this, "leftPanel", BorderLayout.LINE_START);
		
		int row = 0;
		new InventoryDownloadButton(this, 0, row++);
		GBCHelper.addSpacer(this, 0, row++);
		new GenerateButton(this, 0, row++);
	}
}
