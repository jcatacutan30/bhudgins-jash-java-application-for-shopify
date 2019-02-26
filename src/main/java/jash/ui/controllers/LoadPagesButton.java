package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Iterator;
import java.util.concurrent.Callable;
import java.util.concurrent.Future;

import javax.swing.JButton;
import javax.swing.JOptionPane;

import com.fasterxml.jackson.databind.JsonNode;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import jash.api.AdminPages;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.helpers.JashException;
import jash.logic.Pages;
import jash.model.KeySet;
import jash.ui.MainUI;
import jash.ui.tables.PagesSearchTable;
import jash.ui.tables.PagesSearchTableModel;

public class LoadPagesButton extends JButton implements ActionListener {

	private static final long serialVersionUID = 1977546920347578342L;
	
	Future<Object> callFuture;

	public LoadPagesButton(Container parent) {

		super("Reload Pages");
		
		GBC gbc = new GBC()
			.setWeight(1, 0)
			.setFill(GBC.NONE)
			.setAnchor(GBC.EAST);
		
		MainUI.addJComp(parent, this,
			"loadPagesButton", gbc);
		
		addActionListener(this);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		Pages.reload();
	}
}
