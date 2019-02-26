package jash.api;

import jash.helpers.JashException;

public interface RequestListener {

	public void response(Response response);
	public void statusUpdate(Object object, String status);
	public void requestError(JashException exc, Object parameter);
}
