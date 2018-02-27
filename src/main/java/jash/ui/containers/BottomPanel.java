package jash.ui.containers;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Container;
import java.awt.Dimension;
import java.awt.GridBagLayout;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.CompoundBorder;

import jash.ui.MainUI;
import jash.ui.controllers.StatusLabel;
import jash.ui.controllers.StatusProgressBar;

public class BottomPanel extends JPanel{

	private static final long serialVersionUID = 1222443736383641678L;

	public BottomPanel(Container parent) {
		
		super(new BorderLayout());
		setBorder(new CompoundBorder(
				BorderFactory.createMatteBorder(5, 0, 0, 0, new Color(0,0,0,0)),
				new CompoundBorder(
					BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
					BorderFactory.createMatteBorder(1, 0, 0, 0, Color.WHITE)
				)
			)
		);
		
		setPreferredSize(new Dimension(getSize().width, 40));
		setLayout(new GridBagLayout());
		
		new StatusProgressBar(this);
		new StatusLabel(this);
		
		MainUI.addJComp(parent, this, "bottomPanel", BorderLayout.PAGE_END);
	}
}