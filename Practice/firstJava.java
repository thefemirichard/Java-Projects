// My First Simple JAVA Program

import java.util.Scanner;

class Course {
	// Define the Attributes
	static String title, grade;
	static double score;
	static Scanner name = new Scanner(System.in);
	
	// Define the attribute's methods
	static void display_title(){System.out.println(title);}
	static double show_score() {return score;}
	static String show_grade() {return grade;}
	
	// main
	public static void main(String args[]) {
		System.out.println("Enter title: ");
		title = name.nextLine();
		
		System.out.println("Enter grade: ");
		grade = name.nextLine();
		
		System.out.println("Enter score: ");
		score = name.nextDouble();
		
		System.out.println("Here are the course details: \n");
		display_title();

		System.out.println(show_score());
		System.out.println(show_grade());
	}
}