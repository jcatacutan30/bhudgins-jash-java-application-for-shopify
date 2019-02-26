package jash.api.entity;

import java.util.ArrayList;
import java.util.List;

import jash.entity.ShopifyProduct;
import jash.entity.ShopifyVariant;

public class SProduct {
	
	private long id;
	private String title;
	private String bodyHtml;
	private String vendor;
	private String productType;
	private String parentSku;
	private String handle;
	private List<SVariant> variants;
	private List<String> images;
	
	public SProduct(long i, String t, String b, String v, String p, String h, List<SVariant> va, List<String> imgs) {
		
		id = i;
		title = t;
		bodyHtml = b;
		vendor = v;
		productType = p;
		handle = h;
		variants = va;
		images = imgs;
		setParentSku();
	}
	
	private void setParentSku() {

		if (variants.size() > 0) {
			parentSku = variants.get(0).getSku();
			int lastDash = parentSku.lastIndexOf("-") + 1;
			parentSku = parentSku.substring(0, lastDash);
		}
	}
	
	public String getParentSku() {
		return parentSku;
	}

	public long getId() {
		return id;
	}
	
	public String getHandle() {
		return handle;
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
	
	public List<SVariant> getVariants() {
		return variants;
	}
	
	public List<String> getImages() {
		return images;
	}

	@Override
	public String toString() {
		return "SProduct [id=" + id + ", title=" + title + ", bodyHtml=" + bodyHtml
				+ ", vendor=" + vendor + ", productType=" + productType + ", variants=" + variants + ", images="
				+ images + "]";
	}

	public static SProduct fromShopifyProduct(ShopifyProduct shopProd) {
		
		List<SVariant> variants = new ArrayList<>();
		
		for (ShopifyVariant v : shopProd.getVariants()) {
			variants.add(new SVariant(v.getVariantId(),
					v.getName(), v.getPrice(), v.getLabel(), v.getImageUrl()));
		}
		
		return new SProduct(
				shopProd.getProductId(), shopProd.getTitle(),
				shopProd.getBodyHtml(), shopProd.getVendor(),
				shopProd.getProductType(), shopProd.getHandle(),
				variants, shopProd.getImages());
	}
}
