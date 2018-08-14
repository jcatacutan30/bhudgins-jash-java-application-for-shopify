package jash.helpers;

import java.sql.ResultSet;
import java.sql.SQLException;
import hudgins.bobby.logging.JLog;
import hudgins.bobby.process.BThread;

public class Helper {
	
	protected static ResultSet rs;
	
	public final static String SH = "/";
	public final static String DH = "-";
	public final static String SP = " ";
	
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
		JLog.info("Exiting application in 5 seconds");
		
		// e.printStackTrace();
		BThread.sleepSeconds(5);
		
		System.exit(1);
	}
	
	/*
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
	*/
}
