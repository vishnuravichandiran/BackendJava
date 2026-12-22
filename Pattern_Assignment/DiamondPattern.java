package com.pattern.java;

import java.util.Scanner;

public class DiamondPattern {
	public static void main(String[] args) {
		Scanner sc = new Scanner(System.in);
		System.out.print("Enter number of rows : ");
		int rows = sc.nextInt();

		for (int i = 1; i <= rows; i++) {
			printRow(rows, i);
		}
		for (int i = rows - 1; i >= 1; i--) {
			printRow(rows, i);
		}
		sc.close();
	}

	static void printRow(int rows, int i) {
		System.out.print(" ".repeat(rows - i));
		System.out.println("*".repeat(2 * i - 1));
	}
}