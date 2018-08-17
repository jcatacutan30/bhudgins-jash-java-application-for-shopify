package jash.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;

import javax.swing.JMenuItem;

import hudgins.bobby.UI.AbstractMainUi;
import hudgins.bobby.data.BProp;
import jash.ui.containers.BottomPanel;
import jash.ui.containers.ControlPanel;
import jash.ui.containers.LogPanel;

public class MainUI extends AbstractMainUi{

	/**
	 * 
	 */
	private static final long serialVersionUID = 4278716442059565187L;

	public MainUI() {

		setTitle("ShopMan v" + BProp.get("applicationVersion"));
		setLayout(new BorderLayout());
		setMinimumSize(new Dimension(650, 450));

		setJMenuBar(new MainMenu());
		new ControlPanel(this);
		new LogPanel(this);
		new BottomPanel(this);
		
		JMenuItem jmi = (JMenuItem) MainUI.getJComp("actionListMenuItem");
		jmi.doClick();
		
		// PanelManager.change(PanelManager.PANEL_LISTING);
	}
}
