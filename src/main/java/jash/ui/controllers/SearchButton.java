package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.Map;
import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;
import hudgins.bobby.process.IBProgressMonitor;
import jash.api.entity.SProduct;
import jash.logic.ProductsGetter;
import jash.ui.MainUI;
import jash.ui.tables.SearchResultTable;

public class SearchButton extends JButton implements IBProgressMonitor, ActionListener {
	
	private static final long serialVersionUID = 2616972406855328296L;

	public SearchButton(Container parent) {
		
		super("Search");
		setEnabled(false);
		
		addActionListener(this);
		
		MainUI.addJComp(parent, this, "searchButton", new GBC(1, 0));
	}

	private void countAll(String query) {
		
		IBProgressMonitor ibpm = new IBProgressMonitor() {
			@Override
			public void done(Object object) {
				JLog.info("Total Result: " + object.toString());
			}
		};

		ProductsGetter prdget = new ProductsGetter(query, true);
		prdget.addListener(ibpm);
		BThread.addCompService(prdget);
	}
	
	@Override
	public void actionPerformed(ActionEvent e) {
		
		setEnabled(false);
		((SearchTextField) MainUI.getJComp("searchTextField")).setEnabled(false);
		((ActionComboBox) MainUI.getJComp("actionComboBox")).setEnabled(false);

		SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
		srt.clear();
		
		String search = ((SearchTextField) MainUI.getJComp("searchTextField")).getText();
		JLog.info("Please wait while I search for \"" + search + "\"");
		
		countAll(search);
		
		ProductsGetter prdget = new ProductsGetter(search);
		prdget.addListener(this);
		BThread.addCompService(prdget);
	}

	@Override
	public void done(Object object) {
		
		SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
		
		@SuppressWarnings("unchecked")
		Map<String, SProduct> products = (Map<String, SProduct>) object;
		
		for (SProduct product : products.values())
			srt.addRecord(product);
		
		if (products.values().size() == 0) {
			
			JLog.info("No Result");
		}
		else {

			srt.fireTableChanged();
			JLog.info(products.size() + " result");
		}

		setEnabled(true);
		((SearchTextField) MainUI.getJComp("searchTextField")).setEnabled(true);
		((ActionComboBox) MainUI.getJComp("actionComboBox")).setEnabled(true);
	}

}
