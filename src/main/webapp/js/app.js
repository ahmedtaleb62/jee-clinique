// ======================
// Configuration globale
// ======================
const API_BASE_URL = 'http://localhost:8080/ClinicManagementSystem/api';

// ======================
// Helpers (Storage)
// ======================
function getToken() {
  return localStorage.getItem('authToken');
}

function getUserRole() {
  return localStorage.getItem('userRole');
}

function clearSession() {
  localStorage.clear();
}

function redirectToLogin() {
  window.location.href = '/ClinicManagementSystem/login.html';
}

// ======================
// Fetch helpers
// ======================
async function parseResponse(response) {
  // 204 No Content
  if (response.status === 204) return null;

  const contentType = response.headers.get('content-type') || '';

  // JSON
  if (contentType.includes('application/json')) {
    return await response.json();
  }

  // Text/HTML/Other
  return await response.text();
}

async function extractErrorMessage(response) {
  const body = await parseResponse(response);

  // لو JSON وفيه message
  if (body && typeof body === 'object' && body.message) {
    return body.message;
  }

  // لو النص فارغ
  if (!body) return 'Erreur serveur';

  // نص عادي
  if (typeof body === 'string') return body;

  return 'Erreur serveur';
}

/**
 * Fonction générique pour appeler l'API (JSON par défaut)
 * endpoint مثال: "/patient/me"
 */
async function fetchAPI(endpoint, method = 'GET', data = null) {
  const token = getToken();

  const headers = {};
  // Content-Type فقط عند body
  if (data && (method === 'POST' || method === 'PUT' || method === 'PATCH')) {
    headers['Content-Type'] = 'application/json';
  }

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const options = { method, headers };

  if (data && (method === 'POST' || method === 'PUT' || method === 'PATCH')) {
    options.body = JSON.stringify(data);
  }

  const response = await fetch(`${API_BASE_URL}${endpoint}`, options);

  // 401 -> خروج
  if (response.status === 401) {
    clearSession();
    redirectToLogin();
    throw new Error('Session expirée');
  }

  // أي خطأ آخر
  if (!response.ok) {
    const msg = await extractErrorMessage(response);
    throw new Error(msg || 'Erreur serveur');
  }

  return await parseResponse(response);
}

/**
 * Variante: fetchTextAPI (عندما تتوقع نص مثل تحميل prescription)
 */
async function fetchTextAPI(endpoint, method = 'GET') {
  const token = getToken();

  const headers = {};
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const response = await fetch(`${API_BASE_URL}${endpoint}`, { method, headers });

  if (response.status === 401) {
    clearSession();
    redirectToLogin();
    throw new Error('Session expirée');
  }

  if (!response.ok) {
    const msg = await extractErrorMessage(response);
    throw new Error(msg || 'Erreur serveur');
  }

  return await response.text();
}

// ======================
// Auth helpers
// ======================
/**
 * Vérifie si l'utilisateur est authentifié
 * requiredRole مثال: "ADMINISTRATOR"
 */
function checkAuth(requiredRole = null) {
  const token = getToken();
  const role = getUserRole();

  if (!token) {
    redirectToLogin();
    return false;
  }

  if (requiredRole && role !== requiredRole) {
    alert('Accès non autorisé');
    logout(); // logout ستمسح التخزين وتعيد التوجيه
    return false;
  }

  return true;
}

/**
 * Déconnexion
 */
async function logout() {
  try {
    // إذا endpoint logout يتطلب token: ok
    await fetchAPI('/auth/logout', 'POST');
  } catch (error) {
    console.error('Logout error:', error);
  } finally {
    clearSession();
    redirectToLogin();
  }
}

// ======================
// UI helpers
// ======================
/**
 * Affiche/Cache les sections du dashboard
 * استدعاء صحيح من HTML:
 * onclick="showSection('appointments', event)"
 */
function showSection(sectionId, ev) {
  // Masquer toutes les sections
  document.querySelectorAll('.content-section').forEach(section => {
    section.classList.remove('active');
  });

  // Désactiver tous les items du menu
  document.querySelectorAll('.sidebar-menu li').forEach(item => {
    item.classList.remove('active');
  });

  // Afficher la section demandée
  const section = document.getElementById(sectionId);
  if (section) section.classList.add('active');

  // Activer l'item du menu correspondant
  if (ev && ev.target) {
    // إذا الضغط على عنصر داخل li (span مثلا)
    const li = ev.target.closest('li') || ev.target;
    li.classList.add('active');
  }
}

/**
 * Formate une date en français
 */
function formatDate(dateString) {
  const date = new Date(dateString);
  return date.toLocaleDateString('fr-FR', {
    year: 'numeric',
    month: 'long',
    day: 'numeric'
  });
}

/**
 * Formate une heure
 */
function formatTime(dateString) {
  const date = new Date(dateString);
  return date.toLocaleTimeString('fr-FR', {
    hour: '2-digit',
    minute: '2-digit'
  });
}

/**
 * Formate une date et heure
 */
function formatDateTime(dateString) {
  return `${formatDate(dateString)} à ${formatTime(dateString)}`;
}

/**
 * Confirmation
 */
function confirmAction(message) {
  return window.confirm(message);
}

/**
 * Alerte simple (يمكن تطويرها لاحقًا)
 */
function showAlert(message, type = 'info') {
  alert(message);
}

/**
 * Valide un email
 */
function validateEmail(email) {
  const re = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  return re.test(email);
}

/**
 * Valide un numéro de téléphone
 */
function validatePhone(phone) {
  const re = /^[\d\s\+\-\(\)]+$/;
  return re.test(phone) && phone.replace(/\D/g, '').length >= 8;
}

/**
 * Traductions
 */
function translateAppointmentStatus(status) {
  const translations = {
    SCHEDULED: 'Programmé',
    CONFIRMED: 'Confirmé',
    COMPLETED: 'Terminé',
    CANCELLED: 'Annulé',
    NO_SHOW: 'Absent'
  };
  return translations[status] || status;
}

function translateAppointmentType(type) {
  const translations = {
    FIRST_CONSULTATION: 'Première consultation',
    FOLLOW_UP: 'Suivi',
    EMERGENCY: 'Urgence'
  };
  return translations[type] || type;
}

function translateRole(role) {
  const translations = {
    ADMINISTRATOR: 'Administrateur',
    DOCTOR: 'Médecin',
    RECEPTIONIST: 'Réceptionniste',
    PATIENT: 'Patient'
  };
  return translations[role] || role;
}

function translateGender(gender) {
  const translations = {
    MALE: 'Masculin',
    FEMALE: 'Féminin',
    OTHER: 'Autre'
  };
  return translations[gender] || gender;
}

/**
 * Calcule l'âge à partir d'une date de naissance
 */
function calculateAge(birthDate) {
  const today = new Date();
  const birth = new Date(birthDate);
  let age = today.getFullYear() - birth.getFullYear();
  const monthDiff = today.getMonth() - birth.getMonth();

  if (monthDiff < 0 || (monthDiff === 0 && today.getDate() < birth.getDate())) {
    age--;
  }
  return age;
}

/**
 * Format devise
 */
function formatCurrency(amount) {
  return new Intl.NumberFormat('fr-FR', {
    style: 'currency',
    currency: 'MRU'
  }).format(amount);
}

/**
 * Dates helpers
 */
function isFutureDate(dateString) {
  return new Date(dateString) > new Date();
}

function isPastDate(dateString) {
  return new Date(dateString) < new Date();
}

function getTodayISO() {
  return new Date().toISOString().split('T')[0];
}

function getCurrentTime() {
  const now = new Date();
  return `${String(now.getHours()).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
}

/**
 * HTML helpers
 */
function createElementFromHTML(htmlString) {
  const div = document.createElement('div');
  div.innerHTML = htmlString.trim();
  return div.firstChild;
}

function showLoader(elementId) {
  const element = document.getElementById(elementId);
  if (element) element.innerHTML = '<div class="loader">Chargement...</div>';
}

function hideLoader(elementId, content) {
  const element = document.getElementById(elementId);
  if (element) element.innerHTML = content;
}

/**
 * Clipboard
 */
async function copyToClipboard(text) {
  try {
    await navigator.clipboard.writeText(text);
    showAlert('Copié dans le presse-papier', 'success');
  } catch (error) {
    console.error('Erreur de copie:', error);
    showAlert('Erreur lors de la copie', 'error');
  }
}

/**
 * Download file (client-side)
 */
function downloadFile(content, filename, mimeType = 'text/plain') {
  const blob = new Blob([content], { type: mimeType });
  const url = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = filename;
  document.body.appendChild(a);
  a.click();
  window.URL.revokeObjectURL(url);
  document.body.removeChild(a);
}

/**
 * Initialise validation HTML5
 */
function initFormValidation() {
  document.querySelectorAll('form').forEach(form => {
    form.addEventListener('submit', function (e) {
      if (!form.checkValidity()) {
        e.preventDefault();
        e.stopPropagation();
      }
      form.classList.add('was-validated');
    }, false);
  });
}

function initTooltips() {
  // (Optionnel)
}

/**
 * Debounce
 */
function debounce(func, wait) {
  let timeout;
  return function executedFunction(...args) {
    const later = () => {
      clearTimeout(timeout);
      func(...args);
    };
    clearTimeout(timeout);
    timeout = setTimeout(later, wait);
  };
}

/**
 * Escape HTML
 */
function escapeHtml(text) {
  const map = {
    '&': '&amp;',
    '<': '&lt;',
    '>': '&gt;',
    '"': '&quot;',
    "'": '&#039;'
  };
  return String(text).replace(/[&<>"']/g, m => map[m]);
}

// ======================
// Init
// ======================
document.addEventListener('DOMContentLoaded', () => {
  initFormValidation();
  initTooltips();
});




 
  async function loadSpecialtiesIntoSelect(selectId = "doctorSpecialty") {
    const select = document.getElementById(selectId);
    if (!select) return;

    // reset
    select.innerHTML = '<option value="">Sélectionner</option>';

    try {
      // لازم تكون Admin عامل login (token موجود)
      const specialties = await fetchAPI("/admin/specialties", "GET");

      if (!Array.isArray(specialties)) {
        console.error("Specialties response is not an array:", specialties);
        return;
      }

      specialties.forEach(s => {
        // تأكد أن model Specialty فيه id و name
        const opt = document.createElement("option");
        opt.value = s.id;     // أو s.getId() في backend -> json: id
        opt.textContent = s.name; // أو name
        select.appendChild(opt);
      });

    } catch (err) {
      console.error("Erreur chargement spécialités:", err);
      alert("Impossible de charger les spécialités: " + (err.message || err));
    }
  }

  // إذا عندك زر يفتح modal، استدعِ التحميل عند الفتح
  function openAddDoctorModal() {
    loadSpecialtiesIntoSelect("doctorSpecialty");
    document.getElementById("addDoctorModal").style.display = "block";
  }

  // أو حمّلها مرة عند فتح الصفحة (اختياري)
  document.addEventListener("DOMContentLoaded", () => {
    // تأكد أنك في صفحة admin وأنك عامل login
    // checkAuth("ADMINISTRATOR");
    loadSpecialtiesIntoSelect("doctorSpecialty");
  });

