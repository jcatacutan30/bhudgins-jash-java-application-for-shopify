package jash.ui.generation.containers;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.SwingConstants;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import jash.helpers.Helper;
import jash.logging.IJLog;
import jash.logging.JLog;
import jash.ui.generation.GenerationUI;
import jash.ui.generation.StatusLabel;
import jash.ui.generation.controllers.StatusProgressBar;

public class BottomPanel extends JPanel{

	public BottomPanel(GenerationUI mainUi) {
		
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
		
		new StatusProgressBar(this, 0, 0);
		new StatusLabel(this, 2, 0);
		
		GenerationUI.addJComp(this, "bottomPanel", BorderLayout.PAGE_END);
	}
}