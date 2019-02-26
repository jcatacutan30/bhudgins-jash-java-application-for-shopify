package jash.ui.containers;

import jash.logic.Pages;
import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;
import jash.ui.tables.PagesSearchTable;
import jash.ui.tables.SearchResultTable;

public class PanelManager {
	
	public static final String PANEL_LISTING = "Listing";
	public static final String PANEL_SEARCH = "Search";
	public static final String PANEL_PAGES = "Pages";
	public static final String PANEL_OTHERS = "Others";
	
	public static String activePanel = "Bob";

	public static void change (String panel) {
		
		if (activePanel.equals(panel))
			return;
		
		if (panel.equals(PANEL_LISTING))
			toggleListing(true);
		
		else if (panel.equals(PANEL_SEARCH))
			toggleSearch(true);
		
		else if (panel.equals(PANEL_PAGES))
			togglePages(true);
		
		else if (panel.equals(PANEL_OTHERS))
			toggleOthers(true);
	}
	
	public static String getActivePanel() {
		return activePanel;
	}
	
	private static void toggleListing(Boolean show) {

		if (show) {
			
			toggleSearch(false);
			togglePages(false);
			toggleOthers(false);

			new ListingLogTable(MainUI.getJComp("logPanel"));
			new ListingOptionsPanel(MainUI.getJComp("controlPanel"));
			
			activePanel = PANEL_LISTING;
			return;
		}

		MainUI.removeIfExisting("listingOptionsPanel");
		MainUI.removeIfExisting("listingLogTable");
		MainUI.removeIfExisting("listingLogTableScroller");
	}

	private static void toggleSearch(Boolean show) {
		
		if (show) {
			
			toggleListing(false);
			togglePages(false);
			toggleOthers(false);

			new SearchResultTable(MainUI.getJComp("logPanel"));
			new SearchOptionsPanel(MainUI.getJComp("controlPanel"));
			
			activePanel = PANEL_SEARCH;
			return;
		}
		
		MainUI.removeIfExisting("searchPanel");
		MainUI.removeIfExisting("searchResultTable");
		MainUI.removeIfExisting("searchResultTableScroller");
		MainUI.removeIfExisting("searchOptionsPanel");
		MainUI.removeIfExisting("searchPaginationPanel");
	}
	
	private static void togglePages(Boolean show) {
		
		if (show) {
			
			toggleListing(false);
			toggleSearch(false);
			toggleOthers(false);
			
			new PagesSearchTable(MainUI.getJComp("logPanel"));
			new PagesOptionsPanel(MainUI.getJComp("controlPanel"));
			Pages.setEnabled(true);

			activePanel = PANEL_PAGES;
			
			return;
			
		}

		MainUI.removeIfExisting("pagesPaginationPanel");
		MainUI.removeIfExisting("pagesSearchTable");
		MainUI.removeIfExisting("pagesSearchTableScroller");
		MainUI.removeIfExisting("pagesOptionsPanel");
	}
	
	private static void toggleOthers(Boolean show) {
		
		if (show) {
			
			toggleListing(false);
			toggleSearch(false);
			togglePages(false);
			
			new OthersPanel(MainUI.getJComp("controlPanel"));
			
			activePanel = PANEL_OTHERS;
			return;
		}

		MainUI.removeIfExisting("othersPanel");
	}
}
