// Java Program for Comparison

import java.util.Scanner;
import javax.swing.JOptionPane;

public class TwoNumbers {
    public static void main(String[] args) {
        Scanner input = new Scanner(System.in);

        System.out.println("Enter first number: ");
        double a = input.nextDouble();

        System.out.println("Enter second number: ");
        double b = input.nextDouble();
		
		if (a > b) {
            JOptionPane.showMessageDialog(null, "Greater: " + a + "\nLesser: " + b);
        } else if (b > a) {
            JOptionPane.showMessageDialog(null, "Greater: " + b + "\nLesser: " + a);
        } else {
            JOptionPane.showMessageDialog(null, "Both numbers are equal: " + a);
        }
		
        input.close();
    }
}
    