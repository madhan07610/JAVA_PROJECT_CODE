import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.sql.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.AbstractBorder;
class RoundedBorderCourse extends AbstractBorder {
    private int radius;
    private Color color;
    public RoundedBorderCourse(int r, Color c) {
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
interface CourseInterface {
    String getCourseName();
    void setCourseName(String n);
    String getCourseCode();
    void setCourseCode(String c);
    String getCourseDuration();
    void setCourseDuration(String d);
    double getCourseCost();
    void setCourseCost(double c);
    String getCourseContent();
    void setCourseContent(String c);
    void displayInfo();
}
class Course implements CourseInterface {
    private String courseName, courseCode, courseDuration, courseContent;
    private double courseCost;
    public Course() {
    }
    public String getCourseName() {
        return courseName;
    }
    public void setCourseName(String n) {
        this.courseName = n;
    }
    public String getCourseCode() {
        return courseCode;
    }
    public void setCourseCode(String c) {
        this.courseCode = c;
    }
    public String getCourseDuration() {
        return courseDuration;
    }
    public void setCourseDuration(String d) {
        this.courseDuration = d;
    }
    public double getCourseCost() {
        return courseCost;
    }
    public void setCourseCost(double c) {
        this.courseCost = c;
    }
    public String getCourseContent() {
        return courseContent;
    }
    public void setCourseContent(String c) {
        this.courseContent = c;
    }
    public void displayInfo() {
        System.out.println("\n===== COURSE =====\nName: " + courseName + "\nCode: " + courseCode + "\nDuration: "
                + courseDuration +
                "\nCost: ₹" + courseCost + "\nContent: " + courseContent + "\n==================\n");
    }
}
public class coursesinfo extends JFrame implements ActionListener {
    private ArrayList<Course> courseList = new ArrayList<>();
    private JTextField nameField, codeField, durationField, costField, searchField;
    private JTextArea contentArea, display;
    private JButton addBtn, clrBtn, vwBtn, delBtn, backBtn;
    private JList<String> courseDisplay;
    private DefaultListModel<String> model;
    private Color PURPLE = new Color(106, 17, 203), BLUE = new Color(37, 117, 252), DARK = new Color(25, 25, 112),
            GOLD = new Color(255, 215, 0), LIGHT = new Color(240, 248, 255);

    // --- DATABASE CONFIGURATION ---
    private String dbUrl = "jdbc:oracle:thin:@localhost:1521:xe";
    private String dbUser = "system";
    private String dbPass = "123456"; // IMPORTANT: Change to your Oracle DB password

    public coursesinfo() {
        initializeGUI();
        codeField.setText(getNextId());
        loadCoursesToList();
    }
    private void initializeGUI() {
        setTitle("Student Course Registration System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);
        JPanel main = new JPanel(new BorderLayout(15, 15)) {
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setPaint(new GradientPaint(0, 0, PURPLE, 0, getHeight(), BLUE));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        JPanel header = createPanel(DARK, 20);
        header.setPreferredSize(new Dimension(850, 75));
        header.setLayout(new BorderLayout());
        backBtn = btn("Back", new Color(220, 20, 60), 15);
        backBtn.setPreferredSize(new Dimension(70, 30));
        backBtn.setFont(new Font("Arial", Font.BOLD, 12));
        JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 22));
        backPanel.setOpaque(false);
        backPanel.add(backBtn);
        header.add(backPanel, BorderLayout.WEST);
        JLabel title = new JLabel("COURSE MANAGEMENT SYSTEM");
        title.setForeground(GOLD);
        title.setFont(new Font("Arial", Font.BOLD, 22));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = new JLabel("Manage Your Courses");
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
        form.setLayout(new BorderLayout());
        form.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        JPanel formGrid = new JPanel(new GridLayout(5, 2, 12, 12));
        formGrid.setOpaque(false);
        formGrid.add(label("Course Name:", PURPLE));
        nameField = field();
        formGrid.add(nameField);
        formGrid.add(label("Course Code (Auto):", PURPLE));
        codeField = new JTextField();
        codeField.setEditable(false);
        codeField.setFont(new Font("Arial", Font.PLAIN, 12));
        codeField.setBackground(new Color(220, 220, 220));
        codeField.setBorder(new RoundedBorderCourse(10, PURPLE));
        codeField.setMargin(new Insets(8, 10, 8, 10));
        formGrid.add(codeField);
        formGrid.add(label("Duration (e.g., 6 months):", PURPLE));
        durationField = field();
        formGrid.add(durationField);
        formGrid.add(label("Cost (₹):", PURPLE));
        costField = field();
        formGrid.add(costField);
        formGrid.add(label("Content:", PURPLE));
        contentArea = new JTextArea(2, 30);
        contentArea.setFont(new Font("Arial", Font.PLAIN, 12));
        contentArea.setBackground(Color.WHITE);
        contentArea.setLineWrap(true);
        contentArea.setWrapStyleWord(true);
        contentArea.setBorder(new RoundedBorderCourse(10, PURPLE));
        JScrollPane contentScroll = new JScrollPane(contentArea);
        contentScroll.setBorder(BorderFactory.createEmptyBorder());
        formGrid.add(contentScroll);
        form.add(formGrid, BorderLayout.NORTH);
        JPanel buttons = createPanel(LIGHT, 15);
        buttons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 12));
        buttons.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        addBtn = btn("Add Course", new Color(34, 139, 34), 20);
        clrBtn = btn("Clear", new Color(220, 20, 60), 20);
        vwBtn = btn("Display All", DARK, 20);
        delBtn = btn("Delete", new Color(178, 34, 34), 20);
        buttons.add(addBtn);
        buttons.add(clrBtn);
        buttons.add(vwBtn);
        buttons.add(delBtn);
        JPanel list = createPanel(LIGHT, 15);
        list.setLayout(new BorderLayout(10, 10));
        list.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel listLbl = new JLabel("Courses Added");
        listLbl.setFont(new Font("Arial", Font.BOLD, 13));
        listLbl.setForeground(PURPLE);
        // Search Bar Setup
        searchField = new JTextField();
        searchField.setBorder(new RoundedBorderCourse(10, PURPLE));
        searchField.setPreferredSize(new Dimension(100, 30));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filterCourses(searchField.getText());
            }
        });
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setOpaque(false);
        searchPanel.add(listLbl, BorderLayout.NORTH);
        searchPanel.add(searchField, BorderLayout.CENTER);
        model = new DefaultListModel<>();
        courseDisplay = new JList<>(model);
        courseDisplay.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        courseDisplay.setFont(new Font("Courier New", Font.PLAIN, 11));
        courseDisplay.setBackground(new Color(255, 255, 240));
        courseDisplay.setForeground(DARK);
        JScrollPane listScroll = new JScrollPane(courseDisplay);
        listScroll.setBorder(new RoundedBorderCourse(10, PURPLE));
        list.add(searchPanel, BorderLayout.NORTH);
        list.add(listScroll, BorderLayout.CENTER);
        JPanel disp = createPanel(LIGHT, 15);
        disp.setLayout(new BorderLayout(10, 10));
        disp.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel dispLbl = new JLabel("Course Information Display");
        dispLbl.setFont(new Font("Arial", Font.BOLD, 13));
        dispLbl.setForeground(PURPLE);
        display = new JTextArea(5, 50);
        display.setEditable(false);
        display.setFont(new Font("Courier New", Font.PLAIN, 11));
        display.setBackground(new Color(255, 255, 240));
        display.setForeground(DARK);
        JScrollPane dispScroll = new JScrollPane(display);
        dispScroll.setBorder(new RoundedBorderCourse(10, PURPLE));
        disp.add(dispLbl, BorderLayout.NORTH);
        disp.add(dispScroll, BorderLayout.CENTER);
        JPanel leftPanel = new JPanel(new GridLayout(2, 1, 15, 15));
        leftPanel.setOpaque(false);
        leftPanel.add(list);
        leftPanel.add(disp);
        JPanel rightPanel = new JPanel(new BorderLayout(15, 15));
        rightPanel.setOpaque(false);
        rightPanel.add(form, BorderLayout.CENTER);
        rightPanel.add(buttons, BorderLayout.SOUTH);

        JPanel content = new JPanel(new GridLayout(1, 2, 20, 0));
        content.setOpaque(false);
        content.add(leftPanel);
        content.add(rightPanel);

        main.add(header, BorderLayout.NORTH);
        main.add(content, BorderLayout.CENTER);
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
        p.setBorder(new RoundedBorderCourse(r, PURPLE));
        return p;
    }
    private JLabel label(String txt, Color c) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("Arial", Font.BOLD, 12));
        l.setForeground(c);
        return l;
    }
    private JTextField field() {
        JTextField f = new JTextField(15);
        f.setFont(new Font("Arial", Font.PLAIN, 18));
        f.setBackground(Color.WHITE);
        f.setForeground(DARK);
        f.setBorder(new RoundedBorderCourse(10, PURPLE));
        f.setMargin(new Insets(8, 10, 8, 10));
        return f;
    }
    private JButton btn(String txt, Color bg, int r) {
        JButton b = new JButton(txt);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new RoundedBorderCourse(r, bg));
        b.setPreferredSize(new Dimension(140, 38));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(this);
        return b;
    }
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backBtn) {
            new startingpage();
            dispose();
        }
        if (e.getSource() == addBtn)
            add();
        else if (e.getSource() == clrBtn)
            clear();
        else if (e.getSource() == vwBtn)
            viewAll();
        else if (e.getSource() == delBtn)
            delete();
    }
    private void add() {
        if (nameField.getText().isEmpty() || durationField.getText().isEmpty() || costField.getText().isEmpty()
                || contentArea.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            String newId = codeField.getText();

            Course c = new Course();
            c.setCourseCode(newId);
            c.setCourseName(nameField.getText());
            c.setCourseDuration(durationField.getText());
            c.setCourseCost(Double.parseDouble(costField.getText()));
            c.setCourseContent(contentArea.getText());

            // JDBC INSERT
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 PreparedStatement stmt = conn.prepareStatement(
                     "INSERT INTO courses (course_code, course_name, duration, course_cost, course_content) VALUES (?, ?, ?, ?, ?)")) {
                
                stmt.setString(1, c.getCourseCode());
                stmt.setString(2, c.getCourseName());
                stmt.setString(3, c.getCourseDuration());
                stmt.setDouble(4, c.getCourseCost());
                stmt.setString(5, c.getCourseContent());

                stmt.executeUpdate();

                JOptionPane.showMessageDialog(this, "Course Added Successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                clear();
                loadCoursesToList();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Invalid cost!", "Error", JOptionPane.ERROR_MESSAGE);
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Driver Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    private void clear() {
        nameField.setText("");
        durationField.setText("");
        costField.setText("");
        contentArea.setText("");
        codeField.setText(getNextId());
        display.setText("");
    }
    private void viewAll() {
        StringBuilder s = new StringBuilder("===== ALL COURSES (DATABASE) =====\n\n");
        int count = 0;
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM courses ORDER BY course_code ASC")) {
                
                while (rs.next()) {
                    count++;
                    s.append(count).append(". Code: ").append(rs.getString("course_code")).append("\n");
                    s.append("   Name: ").append(rs.getString("course_name")).append("\n");
                    s.append("   Duration: ").append(rs.getString("duration")).append("\n");
                    s.append("   Cost: ₹").append(rs.getDouble("course_cost")).append("\n");
                    s.append("   Content: ").append(rs.getString("course_content")).append("\n");
                    s.append("--------------------------------------------------\n");
                }
            }
        } catch (Exception e) {
             s.append("Error fetching data: ").append(e.getMessage());
        }
        if (count == 0) s.append("No courses found in database.");
        display.setText(s.toString());
        display.setCaretPosition(0);
    }
    private void delete() {
        String courseCodeToDelete = JOptionPane.showInputDialog(this, "Enter the Course ID to delete (e.g., CR101):", "Delete Course", JOptionPane.QUESTION_MESSAGE);

        if (courseCodeToDelete == null || courseCodeToDelete.trim().isEmpty()) {
            return;
        }
        
        courseCodeToDelete = courseCodeToDelete.trim().toUpperCase();

        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM courses WHERE course_code = ?")) {
                
                stmt.setString(1, courseCodeToDelete);
                int rowsAffected = stmt.executeUpdate();
                
                if (rowsAffected > 0) {
                     JOptionPane.showMessageDialog(this, "Course '" + courseCodeToDelete + "' deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                     loadCoursesToList();
                } else {
                    JOptionPane.showMessageDialog(this, "Course ID '" + courseCodeToDelete + "' not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        display.setText("");
    }

    private void filterCourses(String query) {
        model.clear();
        for (Course c : courseList) {
            if (c.getCourseName().toLowerCase().contains(query.toLowerCase()) || 
                c.getCourseCode().toLowerCase().contains(query.toLowerCase())) {
                model.addElement(c.getCourseCode() + " - " + c.getCourseName());
            }
        }
    }

    private String getNextId() {
        String nextId = "CR100";
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT MAX(TO_NUMBER(SUBSTR(course_code, 3))) FROM courses")) {
                if (rs.next()) {
                    int maxId = rs.getInt(1);
                    if (!rs.wasNull()) {
                        nextId = "CR" + (maxId + 1);
                    }
                }
            }
        } catch (Exception e) {}
        return nextId;
    }

    private void loadCoursesToList() {
        model.clear();
        courseList.clear();
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT course_code, course_name FROM courses ORDER BY course_code ASC")) {
                
                while (rs.next()) {
                    Course c = new Course();
                    c.setCourseCode(rs.getString("course_code"));
                    c.setCourseName(rs.getString("course_name"));
                    courseList.add(c);
                    model.addElement(c.getCourseCode() + " - " + c.getCourseName());
                }
            }
        } catch (Exception e) {
             JOptionPane.showMessageDialog(this, "Error loading courses: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void main(String[] args) {
    } // Entry point disabled - use LOGINPAGE.java to start
}
