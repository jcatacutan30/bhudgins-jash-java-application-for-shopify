package jash.entity;

import java.util.HashMap;
import java.util.Map;

public interface MetafieldProperty {

	Map<String, Map<String, String>> getMeta();
	
	public default void addMeta(String namespace, String key, String value) {
		
		if (!getMeta().containsKey(namespace))
			getMeta().put(namespace, new HashMap<>());
		getMeta().get(namespace).put(key, value);
	}
}
