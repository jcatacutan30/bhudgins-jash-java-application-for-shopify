package jash.ui.generation;

import java.awt.BorderLayout;
import java.awt.Dimension;
import javax.swing.JFrame;

import jash.ui.generation.containers.BottomPanel;
import jash.ui.generation.containers.LeftPanel;
import jash.ui.generation.containers.RightPanel;
import jash.ui.helpers.AbstractMainUi;

@SuppressWarnings("serial")
public class GenerationUI extends AbstractMainUi{

	public GenerationUI() {

		frame = this;
		
		setTitle("Jash 1.0");
		setLayout(new BorderLayout());
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		setMinimumSize(new Dimension(700, 450));
		
		new LeftPanel(this);
		new BottomPanel(this);
		new RightPanel(this);

		setLocationRelativeTo(null);
	}
}
