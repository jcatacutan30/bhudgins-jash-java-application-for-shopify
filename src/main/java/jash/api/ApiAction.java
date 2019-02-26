package jash.api;

public enum ApiAction {
	
	PRODUCTS_GETALL(Api.PRODUCTS,  "Products - Get All"),
	PRODUCTS_CREATE(Api.PRODUCTS, "Products - Create"),
	PRODUCTS_UPDATE(Api.PRODUCTS, "Products - Update"),
	PRODUCT_DELETE(Api.PRODUCTS, "Product - Delete"),
	
	PRODUCT_METAFIELDS_GETALL(Api.PRODUCTS, "Product Metafields - Get All"),
	PRODUCT_METAFIELDS_DELETE(Api.PRODUCTS, "Product Metafields - Delete"),
	
	VARIANTS_UPDATE(Api.VARIANTS, "Variants - Update"),
	
	PAGES_GETALL(Api.PAGES, "Pages - Get All"),
	PAGES_UPDATE(Api.PAGES, "Pages - Update"),
	
	PAGE_METAFIELDS_GETALL(Api.PAGES, "Page Metafields - Get All"),
	
	METAFIELDS_CREATE(Api.METAFIELDS, "Metafields - Create"),
	METAFIELDS_GETALL(Api.METAFIELDS, "Metafields - Get All"),
	METAFIELDS_DELETE(Api.METAFIELDS, "Metafields - Delete"),
	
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
