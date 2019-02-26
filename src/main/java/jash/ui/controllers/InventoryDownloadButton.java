package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import jash.logic.InventoryDownload;
import jash.model.KeySet;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BProgressMonitor;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.ui.MainUI;

public class InventoryDownloadButton extends JButton implements ActionListener, IBProgressMonitor{

	private static final long serialVersionUID = 5882635400381467536L;

	public InventoryDownloadButton(Container parent) {
		
		super("Download Inventory");
		MainUI.addJComp(parent, this, "inventoryDownloadButton", new GBC());
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {

		MainUI.getJComp("tokenMenu").setEnabled(false);
		MainUI.getJComp("actionMenu").setEnabled(false);
		MainUI.getJComp("inventoryDownloadButton").setEnabled(false);
		MainUI.getJComp("createPhoneCollectionsButton").setEnabled(false);
		
		int storeId = KeySet.getActiveKeySet().getStoreId();
		
		BProgressMonitor bpm = new BProgressMonitor();
		bpm.addListener(this);
		bpm.addListener((StatusProgressBar) MainUI.getJComp("statusProgressBar"));
		
		InventoryDownload.setProgressMonitor(bpm);
		InventoryDownload dl = new InventoryDownload(storeId);
		
		BThread.addExecService(dl);
	}

	@Override
	public void done() {

		MainUI.getJComp("tokenMenu").setEnabled(true);
		MainUI.getJComp("actionMenu").setEnabled(true);
		MainUI.getJComp("inventoryDownloadButton").setEnabled(true);
		MainUI.getJComp("createPhoneCollectionsButton").setEnabled(true);
		
		JLog.info("Done!");
	}

	@Override
	public void progressed(int pro, int totPro) { }
}
