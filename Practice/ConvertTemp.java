// A Simple Program For Temperature Conversion
// Conversion: //c = (5f - 160) / 9.0
import java.util.Scanner;
class ConvertTemp {
	static Scanner Femi = new Scanner(System.in);
	
	static void compTemp() {
		double fahr, c;
		System.out.println("Enter Fahrenheit: ");
		fahr = Femi.nextDouble();
		c = ((5*fahr)- 160) / 9.0;
		
		System.out.println("===Result===");
		System.out.println("Celcius value is: " + c);
		if (c <= 0) {
			System.out.println("Freeze point");
		}else if (c > 0 && c <= 36.6) {
			System.out.println("The Temperature is Normal");
		} else if (c >= 36.7 && c <= 38.5) {
			System.out.println("This is Normal for a Child but High for an Adult");
		} else if (c > 38.5){
			System.out.println("This is High for all Categories");
		} else {
			System.out.println("Enter valid Fahrenheit Value.");
		}
	}
	public static void main(String args[]) {
		compTemp();
	}
}