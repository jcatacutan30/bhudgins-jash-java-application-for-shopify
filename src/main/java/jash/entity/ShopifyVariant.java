package jash.entity;

import java.util.HashMap;
import java.util.Map;

public class ShopifyVariant implements MetafieldProperty {
	
	private Long productId;
	private Long imageId;
	private Long variantId;
	private int status;
	
	private int designId;
	
	private String name;
	private Double price;
	private String label;
	private String imageUrl;
	
	private ShopifyProduct shopifyProduct;
	
	public static final int STATUS_PENDING = 0;
	public static final int STATUS_ONGOING = 1;
	public static final int STATUS_DONE = 2;

	public ShopifyVariant(int dId, double prc, String lbl, String url) {
		
		designId = dId;
		price = prc;
		label = lbl;
		imageUrl = url;
		
		status = STATUS_PENDING;
	}
	
	public void setName(String nme) {
		name = nme;
	}
	
	public String getName() {
		return name;
	}
	
	public Double getPrice() {
		return price;
	}
	
	public String getLabel() {
		return label; 
	}
	
	public String getImageUrl() {
		return imageUrl;
	}

	public int getStatus() {
		return status;
	}
	
	public void setProduct(ShopifyProduct shopProd) {
		shopifyProduct = shopProd;
	}
	
	public ShopifyProduct getProduct() {
		return shopifyProduct;
	}

	public void setStatus(int status) {
		this.status = status;
	}

	public Long getProductId() {
		return productId;
	}
	
	public void setProductId(Long id) {
		productId = id;
	}
	
	public void setImageId(Long id) {
		imageId = id;
	}
	
	public Long getImageId() {
		return imageId;
	}
	
	public Long getVariantId() {
		return variantId;
	}
	
	public void setVariantId(Long id) {
		variantId = id;
	}
	
	public int getDesignId() {
		return designId;
	}

	private Map<String, Map<String, String>> metas = new HashMap<>();
	@Override
	public Map<String, Map<String, String>> getMeta() {
		return metas;
	}
}
