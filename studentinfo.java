

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

class RoundedBorderStudent extends AbstractBorder {
    private int radius;
    private Color color;

    public RoundedBorderStudent(int r, Color c) {
        this.radius = r;
        this.color = c;
    }

    public void paintBorder(Component c, Graphics g, int x, int y, int w, int h) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(color);
        g2.setStroke(new BasicStroke(2));
        g2.drawRoundRect(x, y, w - 1, h - 1, radius, radius);
    }
}

interface StudentInterface {
    String getStudentName();

    void setStudentName(String n);

    String getStudentId();

    void setStudentId(String id);

    String getDateOfBirth();

    void setDateOfBirth(String d);

    int getAge();

    void setAge(int a);

    String getGmail();

    void setGmail(String g);

    String getFatherName();

    void setFatherName(String f);

    String getDepartment();

    void setDepartment(String d);

    String getGender();

    void setGender(String g);

    void displayInfo();
}

class Student implements StudentInterface {
    private String studentName, studentId, dateOfBirth, gmail, fatherName, department, gender;
    private int age;

    public Student() {
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String n) {
        this.studentName = n;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String id) {
        this.studentId = id;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String d) {
        this.dateOfBirth = d;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int a) {
        this.age = a;
    }

    public String getGmail() {
        return gmail;
    }

    public void setGmail(String g) {
        this.gmail = g;
    }

    public String getFatherName() {
        return fatherName;
    }

    public void setFatherName(String f) {
        this.fatherName = f;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String d) {
        this.department = d;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String g) {
        this.gender = g;
    }

    public void displayInfo() {
        System.out.println("\n===== STUDENT INFO =====\nName: " + studentName + "\nID: " + studentId + "\nDOB: "
                + dateOfBirth + "\nAge: " + age +
                "\nGmail: " + gmail + "\nFather: " + fatherName + "\nDept: " + department + "\nGender: " + gender
                + "\n=======================\n");
    }
}

public class studentinfo extends JFrame implements ActionListener {
    private Student student;
    private JTextField nameField, idField, dobField, ageField, gmailField, fatherNameField, searchField;
    private JComboBox<String> departmentCombo, genderCombo;
    private JButton submitBtn, clearBtn, displayBtn, backBtn;
    private JTextArea infoDisplay;
    private Color PURPLE = new Color(106, 17, 203), BLUE = new Color(37, 117, 252), DARK = new Color(25, 25, 112),
            GOLD = new Color(255, 215, 0), LIGHT = new Color(240, 248, 255);

    // --- DATABASE CONFIGURATION ---
    private String dbUrl = "jdbc:oracle:thin:@localhost:1521:xe";
    private String dbUser = "system";
    private String dbPass = "123456"; // IMPORTANT: Change to your Oracle DB password

    public studentinfo() {
        student = new Student();
        student.setStudentId(getNextId());
        initializeGUI();
    }

    private void initializeGUI() {
        setTitle("Student Course Registration System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        JPanel main = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, PURPLE, 0, getHeight(), BLUE));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };

        JPanel card = new JPanel(new BorderLayout(15, 15)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(LIGHT);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                super.paintComponent(g);
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = createPanel(DARK, 20);
        header.setPreferredSize(new Dimension(650, 70));
        header.setLayout(new BorderLayout());

        backBtn = btn("Back", new Color(220, 20, 60), 15);
        backBtn.setPreferredSize(new Dimension(70, 30));
        backBtn.setFont(new Font("Arial", Font.BOLD, 12));
        JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 20));
        backPanel.setOpaque(false);
        backPanel.add(backBtn);
        header.add(backPanel, BorderLayout.WEST);

        JLabel title = new JLabel("STUDENT INFORMATION FORM");
        title.setForeground(GOLD);
        title.setFont(new Font("Arial", Font.BOLD, 13));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = new JLabel("Manage Student Records");
        sub.setForeground(new Color(173, 216, 230));
        sub.setFont(new Font("Arial", Font.ITALIC, 11));
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.CENTER);
        titlePanel.add(sub, BorderLayout.SOUTH);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        header.add(titlePanel, BorderLayout.CENTER);

        JPanel form = createPanel(LIGHT, 15);
        form.setLayout(new GridLayout(9, 2, 12, 12));
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        form.add(label("Student Name:", PURPLE));
        nameField = field();
        form.add(nameField);
        form.add(label("Student ID (Auto):", PURPLE));
        idField = new JTextField(student.getStudentId());
        idField.setEditable(false);
        idField.setFont(new Font("Arial", Font.PLAIN, 12));
        idField.setBackground(new Color(220, 220, 220));
        idField.setBorder(new RoundedBorderStudent(10, PURPLE));
        idField.setMargin(new Insets(8, 10, 8, 10));
        form.add(idField);
        form.add(label("Date of Birth (DD/MM/YYYY):", PURPLE));
        dobField = field();
        form.add(dobField);
        form.add(label("Age:", PURPLE));
        ageField = field();
        form.add(ageField);
        form.add(label("Gmail:", PURPLE));
        gmailField = field();
        form.add(gmailField);
        form.add(label("Father Name:", PURPLE));
        fatherNameField = field();
        form.add(fatherNameField);
        form.add(label("Department:", PURPLE));
        departmentCombo = combo(
                new String[] { "Select Dept", "CS", "Electronics", "Mechanical", "Civil", "Electrical", "IT" });
        form.add(departmentCombo);
        form.add(label("Gender:", PURPLE));
        genderCombo = combo(new String[] { "Select", "Male", "Female", "Other" });
        form.add(genderCombo);

        JPanel buttons = createPanel(LIGHT, 15);
        buttons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 12));
        buttons.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        submitBtn = btn("Submit", new Color(34, 139, 34), 20);
        clearBtn = btn("Clear", new Color(220, 20, 60), 20);
        displayBtn = btn("Display Info", DARK, 20);
        buttons.add(submitBtn);
        buttons.add(clearBtn);
        buttons.add(displayBtn);

        JPanel disp = createPanel(LIGHT, 15);
        disp.setLayout(new BorderLayout(10, 10));
        disp.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel dispLbl = new JLabel("Display Information");
        dispLbl.setFont(new Font("Arial", Font.BOLD, 13));
        dispLbl.setForeground(PURPLE);

        // Search Bar Setup
        searchField = new JTextField();
        searchField.setBorder(new RoundedBorderStudent(10, PURPLE));
        searchField.setPreferredSize(new Dimension(100, 30));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filterStudents(searchField.getText());
            }
        });
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setOpaque(false);
        searchPanel.add(dispLbl, BorderLayout.NORTH);
        searchPanel.add(searchField, BorderLayout.CENTER);

        infoDisplay = new JTextArea(6, 40);
        infoDisplay.setEditable(false);
        infoDisplay.setFont(new Font("Courier New", Font.PLAIN, 11));
        infoDisplay.setBackground(new Color(255, 255, 240));
        infoDisplay.setForeground(DARK);
        JScrollPane scroll = new JScrollPane(infoDisplay);
        scroll.setBorder(new RoundedBorderStudent(10, PURPLE));
        disp.add(searchPanel, BorderLayout.NORTH);
        disp.add(scroll, BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new BorderLayout(15, 15));
        rightPanel.setOpaque(false);
        rightPanel.add(form, BorderLayout.CENTER);
        rightPanel.add(buttons, BorderLayout.SOUTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 20, 0));
        content.setOpaque(false);
        content.add(disp);
        content.add(rightPanel);

        card.add(header, BorderLayout.NORTH);
        card.add(content, BorderLayout.CENTER);

        main.add(card);
        add(main);
        setVisible(true);
    }

    private JPanel createPanel(Color bg, int r) {
        JPanel p = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), r, r);
                super.paintComponent(g);
            }
        };
        p.setOpaque(false);
        p.setBorder(new RoundedBorderStudent(r, PURPLE));
        return p;
    }

    private JLabel label(String txt, Color c) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("Arial", Font.BOLD, 12));
        l.setForeground(c);
        return l;
    }

    private JTextField field() {
        JTextField f = new JTextField();
        f.setFont(new Font("Arial", Font.PLAIN, 18));
        f.setBackground(Color.WHITE);
        f.setForeground(DARK);
        f.setBorder(new RoundedBorderStudent(10, PURPLE));
        f.setMargin(new Insets(8, 10, 8, 10));
        return f;
    }

    private JComboBox<String> combo(String[] items) {
        JComboBox<String> c = new JComboBox<>(items);
        c.setFont(new Font("Arial", Font.PLAIN, 12));
        c.setBackground(Color.WHITE);
        c.setForeground(DARK);
        c.setBorder(new RoundedBorderStudent(10, PURPLE));
        return c;
    }

    private JButton btn(String txt, Color bg, int r) {
        JButton b = new JButton(txt);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new RoundedBorderStudent(r, bg));
        b.setPreferredSize(new Dimension(120, 38));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(this);
        return b;
    }

    public void actionPerformed(java.awt.event.ActionEvent e) {
        if (e.getSource() == backBtn) {
            new startingpage();
            dispose();
        }
        if (e.getSource() == submitBtn)
            submit();
        else if (e.getSource() == clearBtn)
            clear();
        else if (e.getSource() == displayBtn)
            display();
    }

    private void submit() {
        if (nameField.getText().isEmpty() || dobField.getText().isEmpty() || ageField.getText().isEmpty()
                || gmailField.getText().isEmpty() ||
                fatherNameField.getText().isEmpty() || departmentCombo.getSelectedIndex() == 0
                || genderCombo.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            int studentAge = Integer.parseInt(ageField.getText());

            // Set student object properties before saving
            student.setStudentName(nameField.getText());
            student.setDateOfBirth(dobField.getText());
            student.setAge(studentAge);
            student.setGmail(gmailField.getText());
            student.setFatherName(fatherNameField.getText());
            student.setDepartment((String) departmentCombo.getSelectedItem());
            student.setGender((String) genderCombo.getSelectedItem());

            // Load driver and connect to DB
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO students (student_id, student_name, date_of_birth, age, gmail, father_name, department, gender) VALUES (?, ?, ?, ?, ?, ?, ?, ?)")) {

                // Set PreparedStatement parameters from the student object
                stmt.setString(1, student.getStudentId());
                stmt.setString(2, student.getStudentName());
                stmt.setString(3, student.getDateOfBirth());
                stmt.setInt(4, student.getAge());
                stmt.setString(5, student.getGmail());
                stmt.setString(6, student.getFatherName());
                stmt.setString(7, student.getDepartment());
                stmt.setString(8, student.getGender());

                // Execute the update
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    JOptionPane.showMessageDialog(this, "Student record saved successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    student.displayInfo(); // Log to console for verification
                    clear(); // Clear form for the next entry
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to save the student record.", "Database Error", JOptionPane.ERROR_MESSAGE);
                }

            } catch (SQLException ex) {
                // Handle potential primary key violation (duplicate student ID)
                if (ex.getErrorCode() == 1) { // ORA-00001: unique constraint violated
                     JOptionPane.showMessageDialog(this, "Error: A student with ID '" + student.getStudentId() + "' already exists in the database.", "Duplicate Entry", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    ex.printStackTrace();
                }
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a valid number!", "Input Error", JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "CRITICAL ERROR: Oracle JDBC driver (ojdbc) not found. Please add it to your project's libraries.", "Missing Driver", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clear() {
        nameField.setText("");
        dobField.setText("");
        ageField.setText("");
        gmailField.setText("");
        fatherNameField.setText("");
        departmentCombo.setSelectedIndex(0);
        genderCombo.setSelectedIndex(0);
        infoDisplay.setText("");
        student = new Student();
        student.setStudentId(getNextId());
        idField.setText(student.getStudentId());
    }

    private void display() {
        StringBuilder s = new StringBuilder("===== STUDENT DATABASE RECORDS =====\n\n");
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM students ORDER BY student_id ASC")) {

                int count = 0;
                while (rs.next()) {
                    count++;
                    s.append(count).append(". ID: ").append(rs.getString("student_id")).append("\n");
                    s.append("   Name: ").append(rs.getString("student_name")).append("\n");
                    s.append("   DOB: ").append(rs.getString("date_of_birth")).append(" | Age: ").append(rs.getInt("age")).append("\n");
                    s.append("   Email: ").append(rs.getString("gmail")).append("\n");
                    s.append("   Father: ").append(rs.getString("father_name")).append("\n");
                    s.append("   Dept: ").append(rs.getString("department")).append(" | Gender: ").append(rs.getString("gender")).append("\n");
                    s.append("--------------------------------------------------\n");
                }
                if (count == 0) s.append("No records found in database.");
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Driver Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        infoDisplay.setText(s.toString());
        infoDisplay.setCaretPosition(0);
    }

    private void filterStudents(String query) {
        StringBuilder s = new StringBuilder("===== SEARCH RESULTS =====\n\n");
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 PreparedStatement stmt = conn.prepareStatement("SELECT * FROM students WHERE LOWER(student_name) LIKE ? OR LOWER(student_id) LIKE ? ORDER BY student_id ASC")) {
                
                String searchPattern = "%" + query.toLowerCase() + "%";
                stmt.setString(1, searchPattern);
                stmt.setString(2, searchPattern);
                
                ResultSet rs = stmt.executeQuery();

                int count = 0;
                while (rs.next()) {
                    count++;
                    s.append(count).append(". ID: ").append(rs.getString("student_id")).append("\n");
                    s.append("   Name: ").append(rs.getString("student_name")).append("\n");
                    s.append("   DOB: ").append(rs.getString("date_of_birth")).append(" | Age: ").append(rs.getInt("age")).append("\n");
                    s.append("   Email: ").append(rs.getString("gmail")).append("\n");
                    s.append("   Father: ").append(rs.getString("father_name")).append("\n");
                    s.append("   Dept: ").append(rs.getString("department")).append(" | Gender: ").append(rs.getString("gender")).append("\n");
                    s.append("--------------------------------------------------\n");
                }
                if (count == 0) s.append("No records found matching '" + query + "'.");
            } catch (SQLException ex) {
                 s.append("Error: ").append(ex.getMessage());
            }
        } catch (ClassNotFoundException ex) {
            s.append("Driver Error: ").append(ex.getMessage());
        }
        infoDisplay.setText(s.toString());
        infoDisplay.setCaretPosition(0);
    }

    private String getNextId() {
        String nextId = "STU100";
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT MAX(TO_NUMBER(SUBSTR(student_id, 4))) FROM students")) {
                if (rs.next()) {
                    int maxId = rs.getInt(1);
                    if (!rs.wasNull()) {
                        nextId = "STU" + (maxId + 1);
                    }
                }
            }
        } catch (Exception e) {}
        return nextId;
    }

    public static void main(String[] args) {
    } // Entry point disabled - use LOGINPAGE.java to start
}
