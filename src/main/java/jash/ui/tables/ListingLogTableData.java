package jash.ui.tables;

public class ListingLogTableData {

	private String label;
	private int totalVariants;
	
	private Long productId = 0L;
	private int revisedVariants = 0;
	
	private String remark = "";
	
	public ListingLogTableData(String lbl, int variants) {
		
		label = lbl;
		totalVariants = variants;
	}
	
	public synchronized void variantUpdated() {
		revisedVariants++;
	}
	
	public void setProductId(long prodId) {
		productId = prodId;
	}
	
	public synchronized void setRemark(String rmrk) {
		remark = rmrk;
	}

	public String getLabel() {
		return label;
	}

	public int getTotalVariants() {
		return totalVariants;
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
}
