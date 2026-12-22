package com.map.java;

import java.util.HashMap;
import java.util.Map;

public class EmployeeRecords {
	public static void main(String[] args) {
		Map<Integer, String> employees = new HashMap<>();
		employees.put(101, "Arun");
		employees.put(102, "Priya");
		employees.put(103, "Karthik");

		String oldName = employees.put(102, "Divya"); 

		System.out.println("Replaced name: " + oldName);
		for (Map.Entry<Integer, String> e : employees.entrySet()) {
			System.out.println(e.getKey() + " : " + e.getValue());
		}
	}
}