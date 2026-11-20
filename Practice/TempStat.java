// Asimple Temp Converter using Static class

import java.util.Scanner;
class TempStat {
	static double f,c;
	static Scanner Femi = new Scanner(System.in);
	public static void main(String args[]) {
		System.out.println("Enter Celcius Value: ");
		c = Femi.nextDouble();
		f = (9.0/5) * c + 32;
		
		System.out.println(f);
	}
}