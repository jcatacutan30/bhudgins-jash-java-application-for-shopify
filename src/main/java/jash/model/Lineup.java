package jash.model;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import jash.helpers.Helper;

public class Lineup {

	private int id;
	private String label;
	private String name;
	
	public Lineup (int i, String lbl, String nme) {
		
		id = i;
		label = lbl;
		name = nme;
	}

	public int getId() {
		return id;
	}

	public String getLabel() {
		return label;
	}

	public String getName() {
		return name;
	}
	
	public String toString() {
		return label + " - " + name;
	}
	
	public static List<Lineup> getByBrandId(int bid) {

		String query = "SELECT * FROM headcase.tblLineups"
				+ " LEFT JOIN cfxb2b_db.lineups_brand USING(LineupID)"
				+ " WHERE BrandID = " + bid
				+ " ORDER BY LineupLabel";
		
		List<Lineup> lineups = new ArrayList<>();
		
		try {
			
			Connection con = Database.connectReader();
			ResultSet rs = Database.query(con, query);
			
			while (rs.next()) {
				
				lineups.add(new Lineup(rs.getInt("LineupID"), rs.getString("LineupLabel"), rs.getString("Lineup")));
			}
			
			Database.close(con, rs);
			
		} catch (SQLException e) {
			
			Helper.exit(e);
		}
		
		return lineups;
	}
}
