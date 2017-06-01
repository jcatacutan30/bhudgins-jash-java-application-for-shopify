package jash.api;

public enum ApiCategory {
	
	ADMIN("admin");
	
	private final String value;
	ApiCategory(final String val) {
		value = val;
	}
	
	@Override
	public String toString() {
		return value;
	}
}
