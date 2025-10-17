package com.hostel;

import com.hostel.dao.DatabaseConnection;
import com.hostel.service.HostelService;
import com.hostel.model.Student;
import com.hostel.model.Room;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 * Test class to demonstrate the Hostel Management System functionality
 */
public class HostelManagementDemo {
    
    public static void main(String[] args) {
        try {
            // Initialize the service
            HostelService hostelService = new HostelService();
            
            System.out.println("=== Hostel Management System Demo ===\n");
            
            // Test 1: Display available rooms
            System.out.println("1. Available Rooms:");
            List<Room> availableRooms = hostelService.getAvailableRooms();
            for (Room room : availableRooms) {
                System.out.printf("   Room %s (%s) - Capacity: %d, Current: %d, Floor: %s\n",
                    room.getRoomNumber(), room.getRoomType(), room.getCapacity(), 
                    room.getCurrentOccupancy(), room.getFloor());
            }
            
            // Test 2: Add a sample student
            System.out.println("\n2. Adding a sample student:");
            Student student = new Student("John", "Doe", "john.doe@email.com", "1234567890", 
                                        LocalDate.of(2000, 5, 15));
            student.setAddress("123 Main Street, City");
            
            if (hostelService.addStudent(student)) {
                System.out.println("   ✓ Student added successfully: " + student.getFullName());
            }
            
            // Test 3: Assign student to a room
            if (!availableRooms.isEmpty()) {
                Room firstRoom = availableRooms.get(0);
                System.out.println("\n3. Assigning student to room:");
                
                if (hostelService.assignStudentToRoom(student.getStudentId(), firstRoom.getRoomId())) {
                    System.out.printf("   ✓ %s assigned to room %s\n", 
                        student.getFullName(), firstRoom.getRoomNumber());
                }
            }
            
            // Test 4: Display statistics
            System.out.println("\n4. Current Statistics:");
            System.out.printf("   Total Students: %d\n", hostelService.getTotalStudents());
            System.out.printf("   Active Students: %d\n", hostelService.getActiveStudents());
            System.out.printf("   Total Rooms: %d\n", hostelService.getTotalRooms());
            System.out.printf("   Available Rooms: %d\n", hostelService.getAvailableRoomsCount());
            System.out.printf("   Occupancy: %d/%d\n", 
                hostelService.getCurrentOccupancy(), hostelService.getTotalCapacity());
            
            // Test 5: Search functionality
            System.out.println("\n5. Search for 'John':");
            List<Student> searchResults = hostelService.searchStudents("John");
            for (Student s : searchResults) {
                System.out.printf("   Found: %s (%s) - Room: %s\n", 
                    s.getFullName(), s.getEmail(), 
                    s.getRoomId() != null ? s.getRoomId() : "Not assigned");
            }
            
            System.out.println("\n=== Demo completed successfully! ===");
            System.out.println("You can now run the GUI application using:");
            System.out.println("java -cp \"bin;lib/*\" com.hostel.ui.HostelManagementGUI");
            
        } catch (SQLException e) {
            System.err.println("Database error: " + e.getMessage());
            e.printStackTrace();
        } finally {
            DatabaseConnection.closeConnection();
        }
    }
}