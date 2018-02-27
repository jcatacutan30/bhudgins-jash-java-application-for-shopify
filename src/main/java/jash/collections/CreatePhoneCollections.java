package jash.collections;

import java.util.HashMap;
import java.util.Map;

import jash.api.AdminSmartCollection;
import jash.api.ApiAction;
import jash.api.entity.SSmartCollection;

public class CreatePhoneCollections {

	public static void Start() {
		
		Map<String, String[]> titles = new HashMap<>();
		
		//*
		//*/
		
		
		for (Map.Entry<String, String[]> item : titles.entrySet()) {
			
			SSmartCollection collect = new SSmartCollection(item.getValue()[0]);
			collect.addRule(SSmartCollection.RELATION_ENDS_WITH, item.getValue()[1]);
			
			AdminSmartCollection req = new AdminSmartCollection(ApiAction.SMART_COLLECTION_CREATE, 2, collect);
			req.call();
		}
	}
}
