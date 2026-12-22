package com.string.java;

public class ReverseEachWordInOrder {
	public static void main(String[] args) {

		String str = "Java is easy";
		String word = "";

		for (int i = 0; i <= str.length(); i++) {

			if (i == str.length() || str.charAt(i) == ' ') {

				for (int j = word.length() - 1; j >= 0; j--) {
					System.out.print(word.charAt(j));
				}

				if (i != str.length()) {
					System.out.print(" ");
				}

				word = "";
			} else {
				word = word + str.charAt(i);
			}
		}
	}

}
