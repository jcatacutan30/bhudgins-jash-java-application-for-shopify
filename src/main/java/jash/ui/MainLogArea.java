package jash.ui;

import java.awt.BorderLayout;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import jash.logging.IJLog;
import jash.logging.JLog;

public class MainLogArea extends JTextArea implements IJLog{

	public MainLogArea(JPanel panel, int x, int y) {
		
		super();
		
		setLineWrap(true);
		setWrapStyleWord(true);
		
		JScrollPane scroller = new JScrollPane(this);
		JLog.addListener(this);
		
		MainUI.addJComp(scroller, "mainLogAreaScroller", BorderLayout.CENTER);
		MainUI.registerJComp(this, "mainLogArea");
	}

	@Override
	public void receiveLog(String log) {
		
		setText(this.getText() + log + System.lineSeparator());
	}
}
