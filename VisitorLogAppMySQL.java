import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Interface for visitor actions
interface VisitorActions {
    void checkIn(String name, String purpose);
    void checkOut(String name);
}

// MySQL-based implementation of VisitorActions
class VisitorDatabaseManager implements VisitorActions {
    Connection conn;
    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // ✅ Constructor - Database connection goes here (INSIDE)
    public VisitorDatabaseManager() {
        try {
            // Explicitly load the JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");

            // Establish the connection (with additional options)
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/organization_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "visitoruser",
                "1234"   // <-- change to your MySQL root password or "" if none
            );

            System.out.println("✅ Connected to MySQL successfully using Connector/J 9.5.0!");
        } catch (Exception e) {
            System.out.println("❌ MySQL Connection failed!");
            e.printStackTrace();
        }
    }

    @Override
    public void checkIn(String name, String purpose) {
        try {
            if (conn == null) {
                System.out.println("❌ Connection is null!");
                return;
            }
            String sql = "INSERT INTO visitor_log (name, purpose, check_in_time) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, purpose);
            stmt.setString(3, LocalDateTime.now().format(dtf));
            int rows = stmt.executeUpdate();
            stmt.close();

            if (rows > 0) {
                System.out.println("✅ Visitor added successfully: " + name);
            } else {
                System.out.println("⚠️ No rows inserted!");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void checkOut(String name) {
        try {
            if (conn == null) {
                System.out.println("❌ Connection is null!");
                return;
            }
            String sql = "UPDATE visitor_log SET check_out_time = ? WHERE name = ? AND check_out_time IS NULL";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, LocalDateTime.now().format(dtf));
            stmt.setString(2, name);
            int rows = stmt.executeUpdate();
            stmt.close();

            if (rows > 0) {
                System.out.println("✅ Visitor checked out: " + name);
            } else {
                System.out.println("⚠️ No rows updated for " + name);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getVisitorLog() {
        StringBuilder log = new StringBuilder();
        try {
            if (conn == null) {
                System.out.println("❌ Connection is null when fetching data!");
                return "Database not connected!";
            }
            String sql = "SELECT * FROM visitor_log ORDER BY id DESC";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                log.append("Name: ").append(rs.getString("name"))
                        .append(" | Purpose: ").append(rs.getString("purpose"))
                        .append(" | Check-In: ").append(rs.getString("check_in_time"))
                        .append(" | Check-Out: ")
                        .append(rs.getString("check_out_time") == null ? "Not yet" : rs.getString("check_out_time"))
                        .append("\n");
            }
            rs.close();
            stmt.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
        return log.toString();
    }
}

// GUI Application
public class VisitorLogAppMySQL {
    private VisitorDatabaseManager dbManager = new VisitorDatabaseManager();

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new VisitorLogAppMySQL().createGUI());
    }

    public void createGUI() {
        JFrame frame = new JFrame("Visitor Log System - Organization Entry");
        frame.setSize(550, 500);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setLayout(new BorderLayout());

        // Header Panel
        JPanel headerPanel = new JPanel();
        headerPanel.setBackground(new Color(45, 118, 232));
        JLabel header = new JLabel("Visitor Log System");
        header.setFont(new Font("SansSerif", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        headerPanel.add(header);
        frame.add(headerPanel, BorderLayout.NORTH);

        // Input Panel
        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        inputPanel.setBackground(new Color(240, 248, 255));

        JLabel nameLabel = new JLabel("Visitor Name:");
        JTextField nameField = new JTextField();
        JLabel purposeLabel = new JLabel("Purpose:");
        JTextField purposeField = new JTextField();

        JButton checkInBtn = new JButton("Check-In");
        JButton checkOutBtn = new JButton("Check-Out");

        checkInBtn.setBackground(new Color(72, 201, 176));
        checkInBtn.setForeground(Color.WHITE);
        checkInBtn.setFont(new Font("Arial", Font.BOLD, 14));

        checkOutBtn.setBackground(new Color(231, 76, 60));
        checkOutBtn.setForeground(Color.WHITE);
        checkOutBtn.setFont(new Font("Arial", Font.BOLD, 14));

        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(purposeLabel);
        inputPanel.add(purposeField);
        inputPanel.add(checkInBtn);
        inputPanel.add(checkOutBtn);

        frame.add(inputPanel, BorderLayout.CENTER);

        // Log area
        JTextArea logArea = new JTextArea(10, 40);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Visitor Log"));
        frame.add(scrollPane, BorderLayout.SOUTH);

        // Button actions
        checkInBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String purpose = purposeField.getText().trim();
            if (name.isEmpty() || purpose.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter both name and purpose!");
            } else {
                dbManager.checkIn(name, purpose);
                JOptionPane.showMessageDialog(frame, "Visitor Checked-In Successfully!");
                logArea.setText(dbManager.getVisitorLog());
            }
        });

        checkOutBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(frame, "Please enter the visitor name to check out!");
            } else {
                dbManager.checkOut(name);
                JOptionPane.showMessageDialog(frame, "Visitor Checked-Out Successfully!");
                logArea.setText(dbManager.getVisitorLog());
            }
        });

        // Load initial visitor log
        logArea.setText(dbManager.getVisitorLog());

        frame.setVisible(true);
    }
}
