package jash.ui.controllers;

import java.awt.Component;
import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.concurrent.Callable;

import javax.swing.JButton;
import javax.swing.JOptionPane;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.logic.StoreMetafieldsCreation;
import jash.model.KeySet;
import jash.ui.MainUI;

public class UpdateStoreMetafieldsButton extends JButton implements ActionListener, IBProgressMonitor {

	private static final long serialVersionUID = -4385462652997498227L;

	public UpdateStoreMetafieldsButton(Container parent) {
		
		super("Update Store Translations");
		MainUI.addJComp(parent, this, "updateStoreMetafieldsButton", new GBC(0, 2));
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		if (KeySet.getActiveKeySet() == null) {
			MainUI.showMessage("Token", "Please select a token to use", JOptionPane.ERROR_MESSAGE);
			return;
		}
		
		for (Component comp : MainUI.getJComp("othersPanel").getComponents())
			comp.setEnabled(false);

		BProgressMonitor bpm = new BProgressMonitor();
		bpm.addListener(this);
		bpm.addListener((StatusProgressBar) MainUI.getJComp("statusProgressBar"));
		
		StoreMetafieldsCreation.setProgressMonitor(bpm);
		
		BThread.addCompService(new Callable<Object>() {
			@Override
			public Object call() throws Exception {
				StoreMetafieldsCreation.update();
				return null;
			}
		});
	}

	@Override
	public void progressed(int pro, int totPro) {}

	@Override
	public void done() {
		for (Component comp : MainUI.getJComp("othersPanel").getComponents())
			comp.setEnabled(true);
		
		MainUI.showMessage("Completed", "Shop metafields have been updated",
				JOptionPane.INFORMATION_MESSAGE);
	}
}
