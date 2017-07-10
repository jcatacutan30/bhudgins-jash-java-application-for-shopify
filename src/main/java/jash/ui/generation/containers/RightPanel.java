package jash.ui.generation.containers;

import java.awt.BorderLayout;
import java.awt.Color;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;

import jash.ui.generation.LogTable;
import jash.ui.generation.GenerationUI;

public class RightPanel extends JPanel{

	public RightPanel(GenerationUI mainUi) {
		
		super(new BorderLayout());
		
		GenerationUI.addJComp(this, "rightPanel", BorderLayout.CENTER);
		
		new LogTable(this, 0, 0);
	}
}
