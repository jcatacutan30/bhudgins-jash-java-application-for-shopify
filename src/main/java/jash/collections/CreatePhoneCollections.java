package jash.collections;

import java.util.HashMap;
import java.util.Map;

import hudgins.bobby.logging.JLog;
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
			
			try {
				AdminSmartCollection req = new AdminSmartCollection(ApiAction.SMART_COLLECTION_CREATE, collect);
				req.call();
			} catch (Exception exc) {
				JLog.error(exc.getMessage());
				JLog.printStackTrace(exc);
			}
		}
	}
}
