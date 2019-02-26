package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import jash.api.RequestListener;
import jash.api.Response;
import jash.collections.CreatePhoneCollections;
import jash.helpers.JashException;
import hudgins.bobby.logging.JLog;
import jash.ui.MainUI;

public class CreatePhoneCollectionsButton extends JButton implements ActionListener, RequestListener {

	private static final long serialVersionUID = 1168045325046085359L;

	public CreatePhoneCollectionsButton(Container parent) {
		
		super("Create Phone Collections");
		MainUI.addJComp(parent, this, "createPhoneCollectionsButton", new GBC(0, 1));
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		CreatePhoneCollections.Start();
	}

	@Override
	public void response(Response response) {
		
		JLog.info("Done!");
	}
	
	@Override 
	public void statusUpdate(Object obj, String status) {
		
	}

	@Override
	public void requestError(JashException exc, Object parameter) {
		
	}
}
