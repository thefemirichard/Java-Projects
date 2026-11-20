// A simple temperature converter program
// f = (9.0/5) * c + 32

import java.util.Scanner;

public class TempConverter {
	public static void main(String[] args) {
		Scanner Femi = new Scanner(System.in);
		double f, c;
		System.out.println("Enter the value for celcius: ");
		c = Femi.nextDouble();
		f = (9.0/5)*c + 32;
		
	double f1 = 9/5;
	double f2 = 9.0/5;
	System.out.println("f1 is : " + f1);
	System.out.println("f2 is : " + f2);
	
		System.out.println("The Farhenheit value is: " + f);
	}
}