package com.hostel.ui;

import com.hostel.model.Room;
import javax.swing.*;
import java.awt.*;

public class RoomDialog extends JDialog {
    private JTextField roomNumberField;
    private JComboBox<String> roomTypeComboBox;
    private JSpinner capacitySpinner;
    private JSpinner occupancySpinner;
    private JComboBox<String> statusComboBox;
    private JTextField floorField;
    private JTextArea descriptionArea;
    private JButton okButton;
    private JButton cancelButton;
    
    private boolean confirmed = false;
    private Room room;

    public RoomDialog(Frame parent, String title, Room room) {
        super(parent, title, true);
        this.room = room;
        initializeDialog();
        if (room != null) {
            populateFields(room);
        }
    }

    private void initializeDialog() {
        setSize(450, 400);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Room Number
        gbc.gridx = 0; gbc.gridy = 0; gbc.anchor = GridBagConstraints.WEST;
        mainPanel.add(new JLabel("Room Number:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        roomNumberField = new JTextField(20);
        mainPanel.add(roomNumberField, gbc);

        // Room Type
        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Room Type:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        roomTypeComboBox = new JComboBox<>(new String[]{"SINGLE", "DOUBLE", "TRIPLE", "QUAD"});
        mainPanel.add(roomTypeComboBox, gbc);

        // Capacity
        gbc.gridx = 0; gbc.gridy = 2; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Capacity:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        capacitySpinner = new JSpinner(new SpinnerNumberModel(1, 1, 10, 1));
        mainPanel.add(capacitySpinner, gbc);

        // Current Occupancy
        gbc.gridx = 0; gbc.gridy = 3; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Current Occupancy:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        occupancySpinner = new JSpinner(new SpinnerNumberModel(0, 0, 10, 1));
        mainPanel.add(occupancySpinner, gbc);

        // Status
        gbc.gridx = 0; gbc.gridy = 4; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        statusComboBox = new JComboBox<>(new String[]{"AVAILABLE", "FULL", "MAINTENANCE"});
        mainPanel.add(statusComboBox, gbc);

        // Floor
        gbc.gridx = 0; gbc.gridy = 5; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Floor:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        floorField = new JTextField(20);
        mainPanel.add(floorField, gbc);

        // Description
        gbc.gridx = 0; gbc.gridy = 6; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        mainPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.BOTH; gbc.weightx = 1.0; gbc.weighty = 1.0;
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        mainPanel.add(scrollPane, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());
        okButton = new JButton("OK");
        okButton.addActionListener(e -> {
            if (validateAndSave()) {
                confirmed = true;
                dispose();
            }
        });
        
        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(okButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weighty = 0;
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
    }

    private void populateFields(Room room) {
        roomNumberField.setText(room.getRoomNumber());
        roomTypeComboBox.setSelectedItem(room.getRoomType());
        capacitySpinner.setValue(room.getCapacity());
        occupancySpinner.setValue(room.getCurrentOccupancy());
        statusComboBox.setSelectedItem(room.getStatus());
        floorField.setText(room.getFloor());
        descriptionArea.setText(room.getDescription());
    }

    private boolean validateAndSave() {
        // Validate required fields
        if (roomNumberField.getText().trim().isEmpty()) {
            showError("Room number is required");
            return false;
        }

        int capacity = (Integer) capacitySpinner.getValue();
        int occupancy = (Integer) occupancySpinner.getValue();
        
        if (occupancy > capacity) {
            showError("Current occupancy cannot exceed capacity");
            return false;
        }

        // Create or update room object
        if (room == null) {
            room = new Room();
        }
        
        room.setRoomNumber(roomNumberField.getText().trim());
        room.setRoomType((String) roomTypeComboBox.getSelectedItem());
        room.setCapacity(capacity);
        room.setCurrentOccupancy(occupancy);
        room.setStatus((String) statusComboBox.getSelectedItem());
        room.setFloor(floorField.getText().trim());
        room.setDescription(descriptionArea.getText().trim());

        return true;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Validation Error", JOptionPane.ERROR_MESSAGE);
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Room getRoom() {
        return room;
    }
}