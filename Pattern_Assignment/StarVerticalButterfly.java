package com.pattern.java;
import java.util.Scanner;

public class StarVerticalButterfly {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter number of rows: ");
        int n = sc.nextInt();

        for (int i = n; i >= 1; i--) {
            printRow(n, i);
        }
        for (int i = 1; i <= n; i++) {
            printRow(n, i);
        }
        sc.close();
    }

    static void printRow(int n, int i) {
        for (int s = 1; s <= n - i; s++) {
            System.out.print(" ");
        }
        for (int j = 1; j <= 2 * i - 1; j++) {
            System.out.print("*");
        }
        System.out.println();
    }
}
