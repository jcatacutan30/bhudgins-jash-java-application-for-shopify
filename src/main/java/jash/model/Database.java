package jash.model;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.List;

import org.apache.commons.dbcp2.BasicDataSource;

public class Database {
	
	private static BasicDataSource readerDataSource = new BasicDataSource();
	
	static {
		
		readerDataSource.setUrl("jdbc:mysql://192.168.20.155/cfxb2b_db?useSSL=false");
		readerDataSource.setUsername("elcell");
		readerDataSource.setPassword("elcell123$%^");
	}
	
	public static Connection connectReader() throws SQLException {
		
		return readerDataSource.getConnection();
	}
	
	public static ResultSet query(Connection con, String query) throws SQLException {

		Statement st = con.createStatement();
        ResultSet rs = st.executeQuery(query);
        return rs;
	}
	
	public static void dataQuery(Connection con, String query) throws SQLException {
		
		Statement st = con.createStatement();
		st.execute(query);
	}
	
	public static void dataQuery(Connection con, String query, List<String> params) throws SQLException {

		PreparedStatement stmt = con.prepareStatement(query);
		
		for (int c = 1; c <= params.size(); c++)
			stmt.setString(c, params.get((c - 1)));
			
		stmt.executeUpdate();
		stmt.close();
	}
	
	public static void close(Connection con, ResultSet rs) {
		
		try {
			rs.close();
			con.close();
			
		} catch (SQLException ex) {

            System.out.println("Error closing database connection.\n\n" + ex.getMessage());
		}
		
	}

}
