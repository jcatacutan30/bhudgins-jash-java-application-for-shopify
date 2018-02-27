package jash.helpers;

public class JashException extends Exception {
	
	private static final long serialVersionUID = 931743336642582733L;

	public JashException(String msg) {
		super(msg);
	}
	
	public JashException(String msg, Exception cause) {
		super(msg, cause);
	}

}
