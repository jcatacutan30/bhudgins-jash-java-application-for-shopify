package jash.ui;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.ButtonGroup;
import javax.swing.JCheckBoxMenuItem;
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
		actionMenu();
		tokenMenu();
	}
	
	private void appMenu() {
		
		JMenu menu = new JMenu("App");
		add(menu);
		
		JMenuItem exit = new JMenuItem("Exit");
		menu.add(exit);
	}
	
	private void actionMenu() {
		
		JMenu menu = new JMenu("Action");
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
		
		JRadioButtonMenuItem revision = new JRadioButtonMenuItem("Revise");
		revision.setActionCommand(PanelManager.PANEL_REVISION);
		revision.addActionListener(al);
		group.add(revision);
		menu.add(revision);
		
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
	
	private void tokenMenu() {

		JMenu menu = new JMenu("Token");
		add(menu);
		
		List<KeySet> keySets = new ArrayList<>();
		
		try {
			keySets = KeySet.getAll();
		} catch (SQLException exc) {
			JLog.error(exc.getMessage());
			JLog.printStackTrace(exc);
		}
		
		
		ButtonGroup group = new ButtonGroup();
		
		for (Store str : Store.getAll()) {
			
			JMenu itm = new JMenu(str.getDescription());
			menu.add(itm);
			
			for (KeySet ks : keySets) {
				if (str.getId() == ks.getStore().getId()) {
					JRadioButtonMenuItem smenu = new JRadioButtonMenuItem(ks.getName());
					group.add(smenu);
					itm.add(smenu);
				}
			}
		}
	}
}
