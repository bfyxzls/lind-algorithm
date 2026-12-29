package com.lind.foundation.unitest;

import java.util.Objects;

public class OrderService {

	private final ProductService productService;

	private final UserService userService;

	public OrderService(ProductService productService, UserService userService) {
		this.productService = productService;
		this.userService = userService;
	}

	public void doOrder(String userId, String productId) {
		UserDTO userDTO = userService.getUser(userId);
		ProductDTO productDTO = productService.getProduct(productId);
		Objects.requireNonNull(userDTO, "user not null");
		Objects.requireNonNull(productDTO, "product not null");
		if (productDTO.getSalePrice() < 10) {
			System.out.println("小微商品");
		}
		else if (productDTO.getSalePrice() < 100) {
			System.out.println("家用小商品");
		}
		else {
			System.out.println("大型需商量的商品");
		}

	}

}
