package jash.api;

public enum Api {
	
	PRODUCTS(ApiCategory.ADMIN, "products"),
	SMART_COLLECTION(ApiCategory.ADMIN, "smart_collections"),
	VARIANTS(ApiCategory.ADMIN, "variants"),
	PAGES(ApiCategory.ADMIN, "pages"),
	METAFIELDS(ApiCategory.ADMIN, "metafields");
	
	public ApiCategory category;
	private final String value;
	
	Api(final ApiCategory cat, final String val) {
		category = cat;
		value = val;
	}
	
	@Override
	public String toString() {
		return value;
	}
}
