package com.string.java;

public class SecondMostRepeatedChar {

	public static void main(String[] args) {

		String str = "aabbcccdddd";

		int max = 0;
		int second = 0;

		char maxChar = ' ';
		char secondChar = ' ';

		for (int i = 0; i < str.length(); i++) {

			boolean duplicate = false;

			for (int k = 0; k < i; k++) {
				if (str.charAt(i) == str.charAt(k)) {
					duplicate = true;
					break;
				}
			}

			if (duplicate == false) {

				int count = 0;

				for (int j = 0; j < str.length(); j++) {
					if (str.charAt(i) == str.charAt(j)) {
						count++;
					}
				}

				if (count > max) {
					second = max;
					secondChar = maxChar;

					max = count;
					maxChar = str.charAt(i);
				} else if (count > second) {
					second = count;
					secondChar = str.charAt(i);
				}
			}
		}

		System.out.println(secondChar + " (frequency: " + second + ")");
	}

}
