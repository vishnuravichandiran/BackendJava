package com.map.java;

import java.util.LinkedHashMap;
import java.util.Map;

public class CustomerOrders {
	private static final Map<String, String> orders = new LinkedHashMap<>();

	static void placeOrder(String id, String item) {
		if (orders.putIfAbsent(id, item) == null) {
			System.out.println("Order placed: " + id);
		} else {
			System.out.println("Duplicate order ID rejected: " + id);
		}
	}

	public static void main(String[] args) {
		placeOrder("103", "Laptop");
		placeOrder("101", "Mobile");
		placeOrder("1002", "Headphones");
		placeOrder("101", "Tablet"); 

		System.out.println("Orders in placement order:");
		orders.forEach((id, item) -> System.out.println(id + " : " + item));
	}
}
