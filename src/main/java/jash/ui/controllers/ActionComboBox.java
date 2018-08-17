package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;

import javax.swing.JComboBox;

import hudgins.bobby.UI.GBC;
import jash.ui.MainUI;
import jash.ui.containers.PanelManager;

public class ActionComboBox extends JComboBox<String> implements ItemListener {
	
	private static final long serialVersionUID = 6292842097060384705L;

	public ActionComboBox(Container parent) {
		
		addItem(PanelManager.PANEL_LISTING);
		addItem(PanelManager.PANEL_REVISION);
		addItem(PanelManager.PANEL_SEARCH);
		addItem(PanelManager.PANEL_OTHERS);
		
		this.addItemListener(this);
		
		GBC gbc = new GBC();
		gbc.anchor = GBC.NORTHWEST;
		gbc.fill = GBC.NONE;
		
		MainUI.addJComp(parent, this, "actionComboBox", gbc);
	}

	@Override
	public void itemStateChanged(ItemEvent e) {
		
		if (e.getStateChange() == ItemEvent.SELECTED) {
			PanelManager.change((String) e.getItem()); 
		}
	}

}
