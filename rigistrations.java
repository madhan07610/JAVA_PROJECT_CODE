
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.Date;
import java.sql.*;
import javax.swing.*;
import javax.swing.border.AbstractBorder;

class RoundedBorder extends AbstractBorder {
    private int radius;
    private Color color;

    public RoundedBorder(int r, Color c) {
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

interface RegistrationInterface {
    String getStudentName();

    void setStudentName(String n);

    String getStudentId();

    void setStudentId(String id);

    String getCourseId();

    void setCourseId(String cid);

    String getRegistrationId();

    void setRegistrationId(String rid);

    Date getRegistrationDate();

    void setRegistrationDate(Date d);

    void displayInfo();
}

class Registration implements RegistrationInterface {
    private String studentName, studentId, courseId, registrationId;
    private Date registrationDate;
    private static int regCounter = 1001;

    public Registration() {
        this.registrationId = "REG" + (regCounter++);
        this.registrationDate = new Date();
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

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String cid) {
        this.courseId = cid;
    }

    public String getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(String rid) {
        this.registrationId = rid;
    }

    public Date getRegistrationDate() {
        return registrationDate;
    }

    public void setRegistrationDate(Date d) {
        this.registrationDate = d;
    }

    public void displayInfo() {
        System.out.println("\n===== REGISTRATION =====\nReg: " + registrationId + "\nName: " + studentName +
                "\nStu ID: " + studentId + "\nCourse: " + courseId + "\nDate: " + registrationDate
                + "\n==========================\n");
    }
}

public class rigistrations extends JFrame implements ActionListener {
    private ArrayList<Registration> regList = new ArrayList<>();
    private JTextField nameField, idField, courseField, searchField;
    private JButton regBtn, clrBtn, vwBtn, delBtn, backBtn;
    private JTextArea display;
    private JList<String> regDisplay;
    private DefaultListModel<String> model;
    private Color PURPLE = new Color(106, 17, 203), BLUE = new Color(37, 117, 252), DARK = new Color(25, 25, 112),
            GOLD = new Color(255, 215, 0), LIGHT = new Color(240, 248, 255);
    
    // --- DATABASE CONFIGURATION ---
    private String dbUrl = "jdbc:oracle:thin:@localhost:1521:xe";
    private String dbUser = "system";
    private String dbPass = "123456"; // IMPORTANT: Change to your Oracle DB password

    public rigistrations() {
        initializeGUI();
        loadRegistrationsToList();
    }

    private void initializeGUI() {
        setTitle("Student Course Registration System");
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(true);

        JPanel main = new JPanel(new BorderLayout(15, 15)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0, 0, PURPLE, 0, getHeight(), BLUE));
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        main.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JPanel header = createPanel(DARK, 20);
        header.setPreferredSize(new Dimension(800, 80));
        header.setLayout(new BorderLayout());

        backBtn = btn("Back", new Color(220, 20, 60), 15);
        backBtn.setPreferredSize(new Dimension(70, 30));
        backBtn.setFont(new Font("Arial", Font.BOLD, 12));
        JPanel backPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 25));
        backPanel.setOpaque(false);
        backPanel.add(backBtn);
        header.add(backPanel, BorderLayout.WEST);

        JLabel title = new JLabel("STUDENT COURSE REGISTRATION");
        title.setForeground(GOLD);
        title.setFont(new Font("Arial", Font.BOLD, 15));
        title.setHorizontalAlignment(SwingConstants.CENTER);
        JLabel sub = new JLabel("Manage Your Course Enrollments");
        sub.setForeground(new Color(173, 216, 230));
        sub.setFont(new Font("Arial", Font.ITALIC, 12));
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setOpaque(false);
        titlePanel.add(title, BorderLayout.CENTER);
        titlePanel.add(sub, BorderLayout.SOUTH);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        header.add(titlePanel, BorderLayout.CENTER);

        JPanel form = createPanel(LIGHT, 15);
        form.setLayout(new BorderLayout());
        form.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        JPanel formGrid = new JPanel(new GridLayout(3, 2, 15, 15));
        formGrid.setOpaque(false);
        formGrid.add(label("Student Name:", PURPLE));
        nameField = field();
        formGrid.add(nameField);
        formGrid.add(label("Student ID:", PURPLE));
        idField = field();
        formGrid.add(idField);
        formGrid.add(label("Course ID (e.g., CR100):", PURPLE));
        courseField = field();
        formGrid.add(courseField);
        form.add(formGrid, BorderLayout.NORTH);

        JPanel buttons = createPanel(LIGHT, 15);
        buttons.setLayout(new FlowLayout(FlowLayout.CENTER, 15, 12));
        buttons.setBorder(BorderFactory.createEmptyBorder(12, 15, 12, 15));
        regBtn = btn("Register", new Color(34, 139, 34), 20);
        clrBtn = btn("Clear", new Color(220, 20, 60), 20);
        vwBtn = btn("View All", DARK, 20);
        delBtn = btn("Delete", new Color(178, 34, 34), 20);
        buttons.add(regBtn);
        buttons.add(clrBtn);
        buttons.add(vwBtn);
        buttons.add(delBtn);

        JPanel list = createPanel(LIGHT, 15);
        list.setLayout(new BorderLayout(10, 10));
        list.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel listLbl = new JLabel("Registered Students");
        listLbl.setFont(new Font("Arial", Font.BOLD, 13));
        listLbl.setForeground(PURPLE);
        
        // Search Bar Setup
        searchField = new JTextField();
        searchField.setBorder(new RoundedBorder(10, PURPLE));
        searchField.setPreferredSize(new Dimension(100, 30));
        searchField.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) {
                filterRegistrations(searchField.getText());
            }
        });
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setOpaque(false);
        searchPanel.add(listLbl, BorderLayout.NORTH);
        searchPanel.add(searchField, BorderLayout.CENTER);

        model = new DefaultListModel<>();
        regDisplay = new JList<>(model);
        regDisplay.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        regDisplay.setFont(new Font("Courier New", Font.PLAIN, 11));
        regDisplay.setBackground(new Color(255, 255, 240));
        regDisplay.setForeground(DARK);
        JScrollPane listScroll = new JScrollPane(regDisplay);
        listScroll.setBorder(new RoundedBorder(10, PURPLE));
        list.add(searchPanel, BorderLayout.NORTH);
        list.add(listScroll, BorderLayout.CENTER);

        JPanel disp = createPanel(LIGHT, 15);
        disp.setLayout(new BorderLayout(10, 10));
        disp.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        JLabel dispLbl = new JLabel("Registration Details");
        dispLbl.setFont(new Font("Arial", Font.BOLD, 13));
        dispLbl.setForeground(PURPLE);
        display = new JTextArea(5, 50);
        display.setEditable(false);
        display.setFont(new Font("Courier New", Font.PLAIN, 11));
        display.setBackground(new Color(255, 255, 240));
        display.setForeground(DARK);
        display.setLineWrap(true);
        display.setWrapStyleWord(true);
        JScrollPane dispScroll = new JScrollPane(display);
        dispScroll.setBorder(new RoundedBorder(10, PURPLE));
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
        p.setBorder(new RoundedBorder(r, PURPLE));
        return p;
    }

    private JLabel label(String txt, Color c) {
        JLabel l = new JLabel(txt);
        l.setFont(new Font("Arial", Font.BOLD, 14));
        l.setForeground(c);
        return l;
    }

    private JTextField field() {
        JTextField f = new JTextField();
        f.setFont(new Font("Arial", Font.PLAIN, 16));
        f.setBackground(Color.WHITE);
        f.setForeground(DARK);
        f.setBorder(new RoundedBorderLogin(12, PURPLE));
        f.setMargin(new Insets(12, 18, 12, 18));
        f.setMinimumSize(new Dimension(330, 55));
        return f;
    }

    private JButton btn(String txt, Color bg, int r) {
        JButton b = new JButton(txt);
        b.setFont(new Font("Arial", Font.BOLD, 12));
        b.setBackground(bg);
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setBorder(new RoundedBorder(r, bg));
        b.setPreferredSize(new Dimension(120, 38));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(this);
        return b;
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == backBtn) {
            new startingpage();
            dispose();
        }
        if (e.getSource() == regBtn)
            register();
        else if (e.getSource() == clrBtn)
            clear();
        else if (e.getSource() == vwBtn)
            viewAll();
        else if (e.getSource() == delBtn)
            delete();
    }

    private void register() {
        if (nameField.getText().isEmpty() || idField.getText().isEmpty() || courseField.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass)) {
                String nextId = getNextId();
                String sql = "INSERT INTO registrations (registration_id, student_name, student_id, course_id) VALUES (?, ?, ?, ?)";
                
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, nextId);
                    stmt.setString(2, nameField.getText());
                    stmt.setString(3, idField.getText());
                    stmt.setString(4, courseField.getText());
                    
                    int rows = stmt.executeUpdate();
                    if (rows > 0) {
                        JOptionPane.showMessageDialog(this, "Registered Successfully!\nRegistration ID: " + nextId, "Success", JOptionPane.INFORMATION_MESSAGE);
                        clear();
                        loadRegistrationsToList();
                    }
                }
            }
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 2291) { // Integrity constraint violation (FK)
                JOptionPane.showMessageDialog(this, "Error: Invalid Student ID or Course ID.\nPlease ensure they exist in the database.", "Constraint Error", JOptionPane.ERROR_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Driver Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clear() {
        nameField.setText("");
        idField.setText("");
        courseField.setText("");
        display.setText("");
    }

    private void viewAll() {
        StringBuilder s = new StringBuilder("===== ALL REGISTRATIONS (DATABASE) =====\n\n");
        int count = 0;
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT * FROM registrations ORDER BY registration_id ASC")) {
                 
                 while(rs.next()) {
                     count++;
                     s.append(count).append(". Reg ID: ").append(rs.getString("registration_id")).append("\n");
                     s.append("   Student: ").append(rs.getString("student_name")).append(" (").append(rs.getString("student_id")).append(")\n");
                     s.append("   Course: ").append(rs.getString("course_id")).append("\n");
                     s.append("   Date: ").append(rs.getTimestamp("registration_date")).append("\n");
                     s.append("--------------------------------------------------\n");
                 }
            }
        } catch (Exception ex) {
            s.append("Error fetching data: ").append(ex.getMessage());
        }
        if (count == 0) s.append("No registrations found.");
        display.setText(s.toString());
        display.setCaretPosition(0);
    }

    private void delete() {
        String regId = JOptionPane.showInputDialog(this, "Enter Registration ID to delete (e.g., REG1001):");
        if (regId == null || regId.trim().isEmpty()) return;
        
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM registrations WHERE registration_id = ?")) {
                stmt.setString(1, regId);
                int rows = stmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Deleted Registration: " + regId, "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadRegistrationsToList();
                } else {
                    JOptionPane.showMessageDialog(this, "Registration ID not found.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception ex) {
             JOptionPane.showMessageDialog(this, "Database Error: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
        display.setText("");
    }

    private String getNextId() {
        String nextId = "REG1001";
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT MAX(TO_NUMBER(SUBSTR(registration_id, 4))) FROM registrations")) {
                if (rs.next()) {
                    int maxId = rs.getInt(1);
                    if (!rs.wasNull()) {
                        nextId = "REG" + (maxId + 1);
                    }
                }
            }
        } catch (Exception e) {}
        return nextId;
    }

    private void filterRegistrations(String query) {
        model.clear();
        for (Registration r : regList) {
            if (r.getStudentName().toLowerCase().contains(query.toLowerCase()) || 
                r.getRegistrationId().toLowerCase().contains(query.toLowerCase()) ||
                r.getCourseId().toLowerCase().contains(query.toLowerCase())) {
                model.addElement(r.getRegistrationId() + " - " + r.getStudentName() + " (" + r.getCourseId() + ")");
            }
        }
    }

    private void loadRegistrationsToList() {
        model.clear();
        regList.clear();
        try {
            Class.forName("oracle.jdbc.driver.OracleDriver");
            try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPass);
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT registration_id, student_name, course_id FROM registrations ORDER BY registration_id ASC")) {
                while(rs.next()) {
                    Registration r = new Registration();
                    r.setRegistrationId(rs.getString("registration_id"));
                    r.setStudentName(rs.getString("student_name"));
                    r.setCourseId(rs.getString("course_id"));
                    regList.add(r);
                    model.addElement(r.getRegistrationId() + " - " + r.getStudentName() + " (" + r.getCourseId() + ")");
                }
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading registrations: " + e.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
    } // Entry point disabled - use LOGINPAGE.java to start
}
