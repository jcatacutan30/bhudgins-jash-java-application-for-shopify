package jash.generation;

import java.util.Map;

import jash.JashException;

public interface ProcessListener {
	
	void processDone(Map<String, Object> result);
	void processError(JashException e);
}
