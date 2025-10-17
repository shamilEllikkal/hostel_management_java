package com.hostel.dao;

import com.hostel.model.Student;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public boolean addStudent(Student student) throws SQLException {
        String sql = """
            INSERT INTO students (first_name, last_name, email, phone_number, 
                                date_of_birth, address, admission_date, room_id, status)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, student.getFirstName());
            pstmt.setString(2, student.getLastName());
            pstmt.setString(3, student.getEmail());
            pstmt.setString(4, student.getPhoneNumber());
            pstmt.setDate(5, student.getDateOfBirth() != null ? Date.valueOf(student.getDateOfBirth()) : null);
            pstmt.setString(6, student.getAddress());
            pstmt.setDate(7, Date.valueOf(student.getAdmissionDate()));
            if (student.getRoomId() != null) {
                pstmt.setInt(8, student.getRoomId());
            } else {
                pstmt.setNull(8, Types.INTEGER);
            }
            pstmt.setString(9, student.getStatus());

            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated student ID
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        student.setStudentId(rs.getInt(1));
                    }
                }
                
                // Update room occupancy if room is assigned
                if (student.getRoomId() != null) {
                    updateRoomOccupancy(student.getRoomId(), 1);
                }
                return true;
            }
            return false;
        }
    }

    public boolean updateStudent(Student student) throws SQLException {
        String sql = """
            UPDATE students SET first_name = ?, last_name = ?, email = ?, 
                              phone_number = ?, date_of_birth = ?, address = ?, 
                              room_id = ?, status = ?
            WHERE student_id = ?
            """;

        // Get current room assignment to handle occupancy changes
        Integer oldRoomId = getCurrentRoomId(student.getStudentId());

        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hostel_management.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, student.getFirstName());
            pstmt.setString(2, student.getLastName());
            pstmt.setString(3, student.getEmail());
            pstmt.setString(4, student.getPhoneNumber());
            pstmt.setDate(5, student.getDateOfBirth() != null ? Date.valueOf(student.getDateOfBirth()) : null);
            pstmt.setString(6, student.getAddress());
            if (student.getRoomId() != null) {
                pstmt.setInt(7, student.getRoomId());
            } else {
                pstmt.setNull(7, Types.INTEGER);
            }
            pstmt.setString(8, student.getStatus());
            pstmt.setInt(9, student.getStudentId());

            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Handle room occupancy changes
                if (oldRoomId != null && !oldRoomId.equals(student.getRoomId())) {
                    updateRoomOccupancy(oldRoomId, -1); // Decrease old room
                }
                if (student.getRoomId() != null && !student.getRoomId().equals(oldRoomId)) {
                    updateRoomOccupancy(student.getRoomId(), 1); // Increase new room
                }
                return true;
            }
            return false;
        }
    }

    public boolean deleteStudent(int studentId) throws SQLException {
        // Get room ID before deletion to update occupancy
        Integer roomId = getCurrentRoomId(studentId);
        
        String sql = "DELETE FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Update room occupancy if student was assigned to a room
                if (roomId != null) {
                    updateRoomOccupancy(roomId, -1);
                }
                return true;
            }
            return false;
        }
    }

    public Student getStudentById(int studentId) throws SQLException {
        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToStudent(rs);
                }
            }
        }
        return null;
    }

    public List<Student> getAllStudents() throws SQLException {
        String sql = "SELECT * FROM students ORDER BY last_name, first_name";
        List<Student> students = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                students.add(mapResultSetToStudent(rs));
            }
        }
        return students;
    }

    public List<Student> getStudentsByRoom(int roomId) throws SQLException {
        String sql = "SELECT * FROM students WHERE room_id = ? AND status = 'ACTIVE'";
        List<Student> students = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, roomId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    public List<Student> searchStudents(String searchTerm) throws SQLException {
        String sql = """
            SELECT * FROM students 
            WHERE LOWER(first_name) LIKE LOWER(?) 
               OR LOWER(last_name) LIKE LOWER(?) 
               OR LOWER(email) LIKE LOWER(?)
            ORDER BY last_name, first_name
            """;
        List<Student> students = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            String searchPattern = "%" + searchTerm + "%";
            pstmt.setString(1, searchPattern);
            pstmt.setString(2, searchPattern);
            pstmt.setString(3, searchPattern);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    students.add(mapResultSetToStudent(rs));
                }
            }
        }
        return students;
    }

    private Student mapResultSetToStudent(ResultSet rs) throws SQLException {
        Student student = new Student();
        student.setStudentId(rs.getInt("student_id"));
        student.setFirstName(rs.getString("first_name"));
        student.setLastName(rs.getString("last_name"));
        student.setEmail(rs.getString("email"));
        student.setPhoneNumber(rs.getString("phone_number"));
        
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) {
            student.setDateOfBirth(dob.toLocalDate());
        }
        
        student.setAddress(rs.getString("address"));
        
        Date admissionDate = rs.getDate("admission_date");
        if (admissionDate != null) {
            student.setAdmissionDate(admissionDate.toLocalDate());
        }
        
        int roomId = rs.getInt("room_id");
        if (!rs.wasNull()) {
            student.setRoomId(roomId);
        }
        
        student.setStatus(rs.getString("status"));
        return student;
    }

    private Integer getCurrentRoomId(int studentId) throws SQLException {
        String sql = "SELECT room_id FROM students WHERE student_id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hostel_management.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    int roomId = rs.getInt("room_id");
                    return rs.wasNull() ? null : roomId;
                }
            }
        }
        return null;
    }

    private void updateRoomOccupancy(int roomId, int change) throws SQLException {
        String sql = "UPDATE rooms SET current_occupancy = current_occupancy + ? WHERE room_id = ?";
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hostel_management.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, change);
            pstmt.setInt(2, roomId);
            pstmt.executeUpdate();
            
            // Update room status based on occupancy
            updateRoomStatus(roomId);
        }
    }

    private void updateRoomStatus(int roomId) throws SQLException {
        String sql = """
            UPDATE rooms 
            SET status = CASE 
                WHEN current_occupancy >= capacity THEN 'FULL'
                WHEN current_occupancy = 0 THEN 'AVAILABLE'
                ELSE 'AVAILABLE'
            END
            WHERE room_id = ?
            """;
        
        try (Connection conn = DriverManager.getConnection("jdbc:sqlite:hostel_management.db");
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, roomId);
            pstmt.executeUpdate();
        }
    }
}