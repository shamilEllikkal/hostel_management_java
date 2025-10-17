package com.hostel.ui;

import com.hostel.model.Student;
import com.hostel.model.Room;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class RoomAssignmentDialog extends JDialog {
    private JLabel studentNameLabel;
    private JComboBox<Room> roomComboBox;
    private JTextArea roomDetailsArea;
    private JButton assignButton;
    private JButton cancelButton;
    
    private boolean confirmed = false;
    private Student student;
    private List<Room> availableRooms;

    public RoomAssignmentDialog(Frame parent, Student student, List<Room> availableRooms) {
        super(parent, "Assign Room", true);
        this.student = student;
        this.availableRooms = availableRooms;
        initializeDialog();
    }

    private void initializeDialog() {
        setSize(500, 300);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Student info panel
        JPanel studentPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        studentPanel.add(new JLabel("Student:"));
        studentNameLabel = new JLabel(student.getFullName() + " (" + student.getEmail() + ")");
        studentNameLabel.setFont(studentNameLabel.getFont().deriveFont(Font.BOLD));
        studentPanel.add(studentNameLabel);
        
        if (student.getRoomId() != null) {
            JLabel currentRoomLabel = new JLabel(" - Currently in room ID: " + student.getRoomId());
            currentRoomLabel.setForeground(Color.BLUE);
            studentPanel.add(currentRoomLabel);
        }
        
        mainPanel.add(studentPanel, BorderLayout.NORTH);

        // Room selection panel
        JPanel roomPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        roomPanel.add(new JLabel("Available Rooms:"), gbc);

        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        roomComboBox = new JComboBox<>();
        for (Room room : availableRooms) {
            roomComboBox.addItem(room);
        }
        roomComboBox.setRenderer(new RoomComboBoxRenderer());
        roomComboBox.addActionListener(e -> updateRoomDetails());
        roomPanel.add(roomComboBox, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.BOTH; 
        gbc.weightx = 1.0; gbc.weighty = 1.0;
        roomDetailsArea = new JTextArea(8, 40);
        roomDetailsArea.setEditable(false);
        roomDetailsArea.setBackground(getBackground());
        roomDetailsArea.setBorder(BorderFactory.createTitledBorder("Room Details"));
        roomPanel.add(new JScrollPane(roomDetailsArea), gbc);

        mainPanel.add(roomPanel, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        assignButton = new JButton("Assign Room");
        assignButton.addActionListener(e -> {
            confirmed = true;
            dispose();
        });
        
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(assignButton);
        buttonPanel.add(cancelButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Update room details for the first room
        if (availableRooms.size() > 0) {
            updateRoomDetails();
        }
    }

    private void updateRoomDetails() {
        Room selectedRoom = (Room) roomComboBox.getSelectedItem();
        if (selectedRoom != null) {
            StringBuilder details = new StringBuilder();
            details.append("Room Number: ").append(selectedRoom.getRoomNumber()).append("\n");
            details.append("Type: ").append(selectedRoom.getRoomType()).append("\n");
            details.append("Capacity: ").append(selectedRoom.getCapacity()).append(" students\n");
            details.append("Current Occupancy: ").append(selectedRoom.getCurrentOccupancy()).append(" students\n");
            details.append("Available Spots: ").append(selectedRoom.getAvailableSpots()).append("\n");
            details.append("Floor: ").append(selectedRoom.getFloor() != null ? selectedRoom.getFloor() : "Not specified").append("\n");
            details.append("Status: ").append(selectedRoom.getStatus()).append("\n");
            if (selectedRoom.getDescription() != null && !selectedRoom.getDescription().trim().isEmpty()) {
                details.append("Description: ").append(selectedRoom.getDescription());
            }
            roomDetailsArea.setText(details.toString());
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public int getSelectedRoomId() {
        Room selectedRoom = (Room) roomComboBox.getSelectedItem();
        return selectedRoom != null ? selectedRoom.getRoomId() : -1;
    }

    private static class RoomComboBoxRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                boolean isSelected, boolean cellHasFocus) {
            super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
            
            if (value instanceof Room) {
                Room room = (Room) value;
                setText(String.format("%s - %s (%d/%d)", 
                    room.getRoomNumber(), 
                    room.getRoomType(), 
                    room.getCurrentOccupancy(), 
                    room.getCapacity()));
            }
            return this;
        }
    }
}