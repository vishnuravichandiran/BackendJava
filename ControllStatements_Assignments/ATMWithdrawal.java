package com.controllstatement.java;

import java.util.Scanner;

public class ATMWithdrawal {

	public static void main(String[] args) {

		Scanner sc = new Scanner(System.in);

		int correctPin = 1234;
		double balance = 10000;

		System.out.print("Enter your ATM PIN: ");
		int enteredPin = sc.nextInt();

		System.out.print("Enter withdrawal amount: ");
		double amount = sc.nextDouble();

		if (enteredPin == correctPin && amount > 0 && amount <= balance) {

			balance = balance - amount;

			System.out.println("Withdrawal Successful");
			System.out.println("Remaining Balance: " + balance);

		} else if (enteredPin != correctPin) {

			System.out.println("Incorrect PIN");

		} else {

			System.out.println("Insufficient Balance or Invalid Amount");
		}

		sc.close();
	}
}
