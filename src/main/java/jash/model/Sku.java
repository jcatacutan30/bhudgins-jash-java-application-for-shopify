package jash.model;

public class Sku {
	
	private String sku;
	
	private String productCode;
	private String colorCode;
	
	private String deviceCode;
	
	private String lineupCode;
	private String designCode;

	public Sku(String s) throws Exception {
		
		sku = s;
		
		String[] segments = sku.split("-");
		
		if (segments.length != 4 && segments.length != 3)
			throw new Exception("Invalid SKU segments count - " + sku + " - with " + segments.length + " segments");
		
		
		if (segments[0].equals("HC")) {
			productCode = "HC";
			colorCode = "CR";
		}
		else {
			productCode = segments[0].substring(1, 3);
			colorCode = segments[0].substring(3, 5);
		}
		
		deviceCode = segments[1];
		lineupCode = segments[2];
		
		designCode = "";
		if (segments.length == 4)
			designCode = segments[3];
	}
	
	public String getSku() { return sku; }
	public String getProductCode() { return productCode; }
	public String getColorCode() { return colorCode; }
	public String getDeviceCode() { return deviceCode; }
	public String getLineupCode() { return lineupCode; }
	public String getDesignCode() { return designCode; }
}
