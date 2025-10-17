package com.hostel.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String DATABASE_URL = "jdbc:sqlite:hostel_management.db";
    private static Connection connection = null;

    private DatabaseConnection() {
        // Private constructor to prevent instantiation
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                // Load SQLite JDBC driver
                Class.forName("org.sqlite.JDBC");
                connection = DriverManager.getConnection(DATABASE_URL);
                connection.setAutoCommit(true); // Ensure auto-commit is enabled
                System.out.println("Connected to SQLite database successfully!");
                
                // Create tables if they don't exist
                createTables();
            } catch (ClassNotFoundException e) {
                throw new SQLException("SQLite JDBC driver not found", e);
            }
        }
        return connection;
    }

    private static void createTables() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Create rooms table
            String createRoomsTable = """
                CREATE TABLE IF NOT EXISTS rooms (
                    room_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    room_number TEXT UNIQUE NOT NULL,
                    room_type TEXT NOT NULL,
                    capacity INTEGER NOT NULL,
                    current_occupancy INTEGER DEFAULT 0,
                    status TEXT DEFAULT 'AVAILABLE',
                    floor TEXT,
                    description TEXT
                )
                """;

            // Create students table
            String createStudentsTable = """
                CREATE TABLE IF NOT EXISTS students (
                    student_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    email TEXT UNIQUE NOT NULL,
                    phone_number TEXT,
                    date_of_birth DATE,
                    address TEXT,
                    admission_date DATE,
                    room_id INTEGER,
                    status TEXT DEFAULT 'ACTIVE',
                    FOREIGN KEY (room_id) REFERENCES rooms (room_id)
                )
                """;

            stmt.execute(createRoomsTable);
            stmt.execute(createStudentsTable);
            
            System.out.println("Tables created successfully!");
        }
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Database connection closed.");
            }
        } catch (SQLException e) {
            System.err.println("Error closing database connection: " + e.getMessage());
        }
    }

    // Method to initialize sample data
    public static void initializeSampleData() throws SQLException {
        try (Statement stmt = connection.createStatement()) {
            // Check if sample data already exists
            var rs = stmt.executeQuery("SELECT COUNT(*) FROM rooms");
            if (rs.next() && rs.getInt(1) == 0) {
                // Insert sample rooms
                String insertSampleRooms = """
                    INSERT INTO rooms (room_number, room_type, capacity, floor, description) VALUES
                    ('101', 'SINGLE', 1, '1st Floor', 'Single occupancy room with attached bathroom'),
                    ('102', 'DOUBLE', 2, '1st Floor', 'Double occupancy room with shared facilities'),
                    ('103', 'TRIPLE', 3, '1st Floor', 'Triple occupancy room for economy stay'),
                    ('201', 'SINGLE', 1, '2nd Floor', 'Premium single room with balcony'),
                    ('202', 'DOUBLE', 2, '2nd Floor', 'Double room with study area'),
                    ('203', 'QUAD', 4, '2nd Floor', 'Four-bed dormitory style room'),
                    ('301', 'SINGLE', 1, '3rd Floor', 'Top floor single room'),
                    ('302', 'DOUBLE', 2, '3rd Floor', 'Double room with city view')
                    """;
                
                stmt.execute(insertSampleRooms);
                System.out.println("Sample room data inserted successfully!");
            }
        }
    }
}