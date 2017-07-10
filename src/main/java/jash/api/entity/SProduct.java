package jash.api.entity;

import java.util.List;

import jash.logging.JLog;

public class SProduct {
	
	private long id;
	private String title;
	private String bodyHtml;
	private String vendor;
	private String productType;
	private List<SVariant> variants;
	private List<String> images;
	
	public SProduct(long i, String t, String b, String v, String p, List<SVariant> va, List<String> imgs) {
		
		id = i;
		title = t;
		bodyHtml = b;
		vendor = v;
		productType = p;
		variants = va;
		images = imgs;
	}

	public long getId() {
		return id;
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
}
