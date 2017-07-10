package jash.inventory;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;

import jash.api.AdminProducts;
import jash.api.ApiAction;
import jash.api.RequestListener;
import jash.api.Response;
import jash.api.entity.SProduct;
import jash.helpers.Helper;
import jash.helpers.JashException;
import jash.helpers.JashThreading;
import jash.logging.JLog;
import jash.model.Database;

public class Download implements RequestListener, Callable<Object>{

	private int page = 1328;
	private int limit = 50;
	
	private List<RequestListener> listeners = new ArrayList<>();
	
	public Download() {
		
	}
	
	public void addListener (RequestListener l) {
		
		listeners.add(l);
	}
	
	
	public Object call() {
		
		request();
		return null;
	}
	
	private void request() {
		
		Map<String, Object> params = new HashMap<>();
		params.put("page", page);
		params.put("limit", limit);
		
		AdminProducts req = new AdminProducts(ApiAction.PRODUCTS_GETALL, params);
		req.addListener(this);
		JashThreading.service.submit(req);
	}

	@Override
	public void response(Response response) {

		int count = 0;
		String query = "";
		SProduct product = null;
		
		try {
			
			Connection con = Database.connectLocal();
			
			for (Object o : response.data.values()) {
				
				count++;
				
				product = (SProduct) o;
				
				query = "INSERT INTO `shopify`.`inventory` (`ProductId`,`Title`) VALUES(?, ?)"
						+ " ON DUPLICATE KEY UPDATE `Title` = ?";
				
				List<String> params = new ArrayList<>();
				params.add(Long.toString(product.getId()));
				params.add(product.getTitle());
				params.add(product.getTitle());
				
				Database.dataQuery(con, query, params);
			}
			
			con.close();
			
		} catch (SQLException e) {
			
			e.printStackTrace();
			
			JLog.error(e.getMessage());
			JLog.error(query);
			JLog.error(product.toString());
			
			
			JLog.error("Retrying in 2 seconds");
			
			count = limit -1;
			page--;
			Helper.secondSleep(2);
			
		}
		
		JLog.debug("COUNT: " + count);
		
		if (count == limit) {
			
			page++;
			request();
			
		} else {
			
			for (RequestListener l : listeners) {
				l.response(response);
			}
		}
	}
	
	@Override
	public void statusUpdate(Object obj, String status) {
		
	}

	@Override
	public void error(JashException exc, Object parameter) {
		
		exc.printStackTrace();
		JLog.error(exc.getMessage());
		JLog.error("Inventory products request failed. Retrying in 5 seconds.");
		Helper.secondSleep(5);
		request();
		
	}
}
