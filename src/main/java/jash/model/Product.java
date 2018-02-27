package jash.model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import jash.helpers.Helper;

public class Product {
	
	private int id;
	private String code;
	private String description;
	private Boolean strawberry;
	private Integer featureImagesCount;
	
	public Product(int i, String cde, String desc, boolean straw, int feat) {
		
		id = i;
		code = cde;
		description = desc;
		strawberry = straw;
		featureImagesCount = feat;
	}	

	public static List<Product> getAll() {

		String query = "SELECT * FROM cfxb2b_db.products";
		List<Product> products = new ArrayList<>();
		
		try {
			
			Connection con = Database.connectReader();
			ResultSet rs = Database.query(con, query);
			
			while (rs.next())
				products.add(new Product(rs.getInt("ProductID"), rs.getString("ProductCode"), rs.getString("Description"), rs.getBoolean("HasStrawberryImage"), rs.getInt("FeatureImageCount")));
			
			Database.close(con, rs);
			
		} catch (SQLException e) {
			
			Helper.exit(e);
		}
		
		return products;
	}
	
	public int getId() {
		return id;
	}

	public String getCode() {
		return code;
	}
	
	public String getDescription() {
		return description;
	}

	public Boolean hasStrawberry() {
		return strawberry;
	}

	public Integer getFeatureImagesCount(int unitTypeId) {
		
		int count = featureImagesCount;
		if ((unitTypeId == 4 || unitTypeId == 2) && code.equals("LB"))
			count = count - 1;
		
		return count;
	}
	
	public String toString() {
		return code + " - " + description;
	}
}
