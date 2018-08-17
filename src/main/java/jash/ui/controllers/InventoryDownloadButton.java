package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;
import javax.swing.JComboBox;

import hudgins.bobby.UI.GBC;
import jash.inventory.InventoryDownload;
import jash.model.KeySet;
import hudgins.bobby.logging.JLog;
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

		@SuppressWarnings("unchecked")
		JComboBox<KeySet> kscb = (JComboBox<KeySet>) MainUI.getJComp("keySetsComboBox");
		
		MainUI.getJComp("actionComboBox").setEnabled(false);
		MainUI.getJComp("inventoryDownloadButton").setEnabled(false);
		MainUI.getJComp("createPhoneCollectionsButton").setEnabled(false);
		kscb.setEnabled(false);
		
		int storeId = ((KeySet) kscb.getSelectedItem()).getStoreId();
		
		InventoryDownload dl = new InventoryDownload(storeId);
		dl.addListener(this);
		dl.addListener((StatusProgressBar) MainUI.getJComp("statusProgressBar"));
		BThread.addExecService(dl);
	}

	@Override
	public void done() {

		MainUI.getJComp("actionComboBox").setEnabled(true);
		MainUI.getJComp("keySetsComboBox").setEnabled(true);
		MainUI.getJComp("inventoryDownloadButton").setEnabled(true);
		MainUI.getJComp("createPhoneCollectionsButton").setEnabled(true);
		
		JLog.info("Done!");
	}
}
