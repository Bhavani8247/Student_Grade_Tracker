
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

/* ---------- STUDENT CLASS ---------- */
class Student {
    String name;
    int math, science, english, computer;
    int total;
    double average;
    String grade;

    Student(String name, int math, int science, int english, int computer) {
        this.name = name;
        this.math = math;
        this.science = science;
        this.english = english;
        this.computer = computer;
        calculate();
    }

    void calculate() {
        total = math + science + english + computer;
        average = total / 4.0;
        grade = calculateGrade(average);
    }

    static String calculateGrade(double avg) {
        if (avg >= 90) return "A";
        else if (avg >= 80) return "B";
        else if (avg >= 70) return "C";
        else if (avg >= 60) return "D";
        else return "F";
    }
}

/* ---------- MAIN GUI CLASS ---------- */
public class StudentGradeGUI extends JFrame implements ActionListener {

    JTextField nameField, mathField, scienceField, englishField, computerField;
    JButton addBtn, editBtn, deleteBtn, summaryBtn;
    JTable table;
    DefaultTableModel model;

    ArrayList<Student> students = new ArrayList<>();

    StudentGradeGUI() {
        setTitle("Student Grade Management System");
        setSize(900, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        /* ---------- INPUT PANEL ---------- */
        JPanel inputPanel = new JPanel(new GridLayout(2, 5, 10, 5));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Student Details"));

        nameField = new JTextField();
        mathField = new JTextField();
        scienceField = new JTextField();
        englishField = new JTextField();
        computerField = new JTextField();

        inputPanel.add(new JLabel("Name"));
        inputPanel.add(new JLabel("Math"));
        inputPanel.add(new JLabel("Science"));
        inputPanel.add(new JLabel("English"));
        inputPanel.add(new JLabel("Computer"));

        inputPanel.add(nameField);
        inputPanel.add(mathField);
        inputPanel.add(scienceField);
        inputPanel.add(englishField);
        inputPanel.add(computerField);

        /* ---------- BUTTON PANEL ---------- */
        JPanel buttonPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        buttonPanel.setBorder(BorderFactory.createTitledBorder("Actions"));

        addBtn = new JButton("Add");
        editBtn = new JButton("Edit");
        deleteBtn = new JButton("Delete");
        summaryBtn = new JButton("Summary");

        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(summaryBtn);

        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.add(inputPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.EAST);

        add(topPanel, BorderLayout.NORTH);

        /* ---------- TABLE ---------- */
        model = new DefaultTableModel(
                new String[]{"Name", "Math", "Science", "English", "Computer", "Total", "Average", "Grade"}, 0
        );
        table = new JTable(model);
        table.setRowHeight(22);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Student Records"));

        add(scrollPane, BorderLayout.CENTER);

        /* ---------- LISTENERS ---------- */
        addBtn.addActionListener(this);
        editBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        summaryBtn.addActionListener(this);

        // Auto-fill fields when a row is selected
        table.getSelectionModel().addListSelectionListener(e -> {
            int row = table.getSelectedRow();
            if (row >= 0) {
                nameField.setText(model.getValueAt(row, 0).toString());
                mathField.setText(model.getValueAt(row, 1).toString());
                scienceField.setText(model.getValueAt(row, 2).toString());
                englishField.setText(model.getValueAt(row, 3).toString());
                computerField.setText(model.getValueAt(row, 4).toString());
            }
        });

        setVisible(true);
    }

    /* ---------- BUTTON ACTIONS ---------- */
    public void actionPerformed(ActionEvent e) {
        try {
            if (e.getSource() == addBtn) {
                if (!validateInput()) return;

                Student s = new Student(
                        nameField.getText(),
                        Integer.parseInt(mathField.getText()),
                        Integer.parseInt(scienceField.getText()),
                        Integer.parseInt(englishField.getText()),
                        Integer.parseInt(computerField.getText())
                );

                students.add(s);
                model.addRow(new Object[]{
                        s.name, s.math, s.science, s.english, s.computer,
                        s.total, String.format("%.2f", s.average), s.grade
                });

                clearFields();
                JOptionPane.showMessageDialog(this, "Student added successfully!");
            }

            if (e.getSource() == editBtn) {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "Select a row to edit!");
                    return;
                }

                Student s = students.get(row);
                s.name = nameField.getText();
                s.math = Integer.parseInt(mathField.getText());
                s.science = Integer.parseInt(scienceField.getText());
                s.english = Integer.parseInt(englishField.getText());
                s.computer = Integer.parseInt(computerField.getText());
                s.calculate();

                model.setValueAt(s.name, row, 0);
                model.setValueAt(s.math, row, 1);
                model.setValueAt(s.science, row, 2);
                model.setValueAt(s.english, row, 3);
                model.setValueAt(s.computer, row, 4);
                model.setValueAt(s.total, row, 5);
                model.setValueAt(String.format("%.2f", s.average), row, 6);
                model.setValueAt(s.grade, row, 7);

                clearFields();
                JOptionPane.showMessageDialog(this, "Student updated successfully!");
            }

            if (e.getSource() == deleteBtn) {
                int row = table.getSelectedRow();
                if (row == -1) {
                    JOptionPane.showMessageDialog(this, "Select a row to delete!");
                    return;
                }

                students.remove(row);
                model.removeRow(row);
                clearFields();
                JOptionPane.showMessageDialog(this, "Student deleted!");
            }

            if (e.getSource() == summaryBtn) {
                if (students.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "No student data available!");
                    return;
                }

                int highest = Integer.MIN_VALUE;
                int lowest = Integer.MAX_VALUE;
                int sum = 0;

                for (Student s : students) {
                    highest = Math.max(highest, s.total);
                    lowest = Math.min(lowest, s.total);
                    sum += s.total;
                }

                double avg = sum / (double) students.size();

                JOptionPane.showMessageDialog(this,
                        "Class Average Total: " + String.format("%.2f", avg) +
                                "\nHighest Total: " + highest +
                                "\nLowest Total: " + lowest,
                        "Class Summary",
                        JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Enter valid numeric marks (0–100)!");
        }
    }

    /* ---------- HELPER METHODS ---------- */
    boolean validateInput() {
        if (nameField.getText().isEmpty() ||
                mathField.getText().isEmpty() ||
                scienceField.getText().isEmpty() ||
                englishField.getText().isEmpty() ||
                computerField.getText().isEmpty()) {

            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return false;
        }
        return true;
    }

    void clearFields() {
        nameField.setText("");
        mathField.setText("");
        scienceField.setText("");
        englishField.setText("");
        computerField.setText("");
    }

    public static void main(String[] args) {
        new StudentGradeGUI();
    }
}
