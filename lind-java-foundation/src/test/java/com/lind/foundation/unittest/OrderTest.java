package com.lind.foundation.unittest;

import com.lind.foundation.unitest.OrderService;
import com.lind.foundation.unitest.ProductDTO;
import com.lind.foundation.unitest.ProductService;
import com.lind.foundation.unitest.UserDTO;
import com.lind.foundation.unitest.UserService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderTest {

	@Mock
	ProductService productService;

	@Mock
	UserService userService;

	@InjectMocks
	OrderService orderService;

	@Test
	public void doOrder() {
		when(productService.getProduct(any())).thenReturn(new ProductDTO("2", "tv", 1000));
		when(userService.getUser(any())).thenReturn(new UserDTO("2", "lind"));
		orderService.doOrder("1", "1");
	}

	@BeforeEach
	void setUp() {
		System.out.println("init");
	}

	@AfterEach
	void tearDown() {
		System.out.println("clear resource");
	}

}
