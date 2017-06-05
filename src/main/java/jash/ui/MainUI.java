package jash.ui;

import java.awt.BorderLayout;
import java.awt.Container;
import java.awt.Dimension;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JFrame;

public class MainUI extends JFrame{
	
	private LeftPanel leftPanel;
	private RightPanel rightPanel;
	private BottomPanel bottomPanel;
	public static MainUI frame;

	public MainUI() {

		frame = this;
		
		setTitle("Jash 1.0");
		setLayout(new BorderLayout());
		setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		
		setMinimumSize(new Dimension(700, 450));
		
		leftPanel = new LeftPanel(this);
		rightPanel = new RightPanel(this);
		bottomPanel = new BottomPanel(this);

		setLocationRelativeTo(null);
	}
	
	private static Map<String, JComponent> jComps = new HashMap<>();
	
	protected static void addJComp(Container dst, JComponent src, String name, Object cnst) {
		
		dst.add(src, cnst);
		registerJComp(src, name);
	}
	
	protected static void addJComp(JComponent src, String name, Object cnst) {
		
		MainUI.frame.add(src, cnst);
		registerJComp(src, name);
	}
	
	protected static void addJComp(JComponent src, String name) {
		
		MainUI.frame.add(src);
		registerJComp(src, name);
	}
	
	
	protected static void registerJComp(JComponent src, String name) {
		jComps.put(name, src);
	}
	
	public static JComponent getJComp(String name) {
		
		if (!jComps.containsKey(name))
			throw new IndexOutOfBoundsException("Jcomponent " + name + " does not exist");
		
		return jComps.get(name);
	}
}
