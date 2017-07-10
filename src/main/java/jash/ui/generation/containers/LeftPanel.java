package jash.ui.generation.containers;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import jash.ui.generation.GenerationUI;
import jash.ui.generation.controllers.BrandsComboBox;
import jash.ui.generation.controllers.GenerateButton;
import jash.ui.generation.controllers.LineupsComboBox;
import jash.ui.generation.controllers.ProductsComboBox;
import jash.ui.helpers.GBCHelper;

public class LeftPanel extends JPanel{
	
	public LeftPanel(GenerationUI mainUi) {
		
		super(new GridBagLayout());
		
		GenerationUI.addJComp(this, "leftPanel", BorderLayout.LINE_START);
		
		setBorder(new EmptyBorder(10, 10, 0, 5));
		
		int row = 0;
		
		// new InventoryDownloadButton(this, 0, row++);
		
		new ProductsComboBox(this, 0, row++);
		new BrandsComboBox(this, 0, row++);
		new LineupsComboBox(this, 0, row++);
		
		GBCHelper.addSpacer(this, 0, row++);
		new ThrottlePanel(this, 0, row++);
		
		GBCHelper.addSpacer(this, 0, row++);
		
		new GenerateButton(this, 0, row++);
	}
}
