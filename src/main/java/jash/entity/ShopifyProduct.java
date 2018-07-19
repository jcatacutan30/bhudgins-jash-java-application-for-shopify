package jash.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

public class ShopifyProduct {
	
	private String title;
	private String bodyHtml;
	private String vendor = "Ecell Global";
	private String productType;
	private List<String> images = new ArrayList<>();

	private List<ShopifyVariant> variants = new ArrayList<>();
	private Map<Integer, Long> imageIds = new HashMap<>();
	private Map<String, String> metafields = new HashMap<>();

	private String variantLabel;
	private Long productId = 0L;
	private String handle;
	
	private int storeId;
	
	private AtomicInteger updatedVariantCount = new AtomicInteger(0);
	private AtomicInteger retries = new AtomicInteger(0);
	private AtomicInteger status;
	
	public static final int STATUS_PENDING = 0;
	public static final int STATUS_ONGOING = 1;
	public static final int STATUS_DONE = 2;

	public ShopifyProduct(String vLabel, String ttl, String html, String prod, int sId) {
		
		variantLabel = vLabel;
		title = ttl;
		bodyHtml = html;
		productType = prod;
		storeId = sId;
		
		status = new AtomicInteger(STATUS_PENDING);
	}
	
	public void setVariantImageId(String sku, Long vid, Long iid) {
		
		for (ShopifyVariant shopVar : variants) {
			if (shopVar.getLabel().equals(sku)) {
				shopVar.setVariantId(vid);
				shopVar.setImageId(iid);
				break;
			}
		}
	}
	
	public void addMeta(String key, String value) {
		
		metafields.put(key, value);
	}
	
	public void addVariant(ShopifyVariant shopVar) {
		try {
			variants.add(shopVar);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
	
	public void addImage(String url) {
		images.add(url);
	}
	
	public int getRetries() {
		return retries.get();
	}
	
	public void incrementRetries() {
		retries.incrementAndGet();
	}
	
	public void addImageId(Long id) {
		imageIds.put(imageIds.size(), id);
	}
	
	public Map<String, String> getMeta() {
		return metafields;
	}
	
	public String getHandle() {
		return handle;
	}
	
	public Map<Integer, Long> getImageIds() {
		return imageIds;
	}
	
	public void setHandle(String h) {
		handle = h;
	}

	public String getVariantLabel() {
		return variantLabel;
	}
	
	public Long getProductId() {
		return productId;
	}
	
	public int getStoreId() {
		return storeId;
	}
	
	public void setProductId(Long id) {
		
		productId = id;
		
		for (ShopifyVariant shopVar : variants)
			shopVar.setProductId(id);
	}
	
	public int getStatus() {
		return status.get();
	}
	
	public void setStatus(int stats) {
		status.set(stats);
	}
	
	public String getTitle() {
		return title;
	}

	public String getBodyHtml() {
		return bodyHtml;
	}

	public String getVendor() {
		return vendor;
	}

	public String getProductType() {
		return productType;
	}
	
	public List<ShopifyVariant> getVariants() {
		return variants;
	}
	
	public List<String> getImages() {
		return images;
	}
	
	public Integer getUpdatedVariantCount() {
		return updatedVariantCount.get();
	}
}
