package jash.api.entity;

public class SVariant {

	private long id;
	private String name;
	private double price;
	private String sku;
	private String imageUrl;
	private long imageId;
	
	public SVariant(long i, String nme, double prc, String label, String url) {
		
		id = i;
		name = nme;
		price = prc;
		sku = label;
		imageUrl = url;
	}
	
	public void setImageId(long imgId) {
		imageId = imgId;
	}
	
	public long getId() {
		return id;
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
	
	public long getImageId() {
		return imageId;
	}

	@Override
	public String toString() {
		return "SProductVariant [name=" + name + ", price=" + price + ", sku=" + sku + "]";
	}
}
