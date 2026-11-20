// My First JOptionPane

import javax.swing.JOptionPane;

class Course {
	String title, grade;
	double score;
	
	void displayDetails() {
		JOptionPane.showMessageDialog(null,
		"Title: " + title + "/n" +
		"Grade: " + grade + "/n" +
		"Score: " + score + "/n"); 
	}
	
    public static void main(String[] args) {
        Course c = new Course();
        c.title = JOptionPane.showInputDialog("Enter title:");
        c.grade = JOptionPane.showInputDialog("Enter grade:");
        String text = JOptionPane.showInputDialog("Enter score:");
        c.score = Double.parseDouble(text);
        c.displayDetails();
    }
}