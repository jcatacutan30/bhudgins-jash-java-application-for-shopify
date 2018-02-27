package jash.ui.tables;

public class SearchResultTableItem {
	
	private long id;
	private String label;
	private String title;
	
	public SearchResultTableItem(long m, String l, String t) {
		
		id = m;
		label = l;
		title = t;
	}
	
	public long getID() {
		return id;
	}
	
	public String getLabel() {
		return label;
	}
	
	public String getTitle() {
		return title;
	}
}
