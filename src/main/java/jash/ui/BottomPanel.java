package jash.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;
import javax.swing.border.LineBorder;

public class BottomPanel extends JPanel{

	public BottomPanel(MainUI mainUi) {
		
		super(new BorderLayout());
		setBorder(new CompoundBorder(
				BorderFactory.createMatteBorder(5, 0, 0, 0, new Color(0,0,0,0)),
				new CompoundBorder(
					BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
					BorderFactory.createMatteBorder(1, 0, 0, 0, Color.WHITE)
				)
			)
		);
		
		setPreferredSize(new Dimension(getSize().width, 30));
		
		MainUI.addJComp(this, "bottomPanel", BorderLayout.PAGE_END);
	}
}