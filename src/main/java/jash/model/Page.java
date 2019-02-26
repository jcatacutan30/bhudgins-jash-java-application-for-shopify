package jash.model;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import hudgins.bobby.data.BProp;
import hudgins.bobby.data.DataQuery;
import jash.entity.MetafieldProperty;

public class Page implements MetafieldProperty {
	
	private Long id = 0L;
	private int brandId = 0;
	private String title;
	private String bodyHtml;
	
	private Map<String, Map<String, String>> metas = new HashMap<>();
	
	public Page(String ttl, String body, int brandId) {
		
	}
	
	public Page(String ttl, String body, int pageId, int brandId) {
		
	}
	
	public void setPageId(Long pgId) {
		id = pgId;
	}

	@Override
	public Map<String, Map<String, String>> getMeta() {
		return metas;
	}
	
	public Long getId() {
		return id;
	}
	
	public String getTitle() {
		return title;
	}
	
	public String getBody() {
		return bodyHtml;
	}
	
	public int getBrandId() {
		return brandId;
	}
	
	/* METAFIELDS
	 * 
	 * Info
	 * 	brand-id = [brandId]
	 * 
	 * Lineups
	 * 		[lineupID] = [lineupTitle]
	 * 
	 * L-[id]-[countryCode]
	 * 		MainImageURL
	 * 		Title
	 * 
	 * Translations
	 * 		[countryCode]-description = [description]
	 * 		[countryCode]-bannerURL = [bannerURL]
	 * 
	 * Theme
	 * 		desc-bg-color = [bgColorHash]
	 * 		desc-text-color = [textColorHash]
	 * 	
	 */
	

	public static Page generate(int brandId) throws SQLException {
		
		String title = getBrandTitle(brandId) + " Phone & Tablet Cases";
		List<Map<String, String>> lineups = getLineups(brandId);
		String bodyHtml = getBodyHtml(brandId, lineups);
		
		return new Page(title, bodyHtml, brandId);
	}
	
	private static List<Map<String, String>> getLineups(int brandId) {
		
//		https://elcellonline.com/atg/MARATYP/HC-CR-IPHX-2.jpg
		
		return new ArrayList<>();
	}

	private static String getBodyHtml(int brandId, List<Map<String, String>> lineups) throws SQLException {
		
		String sql = "SELECT *" 
			+ " FROM `description_template_content`"
			+ " WHERE `BrandID` = " + brandId
			+ " AND `ProductColorID` = 9"
			+ " AND `LanguageID` = 1";
		
		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		dq.query(sql);
		dq.next();
		String desc = dq.getString("Description");
		dq.close();
		
		return desc.split("<p><span class=\"emphasize\">")[0];
	}

	private static String getBrandTitle(int brandId) throws SQLException {
		
		String sql = "SELECT *"
			+ " FROM `cfxb2b_db`.`brand_titles`"
			+ " WHERE `BrandID` = 80"
			+ " AND `LanguageID` = 1";
		
		String tmp = BProp.get("mainDatabase");
		String[] mainDB = tmp.split(";");
		DataQuery dq = new DataQuery(mainDB[0], mainDB[1], mainDB[2]);
		
		dq.query(sql);
		dq.next();
		String title = dq.getString("Title");
		dq.close();
		
		return title;
	}
	
}
