package jash.entity;

import java.util.HashMap;
import java.util.Map;

public class Product {

	private static Map<String, Product> products = new HashMap<>();
	
	private String code;
	private Boolean strawberry;
	private Integer featureImagesCount;
	
	static {

		products.put(
			"HC",
			new Product("HC", true, 4)
		);

		products.put(
			"TP",
			new Product("TP", true, 4)
		);

		products.put(
			"HY",
			new Product("HY", true, 4)
		);

		products.put(
			"RB",
			new Product("RB", true, 3)
		);

		products.put(
			"LB",
			new Product("LB", false, 5)
		);
	}
	
	public Product(String cde, boolean straw, int feat) {
		
		code = cde;
		strawberry = straw;
		featureImagesCount = feat;
	}

	public static Map<String, Product> getAll() {
		return products;
	}

	public String getCode() {
		return code;
	}

	public Boolean hasStrawberry() {
		return strawberry;
	}

	public Integer getFeatureImagesCount() {
		return featureImagesCount;
	}
}
