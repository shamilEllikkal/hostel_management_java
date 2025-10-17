package com.hostel.service;

import com.hostel.dao.StudentDAO;
import com.hostel.dao.RoomDAO;
import com.hostel.model.Student;
import com.hostel.model.Room;
import java.sql.SQLException;
import java.util.List;

public class HostelService {
    private final StudentDAO studentDAO;
    private final RoomDAO roomDAO;

    public HostelService() {
        this.studentDAO = new StudentDAO();
        this.roomDAO = new RoomDAO();
    }

    // Student Management Methods
    public boolean addStudent(Student student) throws SQLException {
        // Validate student data
        validateStudent(student);
        
        // Check if email already exists
        List<Student> existingStudents = studentDAO.searchStudents(student.getEmail());
        for (Student existing : existingStudents) {
            if (existing.getEmail().equalsIgnoreCase(student.getEmail())) {
                throw new SQLException("A student with this email already exists");
            }
        }
        
        return studentDAO.addStudent(student);
    }

    public boolean updateStudent(Student student) throws SQLException {
        validateStudent(student);
        
        // Check if email already exists for a different student
        List<Student> existingStudents = studentDAO.searchStudents(student.getEmail());
        for (Student existing : existingStudents) {
            if (existing.getEmail().equalsIgnoreCase(student.getEmail()) && 
                existing.getStudentId() != student.getStudentId()) {
                throw new SQLException("Another student with this email already exists");
            }
        }
        
        return studentDAO.updateStudent(student);
    }

    public boolean deleteStudent(int studentId) throws SQLException {
        Student student = studentDAO.getStudentById(studentId);
        if (student == null) {
            throw new SQLException("Student not found");
        }
        return studentDAO.deleteStudent(studentId);
    }

    public Student getStudentById(int studentId) throws SQLException {
        return studentDAO.getStudentById(studentId);
    }

    public List<Student> getAllStudents() throws SQLException {
        return studentDAO.getAllStudents();
    }

    public List<Student> searchStudents(String searchTerm) throws SQLException {
        if (searchTerm == null || searchTerm.trim().isEmpty()) {
            return getAllStudents();
        }
        return studentDAO.searchStudents(searchTerm.trim());
    }

    public List<Student> getStudentsByRoom(int roomId) throws SQLException {
        return studentDAO.getStudentsByRoom(roomId);
    }

    // Room Management Methods
    public boolean addRoom(Room room) throws SQLException {
        validateRoom(room);
        
        // Check if room number already exists
        Room existingRoom = roomDAO.getRoomByNumber(room.getRoomNumber());
        if (existingRoom != null) {
            throw new SQLException("A room with this number already exists");
        }
        
        return roomDAO.addRoom(room);
    }

    public boolean updateRoom(Room room) throws SQLException {
        validateRoom(room);
        
        // Check if room number already exists for a different room
        Room existingRoom = roomDAO.getRoomByNumber(room.getRoomNumber());
        if (existingRoom != null && existingRoom.getRoomId() != room.getRoomId()) {
            throw new SQLException("Another room with this number already exists");
        }
        
        return roomDAO.updateRoom(room);
    }

    public boolean deleteRoom(int roomId) throws SQLException {
        Room room = roomDAO.getRoomById(roomId);
        if (room == null) {
            throw new SQLException("Room not found");
        }
        return roomDAO.deleteRoom(roomId);
    }

    public Room getRoomById(int roomId) throws SQLException {
        return roomDAO.getRoomById(roomId);
    }

    public Room getRoomByNumber(String roomNumber) throws SQLException {
        return roomDAO.getRoomByNumber(roomNumber);
    }

    public List<Room> getAllRooms() throws SQLException {
        return roomDAO.getAllRooms();
    }

    public List<Room> getAvailableRooms() throws SQLException {
        return roomDAO.getAvailableRooms();
    }

    public List<Room> getRoomsByType(String roomType) throws SQLException {
        return roomDAO.getRoomsByType(roomType);
    }

    public List<Room> getRoomsByFloor(String floor) throws SQLException {
        return roomDAO.getRoomsByFloor(floor);
    }

    // Room Assignment Methods
    public boolean assignStudentToRoom(int studentId, int roomId) throws SQLException {
        Student student = studentDAO.getStudentById(studentId);
        if (student == null) {
            throw new SQLException("Student not found");
        }

        Room room = roomDAO.getRoomById(roomId);
        if (room == null) {
            throw new SQLException("Room not found");
        }

        if (!room.isAvailable()) {
            throw new SQLException("Room is not available for assignment");
        }

        // Remove student from current room if assigned
        if (student.getRoomId() != null) {
            student.setRoomId(null);
            studentDAO.updateStudent(student);
        }

        // Assign to new room
        student.setRoomId(roomId);
        return studentDAO.updateStudent(student);
    }

    public boolean removeStudentFromRoom(int studentId) throws SQLException {
        Student student = studentDAO.getStudentById(studentId);
        if (student == null) {
            throw new SQLException("Student not found");
        }

        if (student.getRoomId() == null) {
            throw new SQLException("Student is not assigned to any room");
        }

        student.setRoomId(null);
        return studentDAO.updateStudent(student);
    }

    // Utility Methods
    public void refreshRoomOccupancy(int roomId) throws SQLException {
        roomDAO.updateRoomOccupancy(roomId);
    }

    public void refreshAllRoomOccupancies() throws SQLException {
        List<Room> rooms = roomDAO.getAllRooms();
        for (Room room : rooms) {
            roomDAO.updateRoomOccupancy(room.getRoomId());
        }
    }

    // Validation Methods
    private void validateStudent(Student student) throws SQLException {
        if (student.getFirstName() == null || student.getFirstName().trim().isEmpty()) {
            throw new SQLException("First name is required");
        }
        if (student.getLastName() == null || student.getLastName().trim().isEmpty()) {
            throw new SQLException("Last name is required");
        }
        if (student.getEmail() == null || student.getEmail().trim().isEmpty()) {
            throw new SQLException("Email is required");
        }
        if (!isValidEmail(student.getEmail())) {
            throw new SQLException("Invalid email format");
        }
        if (student.getPhoneNumber() != null && !student.getPhoneNumber().trim().isEmpty()) {
            if (!isValidPhoneNumber(student.getPhoneNumber())) {
                throw new SQLException("Invalid phone number format");
            }
        }
    }

    private void validateRoom(Room room) throws SQLException {
        if (room.getRoomNumber() == null || room.getRoomNumber().trim().isEmpty()) {
            throw new SQLException("Room number is required");
        }
        if (room.getRoomType() == null || room.getRoomType().trim().isEmpty()) {
            throw new SQLException("Room type is required");
        }
        if (room.getCapacity() <= 0) {
            throw new SQLException("Room capacity must be greater than 0");
        }
        if (room.getCurrentOccupancy() < 0) {
            throw new SQLException("Current occupancy cannot be negative");
        }
        if (room.getCurrentOccupancy() > room.getCapacity()) {
            throw new SQLException("Current occupancy cannot exceed capacity");
        }
    }

    private boolean isValidEmail(String email) {
        return email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    }

    private boolean isValidPhoneNumber(String phone) {
        // Basic phone number validation (adjust according to your requirements)
        return phone.matches("^[+]?[0-9]{10,15}$");
    }

    // Statistics Methods
    public int getTotalStudents() throws SQLException {
        return getAllStudents().size();
    }

    public int getActiveStudents() throws SQLException {
        List<Student> students = getAllStudents();
        return (int) students.stream().filter(s -> "ACTIVE".equals(s.getStatus())).count();
    }

    public int getTotalRooms() throws SQLException {
        return getAllRooms().size();
    }

    public int getAvailableRoomsCount() throws SQLException {
        return getAvailableRooms().size();
    }

    public int getTotalCapacity() throws SQLException {
        List<Room> rooms = getAllRooms();
        return rooms.stream().mapToInt(Room::getCapacity).sum();
    }

    public int getCurrentOccupancy() throws SQLException {
        List<Room> rooms = getAllRooms();
        return rooms.stream().mapToInt(Room::getCurrentOccupancy).sum();
    }
}