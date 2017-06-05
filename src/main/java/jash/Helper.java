package jash;

import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

import jash.logging.JLog;

public class Helper {
	
	protected static ResultSet rs;
	
	public final static String SH = "/";
	public final static String DH = "-";
	public final static String SP = " ";
	
	private static Properties prop;
	
	protected static void loadProperties() throws IOException {
		
		prop = new Properties();

		Thread currentThread = Thread.currentThread();
		ClassLoader contextClassLoader = currentThread.getContextClassLoader();
		
		prop.load(contextClassLoader.getResourceAsStream("config.properties"));
	}

	public static String P(String propName) {
		return prop.getProperty(propName);
	}
	
	protected static String rStr(String name) throws SQLException {
		return rs.getString(name);
	}
	
	protected static int rInt(String name) throws SQLException {
		return rs.getInt(name);
	}
	
	protected static boolean rBool(String name) throws SQLException {
		return rs.getBoolean(name);
	}
	
	protected static boolean rNext() throws SQLException {
		return rs.next();
	}
	
	public static void startThread(Thread thread) {
		
		boolean started = false;
		
		while (!started) {
			
			try {
				
				thread.start();
				
				started = true;
				
			} catch (OutOfMemoryError e) {
				
				Helper.sleep(2000);
			}
		}
	}
	
	public static void exit(Exception e) {
		
		JLog.error(e.getMessage());
		JLog.info("Exiting application in 30 seconds");
		
		e.printStackTrace();
		sleep(30000);
		
		System.exit(1);
	}
	
	public static void sleep(long ms) {
		
		try {
			Thread.sleep(ms);
		} catch (InterruptedException e) {
			System.out.println("Thread sleep error");
		}
	}
}
