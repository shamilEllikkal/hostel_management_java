package com.hostel.ui;

import com.hostel.model.Student;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RoomOccupantsDialog extends JDialog {
    private JTable occupantsTable;
    private DefaultTableModel tableModel;
    private JButton closeButton;

    public RoomOccupantsDialog(Frame parent, String roomNumber, List<Student> occupants) {
        super(parent, "Room " + roomNumber + " Occupants", true);
        initializeDialog(occupants);
    }

    private void initializeDialog(List<Student> occupants) {
        setSize(800, 400);
        setLocationRelativeTo(getParent());
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Title panel
        JPanel titlePanel = new JPanel(new FlowLayout());
        JLabel titleLabel = new JLabel("Current Occupants (" + occupants.size() + " students)");
        titleLabel.setFont(titleLabel.getFont().deriveFont(Font.BOLD, 16f));
        titlePanel.add(titleLabel);
        mainPanel.add(titlePanel, BorderLayout.NORTH);

        // Table
        String[] columns = {"Student ID", "Name", "Email", "Phone", "Status", "Admission Date"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        occupantsTable = new JTable(tableModel);
        occupantsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Populate table
        for (Student student : occupants) {
            Object[] row = {
                student.getStudentId(),
                student.getFullName(),
                student.getEmail(),
                student.getPhoneNumber() != null ? student.getPhoneNumber() : "Not provided",
                student.getStatus(),
                student.getAdmissionDate() != null ? student.getAdmissionDate().toString() : "Not specified"
            };
            tableModel.addRow(row);
        }

        JScrollPane scrollPane = new JScrollPane(occupantsTable);
        mainPanel.add(scrollPane, BorderLayout.CENTER);

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout());
        closeButton = new JButton("Close");
        closeButton.addActionListener(e -> dispose());
        buttonPanel.add(closeButton);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // If no occupants, show message
        if (occupants.isEmpty()) {
            JLabel noOccupantsLabel = new JLabel("No students currently assigned to this room.", SwingConstants.CENTER);
            noOccupantsLabel.setFont(noOccupantsLabel.getFont().deriveFont(Font.ITALIC));
            mainPanel.add(noOccupantsLabel, BorderLayout.CENTER);
        }

        add(mainPanel);
    }
}