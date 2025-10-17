package com.hostel.ui;

import com.hostel.dao.DatabaseConnection;
import com.hostel.service.HostelService;
import com.hostel.model.Student;
import com.hostel.model.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class HostelManagementGUI extends JFrame {
    private HostelService hostelService;
    private JTabbedPane tabbedPane;
    
    // Student management components
    private JTable studentTable;
    private DefaultTableModel studentTableModel;
    private JTextField studentSearchField;
    
    // Room management components
    private JTable roomTable;
    private DefaultTableModel roomTableModel;
    
    // Statistics components
    private JLabel totalStudentsLabel;
    private JLabel activeStudentsLabel;
    private JLabel totalRoomsLabel;
    private JLabel availableRoomsLabel;
    private JLabel occupancyLabel;

    public HostelManagementGUI() {
        this.hostelService = new HostelService();
        initializeDatabase();
        initializeGUI();
        loadData();
    }

    private void initializeDatabase() {
        try {
            DatabaseConnection.getConnection();
            DatabaseConnection.initializeSampleData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Failed to initialize database: " + e.getMessage(),
                "Database Error",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
    }

    private void initializeGUI() {
        setTitle("Hostel Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);

        // Create tabbed pane
        tabbedPane = new JTabbedPane();
        
        // Add tabs
        tabbedPane.addTab("Students", createStudentPanel());
        tabbedPane.addTab("Rooms", createRoomPanel());
        tabbedPane.addTab("Dashboard", createDashboardPanel());

        add(tabbedPane);

        // Create menu bar
        setJMenuBar(createMenuBar());
    }

    private JPanel createStudentPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Top panel with search and buttons
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Search Students:"));
        
        studentSearchField = new JTextField(20);
        studentSearchField.addActionListener(e -> searchStudents());
        topPanel.add(studentSearchField);
        
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchStudents());
        topPanel.add(searchButton);
        
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> {
            studentSearchField.setText("");
            loadStudents();
        });
        topPanel.add(clearButton);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton addStudentButton = new JButton("Add Student");
        addStudentButton.addActionListener(e -> showAddStudentDialog());
        buttonPanel.add(addStudentButton);
        
        JButton editStudentButton = new JButton("Edit Student");
        editStudentButton.addActionListener(e -> showEditStudentDialog());
        buttonPanel.add(editStudentButton);
        
        JButton deleteStudentButton = new JButton("Delete Student");
        deleteStudentButton.addActionListener(e -> deleteSelectedStudent());
        buttonPanel.add(deleteStudentButton);
        
        JButton assignRoomButton = new JButton("Assign Room");
        assignRoomButton.addActionListener(e -> showAssignRoomDialog());
        buttonPanel.add(assignRoomButton);

        topPanel.add(buttonPanel);
        panel.add(topPanel, BorderLayout.NORTH);

        // Student table
        String[] studentColumns = {"ID", "First Name", "Last Name", "Email", "Phone", "Room", "Status"};
        studentTableModel = new DefaultTableModel(studentColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        studentTable = new JTable(studentTableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane studentScrollPane = new JScrollPane(studentTable);
        panel.add(studentScrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createRoomPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        
        JButton addRoomButton = new JButton("Add Room");
        addRoomButton.addActionListener(e -> showAddRoomDialog());
        buttonPanel.add(addRoomButton);
        
        JButton editRoomButton = new JButton("Edit Room");
        editRoomButton.addActionListener(e -> showEditRoomDialog());
        buttonPanel.add(editRoomButton);
        
        JButton deleteRoomButton = new JButton("Delete Room");
        deleteRoomButton.addActionListener(e -> deleteSelectedRoom());
        buttonPanel.add(deleteRoomButton);
        
        JButton viewOccupantsButton = new JButton("View Occupants");
        viewOccupantsButton.addActionListener(e -> showRoomOccupants());
        buttonPanel.add(viewOccupantsButton);

        panel.add(buttonPanel, BorderLayout.NORTH);

        // Room table
        String[] roomColumns = {"ID", "Room Number", "Type", "Capacity", "Current Occupancy", "Status", "Floor"};
        roomTableModel = new DefaultTableModel(roomColumns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        roomTable = new JTable(roomTableModel);
        roomTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        JScrollPane roomScrollPane = new JScrollPane(roomTable);
        panel.add(roomScrollPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);

        // Statistics panel
        JPanel statsPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Statistics"));

        totalStudentsLabel = new JLabel("Total Students: 0");
        activeStudentsLabel = new JLabel("Active Students: 0");
        totalRoomsLabel = new JLabel("Total Rooms: 0");
        availableRoomsLabel = new JLabel("Available Rooms: 0");
        occupancyLabel = new JLabel("Occupancy Rate: 0%");

        statsPanel.add(totalStudentsLabel);
        statsPanel.add(activeStudentsLabel);
        statsPanel.add(totalRoomsLabel);
        statsPanel.add(availableRoomsLabel);
        statsPanel.add(occupancyLabel);

        JButton refreshButton = new JButton("Refresh Statistics");
        refreshButton.addActionListener(e -> updateStatistics());
        statsPanel.add(refreshButton);

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 1.0;
        gbc.weighty = 0.5;
        gbc.fill = GridBagConstraints.BOTH;
        panel.add(statsPanel, gbc);

        return panel;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        JMenu fileMenu = new JMenu("File");
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> {
            DatabaseConnection.closeConnection();
            System.exit(0);
        });
        fileMenu.add(exitItem);
        
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> JOptionPane.showMessageDialog(this,
            "Hostel Management System v1.0\nBuilt with Java and SQLite",
            "About",
            JOptionPane.INFORMATION_MESSAGE));
        helpMenu.add(aboutItem);
        
        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        
        return menuBar;
    }

    private void loadData() {
        loadStudents();
        loadRooms();
        updateStatistics();
    }

    private void loadStudents() {
        try {
            List<Student> students = hostelService.getAllStudents();
            studentTableModel.setRowCount(0);
            
            for (Student student : students) {
                Object[] row = {
                    student.getStudentId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getEmail(),
                    student.getPhoneNumber(),
                    student.getRoomId() != null ? getRoomNumber(student.getRoomId()) : "Not Assigned",
                    student.getStatus()
                };
                studentTableModel.addRow(row);
            }
        } catch (SQLException e) {
            showError("Failed to load students: " + e.getMessage());
        }
    }

    private void loadRooms() {
        try {
            List<Room> rooms = hostelService.getAllRooms();
            roomTableModel.setRowCount(0);
            
            for (Room room : rooms) {
                Object[] row = {
                    room.getRoomId(),
                    room.getRoomNumber(),
                    room.getRoomType(),
                    room.getCapacity(),
                    room.getCurrentOccupancy(),
                    room.getStatus(),
                    room.getFloor()
                };
                roomTableModel.addRow(row);
            }
        } catch (SQLException e) {
            showError("Failed to load rooms: " + e.getMessage());
        }
    }

    private void searchStudents() {
        String searchTerm = studentSearchField.getText().trim();
        try {
            List<Student> students = hostelService.searchStudents(searchTerm);
            studentTableModel.setRowCount(0);
            
            for (Student student : students) {
                Object[] row = {
                    student.getStudentId(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getEmail(),
                    student.getPhoneNumber(),
                    student.getRoomId() != null ? getRoomNumber(student.getRoomId()) : "Not Assigned",
                    student.getStatus()
                };
                studentTableModel.addRow(row);
            }
        } catch (SQLException e) {
            showError("Search failed: " + e.getMessage());
        }
    }

    private String getRoomNumber(int roomId) {
        try {
            Room room = hostelService.getRoomById(roomId);
            return room != null ? room.getRoomNumber() : "Unknown";
        } catch (SQLException e) {
            return "Error";
        }
    }

    private void showAddStudentDialog() {
        StudentDialog dialog = new StudentDialog(this, "Add Student", null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try {
                hostelService.addStudent(dialog.getStudent());
                loadStudents();
                updateStatistics();
                showSuccess("Student added successfully!");
            } catch (SQLException e) {
                showError("Failed to add student: " + e.getMessage());
            }
        }
    }

    private void showEditStudentDialog() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a student to edit.");
            return;
        }

        int studentId = (Integer) studentTableModel.getValueAt(selectedRow, 0);
        try {
            Student student = hostelService.getStudentById(studentId);
            if (student != null) {
                StudentDialog dialog = new StudentDialog(this, "Edit Student", student);
                dialog.setVisible(true);
                if (dialog.isConfirmed()) {
                    hostelService.updateStudent(dialog.getStudent());
                    loadStudents();
                    loadRooms();
                    updateStatistics();
                    showSuccess("Student updated successfully!");
                }
            }
        } catch (SQLException e) {
            showError("Failed to edit student: " + e.getMessage());
        }
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a student to delete.");
            return;
        }

        int studentId = (Integer) studentTableModel.getValueAt(selectedRow, 0);
        String studentName = studentTableModel.getValueAt(selectedRow, 1) + " " + 
                           studentTableModel.getValueAt(selectedRow, 2);

        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete student: " + studentName + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            try {
                hostelService.deleteStudent(studentId);
                loadStudents();
                loadRooms();
                updateStatistics();
                showSuccess("Student deleted successfully!");
            } catch (SQLException e) {
                showError("Failed to delete student: " + e.getMessage());
            }
        }
    }

    private void showAssignRoomDialog() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a student to assign a room.");
            return;
        }

        int studentId = (Integer) studentTableModel.getValueAt(selectedRow, 0);
        try {
            Student student = hostelService.getStudentById(studentId);
            List<Room> availableRooms = hostelService.getAvailableRooms();
            
            if (availableRooms.isEmpty()) {
                showError("No available rooms found.");
                return;
            }

            RoomAssignmentDialog dialog = new RoomAssignmentDialog(this, student, availableRooms);
            dialog.setVisible(true);
            
            if (dialog.isConfirmed()) {
                hostelService.assignStudentToRoom(studentId, dialog.getSelectedRoomId());
                loadStudents();
                loadRooms();
                updateStatistics();
                showSuccess("Room assigned successfully!");
            }
        } catch (SQLException e) {
            showError("Failed to assign room: " + e.getMessage());
        }
    }

    private void showAddRoomDialog() {
        RoomDialog dialog = new RoomDialog(this, "Add Room", null);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            try {
                hostelService.addRoom(dialog.getRoom());
                loadRooms();
                updateStatistics();
                showSuccess("Room added successfully!");
            } catch (SQLException e) {
                showError("Failed to add room: " + e.getMessage());
            }
        }
    }

    private void showEditRoomDialog() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a room to edit.");
            return;
        }

        int roomId = (Integer) roomTableModel.getValueAt(selectedRow, 0);
        try {
            Room room = hostelService.getRoomById(roomId);
            if (room != null) {
                RoomDialog dialog = new RoomDialog(this, "Edit Room", room);
                dialog.setVisible(true);
                if (dialog.isConfirmed()) {
                    hostelService.updateRoom(dialog.getRoom());
                    loadRooms();
                    updateStatistics();
                    showSuccess("Room updated successfully!");
                }
            }
        } catch (SQLException e) {
            showError("Failed to edit room: " + e.getMessage());
        }
    }

    private void deleteSelectedRoom() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a room to delete.");
            return;
        }

        int roomId = (Integer) roomTableModel.getValueAt(selectedRow, 0);
        String roomNumber = (String) roomTableModel.getValueAt(selectedRow, 1);

        int result = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete room: " + roomNumber + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (result == JOptionPane.YES_OPTION) {
            try {
                hostelService.deleteRoom(roomId);
                loadRooms();
                updateStatistics();
                showSuccess("Room deleted successfully!");
            } catch (SQLException e) {
                showError("Failed to delete room: " + e.getMessage());
            }
        }
    }

    private void showRoomOccupants() {
        int selectedRow = roomTable.getSelectedRow();
        if (selectedRow == -1) {
            showError("Please select a room to view occupants.");
            return;
        }

        int roomId = (Integer) roomTableModel.getValueAt(selectedRow, 0);
        String roomNumber = (String) roomTableModel.getValueAt(selectedRow, 1);
        
        try {
            List<Student> occupants = hostelService.getStudentsByRoom(roomId);
            RoomOccupantsDialog dialog = new RoomOccupantsDialog(this, roomNumber, occupants);
            dialog.setVisible(true);
        } catch (SQLException e) {
            showError("Failed to load room occupants: " + e.getMessage());
        }
    }

    private void updateStatistics() {
        try {
            int totalStudents = hostelService.getTotalStudents();
            int activeStudents = hostelService.getActiveStudents();
            int totalRooms = hostelService.getTotalRooms();
            int availableRooms = hostelService.getAvailableRoomsCount();
            int totalCapacity = hostelService.getTotalCapacity();
            int currentOccupancy = hostelService.getCurrentOccupancy();

            totalStudentsLabel.setText("Total Students: " + totalStudents);
            activeStudentsLabel.setText("Active Students: " + activeStudents);
            totalRoomsLabel.setText("Total Rooms: " + totalRooms);
            availableRoomsLabel.setText("Available Rooms: " + availableRooms);
            
            double occupancyRate = totalCapacity > 0 ? (double) currentOccupancy / totalCapacity * 100 : 0;
            occupancyLabel.setText(String.format("Occupancy Rate: %.1f%% (%d/%d)", 
                occupancyRate, currentOccupancy, totalCapacity));
                
        } catch (SQLException e) {
            showError("Failed to update statistics: " + e.getMessage());
        }
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void showSuccess(String message) {
        JOptionPane.showMessageDialog(this, message, "Success", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new HostelManagementGUI().setVisible(true);
        });
    }
}