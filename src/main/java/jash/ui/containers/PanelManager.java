package jash.ui.containers;

import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;
import jash.ui.tables.SearchResultTable;

public class PanelManager {
	
	public static final String PANEL_LISTING = "Listing";
	public static final String PANEL_SEARCH = "Search";
	public static final String PANEL_OTHERS = "Others";
	
	public static String activePanel = "Bob";

	public static void change (String panel) {
		
		if (activePanel.equals(panel))
			return;
		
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
			toggleOthers(false);

			new SearchResultTable(MainUI.getJComp("logPanel"));
			new SearchOptionsPanel(MainUI.getJComp("controlPanel"));

			MainUI.getJComp("storeMenu").setVisible(true);
			MainUI.getJComp("tokenMenu").setVisible(false);
			
			activePanel = PANEL_SEARCH;
			return;
		}

		MainUI.getJComp("storeMenu").setVisible(false);
		MainUI.getJComp("tokenMenu").setVisible(true);
		
		MainUI.removeIfExisting("searchPanel");
		MainUI.removeIfExisting("searchResultTable");
		MainUI.removeIfExisting("searchResultTableScroller");
		MainUI.removeIfExisting("searchOptionsPanel");
		MainUI.removeIfExisting("searchPaginationPanel");
	}
	
	private static void toggleOthers(Boolean show) {
		
		if (show) {
			
			toggleListing(false);
			toggleSearch(false);
			
			new OthersPanel(MainUI.getJComp("controlPanel"));
			
			activePanel = PANEL_OTHERS;
			return;
		}

		MainUI.removeIfExisting("othersPanel");
	}
}
