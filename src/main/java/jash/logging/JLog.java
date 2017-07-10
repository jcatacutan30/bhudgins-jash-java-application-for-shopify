package jash.logging;

import java.util.ArrayList;
import java.util.List;

public class JLog {

	public static final int LEVEL_NONE = 0;
	public static final int LEVEL_INFO = 1;
	public static final int LEVEL_DEBUG = 2;
	public static final int LEVEL_ERROR = 3;
	public static final int LEVEL_FINE = 4;
	
	private static int level = 4;
	
	private static List<IJLog> listeners = new ArrayList<>();
	
	public static void setLevel(int lvl) {
		level = lvl;
	}
	
	public synchronized static void addListener(IJLog e) {
		listeners.add(e);
	}
	
	public static void removeListener(IJLog e) {
		listeners.remove(e);
	}
	
	private synchronized static void sendLog(String log) {
		for (IJLog l : listeners)
			l.receiveLog(log);
	}
	
	private static void log(String msg) {
		
		System.out.println(msg);
	}
	
	private static void writeLog(String log) {
		
	}
	
	public synchronized static void info(String msg) {
		if (level >= 1) {
			log("INFO: " + msg);
			sendLog(msg);
		}
	}
	
	public synchronized static void debug(String msg) {
		if (level >= 2) {
			log("DEBUG: " + msg);
			sendLog(msg);
		}
	}
	
	public synchronized static void error(String msg) {
		if (level >= 0) {
			log("ERROR: " + msg);
			sendLog(msg);
		}
	}
	
	public synchronized static void fine(String msg) {
		if (level == 4) {
			log("FINE: " + msg);
			sendLog(msg);
		}
	}
}
