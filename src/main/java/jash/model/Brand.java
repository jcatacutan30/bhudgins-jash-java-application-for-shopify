package jash.model;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.Database;
import jash.helpers.Helper;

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
		
		String query = "SELECT * FROM cfxb2b_db.brands ORDER BY Label";

		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		Connection con = Database.connect(mainDB[0], mainDB[1], mainDB[2]);
		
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
		
		Database.close(con);
		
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
		
		String lbl = getLabel() + " - ";
		if (getLabel().length() == 0)
			lbl = "";
		
		return lbl + getName().replace("Bravado", "BV");
	}
}
