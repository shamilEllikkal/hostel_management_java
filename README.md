# Hostel Management System

A Java-based hostel management system with SQLite database support for managing student accommodations and room assignments.

## Features

- **Student Management**: Add, edit, delete, and search students
- **Room Management**: Manage room inventory with capacity tracking
- **Room Assignment**: Assign students to available rooms
- **Dashboard**: View statistics and occupancy rates
- **Database**: SQLite database for persistent data storage

## Project Structure

```
src/
└── main/
    └── java/
        └── com/
            └── hostel/
                ├── model/          # Data models (Student, Room)
                ├── dao/            # Database access objects
                ├── service/        # Business logic layer
                └── ui/             # Swing GUI components

lib/                               # External libraries
```

## Requirements

- Java 8 or higher
- SQLite JDBC driver (sqlite-jdbc-3.42.0.0.jar)

## Setup Instructions

1. **Download SQLite JDBC Driver**:
   Download `sqlite-jdbc-3.42.0.0.jar` from [Maven Central](https://mvnrepository.com/artifact/org.xerial/sqlite-jdbc/3.42.0.0) and place it in the `lib/` directory.

2. **Compile the Project**:
   ```bash
   # Windows PowerShell
   javac -cp "lib/*" -d bin src/main/java/com/hostel/**/*.java
   ```

3. **Run the Application**:
   ```bash
   # Windows PowerShell
   java -cp "bin;lib/*" com.hostel.ui.HostelManagementGUI
   ```

## Usage

### Students Tab
- **Add Student**: Click "Add Student" to register a new student
- **Edit Student**: Select a student and click "Edit Student" to modify details
- **Delete Student**: Select a student and click "Delete Student" to remove
- **Search**: Use the search field to find students by name or email
- **Assign Room**: Select a student and click "Assign Room" to allocate accommodation

### Rooms Tab
- **Add Room**: Click "Add Room" to create a new room
- **Edit Room**: Select a room and click "Edit Room" to modify details
- **Delete Room**: Select a room and click "Delete Room" to remove (only if unoccupied)
- **View Occupants**: Select a room and click "View Occupants" to see current residents

### Dashboard Tab
- View real-time statistics including:
  - Total and active students
  - Total and available rooms
  - Occupancy rates
- Click "Refresh Statistics" to update data

## Database Schema

### Students Table
- `student_id` (Primary Key)
- `first_name`, `last_name`, `email`, `phone_number`
- `date_of_birth`, `address`, `admission_date`
- `room_id` (Foreign Key), `status`

### Rooms Table
- `room_id` (Primary Key)
- `room_number`, `room_type`, `capacity`
- `current_occupancy`, `status`, `floor`, `description`

## Sample Data

The application comes with pre-loaded sample rooms:
- Single, double, triple, and quad occupancy rooms
- Distributed across multiple floors
- Various room types and configurations

## Technical Features

- **MVC Architecture**: Separation of concerns with model, view, and controller layers
- **Data Validation**: Input validation for all forms
- **Error Handling**: Comprehensive error handling with user-friendly messages
- **Responsive UI**: Clean Swing interface with tabbed navigation
- **Transaction Safety**: Database operations with proper error handling
- **Automatic Updates**: Room occupancy and status automatically updated

## Contributing

1. Fork the repository
2. Create a feature branch
3. Make your changes
4. Test thoroughly
5. Submit a pull request

## License

This project is open source and available under the MIT License.