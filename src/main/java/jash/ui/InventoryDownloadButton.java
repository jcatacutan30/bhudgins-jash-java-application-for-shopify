package jash.ui;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import jash.JashException;
import jash.api.RequestListener;
import jash.api.Response;
import jash.inventory.Download;
import jash.logging.JLog;

public class InventoryDownloadButton extends JButton implements ActionListener, RequestListener{

	public InventoryDownloadButton(Container cont, int x, int y) {
		
		super("Download Inventory");
		MainUI.addJComp(cont, this, "inventoryDownloadButton", GBCHelper.create(x, y));
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		Download dl = new Download();
		dl.addListener(this);
		dl.start();
	}

	@Override
	public void response(Response response) {
		
		JLog.info("Done!");
	}

	@Override
	public void error(JashException exc) {
		
	}
}
