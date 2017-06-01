package jash.model;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jash.Helper;

public class Brand extends Helper{
	
	private Integer id;
	private String name;
	private String label;
	private Boolean hasPackaging;
	private Boolean hasMaxPackaging;
	private Boolean isCustom;
	
	public Brand(int i, String nme, String lbl, boolean packaging, boolean maxPackage, boolean custom) {
		
		id = i;
		name = nme;
		label = lbl;
		hasPackaging = packaging;
		hasMaxPackaging = maxPackage;
		isCustom = custom;		
	}
	
	public static List<Brand> getAll() throws SQLException {
		
		List<Brand> brands = new ArrayList<>();
		
		String query = "SELECT * FROM cfxb2b_db.brands WHERE Label IS NOT NULL AND Label != '' AND IsCustom = 0";
		Connection con = Database.connectLive();
		rs = Database.query(con, query);
		
		while (rNext()) {
			brands.add(
				new Brand(
					rInt("BrandID"),
					rStr("Name"),
					rStr("Label"),
					rBool("HasPackaging"),
					rBool("HasMaxSizePackaging"),
					rBool("IsCustom")
				)
			);
		}
		
		return brands;
	}
	
	public static String getName(String brandTitle) {
		return brandTitle.replace("OFFICIAL ", "");
	}

	public Integer getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public String getLabel() {
		return label;
	}

	public Boolean getHasPackaging() {
		return hasPackaging;
	}

	public Boolean getHasMaxPackaging() {
		return hasMaxPackaging;
	}

	public Boolean getIsCustom() {
		return isCustom;
	}
	
	public String toString() {
		return getLabel() + " - " + getName().replace("Bravado", "BV");
	}
}
