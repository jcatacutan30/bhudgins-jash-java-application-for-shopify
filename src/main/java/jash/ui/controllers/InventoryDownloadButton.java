package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.data.BProp;
import jash.inventory.InventoryDownload;
import jash.logic.ProductsGetter;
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
		
		InventoryDownload dl = new InventoryDownload(1227);
		dl.addListener(this);
		dl.addListener((StatusProgressBar) MainUI.getJComp("statusProgressBar"));
		BThread.addExecService(dl);
		
		ProductsGetter pg = new ProductsGetter("", true);
		pg.addListener(new IBProgressMonitor() {
			@Override
			public void done(Object object) {
				
				double totalPages = Integer.parseInt(object.toString()) / Integer.parseInt(BProp.get("productGetAllLimit"));
				dl.setTotalCount((int) Math.ceil(totalPages));
			}
		});
		BThread.addExecService(pg);
	}

	@Override
	public void done() {
		
		JLog.info("Done!");
	}
}
