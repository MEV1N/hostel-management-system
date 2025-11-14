# 🚀 Quick Start Guide - Hostel Management System

## Launch the Application

### Option 1: Double-Click Launch (Easiest)
Simply **double-click** the `launch-app.bat` file in this folder!

### Option 2: Direct Browser Launch
Double-click the `index.html` file to open it in your default browser.

### Option 3: Using VS Code Live Server
1. Right-click on `index.html`
2. Select "Open with Live Server"

---

## 🔐 Login Credentials

### Warden Portal
- **Username:** `warden`
- **Password:** `1234`

### Student Portal (Choose any)
| Admission No | Password | Student Name |
|--------------|----------|--------------|
| ADM001 | pass123 | Raj Kumar |
| ADM002 | pass456 | Priya Singh |
| ADM003 | pass789 | Amit Patel |

---

## 📋 Complete Feature List

### 🏛️ Warden Features (All Functional!)

#### 1. Dashboard Overview
- View total students, rooms, pending outpasses
- Track today's attendance percentage
- See recent activities in real-time

#### 2. Allocate Room
- Enter student admission number
- Select room number
- Click "Allocate Room" button
- ✅ **WORKING:** Room immediately allocated, stats update

#### 3. Mark Attendance
- Enter student admission number
- Select Present/Absent
- Click "Mark Attendance" button
- ✅ **WORKING:** Attendance recorded, history updates

#### 4. Manage Outpass
- View Pending/Approved/Rejected tabs
- Click "Approve" or "Reject" buttons
- ✅ **WORKING:** Status updates, fees auto-calculate

#### 5. View Students
- Search by name or admission number
- View all student details in table
- ✅ **WORKING:** Real-time search and display

#### 6. Room Status
- Visual grid of all rooms
- Green = Available, Red = Occupied
- ✅ **WORKING:** Updates when rooms allocated

---

### 👤 Student Features (All Functional!)

#### 1. Dashboard Overview
- View personal profile
- See room, attendance, fees at a glance
- Quick action buttons
- ✅ **WORKING:** All stats display correctly

#### 2. Room Details
- View your room number
- See roommates
- Check capacity
- ✅ **WORKING:** Shows allocated room info

#### 3. My Attendance
- Mark yourself Present/Absent
- Click "Submit Attendance" button
- View attendance statistics
- ✅ **WORKING:** Records attendance, updates percentage

#### 4. Apply Outpass
- Select start and end dates
- Enter reason
- Click "Submit Application" button
- Track application status
- ✅ **WORKING:** Submits to warden for approval

#### 5. View Fees
- See base fee (₹4100)
- View days out and reductions
- Final fee calculation
- ✅ **WORKING:** Auto-updates when outpass approved

---

## 🎯 Testing the Complete Workflow

### Test Scenario 1: Room Allocation
1. Login as **Warden** (warden/1234)
2. Go to "Allocate Room"
3. Enter: ADM001
4. Enter Room: 101
5. Click "Allocate Room"
6. ✅ **Result:** Success message appears, room shows as occupied

### Test Scenario 2: Attendance Marking
1. Stay logged in as Warden
2. Go to "Mark Attendance"
3. Enter: ADM001
4. Select: Present
5. Click "Mark Attendance"
6. ✅ **Result:** Attendance recorded, shows in history

### Test Scenario 3: Outpass Application (Full Cycle)
1. Logout and login as **Student** (ADM001/pass123)
2. Go to "Apply Outpass"
3. Start Date: Select tomorrow's date
4. End Date: Select 3 days later
5. Reason: "Family function"
6. Click "Submit Application"
7. ✅ **Result:** Application submitted, shows as PENDING

8. Logout and login as **Warden**
9. Go to "Manage Outpass"
10. View the pending application
11. Click "Approve"
12. ✅ **Result:** Status changes to APPROVED

13. Logout and login back as **Student** (ADM001/pass123)
14. Go to "View Fees"
15. ✅ **Result:** Fee reduced by ₹400 (4 days × ₹100)

---

## 💾 Data Persistence

- All data is saved in browser's **localStorage**
- Data persists even after closing browser
- Works completely offline
- No server or database needed

### To Reset All Data:
1. Open browser Developer Tools (F12)
2. Go to "Application" tab
3. Click "Local Storage"
4. Clear the storage
5. Refresh the page

---

## 🎨 Features Included

✅ **Responsive Design** - Works on desktop, tablet, mobile  
✅ **Real-time Updates** - All changes reflect immediately  
✅ **Toast Notifications** - Success/error messages for all actions  
✅ **Activity Feed** - Tracks all warden actions  
✅ **Auto Calculations** - Fees update automatically  
✅ **Search Function** - Filter students by name/admission  
✅ **Visual Indicators** - Color-coded status badges  
✅ **Form Validation** - Prevents invalid inputs  
✅ **Data Persistence** - Saves all data locally  

---

## 🔧 Troubleshooting

### Buttons Not Working?
- Ensure JavaScript is enabled in your browser
- Try clearing browser cache
- Open in different browser (Chrome recommended)

### Data Not Saving?
- Check if localStorage is enabled
- Some private/incognito modes block localStorage
- Try normal browsing mode

### Cannot Login?
- Use exact credentials (case-sensitive)
- Warden: `warden` / `1234`
- Student: `ADM001` / `pass123`

---

## 📱 Browser Requirements

- ✅ Google Chrome (Recommended)
- ✅ Microsoft Edge
- ✅ Mozilla Firefox
- ✅ Safari
- ✅ Opera

---

## 💡 Pro Tips

1. **Test with Multiple Students:** Login as different students to see isolated data
2. **Use Activity Feed:** Warden can track all recent actions
3. **Check Room Status:** Visual way to see occupancy at a glance
4. **Track Attendance:** Students can see their attendance percentage
5. **Monitor Fees:** Fee automatically reduces with approved outpasses

---

## 🎉 You're All Set!

The application is **100% functional** with all buttons working. Just launch it and start testing!

**Need Help?** Refer to the detailed README.md in this folder.
