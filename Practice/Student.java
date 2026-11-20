// Creating a Simple Student Report

import java.util.Scanner;

class Student{
	static String name, course;
	static int level, matric_no;
	static Scanner Femi = new Scanner(System.in);
	
	static void disp_name() {
		System.out.println(name);
	}
	static String disp_course(){
		return course;
	}
	static int disp_matric_no() {
		return matric_no;
	}
	static int show_lvl() {
		return level;
	}
	
	public static void main(String[] args) {
		System.out.println("Enter Name: ");
		name = Femi.nextLine();
		
		System.out.println("Enter Course of Study: ");
		course = Femi.nextLine();
		
		System.out.println("Enter your Matric Number: ");
		matric_no = Femi.nextInt();
		
		System.out.println("Enter your Level: ");
		level = Femi.nextInt();
		
		System.out.println("=== Here are your printed details Student === ");
		disp_name();
		System.out.println(disp_course());
		System.out.println(disp_matric_no());
		System.out.println(disp_matric_no());
	}
}