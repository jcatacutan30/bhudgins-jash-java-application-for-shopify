package jash.ui;

import java.awt.Color;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JRadioButtonMenuItem;

import hudgins.bobby.logging.JLog;
import jash.model.KeySet;
import jash.model.Store;
import jash.ui.containers.PanelManager;

public class MainMenu extends JMenuBar {

	private static final long serialVersionUID = -6387947884949246711L;

	MainMenu() {
		
		appMenu();
		addSeparator();
		
		actionMenu();
		addSeparator();
		
		storeMenu();
		tokenMenu();
	}
	
	private void addSeparator() {
		JMenu s = new JMenu("|");
		s.setForeground(Color.GRAY);
		s.setEnabled(false);
		add(s);
	}
	
	private void appMenu() {
		
		JMenu menu = new JMenu("App");
		add(menu);
		
		JMenuItem exit = new JMenuItem("Exit");
		menu.add(exit);
	}
	
	private void actionMenu() {
		
		JMenu menu = new JMenu("Action");
		MainUI.registerJComp(menu, "actionMenu");
		add(menu);
		
		ActionListener al = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				JMenuItem jmi = (JMenuItem) e.getSource();
				String cmd = jmi.getActionCommand();
				PanelManager.change(cmd);
			}
		};
		

		ButtonGroup group = new ButtonGroup();
		
		JRadioButtonMenuItem listing = new JRadioButtonMenuItem("List");
		listing.setActionCommand(PanelManager.PANEL_LISTING);
		listing.addActionListener(al);
		group.add(listing);
		menu.add(listing);
		
		MainUI.registerJComp(listing, "actionListMenuItem");
		
		JRadioButtonMenuItem search = new JRadioButtonMenuItem("Search");
		search.setActionCommand(PanelManager.PANEL_SEARCH);
		search.addActionListener(al);
		group.add(search);
		menu.add(search);
		
		JRadioButtonMenuItem other = new JRadioButtonMenuItem("Other");
		other.setActionCommand(PanelManager.PANEL_OTHERS);
		other.addActionListener(al);
		group.add(other);
		menu.add(other);
	}
	
	private void storeMenu() {
		
		JMenu menu = new JMenu("Store");
		MainUI.registerJComp(menu, "storeMenu");
		add(menu);
		
		ActionListener al = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				
				JMenuItem jmi = (JMenuItem) e.getSource();
				int storeId = Integer.parseInt(jmi.getActionCommand());
				
				MainUI.registerJComp(jmi, "selectedRadioMenuStore");
				menu.setText("Store: " + Store.getById(storeId).getDescription());
			}
		};
		
		boolean first = true;

		for(Store store : Store.getAll()) {
			
			JMenuItem smenu = new JMenuItem(store.getDescription());
			smenu.setActionCommand(Integer.toString(store.getId()));
			smenu.addActionListener(al);
			menu.add(smenu);
			
			if (first) {
				first = false;
				smenu.doClick();
			}
		}
	}
	
	private void tokenMenu() {

		JMenu menu = new JMenu("Token");
		MainUI.registerJComp(menu, "tokenMenu");
		add(menu);
		
		List<KeySet> keySets = new ArrayList<>();
		
		try {
			keySets = KeySet.getAll();
		} catch (SQLException exc) {
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		

		
		ActionListener al = new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				
				JMenuItem jmi = (JMenuItem) e.getSource();
				
				int keysetId = Integer.parseInt(jmi.getActionCommand());
				KeySet.setActiveKeySet(keysetId);
				
				MainUI.registerJComp(jmi, "selectedRadioMenuToken");
				menu.setText("Token: " + KeySet.getActiveKeySet().getName());
			}
		};
		
		
		boolean first = true;
		
		for (Store str : Store.getAll()) {
			
			JMenu itm = new JMenu(str.getDescription());
			menu.add(itm);
			
			for (KeySet ks : keySets) {
				if (str.getId() == ks.getStore().getId()) {
					JMenuItem smenu = new JMenuItem(ks.getName());
					smenu.setActionCommand(Integer.toString(ks.getId()));
					smenu.addActionListener(al);
					itm.add(smenu);
					
					if (first) {
						first = false;
						smenu.doClick();
					}
				}
			}
		}
	}
	
}
