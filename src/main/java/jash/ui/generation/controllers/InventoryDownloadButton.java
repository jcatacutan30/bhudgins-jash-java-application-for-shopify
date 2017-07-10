package jash.ui.generation.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import jash.api.RequestListener;
import jash.api.Response;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import jash.inventory.Download;
import jash.logging.JLog;
import jash.ui.generation.GenerationUI;
import jash.ui.helpers.GBCHelper;

public class InventoryDownloadButton extends JButton implements ActionListener, RequestListener{

	public InventoryDownloadButton(Container cont, int x, int y) {
		
		super("Download Inventory");
		GenerationUI.addJComp(cont, this, "inventoryDownloadButton", GBCHelper.create(x, y));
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
