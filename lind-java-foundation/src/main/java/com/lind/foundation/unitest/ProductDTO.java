package com.lind.foundation.unitest;

public class ProductDTO {

	private String id;

	private String productName;

	private double salePrice;

	public ProductDTO(String id, String productName, double salePrice) {
		this.id = id;
		this.productName = productName;
		this.salePrice = salePrice;
	}

	public ProductDTO() {
	}

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getProductName() {
		return productName;
	}

	public void setProductName(String productName) {
		this.productName = productName;
	}

	public double getSalePrice() {
		return salePrice;
	}

	public void setSalePrice(double salePrice) {
		this.salePrice = salePrice;
	}

}
