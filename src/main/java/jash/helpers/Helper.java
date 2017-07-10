package jash.helpers;

import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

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
	
	public static void updateP(String key, String value) {
		
		prop.setProperty(key, value);

		Thread currentThread = Thread.currentThread();
		ClassLoader contextClassLoader = currentThread.getContextClassLoader();
		
		try {
			
			prop.store(new FileOutputStream("config.properties"), null);
			
		} catch (IOException e) {

			JLog.error("Unable to save config file");
		}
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
	
	public static void exit(Exception e) {
		
		JLog.error(e.getMessage());
		JLog.info("Exiting application in 30 seconds");
		
		e.printStackTrace();
		secondSleep(30);
		
		System.exit(1);
	}
	
	public static void millisecondSleep(long s) {

		try {
			//TimeUnit.MILLISECONDS.sleep(s);
			Thread.sleep(s);
		} catch (InterruptedException e) {
			System.out.println("Helpder#sleep error");
		}
	}
	
	public static void secondSleep(long s) {
	
		millisecondSleep((s * 1000));
	}
}
