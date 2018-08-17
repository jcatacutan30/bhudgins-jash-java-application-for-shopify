package jash.ui.containers;

import jash.ui.MainUI;
import jash.ui.tables.ListingLogTable;
import jash.ui.tables.RevisionResultTable;
import jash.ui.tables.SearchResultTable;

public class PanelManager {
	
	public static final String PANEL_LISTING = "Listing";
	public static final String PANEL_REVISION = "Revision";
	public static final String PANEL_SEARCH = "Search";
	public static final String PANEL_OTHERS = "Others";

	public static void change (String panel) {
		
		if (panel.equals(PANEL_LISTING))
			toggleListing(true);
		
		else if (panel.equals(PANEL_REVISION))
			toggleRevision(true);
		
		else if (panel.equals(PANEL_SEARCH))
			toggleSearch(true);
		
		else if (panel.equals(PANEL_OTHERS))
			toggleOthers(true);
	}
	
	private static void toggleListing(Boolean show) {

		if (show) {
			
			toggleSearch(false);
			toggleRevision(false);
			toggleOthers(false);
			
			new ListingOptionsPanel(MainUI.getJComp("controlPanel"));
			new ListingLogTable(MainUI.getJComp("logPanel"));
			
			return;
		}

		MainUI.removeIfExisting("listingOptionsPanel");
		MainUI.removeIfExisting("listingLogTable");
		MainUI.removeIfExisting("listingLogTableScroller");
	}
	
	private static void toggleRevision(Boolean show) {
		
		if (show) {
			
			toggleListing(false);
			toggleSearch(false);
			toggleOthers(false);
			
			new RevisionOptionsPanel(MainUI.getJComp("controlPanel"));
			new RevisionResultTable(MainUI.getJComp("logPanel"));
			
			return;
		}
		
		MainUI.removeIfExisting("revisionOptionsPanel");
		MainUI.removeIfExisting("revisionResultTable");
		MainUI.removeIfExisting("revisionResultTableScroller");
	}

	private static void toggleSearch(Boolean show) {
		
		if (show) {
			
			toggleListing(false);
			toggleRevision(false);
			toggleOthers(false);
			
			new SearchOptionsPanel(MainUI.getJComp("controlPanel"));
			new SearchResultTable(MainUI.getJComp("logPanel"));
			
			return;
		}
		
		MainUI.removeIfExisting("searchPanel");
		MainUI.removeIfExisting("searchResultTable");
		MainUI.removeIfExisting("searchResultTableScroller");
		MainUI.removeIfExisting("searchOptionsPanel");
	}
	
	private static void toggleOthers(Boolean show) {
		
		if (show) {
			
			toggleListing(false);
			toggleRevision(false);
			toggleSearch(false);
			
			new OthersPanel(MainUI.getJComp("controlPanel"));
			
			return;
		}

		MainUI.removeIfExisting("othersPanel");
	}
}
