package jash.api;

public enum ApiAction {
	
	PRODUCTS_GETALL(Api.PRODUCTS,  "Products - Get All"),
	PRODUCTS_CREATE(Api.PRODUCTS, "Products - Create"),
	PRODUCT_DELETE(Api.PRODUCTS, "Product - Delete"),
	VARIANTS_UPDATE(Api.VARIANTS, "Variants - Update"),
	SMART_COLLECTION_CREATE(Api.SMART_COLLECTION, "SmartCollection - Create");
	
	public final Api api;
	private final String value;
	
	ApiAction(Api a, String v) {
		api = a;
		value = v;
	}
	
	@Override
	public String toString() {
		return value;
	}
}
