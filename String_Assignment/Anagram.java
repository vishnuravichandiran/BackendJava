package com.string.java;

public class Anagram {

	public static void main(String[] args) {

		String str1 = "listen";
		String str2 = "silent";

		boolean flag = true;

		if (str1.length() != str2.length()) {
			flag = false;
		} else {

			for (int i = 0; i < str1.length(); i++) {

				int count1 = 0;
				int count2 = 0;

				for (int j = 0; j < str1.length(); j++) {

					if (str1.charAt(i) == str1.charAt(j)) {
						count1++;
					}

					if (str1.charAt(i) == str2.charAt(j)) {
						count2++;
					}
				}

				if (count1 != count2) {
					flag = false;
					break;
				}
			}
		}

		if (flag == true) {
			System.out.println("Anagram");
		} else {
			System.out.println("Not Anagram");
		}
	}

}
