// A Calculator program for Computing Operations.

import java.util.Scanner;

public class Calculator{
	public static void calculate(int a, int b, char operator) {
		switch (operator) {
			case '+':
				System.out.println(a + " + " + b + " = " + (a + b));
				break;
			case '-':
				System.out.println(a + " - " + b + " = " + (a - b));
				break;
			case '*':
				System.out.println(a + " * " + b + " = " + (a * b));
				break;
			case '/':
				if (b == 0) {
					System.out.println("Error: Cannot Divide by Zero");
				} else {
					System.out.println(a + " / " + b + " = " + (double) a / b);
				}
				break;
			default:
				System.out.println("Invalid Operator: " + operator);
		}
	}
	
	public static void main(String[] args){
		Scanner input = new Scanner(System.in);
		System.out.println("Enter your Two Numbers to Compute: ");
		
		int a = input.nextInt();
		int b = input.nextInt();
		char operator = input.next().charAt(0);
		
		calculate(a, b, operator);
		// calculate(10, 4, '*');
		// calculate(20, 4, '-');
		// calculate(20, 2, '/');
		// calculate(10, 0, '/');
        // calculate(10, 5, '%');
		
		input.close();
	}
}