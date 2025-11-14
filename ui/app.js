// Data Storage
let data = {
    students: [
        { admissionNo: 'ADM001', name: 'Raj Kumar', password: 'pass123', roomNo: -1, daysOut: 0, totalFee: 4100, finalFee: 4100, attendanceCount: 0, totalDays: 0 },
        { admissionNo: 'ADM002', name: 'Priya Singh', password: 'pass456', roomNo: -1, daysOut: 0, totalFee: 4100, finalFee: 4100, attendanceCount: 0, totalDays: 0 },
        { admissionNo: 'ADM003', name: 'Amit Patel', password: 'pass789', roomNo: -1, daysOut: 0, totalFee: 4100, finalFee: 4100, attendanceCount: 0, totalDays: 0 }
    ],
    rooms: [],
    outpasses: [],
    attendanceRecords: [],
    activities: [],
    currentUser: null,
    currentRole: null,
    outpassCounter: 1
};

// Initialize rooms
for (let i = 101; i <= 110; i++) {
    data.rooms.push({ roomNo: i, capacity: 2, occupiedBy: [] });
}

// Load data from localStorage
function loadData() {
    const savedData = localStorage.getItem('hostelManagementData');
    if (savedData) {
        data = JSON.parse(savedData);
    }
}

// Save data to localStorage
function saveData() {
    localStorage.setItem('hostelManagementData', JSON.stringify(data));
}

// Initialize app
function init() {
    loadData();
    showScreen('loginScreen');
}

// Screen Management
function showScreen(screenId) {
    document.querySelectorAll('.screen').forEach(screen => {
        screen.classList.remove('active');
    });
    document.getElementById(screenId).classList.add('active');
}

// Login Tab Switching
function switchLoginTab(type) {
    document.querySelectorAll('.login-tabs .tab-btn').forEach(btn => {
        btn.classList.remove('active');
    });
    
    document.querySelectorAll('.login-form').forEach(form => {
        form.classList.remove('active');
    });
    
    if (type === 'warden') {
        document.querySelector('.login-tabs .tab-btn:first-child').classList.add('active');
        document.getElementById('wardenLoginForm').classList.add('active');
    } else {
        document.querySelector('.login-tabs .tab-btn:last-child').classList.add('active');
        document.getElementById('studentLoginForm').classList.add('active');
    }
}

// Warden Login
function wardenLogin() {
    const username = document.getElementById('wardenUsername').value;
    const password = document.getElementById('wardenPassword').value;
    
    if (username === 'warden' && password === '1234') {
        data.currentRole = 'warden';
        showScreen('wardenDashboard');
        loadWardenDashboard();
        showToast('Welcome, Warden!', 'success');
    } else {
        showToast('Invalid credentials. Please try again.', 'error');
    }
}

// Student Login
function studentLogin() {
    const admissionNo = document.getElementById('studentAdmission').value;
    const password = document.getElementById('studentPassword').value;
    
    const student = data.students.find(s => s.admissionNo === admissionNo && s.password === password);
    
    if (student) {
        data.currentUser = student;
        data.currentRole = 'student';
        showScreen('studentDashboard');
        loadStudentDashboard();
        showToast(`Welcome, ${student.name}!`, 'success');
    } else {
        showToast('Invalid credentials. Please try again.', 'error');
    }
}

// Logout
function logout() {
    data.currentUser = null;
    data.currentRole = null;
    showScreen('loginScreen');
    showToast('Logged out successfully.', 'success');
}

// Toast Notification
function showToast(message, type = 'success') {
    const toast = document.getElementById('toast');
    toast.textContent = message;
    toast.className = `toast ${type} show`;
    
    setTimeout(() => {
        toast.classList.remove('show');
    }, 3000);
}

// Add Activity
function addActivity(text) {
    const activity = {
        text: text,
        time: new Date().toLocaleString()
    };
    data.activities.unshift(activity);
    if (data.activities.length > 20) {
        data.activities.pop();
    }
    saveData();
}

// ============= WARDEN FUNCTIONS =============

function loadWardenDashboard() {
    updateWardenStats();
    loadRecentActivities();
    showWardenSection('overview');
}

function updateWardenStats() {
    document.getElementById('totalStudents').textContent = data.students.length;
    document.getElementById('totalRooms').textContent = data.rooms.length;
    
    const pendingOutpasses = data.outpasses.filter(o => o.status === 'PENDING').length;
    document.getElementById('pendingOutpasses').textContent = pendingOutpasses;
    
    const today = new Date().toDateString();
    const todayAttendance = data.attendanceRecords.filter(a => 
        new Date(a.date).toDateString() === today && a.present
    );
    const attendanceRate = data.students.length > 0 
        ? Math.round((todayAttendance.length / data.students.length) * 100) 
        : 0;
    document.getElementById('todayAttendance').textContent = `${attendanceRate}%`;
}

function loadRecentActivities() {
    const container = document.getElementById('recentActivities');
    
    if (data.activities.length === 0) {
        container.innerHTML = '<p style="color: #7f8c8d; text-align: center;">No recent activities</p>';
        return;
    }
    
    container.innerHTML = data.activities.slice(0, 10).map(activity => `
        <div class="activity-item">
            <div class="activity-time">${activity.time}</div>
            <div class="activity-text">${activity.text}</div>
        </div>
    `).join('');
}

function showWardenSection(sectionId) {
    // Update menu active state
    document.querySelectorAll('#wardenDashboard .menu-item').forEach(item => {
        item.classList.remove('active');
    });
    event.target.closest('.menu-item').classList.add('active');
    
    // Hide all sections
    document.querySelectorAll('#wardenDashboard .content-section').forEach(section => {
        section.classList.remove('active');
    });
    
    // Show selected section
    const sectionMap = {
        'overview': 'wardenOverview',
        'allocateRoom': 'wardenAllocateRoom',
        'attendance': 'wardenAttendance',
        'outpass': 'wardenOutpass',
        'students': 'wardenStudents',
        'rooms': 'wardenRooms'
    };
    
    document.getElementById(sectionMap[sectionId]).classList.add('active');
    
    // Load section-specific data
    switch(sectionId) {
        case 'overview':
            updateWardenStats();
            loadRecentActivities();
            break;
        case 'allocateRoom':
            loadAvailableRooms();
            break;
        case 'attendance':
            loadAttendanceHistory();
            break;
        case 'outpass':
            loadOutpassLists();
            break;
        case 'students':
            loadStudentsList();
            break;
        case 'rooms':
            loadRoomsList();
            break;
    }
}

function allocateRoom() {
    const admissionNo = document.getElementById('allocateStudentNo').value.trim();
    const roomNo = parseInt(document.getElementById('allocateRoomNo').value);
    
    if (!admissionNo || !roomNo) {
        showToast('Please fill all fields.', 'error');
        return;
    }
    
    const student = data.students.find(s => s.admissionNo === admissionNo);
    if (!student) {
        showToast('Student not found.', 'error');
        return;
    }
    
    const room = data.rooms.find(r => r.roomNo === roomNo);
    if (!room) {
        showToast('Room not found.', 'error');
        return;
    }
    
    if (room.occupiedBy.length >= room.capacity) {
        showToast('Room is already full.', 'error');
        return;
    }
    
    // Remove student from previous room if allocated
    if (student.roomNo !== -1) {
        const oldRoom = data.rooms.find(r => r.roomNo === student.roomNo);
        if (oldRoom) {
            oldRoom.occupiedBy = oldRoom.occupiedBy.filter(a => a !== admissionNo);
        }
    }
    
    // Allocate new room
    student.roomNo = roomNo;
    room.occupiedBy.push(admissionNo);
    
    addActivity(`Room ${roomNo} allocated to ${student.name} (${admissionNo})`);
    saveData();
    
    document.getElementById('allocateStudentNo').value = '';
    document.getElementById('allocateRoomNo').value = '';
    loadAvailableRooms();
    updateWardenStats();
    
    showToast(`Room ${roomNo} allocated to ${student.name} successfully!`, 'success');
}

function loadAvailableRooms() {
    const container = document.getElementById('availableRoomsList');
    
    const availableRooms = data.rooms.filter(r => r.occupiedBy.length < r.capacity);
    
    if (availableRooms.length === 0) {
        container.innerHTML = '<p style="color: #7f8c8d; text-align: center;">No available rooms</p>';
        return;
    }
    
    container.innerHTML = availableRooms.map(room => `
        <div class="room-card available">
            <div class="room-number">${room.roomNo}</div>
            <div class="room-status">${room.capacity - room.occupiedBy.length} spots available</div>
        </div>
    `).join('');
}

function markAttendance() {
    const admissionNo = document.getElementById('attendanceStudentNo').value.trim();
    const isPresent = document.querySelector('input[name="attendanceStatus"]:checked').value === 'present';
    
    if (!admissionNo) {
        showToast('Please enter admission number.', 'error');
        return;
    }
    
    const student = data.students.find(s => s.admissionNo === admissionNo);
    if (!student) {
        showToast('Student not found.', 'error');
        return;
    }
    
    const today = new Date();
    const dateString = today.toDateString();
    
    // Check if attendance already marked today
    const existingRecord = data.attendanceRecords.find(r => 
        r.admissionNo === admissionNo && new Date(r.date).toDateString() === dateString
    );
    
    if (existingRecord) {
        existingRecord.present = isPresent;
        showToast('Attendance updated successfully!', 'success');
    } else {
        data.attendanceRecords.push({
            admissionNo: admissionNo,
            date: today.toISOString(),
            present: isPresent
        });
        
        student.totalDays++;
        if (isPresent) {
            student.attendanceCount++;
        }
        
        showToast('Attendance marked successfully!', 'success');
    }
    
    addActivity(`Attendance marked for ${student.name} (${admissionNo}) - ${isPresent ? 'Present' : 'Absent'}`);
    saveData();
    
    document.getElementById('attendanceStudentNo').value = '';
    loadAttendanceHistory();
    updateWardenStats();
}

function loadAttendanceHistory() {
    const container = document.getElementById('attendanceHistory');
    
    if (data.attendanceRecords.length === 0) {
        container.innerHTML = '<p style="color: #7f8c8d; text-align: center;">No attendance records</p>';
        return;
    }
    
    const recentRecords = data.attendanceRecords.slice(-20).reverse();
    
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>Admission No</th>
                    <th>Student Name</th>
                    <th>Date</th>
                    <th>Status</th>
                </tr>
            </thead>
            <tbody>
                ${recentRecords.map(record => {
                    const student = data.students.find(s => s.admissionNo === record.admissionNo);
                    return `
                        <tr>
                            <td>${record.admissionNo}</td>
                            <td>${student ? student.name : 'Unknown'}</td>
                            <td>${new Date(record.date).toLocaleDateString()}</td>
                            <td>
                                <span class="outpass-status ${record.present ? 'approved' : 'rejected'}">
                                    ${record.present ? 'Present' : 'Absent'}
                                </span>
                            </td>
                        </tr>
                    `;
                }).join('')}
            </tbody>
        </table>
    `;
}

function switchOutpassTab(tab) {
    // Update tab buttons
    const tabButtons = document.querySelectorAll('#wardenOutpass .tabs .tab-btn');
    tabButtons.forEach(btn => btn.classList.remove('active'));
    
    if (tab === 'pending') tabButtons[0].classList.add('active');
    else if (tab === 'approved') tabButtons[1].classList.add('active');
    else if (tab === 'rejected') tabButtons[2].classList.add('active');
    
    // Update lists
    document.querySelectorAll('.outpass-list').forEach(list => {
        list.classList.remove('active');
    });
    
    document.getElementById(`${tab}OutpassList`).classList.add('active');
}

function loadOutpassLists() {
    loadOutpassByStatus('pending', 'PENDING');
    loadOutpassByStatus('approved', 'APPROVED');
    loadOutpassByStatus('rejected', 'REJECTED');
}

function loadOutpassByStatus(containerId, status) {
    const container = document.getElementById(`${containerId}OutpassList`);
    const outpasses = data.outpasses.filter(o => o.status === status);
    
    if (outpasses.length === 0) {
        container.innerHTML = `<p style="color: #7f8c8d; text-align: center;">No ${status.toLowerCase()} outpass applications</p>`;
        return;
    }
    
    container.innerHTML = outpasses.map(outpass => {
        const student = data.students.find(s => s.admissionNo === outpass.admissionNo);
        return `
            <div class="outpass-card ${status.toLowerCase()}">
                <div class="outpass-header">
                    <span class="outpass-id">ID: ${outpass.outpassId}</span>
                    <span class="outpass-status ${status.toLowerCase()}">${status}</span>
                </div>
                <div class="outpass-details">
                    <p><strong>Student:</strong> ${student ? student.name : 'Unknown'} (${outpass.admissionNo})</p>
                    <p><strong>From:</strong> ${outpass.startDate} <strong>To:</strong> ${outpass.endDate}</p>
                    <p><strong>Days:</strong> ${outpass.daysRequested}</p>
                    <p><strong>Reason:</strong> ${outpass.reason}</p>
                </div>
                ${status === 'PENDING' ? `
                    <div class="outpass-actions">
                        <button class="btn btn-success" onclick="approveOutpass('${outpass.outpassId}')">Approve</button>
                        <button class="btn btn-danger" onclick="rejectOutpass('${outpass.outpassId}')">Reject</button>
                    </div>
                ` : ''}
            </div>
        `;
    }).join('');
}

function approveOutpass(outpassId) {
    const outpass = data.outpasses.find(o => o.outpassId === outpassId);
    if (!outpass) {
        showToast('Outpass not found.', 'error');
        return;
    }
    
    const student = data.students.find(s => s.admissionNo === outpass.admissionNo);
    if (student) {
        student.daysOut += outpass.daysRequested;
        
        // Calculate fee reduction (Rs. 100 per day out)
        const reduction = outpass.daysRequested * 100;
        student.finalFee = Math.max(0, student.finalFee - reduction);
    }
    
    outpass.status = 'APPROVED';
    
    addActivity(`Outpass ${outpassId} approved for ${student ? student.name : outpass.admissionNo}`);
    saveData();
    loadOutpassLists();
    updateWardenStats();
    
    showToast('Outpass approved successfully!', 'success');
}

function rejectOutpass(outpassId) {
    const outpass = data.outpasses.find(o => o.outpassId === outpassId);
    if (!outpass) {
        showToast('Outpass not found.', 'error');
        return;
    }
    
    outpass.status = 'REJECTED';
    
    const student = data.students.find(s => s.admissionNo === outpass.admissionNo);
    addActivity(`Outpass ${outpassId} rejected for ${student ? student.name : outpass.admissionNo}`);
    saveData();
    loadOutpassLists();
    updateWardenStats();
    
    showToast('Outpass rejected.', 'warning');
}

function loadStudentsList() {
    const container = document.getElementById('studentsList');
    
    if (data.students.length === 0) {
        container.innerHTML = '<p style="color: #7f8c8d; text-align: center;">No students found</p>';
        return;
    }
    
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>Admission No</th>
                    <th>Name</th>
                    <th>Room No</th>
                    <th>Days Out</th>
                    <th>Attendance Rate</th>
                    <th>Final Fee</th>
                </tr>
            </thead>
            <tbody>
                ${data.students.map(student => {
                    const attendanceRate = student.totalDays > 0 
                        ? Math.round((student.attendanceCount / student.totalDays) * 100) 
                        : 0;
                    return `
                        <tr>
                            <td>${student.admissionNo}</td>
                            <td>${student.name}</td>
                            <td>${student.roomNo !== -1 ? student.roomNo : 'Not Allocated'}</td>
                            <td>${student.daysOut}</td>
                            <td>${attendanceRate}% (${student.attendanceCount}/${student.totalDays})</td>
                            <td>₹${student.finalFee.toFixed(2)}</td>
                        </tr>
                    `;
                }).join('')}
            </tbody>
        </table>
    `;
}

function searchStudents() {
    const searchTerm = document.getElementById('studentSearch').value.toLowerCase();
    const filteredStudents = data.students.filter(s => 
        s.admissionNo.toLowerCase().includes(searchTerm) || 
        s.name.toLowerCase().includes(searchTerm)
    );
    
    const container = document.getElementById('studentsList');
    
    if (filteredStudents.length === 0) {
        container.innerHTML = '<p style="color: #7f8c8d; text-align: center;">No students found</p>';
        return;
    }
    
    container.innerHTML = `
        <table>
            <thead>
                <tr>
                    <th>Admission No</th>
                    <th>Name</th>
                    <th>Room No</th>
                    <th>Days Out</th>
                    <th>Attendance Rate</th>
                    <th>Final Fee</th>
                </tr>
            </thead>
            <tbody>
                ${filteredStudents.map(student => {
                    const attendanceRate = student.totalDays > 0 
                        ? Math.round((student.attendanceCount / student.totalDays) * 100) 
                        : 0;
                    return `
                        <tr>
                            <td>${student.admissionNo}</td>
                            <td>${student.name}</td>
                            <td>${student.roomNo !== -1 ? student.roomNo : 'Not Allocated'}</td>
                            <td>${student.daysOut}</td>
                            <td>${attendanceRate}% (${student.attendanceCount}/${student.totalDays})</td>
                            <td>₹${student.finalFee.toFixed(2)}</td>
                        </tr>
                    `;
                }).join('')}
            </tbody>
        </table>
    `;
}

function loadRoomsList() {
    const container = document.getElementById('roomsList');
    
    container.innerHTML = data.rooms.map(room => {
        const isAvailable = room.occupiedBy.length < room.capacity;
        return `
            <div class="room-card ${isAvailable ? 'available' : 'occupied'}">
                <div class="room-number">${room.roomNo}</div>
                <div class="room-status">${room.occupiedBy.length}/${room.capacity} occupied</div>
                ${room.occupiedBy.length > 0 ? `
                    <div style="margin-top: 10px; font-size: 12px;">
                        ${room.occupiedBy.map(admNo => {
                            const student = data.students.find(s => s.admissionNo === admNo);
                            return student ? `<div>${student.name}</div>` : '';
                        }).join('')}
                    </div>
                ` : ''}
            </div>
        `;
    }).join('');
}

// ============= STUDENT FUNCTIONS =============

function loadStudentDashboard() {
    updateStudentInfo();
    showStudentSection('overview');
}

function updateStudentInfo() {
    const student = data.currentUser;
    
    document.getElementById('studentNameBadge').textContent = `👤 ${student.name}`;
    document.getElementById('studentNameDisplay').textContent = student.name;
    document.getElementById('studentAdmissionDisplay').textContent = student.admissionNo;
    document.getElementById('studentRoomDisplay').textContent = student.roomNo !== -1 ? `Room ${student.roomNo}` : 'Not Allocated';
    
    const attendanceRate = student.totalDays > 0 
        ? Math.round((student.attendanceCount / student.totalDays) * 100) 
        : 0;
    document.getElementById('studentAttendanceDisplay').textContent = `${attendanceRate}%`;
    document.getElementById('studentDaysOutDisplay').textContent = student.daysOut;
    document.getElementById('studentTotalFeeDisplay').textContent = `₹${student.totalFee.toFixed(2)}`;
    document.getElementById('studentFinalFeeDisplay').textContent = `₹${student.finalFee.toFixed(2)}`;
}

function showStudentSection(sectionId) {
    // Update menu active state
    document.querySelectorAll('#studentDashboard .menu-item').forEach(item => {
        item.classList.remove('active');
    });
    event.target.closest('.menu-item').classList.add('active');
    
    // Hide all sections
    document.querySelectorAll('#studentDashboard .content-section').forEach(section => {
        section.classList.remove('active');
    });
    
    // Show selected section
    const sectionMap = {
        'overview': 'studentOverview',
        'room': 'studentRoom',
        'attendance': 'studentAttendance',
        'outpass': 'studentOutpass',
        'fees': 'studentFees'
    };
    
    document.getElementById(sectionMap[sectionId]).classList.add('active');
    
    // Load section-specific data
    switch(sectionId) {
        case 'overview':
            updateStudentInfo();
            break;
        case 'room':
            loadStudentRoomDetails();
            break;
        case 'attendance':
            loadStudentAttendanceStats();
            break;
        case 'outpass':
            loadStudentOutpasses();
            break;
        case 'fees':
            loadStudentFeeDetails();
            break;
    }
}

function loadStudentRoomDetails() {
    const container = document.getElementById('studentRoomDetails');
    const student = data.currentUser;
    
    if (student.roomNo === -1) {
        container.innerHTML = '<p style="color: #7f8c8d; text-align: center; padding: 40px;">Room not allocated yet. Please contact the warden.</p>';
        return;
    }
    
    const room = data.rooms.find(r => r.roomNo === student.roomNo);
    
    if (!room) {
        container.innerHTML = '<p style="color: #7f8c8d; text-align: center; padding: 40px;">Room information not available.</p>';
        return;
    }
    
    const roommates = room.occupiedBy
        .filter(admNo => admNo !== student.admissionNo)
        .map(admNo => {
            const roommate = data.students.find(s => s.admissionNo === admNo);
            return roommate ? roommate.name : 'Unknown';
        });
    
    container.innerHTML = `
        <div style="padding: 20px;">
            <div class="detail-item">
                <span class="detail-label">Room Number:</span>
                <span class="detail-value">${room.roomNo}</span>
            </div>
            <div class="detail-item">
                <span class="detail-label">Capacity:</span>
                <span class="detail-value">${room.capacity} persons</span>
            </div>
            <div class="detail-item">
                <span class="detail-label">Current Occupancy:</span>
                <span class="detail-value">${room.occupiedBy.length}/${room.capacity}</span>
            </div>
            ${roommates.length > 0 ? `
                <div class="detail-item">
                    <span class="detail-label">Roommates:</span>
                    <span class="detail-value">${roommates.join(', ')}</span>
                </div>
            ` : ''}
        </div>
    `;
}

function markSelfAttendance() {
    const isPresent = document.querySelector('input[name="selfAttendance"]:checked').value === 'present';
    const student = data.currentUser;
    
    const today = new Date();
    const dateString = today.toDateString();
    
    // Check if attendance already marked today
    const existingRecord = data.attendanceRecords.find(r => 
        r.admissionNo === student.admissionNo && new Date(r.date).toDateString() === dateString
    );
    
    if (existingRecord) {
        showToast('Attendance already marked for today!', 'warning');
        return;
    }
    
    data.attendanceRecords.push({
        admissionNo: student.admissionNo,
        date: today.toISOString(),
        present: isPresent
    });
    
    student.totalDays++;
    if (isPresent) {
        student.attendanceCount++;
    }
    
    addActivity(`${student.name} marked self-attendance - ${isPresent ? 'Present' : 'Absent'}`);
    saveData();
    updateStudentInfo();
    loadStudentAttendanceStats();
    
    showToast('Attendance marked successfully!', 'success');
}

function loadStudentAttendanceStats() {
    const container = document.getElementById('studentAttendanceStats');
    const student = data.currentUser;
    
    const attendanceRate = student.totalDays > 0 
        ? Math.round((student.attendanceCount / student.totalDays) * 100) 
        : 0;
    
    const studentRecords = data.attendanceRecords
        .filter(r => r.admissionNo === student.admissionNo)
        .slice(-10)
        .reverse();
    
    container.innerHTML = `
        <div class="stats-grid" style="margin-bottom: 20px;">
            <div class="stat-card">
                <div class="stat-icon">✓</div>
                <div class="stat-info">
                    <h3>${student.attendanceCount}</h3>
                    <p>Days Present</p>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon">✗</div>
                <div class="stat-info">
                    <h3>${student.totalDays - student.attendanceCount}</h3>
                    <p>Days Absent</p>
                </div>
            </div>
            <div class="stat-card">
                <div class="stat-icon">📊</div>
                <div class="stat-info">
                    <h3>${attendanceRate}%</h3>
                    <p>Attendance Rate</p>
                </div>
            </div>
        </div>
        
        ${studentRecords.length > 0 ? `
            <h4 style="margin-bottom: 15px;">Recent Records</h4>
            <table>
                <thead>
                    <tr>
                        <th>Date</th>
                        <th>Status</th>
                    </tr>
                </thead>
                <tbody>
                    ${studentRecords.map(record => `
                        <tr>
                            <td>${new Date(record.date).toLocaleDateString()}</td>
                            <td>
                                <span class="outpass-status ${record.present ? 'approved' : 'rejected'}">
                                    ${record.present ? 'Present' : 'Absent'}
                                </span>
                            </td>
                        </tr>
                    `).join('')}
                </tbody>
            </table>
        ` : '<p style="color: #7f8c8d; text-align: center;">No attendance records yet</p>'}
    `;
}

function applyOutpass() {
    const startDate = document.getElementById('outpassStartDate').value;
    const endDate = document.getElementById('outpassEndDate').value;
    const reason = document.getElementById('outpassReason').value.trim();
    const student = data.currentUser;
    
    if (!startDate || !endDate || !reason) {
        showToast('Please fill all fields.', 'error');
        return;
    }
    
    const start = new Date(startDate);
    const end = new Date(endDate);
    
    if (end < start) {
        showToast('End date cannot be before start date.', 'error');
        return;
    }
    
    const daysRequested = Math.ceil((end - start) / (1000 * 60 * 60 * 24)) + 1;
    
    const outpassId = `OP${String(data.outpassCounter++).padStart(4, '0')}`;
    
    data.outpasses.push({
        outpassId: outpassId,
        admissionNo: student.admissionNo,
        startDate: startDate,
        endDate: endDate,
        reason: reason,
        status: 'PENDING',
        daysRequested: daysRequested
    });
    
    addActivity(`${student.name} applied for outpass (${outpassId})`);
    saveData();
    
    document.getElementById('outpassStartDate').value = '';
    document.getElementById('outpassEndDate').value = '';
    document.getElementById('outpassReason').value = '';
    
    loadStudentOutpasses();
    showToast('Outpass application submitted successfully!', 'success');
}

function loadStudentOutpasses() {
    const container = document.getElementById('studentOutpassList');
    const student = data.currentUser;
    
    const studentOutpasses = data.outpasses.filter(o => o.admissionNo === student.admissionNo);
    
    if (studentOutpasses.length === 0) {
        container.innerHTML = '<p style="color: #7f8c8d; text-align: center; padding: 20px;">No outpass applications yet</p>';
        return;
    }
    
    container.innerHTML = studentOutpasses.reverse().map(outpass => `
        <div class="outpass-card ${outpass.status.toLowerCase()}">
            <div class="outpass-header">
                <span class="outpass-id">ID: ${outpass.outpassId}</span>
                <span class="outpass-status ${outpass.status.toLowerCase()}">${outpass.status}</span>
            </div>
            <div class="outpass-details">
                <p><strong>From:</strong> ${outpass.startDate} <strong>To:</strong> ${outpass.endDate}</p>
                <p><strong>Days:</strong> ${outpass.daysRequested}</p>
                <p><strong>Reason:</strong> ${outpass.reason}</p>
            </div>
        </div>
    `).join('');
}

function loadStudentFeeDetails() {
    const container = document.getElementById('studentFeeDetails');
    const student = data.currentUser;
    
    const feeReduction = student.totalFee - student.finalFee;
    
    container.innerHTML = `
        <div style="padding: 20px;">
            <div class="detail-item">
                <span class="detail-label">Base Hostel Fee:</span>
                <span class="detail-value">₹${student.totalFee.toFixed(2)}</span>
            </div>
            <div class="detail-item">
                <span class="detail-label">Days Out:</span>
                <span class="detail-value">${student.daysOut} days</span>
            </div>
            <div class="detail-item">
                <span class="detail-label">Fee Reduction (₹100/day):</span>
                <span class="detail-value" style="color: var(--success-color);">- ₹${feeReduction.toFixed(2)}</span>
            </div>
            <div class="detail-item" style="background: var(--secondary-color); color: white; font-size: 18px; font-weight: bold;">
                <span class="detail-label">Final Fee Payable:</span>
                <span class="detail-value" style="color: white;">₹${student.finalFee.toFixed(2)}</span>
            </div>
        </div>
        
        <div style="margin-top: 20px; padding: 15px; background: var(--light-bg); border-radius: 8px;">
            <h4 style="margin-bottom: 10px;">Fee Structure</h4>
            <ul style="list-style: none; padding-left: 0; color: var(--text-secondary);">
                <li>• Base hostel fee: ₹4100.00</li>
                <li>• Fee reduction: ₹100 per day for approved outpasses</li>
                <li>• Your days out: ${student.daysOut} days</li>
                <li>• Total reduction: ₹${feeReduction.toFixed(2)}</li>
            </ul>
        </div>
    `;
}

// Initialize app on page load
window.onload = init;
