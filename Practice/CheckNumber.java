// An Interactive Program to Check Numbers if Positive, Negative or Zero.

import java.util. Scanner;

public class CheckNumber{
	public static void checkNumber(int num){
		if(num >= 1) {
			System.out.println(num + " is Positive");
		} else if (num < 0) {
			System.out.println(num + " is Negative");
		} else {
			System.out.println(num + " is Zero");
		}
	}
	
	public static void main(String[] args){
		Scanner input = new Scanner(System.in);
		
		System.out.println("Enter 3 Numbers: ");
		int n  = input.nextInt();
		int n1  = input.nextInt();
		int n2  = input.nextInt();
		checkNumber(n);
		checkNumber(n1);
		checkNumber(n2);
		
		// checkNumber(16);
		// checkNumber(-8);
		// checkNumber(0);
		
		input.close();
	}
}