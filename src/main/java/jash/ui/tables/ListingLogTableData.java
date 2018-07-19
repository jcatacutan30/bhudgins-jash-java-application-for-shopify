package jash.ui.tables;

import jash.entity.ShopifyProduct;

public class ListingLogTableData {

	private ShopifyProduct shopProd;
	
	private Long productId = 0L;
	private int revisedVariants = 0;
	
	private String remark = "";
	
	public ListingLogTableData(ShopifyProduct sp) {
		
		shopProd = sp;
	}
	
	public synchronized void variantUpdated() {
		revisedVariants++;
	}
	
	public synchronized void reset() {
		revisedVariants = 0;
		productId = 0L;
	}
	
	public void setProductId(long prodId) {
		productId = prodId;
	}
	
	public synchronized void setRemark(String rmrk) {
		remark = rmrk;
	}

	public String getLabel() {
		return shopProd.getVariantLabel();
	}

	public int getTotalVariants() {
		return shopProd.getVariants().size();
	}

	public Long getProductId() {
		return productId;
	}

	public synchronized int getRevisedVariants() {
		return revisedVariants;
	}

	public synchronized String getRemark() {
		return remark;
	}

	public ShopifyProduct getShopProd() {
		return shopProd;
	}
}
