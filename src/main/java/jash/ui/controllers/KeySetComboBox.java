package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.sql.SQLException;
import java.util.List;

import javax.swing.JComboBox;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.logging.JLog;
import jash.Jash;
import jash.api.Key;
import jash.model.KeySet;
import jash.ui.MainUI;

public class KeySetComboBox extends JComboBox<KeySet> {

	private static final long serialVersionUID = 2496913868645480531L;

	public KeySetComboBox (Container parent) {
		
		super();
		
		try {
			loadKeySets();
		} catch (SQLException e) {
			JLog.error("Unable to load brands");
		}
		
		addActionListener(this);
		
		MainUI.addJComp(parent, this, "keySetsComboBox", new GBC(0, 1));
	}
	
	private void loadKeySets() throws SQLException {
		
		setPrototypeDisplayValue(new KeySet(0, "Api Token 99", "http://www.bobby.hudgins.com/", 1, 0));		
		
		List<KeySet> keySets = KeySet.getAll();
		
		for (KeySet keySet : keySets) {
			addItem(keySet);
		}
		
		KeySet.activeKeyset = keySets.get(0);
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		
		KeySet keySet = (KeySet) getSelectedItem();
		KeySet.activeKeyset = keySet;

		try {
			Key.loadKeys();
		} catch (SQLException e1) {
			Jash.exit(e1);
		}
	}

	public KeySet getSelectedKeySet() {
		return (KeySet) getSelectedItem();
	}
}
