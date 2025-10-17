package com.hostel.dao;

import com.hostel.model.Room;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RoomDAO {

    public boolean addRoom(Room room) throws SQLException {
        String sql = """
            INSERT INTO rooms (room_number, room_type, capacity, current_occupancy, 
                             status, floor, description)
            VALUES (?, ?, ?, ?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, room.getRoomNumber());
            pstmt.setString(2, room.getRoomType());
            pstmt.setInt(3, room.getCapacity());
            pstmt.setInt(4, room.getCurrentOccupancy());
            pstmt.setString(5, room.getStatus());
            pstmt.setString(6, room.getFloor());
            pstmt.setString(7, room.getDescription());

            int rowsAffected = pstmt.executeUpdate();
            
            if (rowsAffected > 0) {
                // Get the generated room ID
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        room.setRoomId(rs.getInt(1));
                    }
                }
                return true;
            }
            return false;
        }
    }

    public boolean updateRoom(Room room) throws SQLException {
        String sql = """
            UPDATE rooms SET room_number = ?, room_type = ?, capacity = ?, 
                           current_occupancy = ?, status = ?, floor = ?, description = ?
            WHERE room_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, room.getRoomNumber());
            pstmt.setString(2, room.getRoomType());
            pstmt.setInt(3, room.getCapacity());
            pstmt.setInt(4, room.getCurrentOccupancy());
            pstmt.setString(5, room.getStatus());
            pstmt.setString(6, room.getFloor());
            pstmt.setString(7, room.getDescription());
            pstmt.setInt(8, room.getRoomId());

            return pstmt.executeUpdate() > 0;
        }
    }

    public boolean deleteRoom(int roomId) throws SQLException {
        // Check if room has any students assigned
        if (hasAssignedStudents(roomId)) {
            throw new SQLException("Cannot delete room with assigned students");
        }

        String sql = "DELETE FROM rooms WHERE room_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, roomId);
            return pstmt.executeUpdate() > 0;
        }
    }

    public Room getRoomById(int roomId) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE room_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, roomId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoom(rs);
                }
            }
        }
        return null;
    }

    public Room getRoomByNumber(String roomNumber) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE room_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, roomNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToRoom(rs);
                }
            }
        }
        return null;
    }

    public List<Room> getAllRooms() throws SQLException {
        String sql = "SELECT * FROM rooms ORDER BY room_number";
        List<Room> rooms = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
        }
        return rooms;
    }

    public List<Room> getAvailableRooms() throws SQLException {
        String sql = """
            SELECT * FROM rooms 
            WHERE status != 'MAINTENANCE' AND current_occupancy < capacity
            ORDER BY room_number
            """;
        List<Room> rooms = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                rooms.add(mapResultSetToRoom(rs));
            }
        }
        return rooms;
    }

    public List<Room> getRoomsByType(String roomType) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE room_type = ? ORDER BY room_number";
        List<Room> rooms = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, roomType);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapResultSetToRoom(rs));
                }
            }
        }
        return rooms;
    }

    public List<Room> getRoomsByFloor(String floor) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE floor = ? ORDER BY room_number";
        List<Room> rooms = new ArrayList<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, floor);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    rooms.add(mapResultSetToRoom(rs));
                }
            }
        }
        return rooms;
    }

    private Room mapResultSetToRoom(ResultSet rs) throws SQLException {
        Room room = new Room();
        room.setRoomId(rs.getInt("room_id"));
        room.setRoomNumber(rs.getString("room_number"));
        room.setRoomType(rs.getString("room_type"));
        room.setCapacity(rs.getInt("capacity"));
        room.setCurrentOccupancy(rs.getInt("current_occupancy"));
        room.setStatus(rs.getString("status"));
        room.setFloor(rs.getString("floor"));
        room.setDescription(rs.getString("description"));
        return room;
    }

    private boolean hasAssignedStudents(int roomId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM students WHERE room_id = ? AND status = 'ACTIVE'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, roomId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    public boolean updateRoomOccupancy(int roomId) throws SQLException {
        String sql = """
            UPDATE rooms 
            SET current_occupancy = (
                SELECT COUNT(*) FROM students 
                WHERE room_id = ? AND status = 'ACTIVE'
            )
            WHERE room_id = ?
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, roomId);
            pstmt.setInt(2, roomId);
            
            boolean updated = pstmt.executeUpdate() > 0;
            if (updated) {
                updateRoomStatus(roomId);
            }
            return updated;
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
            WHERE room_id = ? AND status != 'MAINTENANCE'
            """;
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, roomId);
            pstmt.executeUpdate();
        }
    }
}