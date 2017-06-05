package jash.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.JPanel;
import javax.swing.border.LineBorder;

public class BottomPanel extends JPanel{

	public BottomPanel(MainUI mainUi) {
		
		super(new BorderLayout());
		setBorder(new LineBorder(Color.GREEN));
		setPreferredSize(new Dimension(getSize().width, 100));
		
		MainUI.addJComp(this, "bottomPanel", BorderLayout.PAGE_END);
	}
}