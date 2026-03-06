// ===== OCEAN VIEW RESORT - MAIN JS =====
let currentUser = null;
let allReservationsCache = [];

// ===== INIT =====
document.addEventListener('DOMContentLoaded', () => {
    checkAuthStatus();
    loadPublicRooms();
    setMinDates();
    document.getElementById('reservationForm').addEventListener('submit', submitReservation);
});

function setMinDates() {
    const today = new Date().toISOString().split('T')[0];
    const tomorrow = new Date(Date.now() + 86400000).toISOString().split('T')[0];
    document.getElementById('r_checkIn').min = today;
    document.getElementById('r_checkOut').min = tomorrow;
}

// ===== AUTH =====
async function checkAuthStatus() {
    try {
        const res = await fetch('/OceanViewResort/api/auth/status');
        const data = await res.json();
        if (data.loggedIn) {
            currentUser = data;
            onLoginSuccess(data);
        }
    } catch (e) {}
}

async function login() {
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value;
    const errDiv = document.getElementById('loginError');
    const btn = document.getElementById('loginBtn');
    if (!username || !password) { showAlert(errDiv, 'Please enter username and password.', 'danger'); return; }
    btn.disabled = true; btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Logging in...';
    try {
        const fd = new FormData();
        fd.append('username', username);
        fd.append('password', password);
        const res = await fetch('/OceanViewResort/api/auth/login', { method: 'POST', body: fd });
        const data = await res.json();
        if (data.success) {
            currentUser = data.data;
            bootstrap.Modal.getInstance(document.getElementById('loginModal')).hide();
            onLoginSuccess(data.data);
            showToast('Welcome back, ' + data.data.fullName + '!', 'success');
        } else {
            showAlert(errDiv, data.message, 'danger');
        }
    } catch (e) {
        showAlert(errDiv, 'Connection error. Please try again.', 'danger');
    } finally {
        btn.disabled = false; btn.innerHTML = '<i class="fas fa-sign-in-alt me-2"></i>Login';
    }
}

async function register() {
    const username = document.getElementById('regUsername').value.trim();
    const fullName = document.getElementById('regFullName').value.trim();
    const email = document.getElementById('regEmail').value.trim();
    const password = document.getElementById('regPassword').value;
    const confirm = document.getElementById('regConfirmPassword').value;
    const msgDiv = document.getElementById('registerMsg');
    if (!username || !fullName || !email || !password) { showAlert(msgDiv, 'All fields are required.', 'danger'); return; }
    if (password !== confirm) { showAlert(msgDiv, 'Passwords do not match.', 'danger'); return; }
    if (password.length < 6) { showAlert(msgDiv, 'Password must be at least 6 characters.', 'danger'); return; }
    const fd = new FormData();
    fd.append('username', username); fd.append('fullName', fullName);
    fd.append('email', email); fd.append('password', password);
    try {
        const res = await fetch('/OceanViewResort/api/auth/register', { method: 'POST', body: fd });
        const data = await res.json();
        if (data.success) {
            showAlert(msgDiv, data.message + ' You can now login.', 'success');
            setTimeout(() => { bootstrap.Modal.getInstance(document.getElementById('registerModal')).hide(); showModal('loginModal'); }, 2000);
        } else {
            showAlert(msgDiv, data.message, 'danger');
        }
    } catch (e) { showAlert(msgDiv, 'Error. Please try again.', 'danger'); }
}

async function logout() {
    await fetch('/OceanViewResort/api/auth/logout', { method: 'POST' });
    currentUser = null;
    document.getElementById('heroSection').classList.remove('collapsed');
    document.getElementById('appSections').classList.add('d-none');
    document.getElementById('sidebar').classList.add('d-none');
    document.getElementById('statsBar').classList.add('d-none');
    document.getElementById('navButtons').classList.remove('d-none');
    document.getElementById('navUser').classList.add('d-none');
    document.body.classList.remove('has-sidebar');
    showToast('Logged out successfully.', 'info');
}

async function changePassword() {
    const old = document.getElementById('oldPassword').value;
    const nw = document.getElementById('newPassword').value;
    const confirm = document.getElementById('confirmNewPassword').value;
    const msg = document.getElementById('changePwMsg');
    if (!old || !nw || !confirm) { showAlert(msg, 'All fields required.', 'danger'); return; }
    if (nw !== confirm) { showAlert(msg, 'New passwords do not match.', 'danger'); return; }
    if (nw.length < 6) { showAlert(msg, 'Password must be at least 6 chars.', 'danger'); return; }
    const fd = new FormData();
    fd.append('oldPassword', old); fd.append('newPassword', nw);
    const res = await fetch('/OceanViewResort/api/auth/change-password', { method: 'POST', body: fd });
    const data = await res.json();
    showAlert(msg, data.message, data.success ? 'success' : 'danger');
}

function onLoginSuccess(user) {
    document.getElementById('heroSection').classList.add('collapsed');
    document.getElementById('appSections').classList.remove('d-none');
    document.getElementById('sidebar').classList.remove('d-none');
    document.getElementById('statsBar').classList.remove('d-none');
    document.getElementById('navButtons').classList.add('d-none');
    document.getElementById('navUser').classList.remove('d-none');
    document.getElementById('navUserName').textContent = user.fullName;
    document.getElementById('navUserRole').textContent = user.role;
    document.body.classList.add('has-sidebar');

    // Show/hide admin/staff menu items
    if (user.role === 'ADMIN' || user.role === 'STAFF') {
        document.getElementById('nav-allReservations').classList.remove('d-none');
        document.getElementById('nav-rooms').classList.remove('d-none');
    }
    if (user.role === 'ADMIN') {
        document.getElementById('nav-userManagement').classList.remove('d-none');
    }
    showSection('dashboard');
    loadStats();
}

// ===== NAVIGATION =====
function showSection(name) {
    document.querySelectorAll('.app-section').forEach(s => s.classList.add('d-none'));
    document.querySelectorAll('.sidebar-link').forEach(l => l.classList.remove('active'));
    const section = document.getElementById('section-' + name);
    const navLink = document.getElementById('nav-' + name);
    if (section) { section.classList.remove('d-none'); section.classList.add('fade-in'); }
    if (navLink) navLink.classList.add('active');
    // Load data for section
    if (name === 'myReservations') loadMyReservations();
    if (name === 'allReservations') loadAllReservations();
    if (name === 'rooms') loadAllRooms();
    if (name === 'userManagement') loadUsers();
    if (name === 'dashboard') loadDashboard();
    window.scrollTo(0, document.getElementById('mainContent').offsetTop - 60);
}

function showModal(id) {
    new bootstrap.Modal(document.getElementById(id)).show();
}

function scrollToRooms() {
    document.getElementById('rooms-section').scrollIntoView({ behavior: 'smooth' });
}

// ===== ROOMS (PUBLIC) =====
async function loadPublicRooms() {
    try {
        const res = await fetch('/OceanViewResort/api/rooms/');
        const data = await res.json();
        if (data.success) renderPublicRooms(data.data);
    } catch (e) { console.error('Load rooms error:', e); }
}

const roomImages = {
    STANDARD: { bg: 'linear-gradient(135deg,#667eea,#764ba2)', icon: '🛏️' },
    DELUXE: { bg: 'linear-gradient(135deg,#f093fb,#f5576c)', icon: '✨' },
    OCEAN_VIEW: { bg: 'linear-gradient(135deg,#4facfe,#00f2fe)', icon: '🌊' },
    SUITE: { bg: 'linear-gradient(135deg,#43e97b,#38f9d7)', icon: '👑' },
    FAMILY: { bg: 'linear-gradient(135deg,#fa709a,#fee140)', icon: '👨‍👩‍👧‍👦' }
};
const roomTypeNames = { STANDARD: 'Standard Room', DELUXE: 'Deluxe Room', OCEAN_VIEW: 'Ocean View Room', SUITE: 'Suite', FAMILY: 'Family Room' };

function renderPublicRooms(rooms) {
    const grid = document.getElementById('roomsGrid');
    // Group by type
    const types = {};
    rooms.forEach(r => { if (!types[r.roomType]) types[r.roomType] = []; types[r.roomType].push(r); });
    grid.innerHTML = '';
    Object.entries(types).forEach(([type, typeRooms]) => {
        const avail = typeRooms.filter(r => r.status === 'AVAILABLE').length;
        const img = roomImages[type] || roomImages.STANDARD;
        grid.innerHTML += `
        <div class="col-sm-6 col-lg-4 col-xl-3">
            <div class="card room-card h-100">
                <div class="room-img-placeholder" style="background:${img.bg}">
                    <span style="font-size:3.5rem">${img.icon}</span>
                </div>
                <div class="card-body">
                    <div class="d-flex justify-content-between align-items-start mb-2">
                        <h5 class="card-title mb-0">${roomTypeNames[type] || type}</h5>
                        <span class="badge ${avail > 0 ? 'bg-success' : 'bg-danger'}">${avail > 0 ? avail + ' Available' : 'Full'}</span>
                    </div>
                    <div class="room-price mb-2">LKR ${typeRooms[0].pricePerNight.toLocaleString()} <small class="text-muted fs-6">/night</small></div>
                    <p class="text-muted small mb-2"><i class="fas fa-users me-1"></i>Up to ${typeRooms[0].capacity} guests</p>
                    <p class="small text-secondary mb-3"><i class="fas fa-star me-1 text-warning"></i>${typeRooms[0].amenities}</p>
                    <button class="btn btn-primary btn-sm w-100" onclick="showSection('newReservation')" ${avail === 0 ? 'disabled' : ''}>
                        <i class="fas fa-calendar-plus me-1"></i>${avail > 0 ? 'Book Now' : 'Not Available'}
                    </button>
                </div>
            </div>
        </div>`;
    });
}

// ===== RESERVATIONS =====
async function updateAvailableRooms() {
    const checkIn = document.getElementById('r_checkIn').value;
    const checkOut = document.getElementById('r_checkOut').value;
    if (!checkIn || !checkOut || checkIn >= checkOut) {
        if (checkIn && checkOut && checkIn >= checkOut) {
            document.getElementById('r_checkOut').min = new Date(new Date(checkIn).getTime() + 86400000).toISOString().split('T')[0];
        }
        return;
    }
    // Calculate nights
    const nights = Math.round((new Date(checkOut) - new Date(checkIn)) / 86400000);
    document.getElementById('r_nights').value = nights + ' night' + (nights !== 1 ? 's' : '');
    // Load available rooms
    const area = document.getElementById('roomSelectionArea');
    area.innerHTML = '<div class="text-center p-3"><span class="spinner-border spinner-border-sm me-2"></span>Loading rooms...</div>';
    try {
        const res = await fetch(`/OceanViewResort/api/rooms/available?checkIn=${checkIn}&checkOut=${checkOut}`);
        const data = await res.json();
        if (data.success && data.data.length > 0) {
            area.innerHTML = '<div class="row g-2">' + data.data.map(r => `
                <div class="col-md-6 col-lg-4">
                    <div class="room-select-card" onclick="selectRoom(${r.id}, ${r.pricePerNight}, '${r.roomNumber}', '${r.roomType}')">
                        <div class="d-flex justify-content-between">
                            <strong>${r.roomNumber}</strong>
                            <span class="text-primary fw-bold">LKR ${r.pricePerNight.toLocaleString()}</span>
                        </div>
                        <small class="text-muted">${r.roomType.replace('_',' ')} &bull; ${r.amenities}</small>
                    </div>
                </div>`).join('') + '</div>';
        } else {
            area.innerHTML = '<div class="alert alert-warning"><i class="fas fa-exclamation-triangle me-2"></i>No rooms available for these dates. Please try different dates.</div>';
        }
    } catch (e) {
        area.innerHTML = '<div class="alert alert-danger">Error loading rooms.</div>';
    }
}

function selectRoom(id, price, number, type) {
    document.querySelectorAll('.room-select-card').forEach(c => c.classList.remove('selected'));
    event.currentTarget.classList.add('selected');
    document.getElementById('r_roomId').value = id;
    updateBillPreview(price, number, type);
}

function updateBillPreview(price, number, type) {
    const checkIn = document.getElementById('r_checkIn').value;
    const checkOut = document.getElementById('r_checkOut').value;
    if (!checkIn || !checkOut) return;
    const nights = Math.round((new Date(checkOut) - new Date(checkIn)) / 86400000);
    const base = price * nights;
    const discount = nights >= 30 ? base * 0.15 : nights >= 14 ? base * 0.10 : nights >= 7 ? base * 0.05 : 0;
    const tax = base * 0.10;
    const total = base - discount + tax;
    const discLabel = nights >= 30 ? '15%' : nights >= 14 ? '10%' : '5%';
    document.getElementById('billPreviewContent').innerHTML = `
        <div class="row small">
            <div class="col-md-6">
                <strong>Room:</strong> ${number} (${type.replace('_',' ')})<br>
                <strong>Rate/Night:</strong> LKR ${price.toLocaleString()}<br>
                <strong>Nights:</strong> ${nights}
            </div>
            <div class="col-md-6 text-md-end">
                <strong>Subtotal:</strong> LKR ${base.toLocaleString(undefined,{minimumFractionDigits:2})}<br>
                ${discount > 0 ? `<span class="text-success"><strong>Discount (${discLabel}):</strong> -LKR ${discount.toLocaleString(undefined,{minimumFractionDigits:2})}</span><br>` : ''}
                <strong>Tax (10%):</strong> LKR ${tax.toLocaleString(undefined,{minimumFractionDigits:2})}<br>
                <strong class="text-primary fs-6">TOTAL: LKR ${total.toLocaleString(undefined,{minimumFractionDigits:2})}</strong>
            </div>
        </div>`;
    document.getElementById('billPreviewArea').style.display = 'block';
}

async function submitReservation(e) {
    e.preventDefault();
    const roomId = document.getElementById('r_roomId').value;
    if (!roomId) { showToast('Please select a room.', 'warning'); return; }
    const btn = e.submitter || document.querySelector('#reservationForm [type=submit]');
    btn.disabled = true; btn.innerHTML = '<span class="spinner-border spinner-border-sm me-1"></span>Booking...';
    const fd = new FormData();
    fd.append('guestName', document.getElementById('r_guestName').value);
    fd.append('address', document.getElementById('r_address').value);
    fd.append('contact', document.getElementById('r_contact').value);
    fd.append('email', document.getElementById('r_email').value);
    fd.append('nic', document.getElementById('r_nic').value);
    fd.append('roomId', roomId);
    fd.append('checkIn', document.getElementById('r_checkIn').value);
    fd.append('checkOut', document.getElementById('r_checkOut').value);
    fd.append('specialRequests', document.getElementById('r_specialRequests').value);
    try {
        const res = await fetch('/OceanViewResort/api/reservations/create', { method: 'POST', body: fd });
        const data = await res.json();
        if (data.success) {
            showToast('✅ Reservation confirmed! ' + (data.data ? data.data.reservationNumber : ''), 'success');
            if (data.data) showReservationDetail(data.data);
            resetReservationForm();
            showSection('myReservations');
        } else {
            showToast('❌ ' + data.message, 'danger');
        }
    } catch (e) {
        showToast('Error: ' + e.message, 'danger');
    } finally {
        btn.disabled = false; btn.innerHTML = '<i class="fas fa-check me-2"></i>Confirm Reservation';
    }
}

function resetReservationForm() {
    document.getElementById('reservationForm').reset();
    document.getElementById('r_roomId').value = '';
    document.getElementById('roomSelectionArea').innerHTML = '<div class="text-muted p-3 bg-light rounded text-center"><i class="fas fa-calendar me-2"></i>Select check-in and check-out dates to see available rooms</div>';
    document.getElementById('billPreviewArea').style.display = 'none';
}

async function loadMyReservations() {
    const tbody = document.getElementById('myReservationsTable');
    tbody.innerHTML = '<tr><td colspan="9" class="text-center py-3"><span class="spinner-border spinner-border-sm me-2"></span>Loading...</td></tr>';
    try {
        const res = await fetch('/OceanViewResort/api/reservations/');
        const data = await res.json();
        if (data.success) renderReservationsTable(tbody, data.data, false);
        else tbody.innerHTML = '<tr><td colspan="9" class="text-center text-danger">' + data.message + '</td></tr>';
    } catch (e) { tbody.innerHTML = '<tr><td colspan="9" class="text-center text-danger">Error loading data.</td></tr>'; }
}

async function loadAllReservations() {
    const tbody = document.getElementById('allReservationsTable');
    tbody.innerHTML = '<tr><td colspan="9" class="text-center py-3"><span class="spinner-border spinner-border-sm me-2"></span>Loading...</td></tr>';
    try {
        const res = await fetch('/OceanViewResort/api/reservations/');
        const data = await res.json();
        if (data.success) {
            allReservationsCache = data.data;
            renderReservationsTable(tbody, data.data, true);
        } else tbody.innerHTML = '<tr><td colspan="9" class="text-center text-danger">' + data.message + '</td></tr>';
    } catch (e) { tbody.innerHTML = '<tr><td colspan="9" class="text-danger text-center">Error.</td></tr>'; }
}

function filterReservations() {
    const status = document.getElementById('statusFilter').value;
    const filtered = status ? allReservationsCache.filter(r => r.status === status) : allReservationsCache;
    renderReservationsTable(document.getElementById('allReservationsTable'), filtered, true);
}

function filterReservationsTable() {
    const q = document.getElementById('searchRes').value.toLowerCase();
    const filtered = allReservationsCache.filter(r =>
        r.reservationNumber.toLowerCase().includes(q) ||
        (r.guest && r.guest.name.toLowerCase().includes(q))
    );
    renderReservationsTable(document.getElementById('allReservationsTable'), filtered, true);
}

function renderReservationsTable(tbody, reservations, isAdmin) {
    if (!reservations || reservations.length === 0) {
        tbody.innerHTML = '<tr><td colspan="9" class="text-center py-4 text-muted"><i class="fas fa-calendar-times me-2"></i>No reservations found.</td></tr>';
        return;
    }
    tbody.innerHTML = reservations.map(r => `
        <tr>
            <td><strong>${r.reservationNumber}</strong></td>
            <td>${r.guest ? r.guest.name : '-'}</td>
            <td>${r.room ? r.room.roomNumber + ' <small class="text-muted">('+r.room.roomType+')</small>' : '-'}</td>
            <td>${r.checkInDate}</td>
            <td>${r.checkOutDate}</td>
            <td class="text-center">${r.numberOfNights}</td>
            <td class="text-end fw-semibold">${r.totalBill.toLocaleString(undefined,{minimumFractionDigits:2})}</td>
            <td><span class="status-badge status-${r.status}">${r.status.replace('_',' ')}</span></td>
            <td>
                <div class="d-flex gap-1 flex-wrap">
                    <button class="btn btn-xs btn-outline-primary" onclick="showReservationDetail(${JSON.stringify(r).replace(/"/g,'&quot;')})"><i class="fas fa-eye"></i></button>
                    <button class="btn btn-xs btn-outline-success" onclick="printBill('${r.reservationNumber}')"><i class="fas fa-print"></i></button>
                    ${isAdmin && r.status === 'CONFIRMED' ? `<button class="btn btn-xs btn-outline-info" onclick="checkIn(${r.id})"><i class="fas fa-sign-in-alt"></i></button>` : ''}
                    ${isAdmin && r.status === 'CHECKED_IN' ? `<button class="btn btn-xs btn-outline-secondary" onclick="checkOut(${r.id})"><i class="fas fa-sign-out-alt"></i></button>` : ''}
                    ${r.status !== 'CANCELLED' && r.status !== 'CHECKED_OUT' ? `<button class="btn btn-xs btn-outline-danger" onclick="cancelReservation(${r.id})"><i class="fas fa-times"></i></button>` : ''}
                </div>
            </td>
        </tr>`).join('');
    // Add btn-xs style if not already
    if (!document.getElementById('btn-xs-style')) {
        const s = document.createElement('style');
        s.id = 'btn-xs-style';
        s.textContent = '.btn-xs{padding:2px 7px;font-size:.75rem}';
        document.head.appendChild(s);
    }
}

function showReservationDetail(r) {
    if (typeof r === 'string') r = JSON.parse(r);
    const body = document.getElementById('reservationDetailBody');
    const base = r.room ? r.room.pricePerNight * r.numberOfNights : 0;
    body.innerHTML = `
        <div class="detail-header mb-4 rounded-2 p-3">
            <h4 class="mb-1">${r.reservationNumber}</h4>
            <span class="status-badge status-${r.status}">${r.status.replace('_',' ')}</span>
        </div>
        <div class="row g-4">
            <div class="col-md-6">
                <h6 class="text-muted text-uppercase small">Guest Information</h6>
                <table class="table table-sm table-borderless">
                    <tr><td class="text-muted">Name</td><td><strong>${r.guest ? r.guest.name : '-'}</strong></td></tr>
                    <tr><td class="text-muted">Contact</td><td>${r.guest ? r.guest.contactNumber : '-'}</td></tr>
                    <tr><td class="text-muted">Email</td><td>${r.guest ? r.guest.email || '-' : '-'}</td></tr>
                    <tr><td class="text-muted">Address</td><td>${r.guest ? r.guest.address || '-' : '-'}</td></tr>
                    <tr><td class="text-muted">NIC</td><td>${r.guest ? r.guest.nicNumber || '-' : '-'}</td></tr>
                </table>
            </div>
            <div class="col-md-6">
                <h6 class="text-muted text-uppercase small">Booking Details</h6>
                <table class="table table-sm table-borderless">
                    <tr><td class="text-muted">Room</td><td><strong>${r.room ? r.room.roomNumber : '-'} (${r.room ? r.room.roomType : '-'})</strong></td></tr>
                    <tr><td class="text-muted">Check-In</td><td>${r.checkInDate}</td></tr>
                    <tr><td class="text-muted">Check-Out</td><td>${r.checkOutDate}</td></tr>
                    <tr><td class="text-muted">Nights</td><td>${r.numberOfNights}</td></tr>
                    <tr><td class="text-muted">Special Req.</td><td>${r.specialRequests || 'None'}</td></tr>
                </table>
            </div>
            <div class="col-12">
                <h6 class="text-muted text-uppercase small">Bill Summary</h6>
                <div class="bg-light rounded p-3">
                    <div class="d-flex justify-content-between"><span>Room Rate × ${r.numberOfNights} nights</span><span>LKR ${base.toLocaleString(undefined,{minimumFractionDigits:2})}</span></div>
                    ${r.discountAmount > 0 ? `<div class="d-flex justify-content-between text-success"><span>Discount</span><span>-LKR ${r.discountAmount.toLocaleString(undefined,{minimumFractionDigits:2})}</span></div>` : ''}
                    <div class="d-flex justify-content-between"><span>Tax (10%)</span><span>LKR ${r.taxAmount.toLocaleString(undefined,{minimumFractionDigits:2})}</span></div>
                    <hr class="my-2">
                    <div class="d-flex justify-content-between fw-bold text-primary fs-5"><span>Total</span><span>LKR ${r.totalBill.toLocaleString(undefined,{minimumFractionDigits:2})}</span></div>
                </div>
            </div>
        </div>`;
    document.getElementById('printBillBtn').onclick = () => printBill(r.reservationNumber);
    new bootstrap.Modal(document.getElementById('reservationDetailModal')).show();
}

async function searchReservation() {
    const resNo = document.getElementById('searchResNo').value.trim().toUpperCase();
    if (!resNo) { showToast('Please enter a reservation number.', 'warning'); return; }
    const resultDiv = document.getElementById('searchResult');
    resultDiv.innerHTML = '<div class="text-center p-3"><span class="spinner-border spinner-border-sm me-2"></span>Searching...</div>';
    try {
        const res = await fetch('/OceanViewResort/api/reservations/search?resNo=' + resNo);
        const data = await res.json();
        if (data.success && data.data) {
            const r = data.data;
            const base = r.room ? r.room.pricePerNight * r.numberOfNights : 0;
            resultDiv.innerHTML = `<div class="card reservation-detail-card fade-in">
                <div class="detail-header p-3">
                    <div class="d-flex justify-content-between align-items-center">
                        <div><h5 class="mb-0">${r.reservationNumber}</h5></div>
                        <span class="status-badge status-${r.status}">${r.status.replace('_',' ')}</span>
                    </div>
                </div>
                <div class="card-body p-4">
                    <div class="row g-3">
                        <div class="col-md-6"><strong>Guest:</strong> ${r.guest ? r.guest.name : '-'}<br><strong>Contact:</strong> ${r.guest ? r.guest.contactNumber : '-'}</div>
                        <div class="col-md-6"><strong>Room:</strong> ${r.room ? r.room.roomNumber + ' ('+r.room.roomType+')' : '-'}<br><strong>Dates:</strong> ${r.checkInDate} → ${r.checkOutDate}</div>
                        <div class="col-12"><hr class="my-2"><div class="d-flex justify-content-between fw-bold text-primary"><span>Total Bill (${r.numberOfNights} nights)</span><span>LKR ${r.totalBill.toLocaleString(undefined,{minimumFractionDigits:2})}</span></div></div>
                    </div>
                    <div class="mt-3 d-flex gap-2">
                        <button class="btn btn-primary btn-sm" onclick="showReservationDetail(${JSON.stringify(r).replace(/"/g,'&quot;')})"><i class="fas fa-eye me-1"></i>Details</button>
                        <button class="btn btn-success btn-sm" onclick="printBill('${r.reservationNumber}')"><i class="fas fa-print me-1"></i>Print Bill</button>
                    </div>
                </div></div>`;
        } else {
            resultDiv.innerHTML = '<div class="alert alert-warning"><i class="fas fa-search me-2"></i>No reservation found with number: ' + resNo + '</div>';
        }
    } catch (e) { resultDiv.innerHTML = '<div class="alert alert-danger">Error searching.</div>'; }
}

function printBill(resNo) {
    window.open('/OceanViewResort/api/bill/' + resNo, '_blank');
}

async function cancelReservation(id) {
    if (!confirm('Are you sure you want to cancel this reservation?')) return;
    const fd = new FormData();
    const res = await fetch('/OceanViewResort/api/reservations/cancel/' + id, { method: 'POST', body: fd });
    const data = await res.json();
    showToast(data.message, data.success ? 'success' : 'danger');
    if (data.success) { loadMyReservations(); loadAllReservations(); loadStats(); }
}

async function checkIn(id) {
    const fd = new FormData();
    const res = await fetch('/OceanViewResort/api/reservations/checkin/' + id, { method: 'POST', body: fd });
    const data = await res.json();
    showToast(data.message, data.success ? 'success' : 'danger');
    if (data.success) loadAllReservations();
}

async function checkOut(id) {
    if (!confirm('Confirm check-out?')) return;
    const fd = new FormData();
    const res = await fetch('/OceanViewResort/api/reservations/checkout/' + id, { method: 'POST', body: fd });
    const data = await res.json();
    showToast(data.message, data.success ? 'success' : 'danger');
    if (data.success) loadAllReservations();
}

// ===== ROOMS (ADMIN) =====
async function loadAllRooms() {
    const tbody = document.getElementById('allRoomsTable');
    tbody.innerHTML = '<tr><td colspan="7" class="text-center py-3"><span class="spinner-border spinner-border-sm"></span></td></tr>';
    const res = await fetch('/OceanViewResort/api/rooms/');
    const data = await res.json();
    if (data.success) {
        tbody.innerHTML = data.data.map(r => `
            <tr>
                <td><strong>${r.roomNumber}</strong></td>
                <td>${r.roomType.replace('_',' ')}</td>
                <td>LKR ${r.pricePerNight.toLocaleString()}</td>
                <td class="text-center">${r.capacity}</td>
                <td><small class="text-muted">${r.amenities}</small></td>
                <td><span class="status-badge status-${r.status === 'AVAILABLE' ? 'CONFIRMED' : r.status === 'OCCUPIED' ? 'CHECKED_IN' : 'CANCELLED'}">${r.status}</span></td>
                <td>
                    <select class="form-select form-select-sm" onchange="updateRoomStatus(${r.id}, this.value)" style="width:130px">
                        <option ${r.status==='AVAILABLE'?'selected':''} value="AVAILABLE">Available</option>
                        <option ${r.status==='OCCUPIED'?'selected':''} value="OCCUPIED">Occupied</option>
                        <option ${r.status==='MAINTENANCE'?'selected':''} value="MAINTENANCE">Maintenance</option>
                    </select>
                </td>
            </tr>`).join('');
    }
}

async function addRoom() {
    const number = document.getElementById('newRoomNumber').value.trim();
    const type = document.getElementById('newRoomType').value;
    const msgDiv = document.getElementById('addRoomMsg');
    if (!number) { showAlert(msgDiv, 'Room number required.', 'danger'); return; }
    const fd = new FormData();
    fd.append('type', type); fd.append('number', number);
    const res = await fetch('/OceanViewResort/api/rooms/create', { method: 'POST', body: fd });
    const data = await res.json();
    showAlert(msgDiv, data.message, data.success ? 'success' : 'danger');
    if (data.success) { setTimeout(() => { bootstrap.Modal.getInstance(document.getElementById('addRoomModal')).hide(); loadAllRooms(); }, 1000); }
}

async function updateRoomStatus(id, status) {
    const fd = new FormData(); fd.append('status', status);
    const res = await fetch('/OceanViewResort/api/rooms/status/' + id, { method: 'POST', body: fd });
    const data = await res.json();
    showToast(data.success ? 'Room status updated.' : data.message, data.success ? 'success' : 'danger');
}

// ===== USERS (ADMIN) =====
async function loadUsers() {
    const tbody = document.getElementById('allUsersTable');
    tbody.innerHTML = '<tr><td colspan="8" class="text-center"><span class="spinner-border spinner-border-sm"></span></td></tr>';
    const res = await fetch('/OceanViewResort/api/users/');
    const data = await res.json();
    if (data.success) {
        tbody.innerHTML = data.data.map(u => `
            <tr>
                <td>${u.id}</td>
                <td><strong>${u.username}</strong></td>
                <td>${u.fullName}</td>
                <td>${u.email}</td>
                <td><span class="badge ${u.role==='ADMIN'?'bg-danger':u.role==='STAFF'?'bg-primary':'bg-secondary'}">${u.role}</span></td>
                <td><span class="badge ${u.active?'bg-success':'bg-warning'}">${u.active?'Active':'Inactive'}</span></td>
                <td><small>${u.createdAt ? u.createdAt.substring(0,10) : '-'}</small></td>
                <td>
                    ${u.active ? `<button class="btn btn-xs btn-outline-danger" onclick="deactivateUser(${u.id})"><i class="fas fa-ban"></i></button>` : '<span class="text-muted small">Deactivated</span>'}
                </td>
            </tr>`).join('');
    }
}

async function addUser() {
    const msgDiv = document.getElementById('addUserMsg');
    const fd = new FormData();
    fd.append('username', document.getElementById('nu_username').value);
    fd.append('fullName', document.getElementById('nu_fullName').value);
    fd.append('email', document.getElementById('nu_email').value);
    fd.append('password', document.getElementById('nu_password').value);
    fd.append('role', document.getElementById('nu_role').value);
    const res = await fetch('/OceanViewResort/api/users/create', { method: 'POST', body: fd });
    const data = await res.json();
    showAlert(msgDiv, data.message, data.success ? 'success' : 'danger');
    if (data.success) { setTimeout(() => { bootstrap.Modal.getInstance(document.getElementById('addUserModal')).hide(); loadUsers(); }, 1000); }
}

async function deactivateUser(id) {
    if (!confirm('Deactivate this user?')) return;
    const fd = new FormData();
    const res = await fetch('/OceanViewResort/api/users/deactivate/' + id, { method: 'POST', body: fd });
    const data = await res.json();
    showToast(data.message, data.success ? 'success' : 'danger');
    if (data.success) loadUsers();
}

// ===== STATS/DASHBOARD =====
async function loadStats() {
    try {
        const [statsRes, roomsRes, usersRes] = await Promise.all([
            fetch('/OceanViewResort/api/reservations/stats'),
            fetch('/OceanViewResort/api/rooms/'),
            fetch('/OceanViewResort/api/users/')
        ]);
        const statsData = await statsRes.json();
        const roomsData = await roomsRes.json();
        if (statsData.total !== undefined) {
            document.getElementById('statTotal').textContent = statsData.total;
            document.getElementById('statRevenue').textContent = 'LKR ' + (statsData.revenue || 0).toLocaleString(undefined, {minimumFractionDigits:0});
        }
        if (roomsData.success) {
            const avail = roomsData.data.filter(r => r.status === 'AVAILABLE').length;
            document.getElementById('statRooms').textContent = avail + '/' + roomsData.data.length;
        }
        if (usersData && usersData.success) {
            document.getElementById('statUsers').textContent = usersData.data.length;
        }
    } catch (e) {}
    // Also try to get users
    try {
        const usersRes = await fetch('/OceanViewResort/api/users/');
        const usersData = await usersRes.json();
        if (usersData && usersData.success) document.getElementById('statUsers').textContent = usersData.data.length;
    } catch(e) {}
}

async function loadDashboard() {
    const container = document.getElementById('dashboardCards');
    if (!currentUser) return;
    container.innerHTML = `
        <div class="col-12 mb-2"><h5 class="text-secondary">Welcome back, <strong>${currentUser.fullName}</strong>! 👋</h5></div>
        <div class="col-sm-6 col-md-3">
            <div class="dashboard-card card bg-primary text-white cursor-pointer" onclick="showSection('newReservation')">
                <div class="card-body p-4">
                    <i class="fas fa-plus-circle fa-2x mb-3 opacity-75"></i>
                    <h5 class="mb-1">New Reservation</h5>
                    <small class="opacity-75">Book a room</small>
                </div>
            </div>
        </div>
        <div class="col-sm-6 col-md-3">
            <div class="dashboard-card card bg-success text-white cursor-pointer" onclick="showSection('myReservations')">
                <div class="card-body p-4">
                    <i class="fas fa-calendar-check fa-2x mb-3 opacity-75"></i>
                    <h5 class="mb-1">My Reservations</h5>
                    <small class="opacity-75">View bookings</small>
                </div>
            </div>
        </div>
        <div class="col-sm-6 col-md-3">
            <div class="dashboard-card card bg-info text-white cursor-pointer" onclick="showSection('searchReservation')">
                <div class="card-body p-4">
                    <i class="fas fa-search fa-2x mb-3 opacity-75"></i>
                    <h5 class="mb-1">Search</h5>
                    <small class="opacity-75">Find a reservation</small>
                </div>
            </div>
        </div>
        <div class="col-sm-6 col-md-3">
            <div class="dashboard-card card bg-warning text-white cursor-pointer" onclick="showSection('help')">
                <div class="card-body p-4">
                    <i class="fas fa-question-circle fa-2x mb-3 opacity-75"></i>
                    <h5 class="mb-1">Help</h5>
                    <small class="opacity-75">User guide</small>
                </div>
            </div>
        </div>
        ${(currentUser.role === 'ADMIN' || currentUser.role === 'STAFF') ? `
        <div class="col-sm-6 col-md-3">
            <div class="dashboard-card card text-white cursor-pointer" style="background:#6f42c1" onclick="showSection('allReservations')">
                <div class="card-body p-4">
                    <i class="fas fa-list fa-2x mb-3 opacity-75"></i>
                    <h5 class="mb-1">All Reservations</h5>
                    <small class="opacity-75">Manage bookings</small>
                </div>
            </div>
        </div>
        <div class="col-sm-6 col-md-3">
            <div class="dashboard-card card text-white cursor-pointer" style="background:#fd7e14" onclick="showSection('rooms')">
                <div class="card-body p-4">
                    <i class="fas fa-door-open fa-2x mb-3 opacity-75"></i>
                    <h5 class="mb-1">Rooms</h5>
                    <small class="opacity-75">Manage rooms</small>
                </div>
            </div>
        </div>` : ''}
        ${currentUser.role === 'ADMIN' ? `
        <div class="col-sm-6 col-md-3">
            <div class="dashboard-card card text-white cursor-pointer" style="background:#e83e8c" onclick="showSection('userManagement')">
                <div class="card-body p-4">
                    <i class="fas fa-users-cog fa-2x mb-3 opacity-75"></i>
                    <h5 class="mb-1">Users</h5>
                    <small class="opacity-75">Manage users</small>
                </div>
            </div>
        </div>` : ''}`;
}

// ===== UTILITIES =====
function showAlert(div, message, type) {
    div.className = `alert alert-${type}`;
    div.textContent = message;
    div.classList.remove('d-none');
}

function showToast(message, type = 'primary') {
    const colors = { success: 'bg-success', danger: 'bg-danger', warning: 'bg-warning text-dark', info: 'bg-info', primary: 'bg-primary' };
    const toast = document.getElementById('toast');
    toast.className = 'toast align-items-center text-white border-0 ' + (colors[type] || 'bg-primary');
    document.getElementById('toastMessage').textContent = message;
    const bsToast = new bootstrap.Toast(toast, { delay: 4000 });
    bsToast.show();
}

function togglePassword(id) {
    const input = document.getElementById(id);
    input.type = input.type === 'password' ? 'text' : 'password';
}
