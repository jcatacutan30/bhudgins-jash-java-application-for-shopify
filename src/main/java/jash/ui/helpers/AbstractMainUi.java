package jash.ui.helpers;

import java.awt.Container;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JComponent;
import javax.swing.JFrame;

@SuppressWarnings("serial")
public abstract class AbstractMainUi extends JFrame {
	
	protected static JFrame frame;

	protected static Map<String, JComponent> jComps = new HashMap<>();
	
	public static void addJComp(Container dst, JComponent src, String name, Object cnst) {
		
		dst.add(src, cnst);
		registerJComp(src, name);
	}
	
	public static void addJComp(JComponent src, String name, Object cnst) {
		
		frame.add(src, cnst);
		registerJComp(src, name);
	}
	
	public static void addJComp(JComponent src, String name) {
		
		frame.add(src);
		registerJComp(src, name);
	}
	
	
	public static void registerJComp(JComponent src, String name) {
		jComps.put(name, src);
	}
	
	public static JComponent getJComp(String name) {
		
		if (!jComps.containsKey(name))
			throw new IndexOutOfBoundsException("Jcomponent " + name + " does not exist");
		
		return jComps.get(name);
	}
}
