package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import jash.api.RequestListener;
import jash.api.Response;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import jash.inventory.Download;
import hudgins.bobby.logging.JLog;
import jash.ui.MainUI;

public class InventoryDownloadButton extends JButton implements ActionListener, RequestListener{

	private static final long serialVersionUID = 5882635400381467536L;

	public InventoryDownloadButton(Container parent) {
		
		super("Download Inventory");
		MainUI.addJComp(parent, this, "inventoryDownloadButton", new GBC());
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		Download dl = new Download();
		dl.addListener(this);
		JashThreading.service.submit(dl);
	}

	@Override
	public void response(Response response) {
		
		JLog.info("Done!");
	}
	
	@Override 
	public void statusUpdate(Object obj, String status) {
		
	}

	@Override
	public void error(JashException exc, Object parameter) {
		
	}
}
