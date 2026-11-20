// This is a JAVA program that displays even numbers.

import java.util.Scanner;

public class DisplayEven {
	public static void displayEvenNumbers(int limit) {
		int count = 0;
		for (int i = 1; i <= limit; i++) {
			if (i % 2 == 0) {
				System.out.println(i);
				count++;
			}
		}
		System.out.println("Total Even Numbers: " + count);
	}
	public static void main (String[] args) {
		Scanner input = new Scanner(System.in);
		
		System.out.println("Enter a Number from 1 to 30: ");
		int n = input.nextInt();
		
		displayEvenNumbers(n);
		
		input.close();
	}
}