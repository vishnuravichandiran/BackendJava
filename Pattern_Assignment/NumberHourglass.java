package com.pattern.java;
import java.util.Scanner;

public class NumberHourglass {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter number of rows: ");
        int n = sc.nextInt();

        for (int i = 1; i <= n; i++) {
            printRow(n, i);
        }
        for (int i = n - 1; i >= 1; i--) {
            printRow(n, i);
        }
        sc.close();
    }

    static void printRow(int n, int start) {
        for (int s = 1; s < start; s++) {
            System.out.print(" ");
        }
        for (int j = start; j <= n; j++) {
            System.out.print(j + " ");
        }
        System.out.println();
    }
}