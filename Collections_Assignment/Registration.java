package com.collections.java;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class Registration {
	private static final Set<String> emails = new HashSet<>();

	static void register(String email) {
		String key = email.trim().toLowerCase(Locale.ROOT);
		if (emails.add(key)) {
			System.out.println("Registered: " + key);
		} else {
			System.out.println("Already registered: " + key);
		}
	}

	public static void main(String[] args) {
		register("asha@example.com");
		register("ravi@example.com");
		register("Asha@Example.com");
		System.out.println("Total users: " + emails.size());
	}
}
