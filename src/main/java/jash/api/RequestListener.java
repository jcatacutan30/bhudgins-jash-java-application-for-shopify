package jash.api;

import jash.JashException;

public interface RequestListener {

	public void response(Response response);
	public void error(JashException exc);
}
