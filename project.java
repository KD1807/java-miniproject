
import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.util.*;

class Student {
    String name, roll;
    int[] marks;
    int total;
    double percentage, cgpa;
    String grade;

    Student(String name, String roll, int[] marks) {
        this.name = name;
        this.roll = roll;
        this.marks = marks;

        for (int m : marks) {
            total += m;
        }

        percentage = total / 5.0;
        cgpa = Math.min(10.0, percentage / 9.5);

        if (percentage >= 90)
            grade = "A+";
        else if (percentage >= 80)
            grade = "A";
        else if (percentage >= 70)
            grade = "B";
        else if (percentage >= 60)
            grade = "C";
        else if (percentage >= 50)
            grade = "D";
        else if (percentage >= 40)
            grade = "E";
        else
            grade = "F";
    }
}

public class StudentResultGUI extends JFrame {

    JTextField nameField, rollField;
    JTextField[] markFields = new JTextField[5];
    JTextArea output;
    ArrayList<Student> students = new ArrayList<>();

    StudentResultGUI() {
        setTitle("Student Result Processing System");
        setSize(650, 650);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        panel.add(new JLabel("Student Name:"));
        nameField = new JTextField();
        panel.add(nameField);

        panel.add(new JLabel("Roll Number:"));
        rollField = new JTextField();
        panel.add(rollField);

        String[] subjects = {
            "Java", "DSA", "Mathematics", "CN", "DBMS"
        };

        for (int i = 0; i < 5; i++) {
            panel.add(new JLabel(subjects[i] + " Marks:"));
            markFields[i] = new JTextField();
            panel.add(markFields[i]);
        }

        JButton addButton = new JButton("Add Student");
        JButton resultButton = new JButton("Calculate Rank & Results");
        JButton saveButton = new JButton("Save Report Cards");

        panel.add(addButton);
        panel.add(resultButton);
        panel.add(saveButton);

        output = new JTextArea(15, 45);
        output.setEditable(false);

        add(panel, BorderLayout.NORTH);
        add(new JScrollPane(output), BorderLayout.CENTER);

        addButton.addActionListener(e -> addStudent());
        resultButton.addActionListener(e -> calculateResults());
        saveButton.addActionListener(e -> saveResults());

        setVisible(true);
    }

    void addStudent() {
        try {
            String name = nameField.getText().trim();
            String roll = rollField.getText().trim();

            if (name.isEmpty() || roll.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Please enter name and roll number!");
                return;
            }

            for (Student s : students) {
                if (s.roll.equalsIgnoreCase(roll)) {
                    JOptionPane.showMessageDialog(this,
                        "Roll number already exists!");
                    return;
                }
            }

            int[] marks = new int[5];

            for (int i = 0; i < 5; i++) {
                marks[i] = Integer.parseInt(
                    markFields[i].getText().trim());

                if (marks[i] < 0 || marks[i] > 100) {
                    JOptionPane.showMessageDialog(this,
                        "Marks must be between 0 and 100!");
                    return;
                }
            }

            Student s = new Student(name, roll, marks);
            students.add(s);

            JOptionPane.showMessageDialog(this,
                "Student Added Successfully!");

            nameField.setText("");
            rollField.setText("");

            for (JTextField field : markFields) {
                field.setText("");
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                "Please enter valid numeric marks!");
        }
    }

    void calculateResults() {
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Please add students first!");
            return;
        }

        students.sort((a, b) ->
            Integer.compare(b.total, a.total));

        output.setText("========== STUDENT RESULT REPORT ==========\n\n");

        for (int i = 0; i < students.size(); i++) {
            Student s = students.get(i);

            output.append("Rank: " + (i + 1) + "\n");
            output.append("Name: " + s.name + "\n");
            output.append("Roll Number: " + s.roll + "\n");
            output.append("Total Marks: " + s.total + "/500\n");
            output.append(String.format(
                "Percentage: %.2f%%\n", s.percentage));
            output.append("Grade: " + s.grade + "\n");
            output.append(String.format(
                "CGPA: %.2f\n", s.cgpa));
            output.append("------------------------------------------\n");
        }
    }

    void saveResults() {
        if (students.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "No student records to save!");
            return;
        }

        calculateResults();

        try (BufferedWriter writer =
                 new BufferedWriter(
                     new FileWriter("Student_Report_Cards.txt"))) {

            writer.write(output.getText());

            JOptionPane.showMessageDialog(this,
                "Report Cards Saved Successfully!\n" +
                "File: Student_Report_Cards.txt");

        } catch (IOException ex) {
            JOptionPane.showMessageDialog(this,
                "Error saving file: " + ex.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
            new StudentResultGUI());
    }
}
