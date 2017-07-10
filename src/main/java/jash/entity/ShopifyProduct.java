package jash.entity;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import jash.api.entity.SProduct;
import jash.api.entity.SVariant;
import jash.logging.JLog;

public class ShopifyProduct {
	
	private String title;
	private String bodyHtml;
	private String vendor;
	private String productType;
	private List<String> images;

	private List<ShopifyVariant> variants;
	private Map<Integer, Long> variantIds = new HashMap<>();
	private Map<Integer, Long> imageIds = new HashMap<>();

	private String variantLabel;
	private Long productId;
	private String handle;
	
	private AtomicInteger variantCount = new AtomicInteger(0);
	private AtomicInteger updatedVariantCount = new AtomicInteger(0);
	
	private AtomicInteger status;
	
	public static final int STATUS_PENDING = 0;
	public static final int STATUS_ONGOING = 1;
	public static final int STATUS_DONE = 2;

	public ShopifyProduct(String vLabel, String ttl, String html, String ven, String prod, List<ShopifyVariant> vrts, List<String> imgs) {
		
		variantLabel = vLabel;
		title = ttl;
		bodyHtml = html;
		vendor = ven;
		productType = prod;

		variants = vrts;
		variantCount.set(variants.size());
		images = imgs;
		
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
	
	
	
	public void addImageId(Long id) {
		imageIds.put(imageIds.size(), id);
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

	public Integer getVariantCount() {
		return variantCount.get();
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
