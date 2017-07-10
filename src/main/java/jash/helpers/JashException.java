package jash.helpers;

public class JashException extends Exception {
	
	public JashException(String msg) {
		super(msg);
	}
	
	public JashException(String msg, Exception cause) {
		super(msg, cause);
	}

}
