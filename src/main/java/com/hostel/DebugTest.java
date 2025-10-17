package com.hostel;

import com.hostel.dao.DatabaseConnection;
import com.hostel.service.HostelService;
import com.hostel.model.Student;
import com.hostel.model.Room;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DebugTest {
    public static void main(String[] args) {
        try {
            System.out.println("=== Debug Test Started ===");
            
            // Initialize database
            DatabaseConnection.getConnection();
            DatabaseConnection.initializeSampleData();
            
            HostelService service = new HostelService();
            
            // Test 1: Get all students
            System.out.println("\n1. Testing getAllStudents():");
            List<Student> students = service.getAllStudents();
            System.out.println("Found " + students.size() + " students");
            
            // Test 2: Add a new student
            System.out.println("\n2. Testing addStudent():");
            Student newStudent = new Student("Jane", "Smith", "jane.smith@email.com", "1234567890", LocalDate.of(2000, 1, 1));
            newStudent.setAddress("456 Oak St");
            
            try {
                boolean added = service.addStudent(newStudent);
                System.out.println("Student added: " + added);
                System.out.println("Student ID: " + newStudent.getStudentId());
            } catch (SQLException e) {
                System.out.println("Error adding student: " + e.getMessage());
                e.printStackTrace();
            }
            
            // Test 3: Get available rooms
            System.out.println("\n3. Testing getAvailableRooms():");
            List<Room> rooms = service.getAvailableRooms();
            System.out.println("Found " + rooms.size() + " available rooms");
            if (!rooms.isEmpty()) {
                Room firstRoom = rooms.get(0);
                System.out.println("First room: " + firstRoom.getRoomNumber() + " (ID: " + firstRoom.getRoomId() + ")");
                
                // Test 4: Assign student to room
                if (newStudent.getStudentId() > 0) {
                    System.out.println("\n4. Testing assignStudentToRoom():");
                    try {
                        boolean assigned = service.assignStudentToRoom(newStudent.getStudentId(), firstRoom.getRoomId());
                        System.out.println("Room assigned: " + assigned);
                    } catch (SQLException e) {
                        System.out.println("Error assigning room: " + e.getMessage());
                        e.printStackTrace();
                    }
                }
            }
            
            // Test 5: Update student
            if (newStudent.getStudentId() > 0) {
                System.out.println("\n5. Testing updateStudent():");
                newStudent.setPhoneNumber("9876543210");
                try {
                    boolean updated = service.updateStudent(newStudent);
                    System.out.println("Student updated: " + updated);
                } catch (SQLException e) {
                    System.out.println("Error updating student: " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            System.out.println("\n=== Debug Test Completed ===");
            
        } catch (Exception e) {
            System.out.println("Test failed with error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection();
        }
    }
}