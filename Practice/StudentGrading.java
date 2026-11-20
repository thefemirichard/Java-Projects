// A Student Grading System Java Program

import java.util.Scanner;

public class StudentGrading{
	public static double calculateAverage(int score1, int score2, int score3){
		return (score1 + score2 + score3) / 3.0;
	}
	
	public static char determineGrade(double average){
		if (average >= 70) {
			return 'A';
		}
		else if (average >= 60) {
			return 'B';
		}
		else if (average >= 50) {
			return 'C';
		}
		else if (average >= 45) {
			return 'D';
		}
		else {
			return 'F';
		}
	}
		
	public static void displayRemark(char grade){
		switch(grade){
			case 'A':
				System.out.println("Remark: Excellent");
				break;
			case 'B':
				System.out.println("Remark: Very Good");
				break;
			case 'C':
				System.out.println("Remark: Good");
				break;
			case 'D':
				System.out.println("Remark: Pass");
				break;
			case 'F':
				System.out.println("Remark: Fail");
				break;
		}
	}
	
	public static void main(String[] args) {
		Scanner input = new Scanner(System.in);
		
		System.out.print("Enter score 1: ");
        int s1 = input.nextInt();
        System.out.print("Enter score 2: ");
        int s2 = input.nextInt();
        System.out.print("Enter score 3: ");
        int s3 = input.nextInt();
		
		if (s1 < 0 || s1 > 100 || s2 < 0 || s2 > 100 || s3 < 0 || s3 > 100) {
            System.out.println("Error: each score must be between 0 and 100.");
        } else {
			double avg = calculateAverage(s1,s2,s3);
			char grade = determineGrade(avg);
			System.out.println("Average: " + avg);
			System.out.println("Grade: " + grade);
			displayRemark(grade);
        }
		
		input.close();
	}
}