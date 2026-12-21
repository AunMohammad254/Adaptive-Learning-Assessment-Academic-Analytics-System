/* AdaptiveLearn Interactive Web Preview (mirrors JavaFX 21 + SQLite DemoDataSeeder) */

const LOGO_SVG = (size = 38) => `
<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 160 160" width="${size}" height="${size}" style="flex-shrink:0;border-radius:10px;">
  <defs>
    <linearGradient id="apGrad" x1="0" y1="0" x2="1" y2="1">
      <stop offset="0%" stop-color="#1E3A8A"/>
      <stop offset="55%" stop-color="#0E8EE9"/>
      <stop offset="100%" stop-color="#38BDF8"/>
    </linearGradient>
  </defs>
  <rect width="160" height="160" rx="38" fill="url(#apGrad)"/>
  <rect x="38" y="96" width="18" height="32" rx="6" fill="rgba(255,255,255,0.68)"/>
  <rect x="71" y="76" width="18" height="52" rx="6" fill="rgba(255,255,255,0.86)"/>
  <rect x="104" y="54" width="18" height="74" rx="6" fill="#FFFFFF"/>
  <polygon points="80,26 130,48 80,68 30,48" fill="#FFFFFF" opacity="0.96"/>
  <circle cx="128" cy="48" r="5.5" fill="#7DD3FC"/>
</svg>`;

const DEMO_USERS = [
  { id: 1, username: "admin", pass: "admin123", name: "Dr. Elena Vance", role: "ADMIN", active: true, email: "elena.vance@adaptivelearn.edu" },
  { id: 2, username: "teacher1", pass: "teacher123", name: "Prof. Marcus Sterling", role: "TEACHER", active: true, email: "m.sterling@adaptivelearn.edu" },
  { id: 3, username: "teacher2", pass: "teacher123", name: "Dr. Priya Nair", role: "TEACHER", active: true, email: "p.nair@adaptivelearn.edu" },
  { id: 4, username: "student1", pass: "student123", name: "Aiden Brooks", role: "STUDENT", active: true, email: "aiden.brooks@adaptivelearn.edu" },
  { id: 5, username: "student2", pass: "student123", name: "Maya Lin", role: "STUDENT", active: true, email: "maya.lin@adaptivelearn.edu" },
  { id: 6, username: "student3", pass: "student123", name: "Lucas Meyer", role: "STUDENT", active: true, email: "lucas.meyer@adaptivelearn.edu" },
  { id: 7, username: "inactive_student", pass: "student123", name: "Jordan Frost", role: "STUDENT", active: false, email: "j.frost@adaptivelearn.edu" }
];

const DEMO_COURSES = [
  { code: "CS201", title: "Object-Oriented Programming", teacher: "Prof. Marcus Sterling", enrolled: 8, status: "ACTIVE" },
  { code: "CS205", title: "Database Systems & SQL", teacher: "Prof. Marcus Sterling", enrolled: 7, status: "ACTIVE" },
  { code: "CS302", title: "Algorithms & Complexity", teacher: "Dr. Priya Nair", enrolled: 6, status: "ACTIVE" },
  { code: "SE210", title: "Software Engineering Principles", teacher: "Prof. Marcus Sterling", enrolled: 5, status: "ACTIVE" },
  { code: "CS104", title: "Legacy Pascal Workshop", teacher: "Dr. Priya Nair", enrolled: 3, status: "ARCHIVED" }
];

const DEMO_QUESTIONS = [
  {
    id: 101, course: "CS201", topic: "Polymorphism", type: "MCQ", difficulty: "MEDIUM", marks: 2,
    prompt: "Which OOP mechanism allows a single interface or base reference to invoke subclass-specific implementations at runtime?",
    options: ["Dynamic method dispatch (Runtime Polymorphism)", "Static field shadowing", "Constructor chaining", "Primitive widening"],
    correct: 0, explanation: "Runtime polymorphism resolves overridden methods dynamically based on the actual object instance."
  },
  {
    id: 102, course: "CS201", topic: "SOLID Design", type: "TRUE_FALSE", difficulty: "EASY", marks: 2,
    prompt: "True or False: In Java, an abstract class can declare constructors and concrete helper methods alongside abstract methods.",
    options: ["True", "False"],
    correct: 0, explanation: "Abstract classes can hold shared state, constructors (called via super()), and concrete methods."
  },
  {
    id: 103, course: "CS201", topic: "Encapsulation", type: "MCQ", difficulty: "EASY", marks: 2,
    prompt: "What is the primary benefit of keeping domain fields private and exposing validated setters or domain methods?",
    options: ["Protects class invariants and decouples internal representation", "Increases bytecode execution speed by 10x", "Allows direct SQL queries inside UI controllers", "Eliminates the need for unit testing"],
    correct: 0, explanation: "Encapsulation guards invariants so invalid state cannot bypass validation rules."
  },
  {
    id: 104, course: "CS201", topic: "Architecture", type: "SHORT_ANSWER", difficulty: "HARD", marks: 4,
    prompt: "Explain why a strict 3-layer architecture (UI → Service → Repository) improves testability and maintainability in JavaFX apps.",
    rubric: [
      { id: "r1", label: "Separation of concerns (no SQL in UI/Service)", max: 2 },
      { id: "r2", label: "Unit testability & swappable persistence", max: 2 }
    ]
  },
  {
    id: 105, course: "CS205", topic: "Normalization", type: "MCQ", difficulty: "MEDIUM", marks: 2,
    prompt: "Which normal form removes transitive dependencies between non-key attributes?",
    options: ["First Normal Form (1NF)", "Second Normal Form (2NF)", "Third Normal Form (3NF)", "Unnormalized Form"],
    correct: 2, explanation: "3NF requires 2NF plus no non-key attribute depending transitively on the primary key."
  },
  {
    id: 106, course: "CS205", topic: "Indexing & WAL", type: "TRUE_FALSE", difficulty: "MEDIUM", marks: 2,
    prompt: "True or False: SQLite Write-Ahead Logging (WAL) allows concurrent readers while a writer commits.",
    options: ["True", "False"],
    correct: 0, explanation: "WAL mode dramatically improves read/write concurrency compared to rollback journal mode."
  },
  {
    id: 107, course: "CS302", topic: "Graph Algorithms", type: "MCQ", difficulty: "HARD", marks: 3,
    prompt: "What is the time complexity of Dijkstra's shortest path algorithm using a binary min-heap on a graph with V vertices and E edges?",
    options: ["O((V + E) log V)", "O(V^3)", "O(V + E)", "O(E log E^2)"],
    correct: 0, explanation: "Each vertex extraction and edge relaxation takes O(log V) in a binary heap."
  }
];

const DEMO_QUIZZES = [
  {
    id: 1, course: "CS201", title: "OOP Fundamentals & Polymorphism Quiz", status: "OPEN",
    durationMin: 15, totalMarks: 10, questionIds: [101, 102, 103, 104]
  },
  {
    id: 2, course: "CS205", title: "SQL Normalization & WAL Mastery Check", status: "OPEN",
    durationMin: 10, totalMarks: 4, questionIds: [105, 106]
  },
  {
    id: 3, course: "CS302", title: "Algorithms Midterm Preview", status: "UPCOMING",
    durationMin: 25, totalMarks: 12, questionIds: [107]
  }
];

const state = {
  theme: "dark",
  user: null,
  page: "dashboard",
  sidebarCollapsed: false,
  loginError: "",
  activeQuiz: null,
  timerInterval: null,
  selectedReportQuizId: 1,
  attempts: [
    { id: 901, student: "Aiden Brooks", quizId: 1, quizTitle: "OOP Fundamentals & Polymorphism Quiz", course: "CS201", score: 8.5, max: 10, status: "GRADED", date: "Today, 09:40", breakdown: [
      { q: "Dynamic method dispatch (Polymorphism)", got: 2, max: 2, note: "Correct!" },
      { q: "Abstract class constructors (True/False)", got: 2, max: 2, note: "Correct!" },
      { q: "Encapsulation & invariants", got: 2, max: 2, note: "Correct!" },
      { q: "3-Layer Architecture (Rubric)", got: 2.5, max: 4, note: "Good layering; mention mockable repositories." }
    ]},
    { id: 902, student: "Aiden Brooks", quizId: 2, quizTitle: "SQL Normalization & WAL Mastery Check", course: "CS205", score: 2.0, max: 4, status: "GRADED", date: "2 days ago", breakdown: [
      { q: "Third Normal Form (3NF)", got: 0, max: 2, note: "Selected 2NF instead of 3NF." },
      { q: "SQLite WAL Concurrency", got: 2, max: 2, note: "Correct!" }
    ]},
    { id: 903, student: "Maya Lin", quizId: 1, quizTitle: "OOP Fundamentals & Polymorphism Quiz", course: "CS201", score: 9.5, max: 10, status: "GRADED", date: "Yesterday", breakdown: [] },
    { id: 904, student: "Lucas Meyer", quizId: 1, quizTitle: "OOP Fundamentals & Polymorphism Quiz", course: "CS201", score: 6.0, max: 10, status: "GRADED", date: "3 days ago", breakdown: [] },
    { id: 905, student: "Maya Lin", quizId: 2, quizTitle: "SQL Normalization & WAL Mastery Check", course: "CS205", score: 4.0, max: 4, status: "GRADED", date: "4 days ago", breakdown: [] }
  ],
  pendingRubrics: [
    {
      id: 501, student: "Lucas Meyer", course: "CS201", quizTitle: "OOP Fundamentals & Polymorphism Quiz",
      prompt: DEMO_QUESTIONS[3].prompt,
      answer: "Separating UI, Service, and Repository keeps SQL out of JavaFX controllers so business rules can be tested cleanly with JUnit.",
      rubric: DEMO_QUESTIONS[3].rubric
    },
    {
      id: 502, student: "Maya Lin", course: "CS201", quizTitle: "Polymorphism & Design Quiz",
      prompt: "Compare composition over inheritance using a Rubric and Question example.",
      answer: "A ShortAnswerQuestion composes a Rubric object containing RubricCriterion items, avoiding rigid deep inheritance hierarchies.",
      rubric: [
        { id: "c1", label: "Accurate composition vs inheritance distinction", max: 2 },
        { id: "c2", label: "Concrete domain example", max: 2 }
      ]
    }
  ],
  logs: [
    { time: "10:14", actor: "teacher1", action: "QUIZ_PUBLISHED", detail: "Published 'OOP Fundamentals & Polymorphism Quiz' (CS201)" },
    { time: "09:42", actor: "student1", action: "ATTEMPT_SUBMITTED", detail: "Submitted CS201 Quiz #1 — Auto-graded 6/6, Short Answer graded" },
    { time: "09:15", actor: "admin", action: "USER_DEACTIVATED", detail: "Deactivated account 'inactive_student' (FR-02)" },
    { time: "08:50", actor: "teacher2", action: "CSV_IMPORT", detail: "Imported 12 questions into CS302 Question Bank" }
  ],
  weakTopics: [
    { topic: "Normalization (3NF)", course: "CS205", mastery: 42, questionId: 105 },
    { topic: "Graph Algorithms (Dijkstra)", course: "CS302", mastery: 46, questionId: 107 }
  ]
};

// ==================== UTILITIES ====================
function showToast(message, type = "info") {
  const container = document.getElementById("toastContainer");
  const el = document.createElement("div");
  el.className = `toast ${type}`;
  el.textContent = message;
  container.appendChild(el);
  setTimeout(() => {
    el.style.opacity = "0";
    el.style.transform = "translateY(8px)";
    el.style.transition = "all 0.25s ease";
    setTimeout(() => el.remove(), 260);
  }, 3000);
}

function toggleTheme() {
  state.theme = state.theme === "dark" ? "light" : "dark";
  document.documentElement.setAttribute("data-theme", state.theme);
  document.getElementById("themeIconTop").textContent = state.theme === "dark" ? "☀️" : "🌙";
  document.getElementById("themeLabelTop").textContent = state.theme === "dark" ? "Light Mode" : "Dark Mode";
  const innerBtn = document.getElementById("btnToggleThemeInner");
  if (innerBtn) {
    innerBtn.textContent = state.theme === "dark" ? "☀️ Light" : "🌙 Dark";
  }
  showToast(`Switched to ${state.theme === "dark" ? "Midnight Dark Glass" : "Eduva Light"} theme`, "info");
}

function openModal(html) {
  const backdrop = document.getElementById("modalBackdrop");
  const card = document.getElementById("modalCard");
  card.innerHTML = html;
  backdrop.classList.remove("hidden");
}

function closeModal() {
  document.getElementById("modalBackdrop").classList.add("hidden");
}

function downloadCsv(filename, rows) {
  const csv = rows.map(r => r.map(v => `"${String(v).replace(/"/g, '""')}"`).join(",")).join("\n");
  const blob = new Blob([csv], { type: "text/csv;charset=utf-8;" });
  const a = document.createElement("a");
  a.href = URL.createObjectURL(blob);
  a.download = filename;
  a.click();
  URL.revokeObjectURL(a.href);
  showToast(`Exported ${filename}`, "success");
}

function openRunLocallyModal() {
  openModal(`
    <div class="card-header" style="margin-bottom:10px;">
      <div>
        <div class="card-title">💻 Run Native JavaFX 21 Desktop App</div>
        <div class="card-sub">Full SQLite WAL persistence, PBKDF2 auth & 23 JUnit 5 E2E tests</div>
      </div>
      <button class="icon-btn" onclick="closeModal()">✕</button>
    </div>
    <p style="font-size:13.5px;color:var(--text-secondary);line-height:1.55;margin-bottom:10px;">
      Prerequisites: <strong>JDK 21</strong> and <strong>Apache Maven 3.9+</strong>. Run these commands locally to launch the full desktop application:
    </p>
    <div class="code-block" id="runLocalCmds">git clone https://github.com/AunMohammad254/Adaptive-Learning-Assessment-Academic-Analytics-System.git
cd Adaptive-Learning-Assessment-Academic-Analytics-System
mvn clean verify
mvn javafx:run</div>
    <div style="display:flex;justify-content:flex-end;gap:10px;margin-top:16px;">
      <button class="btn btn-secondary" onclick="copyRunCommands()">📋 Copy Commands</button>
      <button class="btn btn-primary" onclick="closeModal()">Close</button>
    </div>
  `);
}

window.copyRunCommands = function () {
  const txt = document.getElementById("runLocalCmds").textContent;
  navigator.clipboard?.writeText(txt);
  showToast("Commands copied to clipboard!", "success");
};

// ==================== RADIAL GAUGE SVG ====================
function renderRadialGauge(pct, label = "Mastery") {
  const r = 56;
  const c = 2 * Math.PI * r;
  const offset = c - (Math.max(0, Math.min(100, pct)) / 100) * c;
  return `
    <svg class="gauge-svg" viewBox="0 0 148 148">
      <defs>
        <linearGradient id="gaugeGrad" x1="0%" y1="0%" x2="100%" y2="100%">
          <stop offset="0%" stop-color="#38BDF8"/>
          <stop offset="100%" stop-color="#6366F1"/>
        </linearGradient>
      </defs>
      <circle class="gauge-track" cx="74" cy="74" r="${r}"/>
      <circle class="gauge-fill" cx="74" cy="74" r="${r}" stroke-dasharray="${c}" stroke-dashoffset="${offset}"/>
      <text x="74" y="72" text-anchor="middle" class="gauge-text">${Math.round(pct)}%</text>
      <text x="74" y="92" text-anchor="middle" class="gauge-subtext">${label}</text>
    </svg>`;
}

// ==================== LOGIN VIEW ====================
function renderLogin() {
  return `
    <div class="login-shell">
      <section class="login-hero">
        <div class="login-brand">
          ${LOGO_SVG(46)}
          <div>
            <div class="login-brand-name">AdaptiveLearn</div>
            <div class="login-brand-tag">Assessment & Academic Analytics</div>
          </div>
        </div>

        <div class="login-hero-copy">
          <h1>Adaptive Learning,<br/>Reimagined for Desktop.</h1>
          <p>
            Experience the full role-based LMS workflow right in your browser: take timed quizzes with auto-grading,
            grade short answers with rubrics, explore 28-day mastery analytics, and export real CSV reports.
          </p>
          <div class="hero-feature-list">
            <div class="hero-feature"><span>🎨</span> <span><strong>Midnight Glass & Eduva Light</strong> — Press <code>Ctrl+D</code> anytime to toggle themes</span></div>
            <div class="hero-feature"><span>⏱️</span> <span><strong>Interactive Timed Quiz Runner</strong> — Live countdown, keyboard arrows & centered navigator pills</span></div>
            <div class="hero-feature"><span>📊</span> <span><strong>Real-Time Analytics & CSV Export</strong> — Pass-rate rings, score charts & weak-topic practice</span></div>
          </div>
        </div>

        <div class="login-hero-foot">
          Java 21 LTS · JavaFX 21 · AtlantaFX + Ikonli · SQLite WAL · 23/23 JUnit 5 Tests Passing
        </div>
      </section>

      <section class="login-panel">
        <div class="login-card">
          <h2>Welcome Back</h2>
          <p class="subtitle">Sign in with any demo account below or click a role card for 1-click entry.</p>

          ${state.loginError ? `<div class="login-error">⚠️ ${state.loginError}</div>` : ""}

          <form id="loginForm">
            <div class="form-group">
              <label class="form-label" for="usernameInput">Username</label>
              <input class="input" id="usernameInput" placeholder="e.g. student1, teacher1, admin" value="student1" required />
            </div>
            <div class="form-group">
              <label class="form-label" for="passwordInput">Password</label>
              <input class="input" id="passwordInput" type="password" placeholder="Enter password" value="student123" required />
            </div>
            <button type="submit" class="btn btn-primary btn-block">Sign In to AdaptiveLearn →</button>
          </form>

          <div class="demo-divider">One-Click Demo Access</div>

          <div class="demo-grid">
            <button class="demo-chip" onclick="quickLogin('student1','student123')">
              <strong>🎓 Student</strong>
              <span>student1 · Take quizzes & gauge</span>
            </button>
            <button class="demo-chip" onclick="quickLogin('teacher1','teacher123')">
              <strong>👩‍🏫 Teacher</strong>
              <span>teacher1 · Analytics & rubrics</span>
            </button>
            <button class="demo-chip" onclick="quickLogin('admin','admin123')">
              <strong>🛡️ Admin</strong>
              <span>admin · Users & audit log</span>
            </button>
            <button class="demo-chip" onclick="quickLogin('inactive_student','student123')">
              <strong>🚫 Deactivated</strong>
              <span>Test FR-02 login block</span>
            </button>
          </div>
        </div>
      </section>
    </div>`;
}

window.quickLogin = function (username, password) {
  attemptLogin(username, password);
};

function attemptLogin(username, password) {
  const found = DEMO_USERS.find(u => u.username === username.trim() && u.pass === password);
  if (!found) {
    state.loginError = "Invalid username or password. Try student1 / student123.";
    render();
    return;
  }
  if (!found.active) {
    state.loginError = "Account is deactivated (FR-02). Contact an Administrator to reactivate.";
    render();
    return;
  }
  state.loginError = "";
  state.user = found;
  state.page = "dashboard";
  showToast(`Signed in as ${found.name} (${found.role})`, "success");
  render();
}

// ==================== MAIN SHELL ====================
function getNavItems(role) {
  const common = [{ id: "dashboard", icon: "⊞", label: "Dashboard" }];
  if (role === "STUDENT") {
    return [
      ...common,
      { id: "student-quizzes", icon: "⏱️", label: "My Quizzes" },
      { id: "courses", icon: "📚", label: "Enrolled Courses" }
    ];
  }
  if (role === "TEACHER") {
    return [
      ...common,
      { id: "questions", icon: "🗂️", label: "Question Bank" },
      { id: "rubric", icon: "✍️", label: "Rubric Marking", badge: state.pendingRubrics.length },
      { id: "reports", icon: "📊", label: "Class Analytics" },
      { id: "courses", icon: "📚", label: "Courses" }
    ];
  }
  return [
    ...common,
    { id: "users", icon: "👥", label: "User Management" },
    { id: "courses", icon: "📚", label: "All Courses" },
    { id: "reports", icon: "📊", label: "Class Analytics" },
    { id: "logs", icon: "🧾", label: "Activity Log" }
  ];
}

function getPageMeta(page) {
  const map = {
    dashboard: ["Dashboard", "Real-time overview, mastery analytics & quick actions"],
    "student-quizzes": ["My Quizzes", "Launch open timed assessments or review graded results"],
    "take-quiz": ["Timed Assessment Mode", "Auto-save active · Use ← / → arrow keys to navigate"],
    questions: ["Smart Question Bank", "Search & filter MCQ, True/False and Rubric Short Answer items"],
    rubric: ["Rubric Marking Queue", "Grade pending written answers criterion-by-criterion"],
    reports: ["Class Analytics & Reports", "Score distributions, pass-rate ring & one-click CSV export"],
    users: ["User Account Lifecycle", "Activate or deactivate institute accounts (FR-02)"],
    courses: ["Courses & Enrollments", "Active and archived courses across the institute"],
    logs: ["System Activity Audit Log", "Track authentication, publishing & grading events (FR-20)"]
  };
  return map[page] || ["AdaptiveLearn", ""];
}

function renderShell() {
  const u = state.user;
  const nav = getNavItems(u.role);
  const [title, subtitle] = getPageMeta(state.page);
  const initials = u.name.split(" ").map(p => p[0]).slice(0, 2).join("");

  return `
    <div class="main-shell">
      <aside class="sidebar ${state.sidebarCollapsed ? "collapsed" : ""}">
        <div class="sidebar-top">
          <div class="sidebar-brand-row">
            <div class="brand-lockup">
              ${LOGO_SVG(36)}
              <div class="brand-text-col">
                <span class="brand-title">AdaptiveLearn</span>
                <span class="brand-sub">${u.role} PORTAL</span>
              </div>
            </div>
            <button class="icon-btn" title="Collapse / Expand Sidebar" onclick="toggleSidebar()">⇄</button>
          </div>

          <div>
            <div class="nav-section">Navigation</div>
            <div class="nav-list">
              ${nav.map(item => `
                <button class="nav-btn ${state.page === item.id ? "active" : ""}" onclick="navigate('${item.id}')" title="${item.label}">
                  <span>${item.icon}</span>
                  <span class="nav-label">${item.label}</span>
                  ${item.badge ? `<span class="nav-badge">${item.badge}</span>` : ""}
                </button>
              `).join("")}
            </div>
          </div>
        </div>

        <div class="sidebar-bottom">
          <div class="sidebar-tip">
            <strong>💡 Switch Roles Anytime</strong>
            Sign out to test Admin, Teacher, or Student views, or press <code>Ctrl+D</code> for Light/Dark mode.
          </div>
          <button class="nav-btn" onclick="logout()" style="color:var(--danger);">
            <span>⏻</span>
            <span class="nav-label">Sign Out</span>
          </button>
        </div>
      </aside>

      <div class="content-col">
        <header class="topbar">
          <div>
            <div class="topbar-title">${title}</div>
            <div class="topbar-sub">${subtitle}</div>
          </div>
          <div class="topbar-right">
            <button class="btn btn-secondary btn-sm" id="btnToggleThemeInner" onclick="toggleTheme()">
              ${state.theme === "dark" ? "☀️ Light" : "🌙 Dark"}
            </button>
            <div class="user-pill">
              <div class="user-avatar">${initials}</div>
              <div class="user-meta">
                <strong>${u.name}</strong>
                <span>${u.role}</span>
              </div>
            </div>
          </div>
        </header>

        <main class="view-scroll">
          ${renderCurrentView()}
        </main>
      </div>
    </div>`;
}

window.toggleSidebar = function () {
  state.sidebarCollapsed = !state.sidebarCollapsed;
  render();
};

window.navigate = function (page) {
  if (state.activeQuiz && page !== "take-quiz") {
    clearInterval(state.timerInterval);
    state.activeQuiz = null;
    showToast("Exited active quiz — draft answers preserved", "warning");
  }
  state.page = page;
  render();
};

window.logout = function () {
  if (state.timerInterval) clearInterval(state.timerInterval);
  state.activeQuiz = null;
  state.user = null;
  state.page = "dashboard";
  showToast("Signed out cleanly", "info");
  render();
};

// ==================== VIEWS ====================
function renderCurrentView() {
  switch (state.page) {
    case "dashboard": return renderDashboard();
    case "student-quizzes": return renderStudentQuizzes();
    case "take-quiz": return renderTakeQuiz();
    case "questions": return renderQuestionBank();
    case "rubric": return renderRubricMarking();
    case "reports": return renderReports();
    case "users": return renderUsers();
    case "courses": return renderCourses();
    case "logs": return renderLogs();
    default: return renderDashboard();
  }
}

function renderDashboard() {
  if (state.user.role === "STUDENT") return renderStudentDashboard();
  if (state.user.role === "TEACHER") return renderTeacherDashboard();
  return renderAdminDashboard();
}

function renderStudentDashboard() {
  const myAttempts = state.attempts.filter(a => a.student === state.user.name);
  const graded = myAttempts.filter(a => a.status === "GRADED");
  const avgPct = graded.length
    ? graded.reduce((sum, a) => sum + (a.score / a.max) * 100, 0) / graded.length
    : 0;

  const heatPattern = [0,1,2,1,0,3,2,1,0,2,3,2,1,0, 1,2,3,2,1,0,2,3,3,2,1,2,3,2];

  return `
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">Overall Mastery</div>
        <div class="kpi-value" style="color:var(--accent);">${Math.round(avgPct)}%</div>
        <div class="kpi-foot">Across ${graded.length} graded attempts</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Open Quizzes</div>
        <div class="kpi-value">${DEMO_QUIZZES.filter(q => q.status === "OPEN").length}</div>
        <div class="kpi-foot">Ready to start immediately</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Weak Topics (&lt;50%)</div>
        <div class="kpi-value" style="color:var(--warning);">${state.weakTopics.length}</div>
        <div class="kpi-foot">Adaptive practice available</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Study Streak</div>
        <div class="kpi-value" style="color:var(--success);">6 Days</div>
        <div class="kpi-foot">Active this week</div>
      </div>
    </div>

    <div class="bento-2">
      <div class="card">
        <div class="card-header">
          <div>
            <div class="card-title">Mastery Gauge</div>
            <div class="card-sub">Adaptive performance ring (FR-15)</div>
          </div>
          <button class="btn btn-primary btn-sm" onclick="startQuiz(1)">▶ Take Live Quiz</button>
        </div>
        <div class="gauge-wrap">
          ${renderRadialGauge(avgPct, "MASTERY")}
          <div style="flex:1;min-width:160px;">
            <div style="font-size:14px;font-weight:700;margin-bottom:6px;">Great momentum, ${state.user.name.split(" ")[0]}!</div>
            <p style="font-size:12.5px;color:var(--text-secondary);line-height:1.5;margin-bottom:12px;">
              Your OOP mastery is strong (85%). Practice <strong>Normalization (3NF)</strong> to push your overall score past 80%.
            </p>
            <button class="btn btn-secondary btn-sm" onclick="navigate('student-quizzes')">View All Quizzes →</button>
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-header">
          <div>
            <div class="card-title">28-Day Activity Heatmap</div>
            <div class="card-sub">Daily quiz & practice intensity</div>
          </div>
          <span class="badge badge-info">Last 4 Weeks</span>
        </div>
        <div class="heatmap-grid">
          ${heatPattern.map((lvl, idx) => `<div class="heat-cell heat-${lvl}" title="Day ${idx + 1}: ${lvl} learning activities"></div>`).join("")}
        </div>
        <div class="heatmap-legend">
          <span>Less</span>
          <span class="legend-box heat-0"></span>
          <span class="legend-box heat-1"></span>
          <span class="legend-box heat-2"></span>
          <span class="legend-box heat-3"></span>
          <span>More</span>
        </div>
      </div>
    </div>

    <div class="bento-equal">
      <div class="card">
        <div class="card-header">
          <div>
            <div class="card-title">🧠 Adaptive Weak Topics</div>
            <div class="card-sub">Topics below 50% mastery — launch instant practice</div>
          </div>
        </div>
        ${state.weakTopics.length === 0
          ? `<p style="color:var(--success);font-weight:700;">🎉 All topics are above 50% mastery!</p>`
          : state.weakTopics.map(w => `
            <div class="weak-item">
              <div>
                <div style="font-weight:700;font-size:13.5px;">${w.topic}</div>
                <div style="font-size:12px;color:var(--text-secondary);">${w.course} · Current Mastery: <strong style="color:var(--warning);">${w.mastery}%</strong></div>
              </div>
              <button class="btn btn-primary btn-sm" onclick="openPracticeModal(${w.questionId}, '${w.topic}')">Practice Now</button>
            </div>
          `).join("")}
      </div>

      <div class="card">
        <div class="card-header">
          <div>
            <div class="card-title">Recent Attempts</div>
            <div class="card-sub">Click Review to inspect per-question feedback</div>
          </div>
        </div>
        <div class="table-wrap">
          <table>
            <thead><tr><th>Quiz</th><th>Score</th><th>Status</th><th></th></tr></thead>
            <tbody>
              ${myAttempts.map(a => `
                <tr>
                  <td><strong>${a.quizTitle}</strong><div style="font-size:11.5px;color:var(--text-muted);">${a.course} · ${a.date}</div></td>
                  <td><strong>${a.status === "GRADED" ? `${a.score} / ${a.max}` : "Pending"}</strong></td>
                  <td><span class="badge ${a.status === "GRADED" ? "badge-success" : "badge-warning"}">${a.status}</span></td>
                  <td>${a.status === "GRADED" ? `<button class="btn btn-secondary btn-sm" onclick="openResultReview(${a.id})">Review</button>` : ""}</td>
                </tr>
              `).join("")}
            </tbody>
          </table>
        </div>
      </div>
    </div>`;
}

function renderTeacherDashboard() {
  return `
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">Active Courses</div>
        <div class="kpi-value">${DEMO_COURSES.filter(c => c.status === "ACTIVE").length}</div>
        <div class="kpi-foot">1 archived course hidden from students</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Question Bank</div>
        <div class="kpi-value" style="color:var(--accent);">${DEMO_QUESTIONS.length}</div>
        <div class="kpi-foot">MCQ, True/False & Rubric Short Answer</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Pending Rubrics</div>
        <div class="kpi-value" style="color:var(--warning);">${state.pendingRubrics.length}</div>
        <div class="kpi-foot">Written answers awaiting marking</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Class Pass Rate</div>
        <div class="kpi-value" style="color:var(--success);">80%</div>
        <div class="kpi-foot">Score ≥ 50% across graded attempts</div>
      </div>
    </div>

    <div class="card">
      <div class="card-header">
        <div>
          <div class="card-title">Quick Teacher Actions</div>
          <div class="card-sub">Jump directly into marking, analytics, or question management</div>
        </div>
        <div style="display:flex;gap:10px;flex-wrap:wrap;">
          <button class="btn btn-primary btn-sm" onclick="navigate('rubric')">✍️ Grade Pending (${state.pendingRubrics.length})</button>
          <button class="btn btn-secondary btn-sm" onclick="navigate('reports')">📊 Open Class Analytics</button>
          <button class="btn btn-secondary btn-sm" onclick="navigate('questions')">🗂️ Browse Question Bank</button>
        </div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Course</th><th>Quiz Title</th><th>Duration</th><th>Total Marks</th><th>Status</th></tr></thead>
          <tbody>
            ${DEMO_QUIZZES.map(q => `
              <tr>
                <td><strong>${q.course}</strong></td>
                <td>${q.title}</td>
                <td>${q.durationMin} min</td>
                <td>${q.totalMarks}.0</td>
                <td><span class="badge ${q.status === "OPEN" ? "badge-success" : "badge-purple"}">${q.status}</span></td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>`;
}

function renderAdminDashboard() {
  const activeUsers = DEMO_USERS.filter(u => u.active).length;
  return `
    <div class="kpi-grid">
      <div class="kpi-card">
        <div class="kpi-label">Total Accounts</div>
        <div class="kpi-value">${DEMO_USERS.length}</div>
        <div class="kpi-foot">${activeUsers} active · ${DEMO_USERS.length - activeUsers} deactivated</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Institute Courses</div>
        <div class="kpi-value" style="color:var(--accent);">${DEMO_COURSES.length}</div>
        <div class="kpi-foot">4 active · 1 archived</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Recorded Attempts</div>
        <div class="kpi-value" style="color:var(--success);">${state.attempts.length}</div>
        <div class="kpi-foot">SQLite WAL persistence</div>
      </div>
      <div class="kpi-card">
        <div class="kpi-label">Audit Events</div>
        <div class="kpi-value">${state.logs.length}</div>
        <div class="kpi-foot">Exportable to RFC 4180 CSV</div>
      </div>
    </div>

    <div class="card">
      <div class="card-header">
        <div>
          <div class="card-title">Recent System Audit Trail</div>
          <div class="card-sub">Live activity log (FR-20)</div>
        </div>
        <div style="display:flex;gap:8px;">
          <button class="btn btn-secondary btn-sm" onclick="navigate('users')">👥 Manage Users</button>
          <button class="btn btn-primary btn-sm" onclick="exportLogsCsv()">⬇ Export CSV</button>
        </div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Time</th><th>Actor</th><th>Action</th><th>Details</th></tr></thead>
          <tbody>
            ${state.logs.map(l => `
              <tr>
                <td>${l.time}</td>
                <td><strong>${l.actor}</strong></td>
                <td><span class="badge badge-info">${l.action}</span></td>
                <td>${l.detail}</td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>`;
}

// ==================== STUDENT QUIZZES & LIVE RUNNER ====================
function renderStudentQuizzes() {
  return `
    <div class="card">
      <div class="card-header">
        <div>
          <div class="card-title">Available Assessments</div>
          <div class="card-sub">Start any OPEN quiz to test the live countdown timer, keyboard arrows & auto-grading</div>
        </div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Course</th><th>Quiz Title</th><th>Questions</th><th>Duration</th><th>Marks</th><th>Status</th><th>Action</th></tr></thead>
          <tbody>
            ${DEMO_QUIZZES.map(q => `
              <tr>
                <td><strong>${q.course}</strong></td>
                <td>${q.title}</td>
                <td>${q.questionIds.length} items</td>
                <td>${q.durationMin} min</td>
                <td>${q.totalMarks}.0</td>
                <td><span class="badge ${q.status === "OPEN" ? "badge-success" : "badge-purple"}">${q.status}</span></td>
                <td>
                  ${q.status === "OPEN"
                    ? `<button class="btn btn-primary btn-sm" onclick="startQuiz(${q.id})">▶ Start Quiz</button>`
                    : `<span style="font-size:12px;color:var(--text-muted);">Scheduled</span>`}
                </td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>`;
}

window.startQuiz = function (quizId) {
  const quiz = DEMO_QUIZZES.find(q => q.id === quizId);
  if (!quiz) return;
  const questions = quiz.questionIds.map(id => DEMO_QUESTIONS.find(q => q.id === id)).filter(Boolean);
  state.activeQuiz = {
    quiz,
    questions,
    index: 0,
    answers: {},
    secondsLeft: quiz.durationMin * 60
  };
  state.page = "take-quiz";
  if (state.timerInterval) clearInterval(state.timerInterval);
  state.timerInterval = setInterval(() => {
    if (!state.activeQuiz) return;
    state.activeQuiz.secondsLeft--;
    const el = document.getElementById("quizTimerText");
    if (el) {
      el.textContent = formatTime(state.activeQuiz.secondsLeft);
      if (state.activeQuiz.secondsLeft <= 60) el.classList.add("urgent");
    }
    if (state.activeQuiz.secondsLeft <= 0) {
      submitActiveQuiz(true);
    }
  }, 1000);
  showToast(`Started '${quiz.title}' — Timer running!`, "info");
  render();
};

function formatTime(sec) {
  const m = String(Math.floor(Math.max(0, sec) / 60)).padStart(2, "0");
  const s = String(Math.max(0, sec) % 60).padStart(2, "0");
  return `⏱ ${m}:${s}`;
}

function renderTakeQuiz() {
  const aq = state.activeQuiz;
  if (!aq) return renderStudentQuizzes();
  const q = aq.questions[aq.index];
  const saved = aq.answers[q.id];
  const answeredCount = Object.keys(aq.answers).filter(k => aq.answers[k] !== "" && aq.answers[k] !== undefined).length;

  return `
    <div class="quiz-header-bar">
      <div>
        <div style="font-size:16px;font-weight:800;">${aq.quiz.title}</div>
        <div style="font-size:12px;color:var(--text-secondary);">${aq.quiz.course} · Question ${aq.index + 1} of ${aq.questions.length} · Draft auto-saved ✓</div>
      </div>
      <div style="display:flex;align-items:center;gap:12px;">
        <div class="timer-pill ${aq.secondsLeft <= 60 ? "urgent" : ""}" id="quizTimerText">${formatTime(aq.secondsLeft)}</div>
        <button class="btn btn-success" onclick="submitActiveQuiz(false)">Submit Quiz ✓</button>
      </div>
    </div>

    <div class="quiz-layout">
      <div class="card">
        <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
          <span class="badge badge-info">${q.type.replace("_", " ")}</span>
          <span class="badge badge-purple">${q.topic}</span>
          <span class="badge badge-warning">${q.marks} Marks</span>
        </div>

        <div class="question-prompt">${aq.index + 1}. ${q.prompt}</div>

        ${q.type === "SHORT_ANSWER"
          ? `<textarea class="textarea" rows="5" placeholder="Type your written response here (graded via rubric)..." oninput="saveShortAnswer(${q.id}, this.value)">${saved || ""}</textarea>`
          : `<div class="option-list">
              ${q.options.map((opt, idx) => `
                <button class="quiz-option ${saved === idx ? "selected" : ""}" onclick="selectOption(${q.id}, ${idx})">
                  <span class="option-letter">${String.fromCharCode(65 + idx)}</span>
                  <span>${opt}</span>
                </button>
              `).join("")}
            </div>`}

        <div style="display:flex;justify-content:space-between;margin-top:24px;">
          <button class="btn btn-secondary" ${aq.index === 0 ? "disabled" : ""} onclick="jumpQuestion(${aq.index - 1})">← Previous</button>
          ${aq.index < aq.questions.length - 1
            ? `<button class="btn btn-primary" onclick="jumpQuestion(${aq.index + 1})">Next Question →</button>`
            : `<button class="btn btn-success" onclick="submitActiveQuiz(false)">Finish & Submit ✓</button>`}
        </div>
      </div>

      <div class="card">
        <div class="card-title">Question Navigator</div>
        <div class="card-sub">Answered ${answeredCount} / ${aq.questions.length} · Click any pill to jump</div>
        <div class="nav-pills-grid">
          ${aq.questions.map((item, idx) => {
            const isAns = aq.answers[item.id] !== undefined && aq.answers[item.id] !== "";
            const cls = idx === aq.index ? "current" : isAns ? "answered" : "";
            return `<button class="nav-pill ${cls}" onclick="jumpQuestion(${idx})">${idx + 1}</button>`;
          }).join("")}
        </div>
        <div style="margin-top:18px;font-size:11.5px;color:var(--text-muted);line-height:1.6;">
          <div><strong style="color:var(--accent);">■</strong> Current Question</div>
          <div><strong style="color:var(--success);">■</strong> Answered (Auto-saved)</div>
          <div><strong>■</strong> Unanswered</div>
        </div>
      </div>
    </div>`;
}

window.selectOption = function (qId, idx) {
  state.activeQuiz.answers[qId] = idx;
  render();
};

window.saveShortAnswer = function (qId, val) {
  state.activeQuiz.answers[qId] = val;
};

window.jumpQuestion = function (idx) {
  if (!state.activeQuiz) return;
  if (idx < 0 || idx >= state.activeQuiz.questions.length) return;
  state.activeQuiz.index = idx;
  render();
};

window.submitActiveQuiz = function (autoTimedOut) {
  const aq = state.activeQuiz;
  if (!aq) return;
  clearInterval(state.timerInterval);

  let autoScore = 0;
  let hasShort = false;
  const breakdown = [];

  aq.questions.forEach(q => {
    const ans = aq.answers[q.id];
    if (q.type === "SHORT_ANSWER") {
      hasShort = true;
      state.pendingRubrics.unshift({
        id: Date.now(),
        student: state.user.name,
        course: aq.quiz.course,
        quizTitle: aq.quiz.title,
        prompt: q.prompt,
        answer: ans || "(No written response provided)",
        rubric: q.rubric
      });
      breakdown.push({ q: q.topic, got: 0, max: q.marks, note: "Queued for Teacher Rubric Marking (FR-13)" });
    } else {
      const ok = ans === q.correct;
      const got = ok ? q.marks : 0;
      autoScore += got;
      breakdown.push({ q: q.topic, got, max: q.marks, note: ok ? "Correct! " + q.explanation : "Incorrect. " + q.explanation });
    }
  });

  const newAttempt = {
    id: Date.now(),
    student: state.user.name,
    quizId: aq.quiz.id,
    quizTitle: aq.quiz.title,
    course: aq.quiz.course,
    score: autoScore,
    max: aq.quiz.totalMarks,
    status: hasShort ? "PENDING" : "GRADED",
    date: "Just now",
    breakdown
  };
  state.attempts.unshift(newAttempt);
  state.activeQuiz = null;
  state.page = "dashboard";
  render();

  showToast(
    autoTimedOut
      ? "Time expired — Quiz auto-submitted!"
      : hasShort
        ? `Quiz submitted! Auto-graded ${autoScore} pts · Short Answer sent to Teacher Rubric Queue.`
        : `Quiz graded! You scored ${autoScore} / ${aq.quiz.totalMarks}.`,
    "success"
  );
  openResultReview(newAttempt.id);
};

// ==================== RESULT REVIEW & PRACTICE MODALS ====================
window.openResultReview = function (attemptId) {
  const a = state.attempts.find(x => x.id === attemptId);
  if (!a) return;
  const pct = (a.score / a.max) * 100;
  openModal(`
    <div class="card-header">
      <div>
        <div class="card-title">Result Review — ${a.quizTitle}</div>
        <div class="card-sub">${a.course} · ${a.date} · Status: ${a.status}</div>
      </div>
      <button class="icon-btn" onclick="closeModal()">✕</button>
    </div>
    <div class="gauge-wrap" style="margin-bottom:18px;">
      ${renderRadialGauge(pct, `${a.score}/${a.max}`)}
      <div>
        <span class="badge ${a.status === "GRADED" ? "badge-success" : "badge-warning"}" style="margin-bottom:8px;">${a.status}</span>
        <div style="font-size:14px;font-weight:700;">${a.status === "PENDING" ? "Objective questions graded · Written answer awaiting rubric review" : pct >= 50 ? "Passed Assessment!" : "Below 50% — Recommended for Adaptive Practice"}</div>
      </div>
    </div>
    ${a.breakdown.map(b => `
      <div class="weak-item">
        <div>
          <div style="font-weight:700;font-size:13px;">${b.q}</div>
          <div style="font-size:12px;color:var(--text-secondary);">${b.note}</div>
        </div>
        <span class="badge ${b.got === b.max ? "badge-success" : "badge-warning"}">${b.got}/${b.max}</span>
      </div>
    `).join("")}
    <div style="display:flex;justify-content:flex-end;margin-top:16px;">
      <button class="btn btn-primary" onclick="closeModal()">Done</button>
    </div>
  `);
};

window.openPracticeModal = function (questionId, topicName) {
  const q = DEMO_QUESTIONS.find(x => x.id === questionId);
  if (!q) return;
  openModal(`
    <div class="card-header">
      <div>
        <div class="card-title">🧠 Interactive Practice · ${topicName}</div>
        <div class="card-sub">Adaptive drill with instant self-check feedback (FR-15)</div>
      </div>
      <button class="icon-btn" onclick="closeModal()">✕</button>
    </div>
    <div class="question-prompt" style="font-size:15.5px;">${q.prompt}</div>
    <div class="option-list">
      ${q.options.map((opt, idx) => `
        <button class="quiz-option" onclick="checkPracticeAnswer(${q.id}, ${idx}, '${topicName}')">
          <span class="option-letter">${String.fromCharCode(65 + idx)}</span>
          <span>${opt}</span>
        </button>
      `).join("")}
    </div>
    <div id="practiceFeedback" style="margin-top:16px;"></div>
  `);
};

window.checkPracticeAnswer = function (qId, idx, topicName) {
  const q = DEMO_QUESTIONS.find(x => x.id === qId);
  const fb = document.getElementById("practiceFeedback");
  if (idx === q.correct) {
    fb.innerHTML = `<div class="badge badge-success" style="padding:8px 12px;border-radius:10px;display:block;">✅ Correct! ${q.explanation}</div>`;
    state.weakTopics = state.weakTopics.filter(w => w.topic !== topicName);
    showToast(`Mastery boosted on ${topicName}!`, "success");
    setTimeout(() => { closeModal(); render(); }, 1200);
  } else {
    fb.innerHTML = `<div class="badge badge-danger" style="padding:8px 12px;border-radius:10px;display:block;">❌ Not quite — Hint: ${q.explanation}</div>`;
  }
};

// ==================== TEACHER: RUBRIC MARKING ====================
function renderRubricMarking() {
  if (state.pendingRubrics.length === 0) {
    return `
      <div class="card" style="text-align:center;padding:48px 24px;">
        <div style="font-size:40px;margin-bottom:10px;">🎉</div>
        <div class="card-title">All Short Answers Graded!</div>
        <div class="card-sub" style="margin-top:6px;">Every pending submission in the rubric queue has been marked.</div>
      </div>`;
  }
  const item = state.pendingRubrics[0];
  return `
    <div class="card">
      <div class="card-header">
        <div>
          <div class="card-title">Marking Submission #${item.id} · ${item.student}</div>
          <div class="card-sub">${item.course} · ${item.quizTitle} · ${state.pendingRubrics.length} remaining in queue</div>
        </div>
        <span class="badge badge-warning">Pending Rubric</span>
      </div>

      <div style="background:var(--card-inset);border:1px solid var(--border);border-radius:12px;padding:14px 16px;margin-bottom:14px;">
        <div style="font-size:11.5px;font-weight:800;color:var(--text-muted);text-transform:uppercase;margin-bottom:5px;">Question Prompt</div>
        <div style="font-weight:700;margin-bottom:12px;">${item.prompt}</div>
        <div style="font-size:11.5px;font-weight:800;color:var(--accent);text-transform:uppercase;margin-bottom:5px;">Student Answer</div>
        <div style="font-size:14px;line-height:1.55;">"${item.answer}"</div>
      </div>

      <div style="font-size:13px;font-weight:800;margin-bottom:10px;">Rubric Criteria (BR-08 bounds enforced)</div>
      ${item.rubric.map(c => `
        <div class="rubric-row">
          <div>
            <div style="font-weight:700;font-size:13.5px;">${c.label}</div>
            <div style="font-size:11.5px;color:var(--text-secondary);">Max ${c.max} marks</div>
          </div>
          <input type="number" class="input" style="width:90px;" id="crit_${c.id}" min="0" max="${c.max}" step="0.5" value="${c.max}" />
        </div>
      `).join("")}

      <div class="form-group" style="margin-top:14px;">
        <label class="form-label">Teacher Feedback</label>
        <input class="input" id="rubricFeedback" value="Clear architectural reasoning and accurate terminology." />
      </div>

      <button class="btn btn-success" onclick="saveRubricGrade(${item.id})">Save Rubric Marks & Next →</button>
    </div>`;
}

window.saveRubricGrade = function (id) {
  const item = state.pendingRubrics.find(r => r.id === id);
  if (!item) return;
  let total = 0;
  for (const c of item.rubric) {
    const val = parseFloat(document.getElementById(`crit_${c.id}`).value || "0");
    if (val < 0 || val > c.max) {
      showToast(`Criterion "${c.label}" must be between 0 and ${c.max}`, "warning");
      return;
    }
    total += val;
  }
  state.pendingRubrics = state.pendingRubrics.filter(r => r.id !== id);
  state.logs.unshift({ time: "Just now", actor: state.user.username, action: "RUBRIC_GRADED", detail: `Awarded ${total} pts to ${item.student}` });
  showToast(`Saved ${total} marks for ${item.student}!`, "success");
  render();
};

// ==================== CLASS ANALYTICS & REPORTS ====================
function renderReports() {
  const qId = state.selectedReportQuizId;
  const quiz = DEMO_QUIZZES.find(q => q.id === qId) || DEMO_QUIZZES[0];
  const list = state.attempts.filter(a => a.quizId === quiz.id && a.status === "GRADED");
  const avg = list.length ? list.reduce((s, a) => s + (a.score / a.max) * 100, 0) / list.length : 0;
  const passCount = list.filter(a => (a.score / a.max) * 100 >= 50).length;
  const passRate = list.length ? (passCount / list.length) * 100 : 0;

  const buckets = [0, 0, 0, 0, 0];
  list.forEach(a => {
    const p = (a.score / a.max) * 100;
    buckets[Math.min(4, Math.floor(p / 20))]++;
  });
  const maxB = Math.max(1, ...buckets);
  const labels = ["0–19%", "20–39%", "40–59%", "60–79%", "80–100%"];

  return `
    <div class="toolbar">
      <select class="select" onchange="selectReportQuiz(Number(this.value))">
        ${DEMO_QUIZZES.map(q => `<option value="${q.id}" ${q.id === quiz.id ? "selected" : ""}>${q.course} — ${q.title}</option>`).join("")}
      </select>
      <button class="btn btn-primary btn-sm" onclick="exportAnalyticsCsv(${quiz.id})">⬇ Export Quiz Results CSV</button>
    </div>

    <div class="kpi-grid">
      <div class="kpi-card"><div class="kpi-label">Graded Attempts</div><div class="kpi-value">${list.length}</div><div class="kpi-foot">${quiz.course}</div></div>
      <div class="kpi-card"><div class="kpi-label">Average Score</div><div class="kpi-value" style="color:var(--accent);">${Math.round(avg)}%</div><div class="kpi-foot">Across all submissions</div></div>
      <div class="kpi-card"><div class="kpi-label">Pass Rate (≥50%)</div><div class="kpi-value" style="color:var(--success);">${Math.round(passRate)}%</div><div class="kpi-foot">${passCount} of ${list.length} passed</div></div>
      <div class="kpi-card"><div class="kpi-label">Total Marks</div><div class="kpi-value">${quiz.totalMarks}.0</div><div class="kpi-foot">${quiz.durationMin} min window</div></div>
    </div>

    <div class="bento-2">
      <div class="card">
        <div class="card-header">
          <div><div class="card-title">Class Pass Ring</div><div class="card-sub">Students scoring ≥ 50%</div></div>
        </div>
        <div class="gauge-wrap">
          ${renderRadialGauge(passRate, "PASS RATE")}
          <div style="font-size:13px;color:var(--text-secondary);line-height:1.55;">
            <strong style="color:var(--text);display:block;margin-bottom:4px;">${quiz.title}</strong>
            Real-time aggregate computed from graded attempts. Export CSV for full student-by-student breakdown.
          </div>
        </div>
      </div>

      <div class="card">
        <div class="card-header">
          <div><div class="card-title">Score Distribution</div><div class="card-sub">Students per percentage band</div></div>
        </div>
        <div class="bar-chart">
          ${buckets.map((cnt, idx) => `
            <div class="bar-col">
              <div class="bar-val">${cnt}</div>
              <div class="bar-fill" style="height:${Math.max(8, (cnt / maxB) * 125)}px;"></div>
              <div class="bar-label">${labels[idx]}</div>
            </div>
          `).join("")}
        </div>
      </div>
    </div>`;
}

window.selectReportQuiz = function (id) {
  state.selectedReportQuizId = id;
  render();
};

window.exportAnalyticsCsv = function (quizId) {
  const quiz = DEMO_QUIZZES.find(q => q.id === quizId);
  const list = state.attempts.filter(a => a.quizId === quizId);
  const rows = [
    ["Student", "Course", "Quiz", "Score", "Max Marks", "Percentage", "Status"],
    ...list.map(a => [a.student, a.course, a.quizTitle, a.score, a.max, `${Math.round((a.score / a.max) * 100)}%`, a.status])
  ];
  downloadCsv(`adaptivelearn-${quiz.course.toLowerCase()}-results.csv`, rows);
};

// ==================== QUESTION BANK, USERS, COURSES, LOGS ====================
function renderQuestionBank() {
  const search = (window._qbSearch || "").toLowerCase();
  const typeF = window._qbType || "ALL";
  const filtered = DEMO_QUESTIONS.filter(q =>
    (typeF === "ALL" || q.type === typeF) &&
    (q.prompt.toLowerCase().includes(search) || q.topic.toLowerCase().includes(search) || q.course.toLowerCase().includes(search))
  );

  return `
    <div class="card">
      <div class="toolbar">
        <input class="input" placeholder="Search topic, course, or prompt..." value="${window._qbSearch || ""}" oninput="window._qbSearch=this.value;render();" />
        <select class="select" onchange="window._qbType=this.value;render();">
          <option value="ALL" ${typeF === "ALL" ? "selected" : ""}>All Types</option>
          <option value="MCQ" ${typeF === "MCQ" ? "selected" : ""}>MCQ</option>
          <option value="TRUE_FALSE" ${typeF === "TRUE_FALSE" ? "selected" : ""}>True / False</option>
          <option value="SHORT_ANSWER" ${typeF === "SHORT_ANSWER" ? "selected" : ""}>Short Answer</option>
        </select>
        <span class="badge badge-info">${filtered.length} questions</span>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Course</th><th>Topic</th><th>Type</th><th>Difficulty</th><th>Marks</th><th>Prompt</th></tr></thead>
          <tbody>
            ${filtered.map(q => `
              <tr>
                <td><strong>${q.course}</strong></td>
                <td>${q.topic}</td>
                <td><span class="badge badge-purple">${q.type.replace("_", " ")}</span></td>
                <td><span class="badge ${q.difficulty === "HARD" ? "badge-danger" : q.difficulty === "MEDIUM" ? "badge-warning" : "badge-success"}">${q.difficulty}</span></td>
                <td>${q.marks}.0</td>
                <td style="max-width:360px;">${q.prompt}</td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>`;
}

function renderUsers() {
  return `
    <div class="card">
      <div class="card-header">
        <div><div class="card-title">Institute Accounts (${DEMO_USERS.length})</div><div class="card-sub">Toggle Active/Deactivated status to test FR-02 login guard</div></div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Name</th><th>Username</th><th>Role</th><th>Status</th><th>Action</th></tr></thead>
          <tbody>
            ${DEMO_USERS.map(u => `
              <tr>
                <td><strong>${u.name}</strong><div style="font-size:11.5px;color:var(--text-muted);">${u.email}</div></td>
                <td><code>${u.username}</code></td>
                <td><span class="badge badge-info">${u.role}</span></td>
                <td><span class="badge ${u.active ? "badge-success" : "badge-danger"}">${u.active ? "ACTIVE" : "DEACTIVATED"}</span></td>
                <td>
                  ${u.username === "admin"
                    ? `<span style="font-size:12px;color:var(--text-muted);">Protected</span>`
                    : `<button class="btn btn-sm ${u.active ? "btn-danger" : "btn-success"}" onclick="toggleUserActive(${u.id})">${u.active ? "Deactivate" : "Activate"}</button>`}
                </td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>`;
}

window.toggleUserActive = function (id) {
  const u = DEMO_USERS.find(x => x.id === id);
  if (!u) return;
  u.active = !u.active;
  state.logs.unshift({ time: "Just now", actor: state.user.username, action: u.active ? "USER_ACTIVATED" : "USER_DEACTIVATED", detail: `${u.username} set to ${u.active ? "ACTIVE" : "DEACTIVATED"}` });
  showToast(`${u.username} is now ${u.active ? "ACTIVE" : "DEACTIVATED"}`, "info");
  render();
};

function renderCourses() {
  const visible = state.user.role === "STUDENT" ? DEMO_COURSES.filter(c => c.status === "ACTIVE") : DEMO_COURSES;
  return `
    <div class="card">
      <div class="card-header">
        <div><div class="card-title">${state.user.role === "STUDENT" ? "Enrolled Active Courses" : "All Institute Courses"}</div><div class="card-sub">Archived courses are automatically hidden from students (FR-03)</div></div>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Code</th><th>Course Title</th><th>Instructor</th><th>Enrolled</th><th>Status</th></tr></thead>
          <tbody>
            ${visible.map(c => `
              <tr>
                <td><strong>${c.code}</strong></td>
                <td>${c.title}</td>
                <td>${c.teacher}</td>
                <td>${c.enrolled} students</td>
                <td><span class="badge ${c.status === "ACTIVE" ? "badge-success" : "badge-warning"}">${c.status}</span></td>
              </tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>`;
}

function renderLogs() {
  return `
    <div class="card">
      <div class="card-header">
        <div><div class="card-title">System Audit Log</div><div class="card-sub">Full chronological trail (FR-20)</div></div>
        <button class="btn btn-primary btn-sm" onclick="exportLogsCsv()">⬇ Export Logs CSV</button>
      </div>
      <div class="table-wrap">
        <table>
          <thead><tr><th>Time</th><th>Actor</th><th>Action</th><th>Details</th></tr></thead>
          <tbody>
            ${state.logs.map(l => `
              <tr><td>${l.time}</td><td><strong>${l.actor}</strong></td><td><span class="badge badge-info">${l.action}</span></td><td>${l.detail}</td></tr>
            `).join("")}
          </tbody>
        </table>
      </div>
    </div>`;
}

window.exportLogsCsv = function () {
  downloadCsv("adaptivelearn-activity-logs.csv", [["Time", "Actor", "Action", "Details"], ...state.logs.map(l => [l.time, l.actor, l.action, l.detail])]);
};

// ==================== RENDER & GLOBAL EVENTS ====================
function render() {
  const root = document.getElementById("appRoot");
  root.innerHTML = state.user ? renderShell() : renderLogin();

  const loginForm = document.getElementById("loginForm");
  if (loginForm) {
    loginForm.addEventListener("submit", e => {
      e.preventDefault();
      attemptLogin(document.getElementById("usernameInput").value, document.getElementById("passwordInput").value);
    });
  }
}

document.getElementById("btnToggleThemeTop").addEventListener("click", toggleTheme);
document.getElementById("btnRunLocally").addEventListener("click", openRunLocallyModal);
document.getElementById("modalBackdrop").addEventListener("click", e => {
  if (e.target.id === "modalBackdrop") closeModal();
});

document.addEventListener("keydown", e => {
  if ((e.ctrlKey || e.metaKey) && e.key.toLowerCase() === "d") {
    e.preventDefault();
    toggleTheme();
  }
  if (state.page === "take-quiz" && state.activeQuiz && document.activeElement.tagName !== "TEXTAREA") {
    if (e.key === "ArrowRight") jumpQuestion(state.activeQuiz.index + 1);
    if (e.key === "ArrowLeft") jumpQuestion(state.activeQuiz.index - 1);
  }
  if (e.key === "Escape") closeModal();
});

render();
