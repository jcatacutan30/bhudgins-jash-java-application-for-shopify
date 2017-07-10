package jash.ui.generation;

import java.awt.BorderLayout;
import java.util.List;

import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import com.google.common.base.Joiner;
import com.google.common.base.Splitter;
import com.google.common.collect.Lists;

import jash.logging.IJLog;
import jash.logging.JLog;

public class MainLogArea extends JTextArea implements IJLog{
	
	private JScrollPane scroller;
	private int maxLines = 1500;

	public MainLogArea(JPanel panel, int x, int y) {
		
		super();
		
		setLineWrap(true);
		setWrapStyleWord(true);
		
		scroller = new JScrollPane(this);
		JLog.addListener(this);
		
		GenerationUI.addJComp(scroller, "mainLogAreaScroller", BorderLayout.CENTER);
		GenerationUI.registerJComp(this, "mainLogArea");
	}

	@Override
	public synchronized void receiveLog(String log) {
		
		List<String> doc = Lists.newArrayList(Splitter.on("\n").split(getText()));
		int removeUntil = doc.size() - maxLines;
		for (int ctr = 0; ctr < removeUntil; ctr++)
			doc.remove(0);
		
		doc.add(log);
		setText(Joiner.on("\n").join(doc));
		
		JScrollBar scrollBar = scroller.getVerticalScrollBar();
		scrollBar.setValue(scrollBar.getMaximum());
	}
}
