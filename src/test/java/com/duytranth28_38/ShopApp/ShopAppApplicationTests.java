package com.duytranth28_38.ShopApp;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ShopAppApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void random() {
		int code = (int) Math.floor(((Math.random() * 899999) + 100000));
		System.out.println(code);
	}

}
