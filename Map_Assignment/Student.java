package com.map.java;

import java.util.Map;
import java.util.TreeMap;

public class Student {
	public static void main(String[] args) {
		Map<Integer, String> students = new TreeMap<>();
		students.put(105, "Meena");
		students.put(101, "Rahul");
		students.put(103, "Sneha");
		students.put(102, "Vikram");
		students.put(103, "Anitha");

		students.forEach((roll, name) -> System.out.println(roll + " : " + name));
	}
}