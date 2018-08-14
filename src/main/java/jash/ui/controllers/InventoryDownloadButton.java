package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import jash.inventory.InventoryDownload;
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
		
		InventoryDownload dl = new InventoryDownload(0);
		dl.addListener(this);
		dl.addListener((StatusProgressBar) MainUI.getJComp("statusProgressBar"));
		BThread.addExecService(dl);
	}

	@Override
	public void done() {
		
		JLog.info("Done!");
	}
}
