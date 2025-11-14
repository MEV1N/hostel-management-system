# Hostel Management System - Web UI

A modern, responsive web-based user interface for the Hostel Management System built with HTML, CSS, and JavaScript.

## Features

### 🏠 Warden Portal
- **Dashboard Overview**: View statistics including total students, rooms, pending outpasses, and attendance rates
- **Room Allocation**: Assign rooms to students with real-time availability tracking
- **Attendance Management**: Mark student attendance and view attendance history
- **Outpass Management**: 
  - View pending, approved, and rejected outpass applications
  - Approve or reject outpass requests
  - Automatic fee calculation based on outpass days
- **Student Management**: View all students with detailed information
- **Room Status**: Visual display of room occupancy and availability

### 👤 Student Portal
- **Personal Dashboard**: View personal information, room details, and quick actions
- **Room Details**: View room number, capacity, and roommates
- **Attendance**: 
  - Mark self-attendance
  - View attendance statistics and history
  - Track attendance rate
- **Outpass Application**: 
  - Apply for outpass with date range and reason
  - Track outpass application status
  - View all submitted applications
- **Fee Management**: 
  - View base fee and final payable amount
  - See fee reductions based on approved outpasses
  - Transparent fee breakdown

## Getting Started

### 1. Open the Application

Simply open the `index.html` file in any modern web browser:

```bash
# On Windows
start ui/index.html

# On macOS
open ui/index.html

# On Linux
xdg-open ui/index.html
```

Or use the **Live Server** extension in VS Code:
1. Right-click on `index.html`
2. Select "Open with Live Server"

### 2. Login Credentials

**Warden Login:**
- Username: `warden`
- Password: `1234`

**Student Login (Sample Accounts):**
- **Student 1:** 
  - Admission: `ADM001`
  - Password: `pass123`
  - Name: Raj Kumar

- **Student 2:** 
  - Admission: `ADM002`
  - Password: `pass456`
  - Name: Priya Singh

- **Student 3:** 
  - Admission: `ADM003`
  - Password: `pass789`
  - Name: Amit Patel

## How to Use

### As Warden:

1. **Allocate Rooms**
   - Navigate to "Allocate Room" from the sidebar
   - Enter student admission number and room number
   - Click "Allocate Room"
   - Available rooms are displayed below

2. **Mark Attendance**
   - Go to "Mark Attendance"
   - Enter student admission number
   - Select Present/Absent
   - Submit to record

3. **Manage Outpasses**
   - View "Manage Outpass" section
   - Switch between Pending/Approved/Rejected tabs
   - Click "Approve" or "Reject" on pending applications
   - Fee automatically adjusts for approved outpasses

4. **View Students**
   - Access "View Students" to see all registered students
   - Use search bar to find specific students
   - View detailed information in table format

5. **Check Room Status**
   - Navigate to "Room Status"
   - View all rooms with occupancy information
   - Green cards indicate available rooms
   - Red cards show fully occupied rooms

### As Student:

1. **View Dashboard**
   - See your personal information and statistics
   - Quick access to common actions

2. **Check Room Details**
   - View your allocated room number
   - See roommate information
   - Check room capacity

3. **Mark Attendance**
   - Navigate to "My Attendance"
   - Select Present/Absent
   - Submit your daily attendance
   - View attendance statistics and history

4. **Apply for Outpass**
   - Go to "Apply Outpass"
   - Select start and end dates
   - Enter reason for outpass
   - Submit application
   - Track status in the list below

5. **View Fees**
   - Check "View Fees" section
   - See base fee and final payable amount
   - View fee reductions from approved outpasses
   - Understand fee breakdown

## Data Persistence

- All data is stored in the browser's **localStorage**
- Data persists between sessions
- To reset data, clear your browser's localStorage or use browser developer tools

## Features Highlights

### 🎨 Modern Design
- Clean and intuitive interface
- Responsive design for all screen sizes
- Smooth animations and transitions
- Color-coded status indicators

### 📊 Real-time Updates
- Dashboard statistics update automatically
- Activity feed tracks all actions
- Instant feedback with toast notifications

### 🔒 Secure Login
- Separate portals for warden and students
- Password-protected access
- Role-based functionality

### 💰 Automatic Fee Calculation
- Base fee: ₹4100.00
- Reduction: ₹100 per day for approved outpasses
- Real-time fee updates

## File Structure

```
ui/
├── index.html      # Main HTML file with all UI components
├── styles.css      # Complete styling and responsive design
├── app.js          # JavaScript logic and data management
└── README.md       # This file
```

## Browser Compatibility

- ✅ Chrome (recommended)
- ✅ Firefox
- ✅ Safari
- ✅ Edge
- ✅ Opera

## Tips

1. **For Testing**: Use the sample student accounts provided to test the complete workflow
2. **Warden Features**: Try allocating rooms, marking attendance, and managing outpasses
3. **Student Features**: Test the self-attendance, outpass application, and fee viewing
4. **Data Reset**: Clear browser localStorage to reset all data to initial state

## Support

For issues or questions about the UI, please refer to the main project documentation or contact the development team.

## License

This UI is part of the Hostel Management System project.
