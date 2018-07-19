package jash.ui.containers;

import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;
import jash.ui.tables.SearchResultTable;

public class PanelManager {
	
	public static final String PANEL_LISTING = "Listing";
	public static final String PANEL_SEARCH = "Search";
	public static final String PANEL_OTHERS = "Others";

	public static void change (String panel) {
		
		if (panel.equals(PANEL_LISTING))
			toggleListing(true);
		
		else if (panel.equals(PANEL_SEARCH))
			toggleSearch(true);
		
		else if (panel.equals(PANEL_OTHERS))
			toggleOthers(true);
	}
	
	private static void toggleListing(Boolean show) {

		if (show) {
			
			toggleSearch(false);
			toggleOthers(false);
			
			new ListingOptionsPanel(MainUI.getJComp("optionsPanel"));
			new ListingLogTable(MainUI.getJComp("logPanel"));
		}
		else {

			if (MainUI.jCompExist("listingOptionsPanel"))
				MainUI.remove("listingOptionsPanel");

			if (MainUI.jCompExist("listingPanel"))
				MainUI.remove("listingLogTable");

			if (MainUI.jCompExist("listingLogTableScroller"))
				MainUI.remove("listingLogTableScroller");
		}
	}

	private static void toggleSearch(Boolean show) {
		
		if (show) {
			
			toggleListing(false);
			toggleOthers(false);
			
			new SearchOptionsPanel(MainUI.getJComp("optionsPanel"));
			new SearchResultTable(MainUI.getJComp("logPanel"));
		}
		else {
			
			if (MainUI.jCompExist("searchPanel"))
				MainUI.remove("searchPanel");

			if (MainUI.jCompExist("searchResultTable"))
				MainUI.remove("searchResultTable");
			
			if (MainUI.jCompExist("searchResultTableScroller"))
				MainUI.remove("searchResultTableScroller");

			if (MainUI.jCompExist("searchOptionsPanel"))
				MainUI.remove("searchOptionsPanel");
		}
	}
	
	private static void toggleOthers(Boolean show) {
		
		if (show) {
			
			toggleListing(false);
			toggleSearch(false);
			
			new OthersPanel(MainUI.getJComp("optionsPanel"));
		}
		else {

			if (MainUI.jCompExist("othersPanel"))
				MainUI.remove("othersPanel");
		}
	}
}
