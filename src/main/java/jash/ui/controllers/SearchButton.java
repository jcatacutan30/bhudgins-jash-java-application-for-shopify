package jash.ui.controllers;

import java.awt.Container;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JButton;

import hudgins.bobby.UI.GBC;
import hudgins.bobby.logging.JLog;
import jash.api.AdminProducts;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.api.entity.SProduct;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import jash.ui.MainUI;
import jash.ui.tables.SearchResultTable;
import jash.ui.tables.SearchResultTableItem;

public class SearchButton extends JButton implements ActionListener, RequestListener {
	
	private static final long serialVersionUID = 2616972406855328296L;

	public SearchButton(Container parent) {
		
		super("Search");
		addActionListener(this);

		GBC c = new GBC(3, 0);
		
		MainUI.addJComp(parent, this, "searchButton", c);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		
		setEnabled(false);
		((SearchTextField) MainUI.getJComp("searchTextField")).setEnabled(false);
		((ActionComboBox) MainUI.getJComp("actionComboBox")).setEnabled(false);
		
		String search = ((SearchTextField) MainUI.getJComp("searchTextField")).getText();
		JLog.info("Searching for \"" + search + "\". Please wait...");

		Map<String, String> params = new HashMap<>();
		params.put("title", search);
		
		AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_GETALL, 1, params);
		req.addListener(this);
		JashThreading.service.submit(req);
	}

	@Override
	public void response(Response response) {

		SearchResultTable srt = (SearchResultTable) MainUI.getJComp("searchResultTable");
		srt.clear();
		
		@SuppressWarnings("unchecked")
		Map<String, SProduct> products = (Map<String, SProduct>) response.data.get("products");
		
		for (SProduct product : products.values()) {
			JLog.debug(product.getTitle());
			
			String sku = "-";
			
			if (product.getVariants().size() > 0) {
				sku = product.getVariants().get(0).getSku();
				int lastDash = sku.lastIndexOf("-") + 1;
				sku = sku.substring(0, lastDash);
			}
			
			srt.addRecord(new SearchResultTableItem(product.getId(), sku, product.getTitle()));
		}
		
		if (products.values().size() == 0)
			JLog.info("No Result");
		else
			JLog.info(products.size() + " result");
		
		
		setEnabled(true);
		((SearchTextField) MainUI.getJComp("searchTextField")).setEnabled(true);
		((ActionComboBox) MainUI.getJComp("actionComboBox")).setEnabled(true);
		
		srt.fireTableChanged();
	}

	@Override
	public void statusUpdate(Object object, String status) {
		
		JLog.debug(status);
	}

	@Override
	public void error(JashException exc, Object parameter) {
		
		JLog.error(exc.getMessage());
	}

}
