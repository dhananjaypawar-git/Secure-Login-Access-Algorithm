// // register.js - multi-step registration & submit to backend
// const API = "http://localhost:9090";
// const registerMessage = document.getElementById("registerMessage");
// let currentQuestionIndex = 1;
// let securityQuestions = [];
// let allowedIps = [];

// // Step navigation
// function nextStep(step) {
//   document.querySelectorAll(".step").forEach(s => s.classList.add("hidden"));
//   document.getElementById("step" + step).classList.remove("hidden");

//   if (step === 2) {
//     currentQuestionIndex = 1;
//     securityQuestions = [];
//     renderQuestionForm();
//   }
// }

// function prevStep(step) {
//   document.querySelectorAll(".step").forEach(s => s.classList.add("hidden"));
//   document.getElementById("step" + step).classList.remove("hidden");
// }

// // Render one question at a time
// function renderQuestionForm() {
//   const container = document.getElementById("questionsContainer");
//   container.innerHTML = `
//     <div class="question-item">
//       <label>Question ${currentQuestionIndex}</label>
//       <input type="text" id="q" placeholder="Enter question" required>
//       <input type="text" id="a" placeholder="Enter answer" required>

//       <div class="question-buttons">
//         ${currentQuestionIndex > 1 ? 
//           `<button type="button" class="btn-prev" onclick="prevQuestion()">Previous</button>` 
//           : ""}
//         <button type="button" class="btn-next" onclick="nextQuestion()">
//           ${currentQuestionIndex < 3 ? "Next" : "Finish"}
//         </button>
//       </div>
//     </div>
//   `;

//   const prev = securityQuestions[currentQuestionIndex - 1];
//   if (prev) {
//     document.getElementById("q").value = prev.question;
//     document.getElementById("a").value = prev.answer;
//   }
// }

// // Next question
// function nextQuestion() {
//   const q = document.getElementById("q").value.trim();
//   const a = document.getElementById("a").value.trim();

//   if (!q || !a) {
//     registerMessage.textContent = "Please enter both question and answer.";
//     return;
//   }

//   securityQuestions[currentQuestionIndex - 1] = { question: q, answer: a };

//   if (currentQuestionIndex < 3) {
//     currentQuestionIndex++;
//     renderQuestionForm();
//   } else {
//     nextStep(3);
//   }
// }

// // Previous question
// function prevQuestion() {
//   if (currentQuestionIndex > 1) {
//     currentQuestionIndex--;
//     renderQuestionForm();
//   }
// }

// // ---------- IP MANAGEMENT ----------
// function addIp() {
//   const ip = document.getElementById("newIp").value.trim();
//   if (ip && !allowedIps.includes(ip)) {
//     allowedIps.push(ip);
//     renderIps();
//   }
//   document.getElementById("newIp").value = "";
// }

// function renderIps() {
//   const ipList = document.getElementById("ipList");
//   ipList.innerHTML = "";
//   allowedIps.forEach(ip => {
//     const span = document.createElement("span");
//     span.className = "ip-tag";
//     span.textContent = ip;
//     const removeBtn = document.createElement("span");
//     removeBtn.className = "remove";
//     removeBtn.textContent = "×";
//     removeBtn.onclick = () => {
//       allowedIps = allowedIps.filter(i => i !== ip);
//       renderIps();
//     };
//     span.appendChild(removeBtn);
//     ipList.appendChild(span);
//   });
// }

// // Detect current IP
// async function detectIp() {
//   try {
//     const res = await fetch(`${API}/auth/ip`);
//     if (!res.ok) throw new Error(await res.text());
//     const data = await res.json();
//     if (data.ip && !allowedIps.includes(data.ip)) {
//       allowedIps.push(data.ip);
//       renderIps();
//     }
//   } catch (err) {
//     registerMessage.textContent = "Error detecting IP: " + err.message;
//   }
// }

// // ---------- SUBMIT ----------
// async function submitRegistration() {
//   const name = document.getElementById("name").value.trim();
//   const email = document.getElementById("email").value.trim();
//   const contact = document.getElementById("contact").value.trim();
//   const adhar = document.getElementById("adhar").value.trim();
//   const username = document.getElementById("regUsername").value.trim();
//   const password = document.getElementById("regPassword").value;
//   const confirm = document.getElementById("regConfirm").value;

//   if (password !== confirm) {
//     registerMessage.textContent = "Passwords do not match!";
//     return;
//   }

//   // ensure we gathered 3 questions
//   if (securityQuestions.length < 3 || securityQuestions.some(q => !q || !q.question || !q.answer)) {
//     registerMessage.textContent = "Please complete all 3 security questions!";
//     return;
//   }

//   const payload = {
//     name, email, contact, adharId: adhar,
//     username, password,
//     securityQuestions,
//     allowedIps
//   };

//   try {
//     const res = await fetch(`${API}/auth/register`, {
//       method: "POST",
//       headers: { "Content-Type": "application/json" },
//       body: JSON.stringify(payload)
//     });

//     if (!res.ok) {
//       const txt = await res.text();
//       throw new Error(txt || `HTTP ${res.status}`);
//     }
//     registerMessage.textContent = "✅ Your request is raised.";
//     registerMessage.style.color = "green";
//     // Optionally reset form or navigate to a "waiting" page
//   } catch (err) {
//     registerMessage.textContent = "Error: " + err.message;
//   }
// }


// register.js - updated with strict Step-1 validation & immediate feedback
const API = "http://localhost:9090";
const registerMessageEl = document.getElementById("registerMessage");
let currentQuestionIndex = 1;
let securityQuestions = [];
let allowedIps = []; // prototype stores MACs here

/* -------------------------
   Utility & validators
   ------------------------- */
function el(id) { return document.getElementById(id); }

function showMessage(text, { color = "red" } = {}) {
  if (!registerMessageEl) return;
  registerMessageEl.textContent = text;
  registerMessageEl.style.color = color;
}

function clearMessage() {
  if (!registerMessageEl) return;
  registerMessageEl.textContent = "";
}

function setFieldError(id, hasError) {
  const node = el(id);
  if (!node) return;
  if (hasError) {
    node.classList.add("invalid-field");
  } else {
    node.classList.remove("invalid-field");
  }
}

function validateEmail(email) {
  return /^[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}$/.test(email);
}
function validateContact(contact) {
  return /^\d{10}$/.test(contact);
}
function validateAadhaar(aad) {
  return /^\d{12}$/.test(aad);
}
function validateUsername(username) {
  return /^[A-Za-z0-9._-]{3,30}$/.test(username);
}
function validatePassword(password) {
  return typeof password === "string" && password.length >= 6;
}

/* -------------------------
   Hook inputs for live validation
   ------------------------- */
document.addEventListener("DOMContentLoaded", () => {
  // fields to watch
  const fields = ["name","email","contact","adhar","regUsername","regPassword","regConfirm"];
  fields.forEach(id => {
    const node = el(id);
    if (!node) return;
    node.addEventListener("input", () => {
      // on input, clear general message and field-specific error re-check
      clearMessage();
      // re-validate this field
      switch(id) {
        case "email": setFieldError(id, !validateEmail(node.value.trim())); break;
        case "contact": setFieldError(id, !validateContact(node.value.trim())); break;
        case "adhar": setFieldError(id, !validateAadhaar(node.value.trim())); break;
        case "regUsername": setFieldError(id, !validateUsername(node.value.trim())); break;
        case "regPassword": setFieldError(id, !validatePassword(node.value)); break;
        case "regConfirm":
          setFieldError(id, node.value !== (el("regPassword")?.value ?? ""));
          break;
        default:
          setFieldError(id, node.value.trim() === "");
      }
    });
  });

  // render initial question form only when entering step 2
});

/* -------------------------
   Multi-step logic
   ------------------------- */
function nextStep(step) {
  // If moving to step 2, validate step1 first
  if (step === 2) {
    const ok = validateStep1();
    if (!ok) return; // do not proceed
    // reset question state
    currentQuestionIndex = 1;
    securityQuestions = [];
    renderQuestionForm();
  }

  // show requested step
  document.querySelectorAll(".step").forEach(s => s.classList.add("hidden"));
  const target = document.getElementById("step" + step);
  if (target) target.classList.remove("hidden");

  clearMessage();
}

function prevStep(step) {
  document.querySelectorAll(".step").forEach(s => s.classList.add("hidden"));
  const target = document.getElementById("step" + step);
  if (target) target.classList.remove("hidden");
  clearMessage();
}

/* -------------------------
   Step-1 validation logic
   - validates fields, shows message and highlights invalid fields
   - returns true if all good
   ------------------------- */
function validateStep1() {
  clearMessage();

  const name = el("name")?.value.trim() ?? "";
  const email = el("email")?.value.trim() ?? "";
  const contact = el("contact")?.value.trim() ?? "";
  const adhar = el("adhar")?.value.trim() ?? "";
  const username = el("regUsername")?.value.trim() ?? "";
  const password = el("regPassword")?.value ?? "";
  const confirm = el("regConfirm")?.value ?? "";

  // reset errors
  ["name","email","contact","adhar","regUsername","regPassword","regConfirm"].forEach(id => setFieldError(id, false));

  if (!name) {
    setFieldError("name", true);
    showMessage("Full name is required.");
    el("name")?.focus();
    return false;
  }
  if (!validateEmail(email)) {
    setFieldError("email", true);
    showMessage("Enter a valid email (e.g. user@example.com).");
    el("email")?.focus();
    return false;
  }
  if (!validateContact(contact)) {
    setFieldError("contact", true);
    showMessage("Contact must be 10 digits.");
    el("contact")?.focus();
    return false;
  }
  if (!validateAadhaar(adhar)) {
    setFieldError("adhar", true);
    showMessage("Aadhaar must be 12 digits.");
    el("adhar")?.focus();
    return false;
  }
  if (!validateUsername(username)) {
    setFieldError("regUsername", true);
    showMessage("Username must be 3-30 characters (letters, digits, ., _, -).");
    el("regUsername")?.focus();
    return false;
  }
  if (!validatePassword(password)) {
    setFieldError("regPassword", true);
    showMessage("Password must be at least 6 characters.");
    el("regPassword")?.focus();
    return false;
  }
  if (password !== confirm) {
    setFieldError("regConfirm", true);
    showMessage("Passwords do not match.");
    el("regConfirm")?.focus();
    return false;
  }

  // all good
  clearMessage();
  return true;
}

/* -------------------------
   Questions UI (unchanged)
   ------------------------- */
function renderQuestionForm() {
  const container = document.getElementById("questionsContainer");
  container.innerHTML = `
    <div class="question-item">
      <label>Question ${currentQuestionIndex}</label>
      <input type="text" id="q" placeholder="Enter question" required>
      <input type="text" id="a" placeholder="Enter answer" required>

      <div class="question-buttons">
        ${currentQuestionIndex > 1 ? `<button type="button" class="btn-prev" onclick="prevQuestion()">Previous</button>` : ""}
        <button type="button" class="btn-next" onclick="nextQuestion()">
          ${currentQuestionIndex < 3 ? "Next" : "Finish"}
        </button>
      </div>
    </div>
  `;

  const prev = securityQuestions[currentQuestionIndex - 1];
  if (prev) {
    document.getElementById("q").value = prev.question;
    document.getElementById("a").value = prev.answer;
  }
}

function nextQuestion() {
  const q = document.getElementById("q").value.trim();
  const a = document.getElementById("a").value.trim();

  if (!q || !a) {
    showMessage("Please enter both question and answer.");
    return;
  }

  securityQuestions[currentQuestionIndex - 1] = { question: q, answer: a };

  if (currentQuestionIndex < 3) {
    currentQuestionIndex++;
    renderQuestionForm();
  } else {
    nextStep(3);
  }
}

function prevQuestion() {
  if (currentQuestionIndex > 1) {
    currentQuestionIndex--;
    renderQuestionForm();
  }
}

/* -------------------------
   Allowed IPs (MACs) management
   ------------------------- */
function addIp() {
  const ip = document.getElementById("newIp").value.trim();
  if (ip && !allowedIps.includes(ip)) {
    allowedIps.push(ip);
    renderIps();
  }
  document.getElementById("newIp").value = "";
}

function renderIps() {
  const ipList = document.getElementById("ipList");
  ipList.innerHTML = "";
  allowedIps.forEach(ip => {
    const span = document.createElement("span");
    span.className = "ip-tag";
    span.textContent = ip;
    const removeBtn = document.createElement("span");
    removeBtn.className = "remove";
    removeBtn.textContent = "×";
    removeBtn.onclick = () => {
      allowedIps = allowedIps.filter(i => i !== ip);
      renderIps();
    };
    span.appendChild(removeBtn);
    ipList.appendChild(span);
  });
}

// Detect server MAC (used as current-system MAC in local prototype)
async function detectIp() {
  showMessage("");
  try {
    const res = await fetch(`${API}/auth/mac`);
    if (!res.ok) throw new Error(await res.text());
    const data = await res.json();
    const mac = data.mac || "00-00-00-00-00-00";
    if (!allowedIps.includes(mac)) {
      allowedIps.push(mac);
      renderIps();
    }
    showMessage("Detected MAC: " + mac, { color: "green" });
  } catch (err) {
    showMessage("Error detecting MAC: " + err.message);
  }
}

/* -------------------------
   Submit registration (final) with final client validation
   ------------------------- */
async function submitRegistration() {
  // re-run validation of step1 before submit (in case user went back/changed)
  if (!validateStep1()) return;

  // validate QnA presence
  if (securityQuestions.length < 3 || securityQuestions.some(q => !q || !q.question || !q.answer)) {
    showMessage("Please complete all 3 security questions!");
    return;
  }

  const name = el("name").value.trim();
  const email = el("email").value.trim();
  const contact = el("contact").value.trim();
  const adhar = el("adhar").value.trim();
  const username = el("regUsername").value.trim();
  const password = el("regPassword").value;

  const payload = {
    name, email, contact, adharId: adhar,
    username, password,
    securityQuestions,
    allowedIps
  };

  try {
    const res = await fetch(`${API}/auth/register`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    if (!res.ok) {
      const txt = await res.text();
      throw new Error(txt || `HTTP ${res.status}`);
    }
    showMessage("✅ Your request is raised for admin approval.", { color: "green" });
    // Optionally: reset form or navigate away
  } catch (err) {
    showMessage("Error: " + err.message);
  }
}

/* -------------------------
   Export functions to window so buttons in HTML can call them
   (if you use inline onclick attributes)
   ------------------------- */
window.nextStep = nextStep;
window.prevStep = prevStep;
window.addIp = addIp;
window.detectIp = detectIp;
window.submitRegistration = submitRegistration;
window.prevQuestion = prevQuestion;
window.nextQuestion = nextQuestion;
