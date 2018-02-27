package jash.api.entity;

import java.util.ArrayList;
import java.util.List;

public class SSmartCollection {
	
	private String title;
	private String body;
	private List<String[]> rules = new ArrayList<String[]>();
	
	public static final String RELATION_STARTS_WITH = "starts_with";
	public static final String RELATION_ENDS_WITH = "ends_with";
	public static final String RELATION_CONTAINS = "contains";
	
	public SSmartCollection(String t) {
		
		title = t;
		body = "<h1 style=\"display:none\">WWE World Wrestling Entertainment " + title + " - Cell phone / Tablet accessories, back cases, covers and skins.</h1>";
	}
	
	public void addRule(String relation, String condition) {
		
		rules.add(new String[] {relation, condition});
	}

	public String getTitle() {
		return title;
	}
	
	public String getBody() {
		return body;
	}

	public List<String[]> getRules() {
		return rules;
	}
}
