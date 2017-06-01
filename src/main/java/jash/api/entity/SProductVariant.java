package jash.api.entity;

public class SProductVariant {

	private String name;
	private double price;
	private String sku;
	private String imageUrl;
	private long imageId;
	
	public SProductVariant(String nme, double prc, String label, String url) {
		
		name = nme;
		price = prc;
		sku = label;
		imageUrl = url;
	}
	
	public void setImageId(long imgId) {
		imageId = imgId;
	}

	public String getName() {
		return name;
	}

	public double getPrice() {
		return price;
	}

	public String getSku() {
		return sku;
	}
	
	public String getImageUrl() {
		return imageUrl;
	}

	@Override
	public String toString() {
		return "SProductVariant [name=" + name + ", price=" + price + ", sku=" + sku + "]";
	}
}
