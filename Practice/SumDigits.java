// A JAVA program that sums Digits.

public class SumDigits {
	public static int sumOfDigits(int number) {
		if (number <= 0) {
			System.out.println("Only positive values are allowed.");
			return 0;
		}
		int sum = 0;
		while (number > 0){
			int digit = number % 10;
			sum += digit;
			number /= 10;
		}
		return sum;
	}
	public static void main(String[] args) {
		int result = sumOfDigits(4567);
		System.out.println("The sum of Digits is: " + result);
		
		sumOfDigits(-45);
	}
}