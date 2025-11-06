// // login.js - Login + per-user QnA flow
// const BASE_URL = "http://localhost:9090";

// let refreshCount = 0;
// let attemptCount = 0;
// const maxRefresh = 2;
// const maxAttempts = 2;
// let currentQuestion = {};
// let usernameCache = "";

// document.addEventListener("DOMContentLoaded", () => {
//   el("loginBtn")?.addEventListener("click", loginUser);
//   el("refreshBtn")?.addEventListener("click", refreshQuestion);
//   el("submitAnswerBtn")?.addEventListener("click", submitAnswer);
//   el("securitySection")?.classList.add("hidden");
// });

// function el(id) { return document.getElementById(id); }

// function showMessage(msg, { color = "", isError = false } = {}) {
//   const m = el("loginMessage");
//   if (m) {
//     m.textContent = msg;
//     m.style.color = color || (isError ? "red" : "");
//   }
// }

// // ------------------ LOGIN ------------------
// async function loginUser() {
//   const username = el("username")?.value?.trim() ?? "";
//   const password = el("password")?.value ?? "";

//   if (!username || !password) {
//     showMessage("Please enter username and password.", { isError: true });
//     return;
//   }

//   try {
//     const res = await fetch(`${BASE_URL}/auth/login`, {
//       method: "POST",
//       headers: { "Content-Type": "application/json" },
//       body: JSON.stringify({ username, password }),
//     });

//     const text = await res.text();
//     let body = {};
//     try { body = JSON.parse(text); } catch { body = { message: text }; }

//     if (res.ok) {
//       usernameCache = username;
//       el("loginForm")?.classList.add("hidden");
//       el("securitySection")?.classList.remove("hidden");
//       showMessage("");
//       attemptCount = 0;
//       refreshCount = 0;
//       await loadSecurityQuestion();
//       return;
//     } else {
//       if (res.status === 401) {
//         const attemptsLeft = body.attemptsLeft ?? 0;
//         showMessage(`Invalid credentials. Attempts left: ${attemptsLeft}`, { isError: true });
//       } else if (res.status === 423 || (body.error && body.error.toLowerCase().includes("blocked"))) {
//         showMessage(`User blocked: ${body.error ?? 'blocked'}`, { isError: true });
//       } else {
//         showMessage(body.error ?? body.message ?? `Login failed (HTTP ${res.status})`, { isError: true });
//       }
//     }
//   } catch (err) {
//     showMessage("Network/login error: " + (err?.message ?? err), { isError: true });
//   }
// }

// // ------------------ LOAD SECURITY QUESTION ------------------
// async function loadSecurityQuestion() {
//   if (!usernameCache) {
//     showMessage("No username cached", { isError: true });
//     return;
//   }
//   const url = `${BASE_URL}/auth/qna/${encodeURIComponent(usernameCache)}`;
//   try {
//     const res = await fetch(url);
//     if (!res.ok) {
//       const txt = await res.text();
//       throw new Error(txt || `HTTP ${res.status}`);
//     }
//     const obj = await res.json();
//     currentQuestion = obj;
//     const qEl = el("questionText");
//     if (qEl) qEl.textContent = obj.question ?? "No question available.";
//     const ai = el("answerInput");
//     if (ai) ai.value = "";
//     attemptCount = 0;
//     showMessage("");
//   } catch (err) {
//     showMessage("Error loading question: " + (err?.message ?? err), { isError: true });
//   }
// }

// // ------------------ REFRESH ------------------
// function refreshQuestion() {
//   if (refreshCount >= maxRefresh) {
//     showMessage("❌ You cannot refresh anymore.", { isError: true });
//     return;
//   }
//   refreshCount++;
//   loadSecurityQuestion();
// }

// // ------------------ SUBMIT ANSWER ------------------
// async function submitAnswer() {
//   const answer = el("answerInput")?.value?.trim();
//   if (!answer) {
//     showMessage("Please enter an answer.", { isError: true });
//     return;
//   }
//   if (!usernameCache || !currentQuestion?.question) {
//     showMessage("Missing data: username or question. Please login again.", { isError: true });
//     return;
//   }

//   try {
//     const res = await fetch(`${BASE_URL}/auth/qna/verify`, {
//       method: "POST",
//       headers: { "Content-Type": "application/json" },
//       body: JSON.stringify({
//         username: usernameCache,
//         question: currentQuestion.question,
//         answer,
//       }),
//     });

//     const text = await res.text();
//     let body = {};
//     try { body = JSON.parse(text); } catch { body = { message: text }; }

//     if (res.ok) {
//       showMessage("✅ Access Granted!", { color: "green" });
//       el("securitySection")?.classList.add("hidden");
//     } else {
//       attemptCount++;
//       if (attemptCount >= maxAttempts) {
//         showMessage("❌ Too many failed attempts. You are blocked.", { isError: true });
//         try {
//           await fetch(`${BASE_URL}/auth/block`, {
//             method: "POST",
//             headers: { "Content-Type": "application/json" },
//             body: JSON.stringify({ username: usernameCache }),
//           });
//         } catch (e) {
//           console.warn("Failed to call block endpoint:", e);
//         }
//         el("securitySection")?.classList.add("hidden");
//       } else {
//         showMessage(body.status === "incorrect" ? "Incorrect answer. Try again." : (body.error ?? "Answer verification failed"), { isError: true });
//       }
//     }
//   } catch (err) {
//     showMessage("Error: " + (err?.message ?? err), { isError: true });
//   }
// }


// login.js - Login + per-user QnA + MAC verification
const BASE_URL = "http://localhost:9090";

let refreshCount = 0;
let attemptCount = 0;
const maxRefresh = 2;
const maxAttempts = 2;
let currentQuestion = {};
let usernameCache = "";

document.addEventListener("DOMContentLoaded", () => {
  el("loginBtn")?.addEventListener("click", loginUser);
  el("refreshBtn")?.addEventListener("click", refreshQuestion);
  el("submitAnswerBtn")?.addEventListener("click", submitAnswer);
  el("securitySection")?.classList.add("hidden");
});

function el(id) { return document.getElementById(id); }

function showMessage(msg, { color = "", isError = false } = {}) {
  const m = el("loginMessage");
  if (m) {
    m.textContent = msg;
    m.style.color = color || (isError ? "red" : "");
  }
}

// Login -> then MAC check -> then load QnA
async function loginUser() {
  const username = el("username")?.value?.trim() ?? "";
  const password = el("password")?.value ?? "";

  if (!username || !password) {
    showMessage("Please enter username and password.", { isError: true });
    return;
  }

  try {
    const res = await fetch(`${BASE_URL}/auth/login`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username, password }),
    });

    const text = await res.text();
    let body = {};
    try { body = JSON.parse(text); } catch { body = { message: text }; }

    if (!res.ok) {
      if (res.status === 401) {
        const attemptsLeft = body.attemptsLeft ?? 0;
        showMessage(`Invalid credentials. Attempts left: ${attemptsLeft}`, { isError: true });
      } else if (res.status === 423 || (body.error && body.error.toLowerCase().includes("blocked"))) {
        showMessage(`User blocked: ${body.error ?? 'blocked'}`, { isError: true });
      } else {
        showMessage(body.error ?? body.message ?? `Login failed (HTTP ${res.status})`, { isError: true });
      }
      return;
    }

    // credentials ok -> run MAC verification
    // fetch current MAC from backend (for prototype running locally)
    const macRes = await fetch(`${BASE_URL}/auth/mac`);
    let mac = null;
    if (macRes.ok) {
      try { const mObj = await macRes.json(); mac = mObj.mac; } catch {}
    }
    if (!mac) mac = "00-00-00-00-00-00";

    // ask server to check mac for this username
    const checkRes = await fetch(`${BASE_URL}/auth/check-mac`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username, mac })
    });

    if (!checkRes.ok) {
      // mac mismatch -> show error and block flow
      const text2 = await checkRes.text();
      showMessage("Device not recognized (MAC mismatch). Contact admin.", { isError: true });
      return;
    }

    // all good: show security section and load question
    usernameCache = username;
    el("loginForm")?.classList.add("hidden");
    el("securitySection")?.classList.remove("hidden");
    showMessage("");
    attemptCount = 0;
    refreshCount = 0;
    await loadSecurityQuestion();
  } catch (err) {
    showMessage("Network/login error: " + (err?.message ?? err), { isError: true });
  }
}

// loadSecurityQuestion, refreshQuestion, submitAnswer remain unchanged (copy from your existing code)
async function loadSecurityQuestion() {
  if (!usernameCache) {
    showMessage("No username cached", { isError: true });
    return;
  }
  const url = `${BASE_URL}/auth/qna/${encodeURIComponent(usernameCache)}`;
  try {
    const res = await fetch(url);
    if (!res.ok) {
      const txt = await res.text();
      throw new Error(txt || `HTTP ${res.status}`);
    }
    const obj = await res.json();
    currentQuestion = obj;
    const qEl = el("questionText");
    if (qEl) qEl.textContent = obj.question ?? "No question available.";
    const ai = el("answerInput");
    if (ai) ai.value = "";
    attemptCount = 0;
    showMessage("");
  } catch (err) {
    showMessage("Error loading question: " + (err?.message ?? err), { isError: true });
  }
}

function refreshQuestion() {
  if (refreshCount >= maxRefresh) {
    showMessage("❌ You cannot refresh anymore.", { isError: true });
    return;
  }
  refreshCount++;
  loadSecurityQuestion();
}

async function submitAnswer() {
  const answer = el("answerInput")?.value?.trim();
  if (!answer) {
    showMessage("Please enter an answer.", { isError: true });
    return;
  }
  if (!usernameCache || !currentQuestion?.question) {
    showMessage("Missing data: username or question. Please login again.", { isError: true });
    return;
  }

  try {
    const res = await fetch(`${BASE_URL}/auth/qna/verify`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({
        username: usernameCache,
        question: currentQuestion.question,
        answer,
      }),
    });

    const text = await res.text();
    let body = {};
    try { body = JSON.parse(text); } catch { body = { message: text }; }

    if (res.ok) {
      showMessage("✅ Access Granted!", { color: "green" });
      el("securitySection")?.classList.add("hidden");
    } else {
      attemptCount++;
      if (attemptCount >= maxAttempts) {
        showMessage("❌ Too many failed attempts. You are blocked.", { isError: true });
        try {
          await fetch(`${BASE_URL}/auth/block`, {
            method: "POST",
            headers: { "Content-Type": "application/json" },
            body: JSON.stringify({ username: usernameCache }),
          });
        } catch (e) {
          console.warn("Failed to call block endpoint:", e);
        }
        el("securitySection")?.classList.add("hidden");
      } else {
        showMessage(body.status === "incorrect" ? "Incorrect answer. Try again." : (body.error ?? "Answer verification failed"), { isError: true });
      }
    }
  } catch (err) {
    showMessage("Error: " + (err?.message ?? err), { isError: true });
  }
}
