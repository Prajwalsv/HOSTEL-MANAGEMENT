const API = '/api/v1/hostelstudents';
let students = [];
let pendingDeleteId = null;

const $ = id => document.getElementById(id);
const money = value => '₹' + Number(value || 0).toLocaleString('en-IN', { maximumFractionDigits: 2 });
const dateText = value => value ? String(value).slice(0, 10) : '—';

function cleanStudentName(value) {
  return String(value || '').replace(/[^A-Za-z ]/g, '').replace(/\s{2,}/g, ' ');
}

function ensureRoomOption(roomValue) {
  const select = $('roomNumber');
  const value = String(roomValue || '');
  if (!value) {
    select.value = '';
    return;
  }
  const exists = Array.from(select.options).some(option => option.value === value);
  if (!exists) {
    const option = document.createElement('option');
    option.value = value;
    option.textContent = value + ' (existing room)';
    select.appendChild(option);
  }
  select.value = value;
}

function openDeleteModal(id) {
  pendingDeleteId = String(id);
  $('deleteModalMessage').textContent =
    `Are you sure you want to delete student ID ${id}? This action cannot be undone.`;
  $('deleteModal').classList.add('show');
  $('deleteModal').setAttribute('aria-hidden', 'false');
  document.body.classList.add('modal-open');
  $('cancelDeleteBtn').focus();
}

function closeDeleteModal() {
  pendingDeleteId = null;
  $('deleteModal').classList.remove('show');
  $('deleteModal').setAttribute('aria-hidden', 'true');
  document.body.classList.remove('modal-open');
}

function toast(message, error = false) {
  const element = $('toast');
  element.textContent = message;
  element.className = 'toast show' + (error ? ' error' : '');
  window.clearTimeout(toast.timer);
  toast.timer = window.setTimeout(() => { element.className = 'toast'; }, 2800);
}

async function request(path = '', options = {}) {
  const response = await fetch(API + path, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(options.headers || {})
    }
  });

  if (!response.ok) {
    let message = `Request failed (${response.status})`;
    try {
      const data = await response.json();
      message = data.message || data.error || message;
      if (data.details && typeof data.details === 'object') {
        message += ': ' + Object.entries(data.details)
          .map(([field, reason]) => `${field}: ${reason}`).join('; ');
      }
    } catch (_) {
      // Keep the HTTP status message when the server response is not JSON.
    }
    throw new Error(message);
  }

  if (response.status === 204) return null;
  const responseText = await response.text();
  return responseText ? JSON.parse(responseText) : null;
}

function normalizeList(data) {
  if (Array.isArray(data)) return data;
  if (data && Array.isArray(data.content)) return data.content;
  return [];
}

function esc(value) {
  return String(value ?? '').replace(/[&<>"']/g, character => ({
    '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
  })[character]);
}

function renderRows(list, target, compact = false) {
  const columns = compact ? 5 : 8;
  if (!list.length) {
    $(target).innerHTML = `<tr><td colspan="${columns}" class="empty-cell">No student records found.</td></tr>`;
    return;
  }

  $(target).innerHTML = list.map(student => {
    const pending = Number(student.totalFees || 0) - Number(student.feesPaid || 0);
    if (compact) {
      return `<tr>
        <td><span class="student-name">${esc(student.studentName)}</span><span class="sub-id">ID #${esc(student.studentId)}</span></td>
        <td>${esc(student.roomNumber)}</td>
        <td>${dateText(student.admissionDate)}</td>
        <td>${money(student.totalFees)}</td>
        <td>${money(pending)}</td>
      </tr>`;
    }
    return `<tr>
      <td>#${esc(student.studentId)}</td>
      <td><span class="student-name">${esc(student.studentName)}</span></td>
      <td>${esc(student.roomNumber)}</td>
      <td>${dateText(student.admissionDate)}</td>
      <td>${money(student.totalFees)}</td>
      <td>${money(student.feesPaid)}</td>
      <td>${money(pending)}</td>
      <td><button type="button" class="action-btn" data-edit="${esc(student.studentId)}">Edit</button>
          <button type="button" class="action-btn delete" data-delete="${esc(student.studentId)}">Delete</button></td>
    </tr>`;
  }).join('');
}

function updateStats() {
  const total = students.reduce((sum, student) => sum + Number(student.totalFees || 0), 0);
  const paid = students.reduce((sum, student) => sum + Number(student.feesPaid || 0), 0);
  $('totalStudents').textContent = students.length;
  $('totalFeesSummary').textContent = money(total);
  $('feesPaidSummary').textContent = money(paid);
  $('pendingFees').textContent = money(total - paid);
  renderRows(students.slice(-5).reverse(), 'recentTable', true);
}

async function loadStudents() {
  try {
    students = normalizeList(await request());
    updateStats();
    const query = $('searchInput').value.trim().toLowerCase();
    const visibleStudents = query
      ? students.filter(student =>
          [student.studentName, student.roomNumber, student.studentId]
            .some(value => String(value ?? '').toLowerCase().includes(query)))
      : students;
    renderRows(visibleStudents, 'studentsTable');
    $('connectionText').textContent = 'Connected to localhost:8080';
    document.querySelector('.status-dot').classList.add('online');
  } catch (error) {
    $('connectionText').textContent = 'Connection unavailable';
    document.querySelector('.status-dot').classList.remove('online');
    $('studentsTable').innerHTML =
      '<tr><td colspan="8" class="empty-cell">Could not load students. Make sure Spring Boot is running.</td></tr>';
    toast(error.message, true);
  }
}

function showPage(id) {
  document.querySelectorAll('.page').forEach(page =>
    page.classList.toggle('active-page', page.id === id));
  document.querySelectorAll('.nav-item').forEach(button =>
    button.classList.toggle('active', button.dataset.target === id));
  $('pageTitle').textContent = id[0].toUpperCase() + id.slice(1);
  if (id === 'students' || id === 'dashboard') loadStudents();
  window.scrollTo({ top: 0, behavior: 'smooth' });
}

document.querySelectorAll('.nav-item').forEach(button =>
  button.addEventListener('click', () => showPage(button.dataset.target)));

document.querySelectorAll('[data-go]').forEach(button =>
  button.addEventListener('click', () => showPage(button.dataset.go)));

function clearForm() {
  $('studentForm').reset();
  $('studentId').value = '';
  $('roomNumber').value = '';
  $('formHeading').textContent = 'Add new student';
  $('saveStudentBtn').textContent = 'Save student';
  $('formMessage').textContent = '';
}

function openForm() {
  showPage('students');
  clearForm();
  $('studentFormCard').scrollIntoView({ behavior: 'smooth', block: 'start' });
  $('studentName').focus();
}

// Block invalid characters immediately while typing (not only during form submission).
$('studentName').addEventListener('keydown', event => {
  if (event.ctrlKey || event.metaKey || event.altKey ||
      ['Backspace', 'Delete', 'Tab', 'Enter', 'ArrowLeft', 'ArrowRight',
       'ArrowUp', 'ArrowDown', 'Home', 'End'].includes(event.key) ||
      event.key.length !== 1) return;

  if (!/^[A-Za-z ]$/.test(event.key)) {
    event.preventDefault();
  }
});

// Also sanitize pasted text and input from mobile keyboards.
$('studentName').addEventListener('paste', event => {
  event.preventDefault();
  const pastedText = (event.clipboardData || window.clipboardData).getData('text');
  const input = event.target;
  const start = input.selectionStart;
  const end = input.selectionEnd;
  const safeText = cleanStudentName(pastedText);
  input.setRangeText(safeText, start, end, 'end');
  input.dispatchEvent(new Event('input', { bubbles: true }));
});

$('studentName').addEventListener('input', event => {
  const cleaned = cleanStudentName(event.target.value);
  if (event.target.value !== cleaned) event.target.value = cleaned;
});

['totalFees', 'feesPaid'].forEach(id => {
  $(id).addEventListener('input', event => {
    if (event.target.value !== '' && Number(event.target.value) < 0) {
      event.target.value = '';
    }
  });
});

$('topAddBtn').addEventListener('click', openForm);
$('addStudentBtn').addEventListener('click', openForm);
$('clearFormBtn').addEventListener('click', clearForm);
$('cancelEditBtn').addEventListener('click', clearForm);

$('studentForm').addEventListener('submit', async event => {
  event.preventDefault();

  const id = $('studentId').value;
  const totalFeesText = $('totalFees').value.trim();
  const feesPaidText = $('feesPaid').value.trim();
  const body = {
    studentName: cleanStudentName($('studentName').value).trim(),
    roomNumber: $('roomNumber').value.trim(),
    admissionDate: $('admissionDate').value,
    totalFees: Number(totalFeesText),
    feesPaid: Number(feesPaidText)
  };

  if (!body.studentName || !/^[A-Za-z ]+$/.test(body.studentName)) {
    toast('Student name must contain letters only.', true);
    $('studentName').focus();
    return;
  }
  if (!body.roomNumber || !body.admissionDate ||
      totalFeesText === '' || feesPaidText === '') {
    toast('Please fill in all student details.', true);
    return;
  }
  if (!Number.isFinite(body.totalFees) || !Number.isFinite(body.feesPaid) ||
      body.totalFees < 0 || body.feesPaid < 0) {
    toast('Enter valid non-negative fee amounts.', true);
    return;
  }
  if (body.feesPaid > body.totalFees) {
    toast('Fees paid cannot exceed total fees.', true);
    return;
  }

  const saveButton = $('saveStudentBtn');
  saveButton.disabled = true;
  saveButton.textContent = id ? 'Updating…' : 'Saving…';
  $('formMessage').textContent = '';

  try {
    await request(id ? `/${encodeURIComponent(id)}` : '', {
      method: id ? 'PUT' : 'POST',
      body: JSON.stringify(body)
    });
    toast(id ? 'Student updated successfully.' : 'Student added successfully.');
    clearForm();
    await loadStudents();
  } catch (error) {
    $('formMessage').textContent = error.message;
    toast(error.message, true);
  } finally {
    saveButton.disabled = false;
    saveButton.textContent = $('studentId').value ? 'Update student' : 'Save student';
  }
});

$('studentsTable').addEventListener('click', async event => {
  const editId = event.target.dataset.edit;
  const deleteId = event.target.dataset.delete;

  if (editId) {
    const student = students.find(item => String(item.studentId) === editId);
    if (!student) {
      toast('Student record was not found. Refresh the list.', true);
      return;
    }
    $('studentId').value = student.studentId;
    $('studentName').value = student.studentName || '';
    ensureRoomOption(student.roomNumber);
    $('admissionDate').value = dateText(student.admissionDate);
    $('totalFees').value = student.totalFees ?? '';
    $('feesPaid').value = student.feesPaid ?? '';
    $('formHeading').textContent = 'Update student';
    $('saveStudentBtn').textContent = 'Update student';
    $('formMessage').textContent = '';
    $('studentFormCard').scrollIntoView({ behavior: 'smooth', block: 'start' });
    $('studentName').focus();
  }

  if (deleteId) {
    openDeleteModal(deleteId);
  }
});

$('cancelDeleteBtn').addEventListener('click', closeDeleteModal);

$('deleteModal').addEventListener('click', event => {
  if (event.target === $('deleteModal')) closeDeleteModal();
});

document.addEventListener('keydown', event => {
  if (event.key === 'Escape' && $('deleteModal').classList.contains('show')) {
    closeDeleteModal();
  }
});

$('confirmDeleteBtn').addEventListener('click', async () => {
  if (!pendingDeleteId) return;
  const id = pendingDeleteId;
  const button = $('confirmDeleteBtn');
  button.disabled = true;
  button.textContent = 'Deleting…';
  try {
    await request(`/${encodeURIComponent(id)}`, { method: 'DELETE' });
    closeDeleteModal();
    toast('Student deleted successfully.');
    await loadStudents();
  } catch (error) {
    toast(error.message, true);
  } finally {
    button.disabled = false;
    button.textContent = 'Yes, delete';
  }
});

$('searchInput').addEventListener('input', event => {
  const query = event.target.value.trim().toLowerCase();
  const filtered = students.filter(student =>
    [student.studentName, student.roomNumber, student.studentId]
      .some(value => String(value ?? '').toLowerCase().includes(query)));
  renderRows(filtered, 'studentsTable');
});

$('refreshBtn').addEventListener('click', loadStudents);
$('studentsRefresh').addEventListener('click', loadStudents);

function reportTable(data) {
  const list = normalizeList(data);
  if (!list.length) return '<p>No matching records found.</p>';
  return `<table><thead><tr><th>ID</th><th>STUDENT</th><th>ROOM</th><th>PENDING</th></tr></thead><tbody>
    ${list.map(student => `<tr>
      <td>${esc(student.studentId ?? '—')}</td>
      <td>${esc(student.studentName)}</td>
      <td>${esc(student.roomNumber)}</td>
      <td>${money(Number(student.totalFees || 0) - Number(student.feesPaid || 0))}</td>
    </tr>`).join('')}
  </tbody></table>`;
}

async function runReport(type) {
  const targetId = type === 'pending' ? 'pendingResult'
    : type === 'room' ? 'roomResult' : 'admissionsResult';
  const target = $(targetId);
  target.textContent = 'Loading report…';

  try {
    let path;
    if (type === 'pending') {
      path = '/reports/pendingfees';
    } else if (type === 'room') {
      const room = $('reportRoom').value.trim();
      if (!room) throw new Error('Please enter a room number.');
      path = '/reports/room?roomNo=' + encodeURIComponent(room);
    } else {
      const start = $('reportStart').value;
      const end = $('reportEnd').value;
      if (!start || !end || start > end) {
        throw new Error('Please select a valid date range.');
      }
      path = `/reports/admissions?start=${encodeURIComponent(start)}&end=${encodeURIComponent(end)}`;
    }
    target.innerHTML = reportTable(await request(path));
  } catch (error) {
    target.textContent = error.message;
    toast(error.message, true);
  }
}

document.querySelectorAll('[data-report]').forEach(button =>
  button.addEventListener('click', () => runReport(button.dataset.report)));

$('reportsRefresh').addEventListener('click', async () => {
  await Promise.all(['pending', 'room', 'admissions'].map(runReport));
});

$('todayLabel').textContent = new Date().toLocaleDateString('en-IN', {
  weekday: 'short', day: 'numeric', month: 'short', year: 'numeric'
});

loadStudents();
