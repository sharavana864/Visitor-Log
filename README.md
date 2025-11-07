# 🏢 Visitor Log Management System

A **Java-based desktop application** that manages visitor check-ins and check-outs using **MySQL** as a backend.  
This project demonstrates **Object-Oriented Programming (OOP)**, **JDBC connectivity**, and a **GUI built with Java Swing**.

---

## 🚀 Features

- ✅ **Check-In:** Add visitor details (name, purpose, timestamp)  
- ✅ **Check-Out:** Update exit time for existing visitors  
- ✅ **MySQL Integration:** Persistent data storage using JDBC  
- ✅ **User-Friendly GUI:** Built with Java Swing  
- ✅ **Real-Time Log View:** Displays all records dynamically  
- ✅ **Export Ready:** Data can be exported from SQL into sheets  

---

## 🧠 Tech Stack

| Layer | Technology Used |
|--------|----------------|
| **Frontend (UI)** | Java Swing |
| **Backend Logic** | Core Java (OOP Concepts) |
| **Database** | MySQL |
| **Connectivity** | JDBC |
| **Database Driver** | mysql-connector-j-9.5.0.jar |
| **IDE (Optional)** | Eclipse / IntelliJ / VS Code |

---

## 🗂️ Project Structure
D:\visitor log sql
│
├── VisitorLogAppMySQL.java # Main program file
├── lib
│ └── mysql-connector-j-9.5.0.jar # JDBC driver
├── organization_db.sql # SQL script for DB setup
└── README.md # Project documentation


## ⚙️ Database Setup (MySQL)

### Step 1: Create Database
```sql
CREATE DATABASE organization_db;
USE organization_db;
Step 2: Create Table
CREATE TABLE visitor_log (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100),
    purpose VARCHAR(200),
    check_in_time DATETIME,
    check_out_time DATETIME
);

🧩 Java Code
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

// Database Manager
class VisitorDatabaseManager implements VisitorActions {
    Connection conn;
    DateTimeFormatter dtf = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public VisitorDatabaseManager() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/organization_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                "root",
                "yourpassword"
            );
            System.out.println("✅ Connected to MySQL successfully!");
        } catch (Exception e) {
            System.out.println("❌ MySQL Connection Failed!");
            e.printStackTrace();
        }
    }

    @Override
    public void checkIn(String name, String purpose) {
        try {
            String sql = "INSERT INTO visitor_log (name, purpose, check_in_time) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, name);
            stmt.setString(2, purpose);
            stmt.setString(3, LocalDateTime.now().format(dtf));
            stmt.executeUpdate();
            stmt.close();
            System.out.println("✅ Visitor Checked-In: " + name);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void checkOut(String name) {
        try {
            String sql = "UPDATE visitor_log SET check_out_time = ? WHERE name = ? AND check_out_time IS NULL";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, LocalDateTime.now().format(dtf));
            stmt.setString(2, name);
            stmt.executeUpdate();
            stmt.close();
            System.out.println("✅ Visitor Checked-Out: " + name);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public String getVisitorLog() {
        StringBuilder log = new StringBuilder();
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT * FROM visitor_log ORDER BY id DESC");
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

// GUI Class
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

        JPanel inputPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 10, 40));
        inputPanel.setBackground(new Color(240, 248, 255));

        JLabel nameLabel = new JLabel("Visitor Name:");
        JTextField nameField = new JTextField();
        JLabel purposeLabel = new JLabel("Purpose:");
        JTextField purposeField = new JTextField();

        JButton checkInBtn = new JButton("Check-In");
        JButton checkOutBtn = new JButton("Check-Out");

        inputPanel.add(nameLabel);
        inputPanel.add(nameField);
        inputPanel.add(purposeLabel);
        inputPanel.add(purposeField);
        inputPanel.add(checkInBtn);
        inputPanel.add(checkOutBtn);

        JTextArea logArea = new JTextArea(10, 40);
        logArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Visitor Log"));

        frame.add(inputPanel, BorderLayout.CENTER);
        frame.add(scrollPane, BorderLayout.SOUTH);

        checkInBtn.addActionListener(e -> {
            dbManager.checkIn(nameField.getText(), purposeField.getText());
            logArea.setText(dbManager.getVisitorLog());
        });

        checkOutBtn.addActionListener(e -> {
            dbManager.checkOut(nameField.getText());
            logArea.setText(dbManager.getVisitorLog());
        });

        frame.setVisible(true);
    }
}


