package jash.ui.containers;

import java.awt.BorderLayout;
import java.awt.Container;

import javax.swing.JPanel;
import jash.ui.MainUI;

public class LogPanel extends JPanel{

	private static final long serialVersionUID = 7071177265894474372L;

	public LogPanel(Container parent) {
		
		setLayout(new BorderLayout());
		MainUI.addJComp(parent, this, "logPanel", BorderLayout.CENTER);
	}
}
