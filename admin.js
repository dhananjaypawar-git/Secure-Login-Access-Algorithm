// ---------- ADMIN DASHBOARD LOGIC ----------
// const adminMessage = document.getElementById("adminMessage");

// // Switch tabs
// function showSection(id) {
//   document.querySelectorAll(".tab-section").forEach(s => s.classList.add("hidden"));
//   document.getElementById(id).classList.remove("hidden");

//   document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
//   event.target.classList.add("active");

//   if (id === "requests") loadRequests();
//   if (id === "allowed") loadAllowedUsers();
//   if (id === "blocked") loadBlockedUsers();
// }


// // -------- Requests Section (fixed) --------
// async function loadRequests() {
//   const tbody = document.getElementById("requestsTable");
//   tbody.innerHTML = "";
//   try {
//     const res = await fetch("http://localhost:9090/admin/requests");
//     if (!res.ok) throw new Error(await res.text());
//     const requests = await res.json();

//     // make sure requests is an array
//     if (!Array.isArray(requests)) throw new Error("Invalid response format");

//     requests.forEach(u => {
//       const row = document.createElement("tr");

//       // safe accessors with fallbacks
//       const name = u.name ?? u.Name ?? "-";
//       const email = u.email ?? u.Email ?? "-";
//       const contact = u.contact ?? u.Contact ?? "-";
//       const adhar = u.adharId ?? u.aadhaar ?? u.Aadhaar ?? "-";
//       const username = u.username ?? u.Username ?? "-";

//       // Format security questions (defensive: handle undefined / non-array)
//       const securityQuestions = Array.isArray(u.securityQuestions)
//         ? u.securityQuestions
//         : Array.isArray(u.securityQuestionsList)
//           ? u.securityQuestionsList
//           : [];
//       let qHtml = "<ul>";
//       if (securityQuestions.length === 0) {
//         qHtml += "<li>-</li>";
//       } else {
//         securityQuestions.forEach(q => {
//           const question = q?.question ?? q?.q ?? "-";
//           const answer = q?.answer ?? q?.a ?? "-";
//           qHtml += `<li><b>${question}</b>: ${answer}</li>`;
//         });
//       }
//       qHtml += "</ul>";

//       // Format allowed IPs (handle string or array)
//       let ips = "-";
//       if (Array.isArray(u.allowedIps)) {
//         ips = u.allowedIps.length ? u.allowedIps.join(", ") : "-";
//       } else if (typeof u.allowedIps === "string" && u.allowedIps.trim() !== "") {
//         // if it's a comma separated string, clean and re-join
//         const parts = u.allowedIps.split(",").map(p => p.trim()).filter(p => p);
//         ips = parts.length ? parts.join(", ") : "-";
//       }

//       row.innerHTML = `
//         <td>${name}</td>
//         <td>${email}</td>
//         <td>${contact}</td>
//         <td>${adhar}</td>
//         <td>${username}</td>
//         <td>${qHtml}</td>
//         <td>${ips}</td>
//         <td>
//           <button class="action-btn btn-approve" onclick="approveUser('${username}')">Approve</button>
//           <button class="action-btn btn-reject" onclick="rejectUser('${username}')">Reject</button>
//         </td>
//       `;
//       tbody.appendChild(row);
//     });
//   } catch (err) {
//     adminMessage.textContent = "Error loading requests: " + err.message;
//   }
// }

/// -------- Requests Section (fixed: removed securityQuestions column) --------
// async function loadRequests() {
//   const tbody = document.getElementById("requestsTable");
//   tbody.innerHTML = "";
//   try {
//     const res = await fetch("http://localhost:9090/admin/requests");
//     if (!res.ok) throw new Error(await res.text());
//     const requests = await res.json();

//     if (!Array.isArray(requests)) throw new Error("Invalid response format");

//     requests.forEach(u => {
//       const row = document.createElement("tr");

//       // Safe accessors with fallbacks
//       const name = u.name ?? u.Name ?? "-";
//       const email = u.email ?? u.Email ?? "-";
//       const contact = u.contact ?? u.Contact ?? "-";
//       const adhar = u.adharId ?? u.aadhaar ?? u.Aadhaar ?? "-";
//       const username = u.username ?? u.Username ?? "-";

//       // Allowed IPs (handle array or comma-string)
//       let ips = "-";
//       if (Array.isArray(u.allowedIps)) {
//         ips = u.allowedIps.length ? u.allowedIps.join(", ") : "-";
//       } else if (typeof u.allowedIps === "string" && u.allowedIps.trim() !== "") {
//         // normalize spacing
//         const parts = u.allowedIps.split(",").map(p => p.trim()).filter(p => p);
//         ips = parts.length ? parts.join(", ") : "-";
//       }

//       // Column order must match your table header exactly:
//       // Name | Email | Contact | Aadhaar | Username | Allowed IPs | Action
//       row.innerHTML = `
//         <td>${name}</td>
//         <td>${email}</td>
//         <td>${contact}</td>
//         <td>${adhar}</td>
//         <td>${username}</td>
//         <td>${ips}</td>
//         <td>
//           <button class="action-btn btn-approve" onclick="approveUser('${username}')">Approve</button>
//           <button class="action-btn btn-reject" onclick="rejectUser('${username}')">Reject</button>
//         </td>
//       `;

//       tbody.appendChild(row);
//     });
//   } catch (err) {
//     adminMessage.textContent = "Error loading requests: " + err.message;
//   }
// }




// // -------- Allowed Users Section --------
// async function loadAllowedUsers() {
//   const tbody = document.getElementById("allowedTable");
//   tbody.innerHTML = "";
//   try {
//     const res = await fetch("http://localhost:9090/admin/allowed-users");
//     if (!res.ok) throw new Error(await res.text());
//     const users = await res.json();
//     users.forEach(u => {
//       const row = document.createElement("tr");
//       row.innerHTML = `
//         <td>${u.username}</td>
//         <td>${u.allowedIps.join(", ")}</td>
//         <td>
//           <button class="action-btn btn-remove" onclick="removeUser('${u.username}')">Remove</button>
//         </td>
//       `;
//       tbody.appendChild(row);
//     });
//   } catch (err) {
//     adminMessage.textContent = "Error loading allowed users: " + err.message;
//   }
// }

// async function removeUser(username) {
//   try {
//     await fetch("/admin/remove-user", {
//       method: "POST",
//       headers: { "Content-Type": "application/json" },
//       body: JSON.stringify({ username })
//     });
//     loadAllowedUsers();
//   } catch (err) {
//     adminMessage.textContent = "Error: " + err.message;
//   }
// }

// // -------- Blocked Users Section --------
// async function loadBlockedUsers() {
//   const tbody = document.getElementById("blockedTable");
//   tbody.innerHTML = "";
//   try {
//     const res = await fetch("http://localhost:9090/admin/blocked-users");
//     console.log(res);
//     if (!res.ok) throw new Error(await res.text());
//     const blocked = await res.json();
//     console.log(blocked);
//     blocked.forEach(b => {
//       const row = document.createElement("tr");
//       row.innerHTML = `
//         <td>${b.bip || b.username}</td>
//         <td>
//           <button class="action-btn btn-approve" onclick="unblock('${b.ip || b.username}')">Unblock</button>
//         </td>
//       `;
//       tbody.appendChild(row);
//     });
//   } catch (err) {
//     adminMessage.textContent = "Error loading blocked users: " + err.message;
//   }
// }

// async function unblock(id) {
//   try {
//     await fetch("/admin/unblock", {
//       method: "POST",
//       headers: { "Content-Type": "application/json" },
//       body: JSON.stringify({ id })
//     });
//     loadBlockedUsers();
//   } catch (err) {
//     adminMessage.textContent = "Error: " + err.message;
//   }
// }

// // Load default tab on page load
// window.onload = () => {
//   showSection("requests");
// };




// admin.js - Admin dashboard client logic
const API = "http://localhost:9090";
const adminMessage = document.getElementById("adminMessage");

// Switch tabs (now accepts event)
function showSection(id, evt) {
  document.querySelectorAll(".tab-section").forEach(s => s.classList.add("hidden"));
  const sec = document.getElementById(id);
  if (sec) sec.classList.remove("hidden");

  document.querySelectorAll(".tab-btn").forEach(b => b.classList.remove("active"));
  if (evt?.target) evt.target.classList.add("active");

  if (id === "requests") loadRequests();
  if (id === "allowed") loadAllowedUsers();
  if (id === "blocked") loadBlockedUsers();
}

// -------- Requests Section --------
async function loadRequests() {
  const tbody = document.getElementById("requestsTable");
  tbody.innerHTML = "";
  adminMessage.textContent = "";

  try {
    const res = await fetch(`${API}/admin/requests`);
    if (!res.ok) throw new Error(await res.text());
    const requests = await res.json();

    if (!Array.isArray(requests)) throw new Error("Invalid response format");

    requests.forEach(u => {
      const row = document.createElement("tr");

      // Safe accessors with fallbacks
      const name = u.name ?? u.Name ?? "-";
      const email = u.email ?? u.Email ?? "-";
      const contact = u.contact ?? u.Contact ?? "-";
      const adhar = u.adharId ?? u.aadhaar ?? u.Aadhaar ?? "-";
      const username = u.username ?? u.Username ?? "-";

      // Allowed IPs (handle array or comma-string)
      let ips = "-";
      if (Array.isArray(u.allowedIps)) {
        ips = u.allowedIps.length ? u.allowedIps.join(", ") : "-";
      } else if (typeof u.allowedIps === "string" && u.allowedIps.trim() !== "") {
        const parts = u.allowedIps.split(",").map(p => p.trim()).filter(p => p);
        ips = parts.length ? parts.join(", ") : "-";
      }

      row.innerHTML = `
        <td>${escapeHtml(name)}</td>
        <td>${escapeHtml(email)}</td>
        <td>${escapeHtml(contact)}</td>
        <td>${escapeHtml(adhar)}</td>
        <td>${escapeHtml(username)}</td>
        <td>${escapeHtml(ips)}</td>
        <td>
          <button class="action-btn btn-approve" onclick="approveUser('${encodeURIComponent(username)}')">Approve</button>
          <button class="action-btn btn-reject" onclick="rejectUser('${encodeURIComponent(username)}')">Reject</button>
        </td>
      `;
      tbody.appendChild(row);
    });
  } catch (err) {
    adminMessage.textContent = "Error loading requests: " + err.message;
  }
}

// -------- Allowed Users Section --------
async function loadAllowedUsers() {
  const tbody = document.getElementById("allowedTable");
  tbody.innerHTML = "";
  adminMessage.textContent = "";

  try {
    const res = await fetch(`${API}/admin/allowed-users`);
    if (!res.ok) throw new Error(await res.text());
    const users = await res.json();

    users.forEach(u => {
      const row = document.createElement("tr");
      row.innerHTML = `
        <td>${escapeHtml(u.username)}</td>
        <td>${escapeHtml((u.allowedIps || []).join(", "))}</td>
        <td>
          <button class="action-btn btn-remove" onclick="removeUser('${encodeURIComponent(u.username)}')">Remove</button>
        </td>
      `;
      tbody.appendChild(row);
    });
  } catch (err) {
    adminMessage.textContent = "Error loading allowed users: " + err.message;
  }
}

async function removeUser(usernameEnc) {
  const username = decodeURIComponent(usernameEnc || "");
  try {
    adminMessage.textContent = "Removing user " + username + "...";
    const res = await fetch(`${API}/admin/remove-user`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username })
    });
    if (!res.ok) throw new Error(await res.text());
    adminMessage.textContent = "Removed: " + username;
    loadAllowedUsers();
  } catch (err) {
    adminMessage.textContent = "Error: " + err.message;
  }
}

// -------- Blocked Users Section --------
async function loadBlockedUsers() {
  const tbody = document.getElementById("blockedTable");
  tbody.innerHTML = "";
  adminMessage.textContent = "";

  try {
    const res = await fetch(`${API}/admin/blocked-users`);
    if (!res.ok) throw new Error(await res.text());
    const blocked = await res.json();

    blocked.forEach(b => {
      const id = b.username ?? b.ip ?? b.bip ?? "";
      const row = document.createElement("tr");
      row.innerHTML = `
        <td>${escapeHtml(id)}</td>
        <td>
          <button class="action-btn btn-approve" onclick="unblock('${encodeURIComponent(id)}')">Unblock</button>
        </td>
      `;
      tbody.appendChild(row);
    });
  } catch (err) {
    adminMessage.textContent = "Error loading blocked users: " + err.message;
  }
}

async function unblock(idEnc) {
  const id = decodeURIComponent(idEnc || "");
  try {
    adminMessage.textContent = "Unblocking " + id + "...";
    const res = await fetch(`${API}/admin/unblock`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ id })
    });
    if (!res.ok) throw new Error(await res.text());
    adminMessage.textContent = "Unblocked: " + id;
    loadBlockedUsers();
  } catch (err) {
    adminMessage.textContent = "Error: " + err.message;
  }
}

// Approve request
async function approveUser(usernameEnc) {
  const username = decodeURIComponent(usernameEnc || "");
  try {
    adminMessage.textContent = "Approving " + username + "...";
    const res = await fetch(`${API}/admin/approve`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username })
    });
    if (!res.ok) throw new Error(await res.text());
    adminMessage.textContent = "User approved: " + username;
    loadRequests();
    loadAllowedUsers();
  } catch (err) {
    adminMessage.textContent = "Error approving user: " + err.message;
  }
}

// Reject request
async function rejectUser(usernameEnc) {
  const username = decodeURIComponent(usernameEnc || "");
  try {
    adminMessage.textContent = "Rejecting " + username + "...";
    const res = await fetch(`${API}/admin/reject`, {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify({ username })
    });
    if (!res.ok) throw new Error(await res.text());
    adminMessage.textContent = "Request rejected: " + username;
    loadRequests();
  } catch (err) {
    adminMessage.textContent = "Error rejecting user: " + err.message;
  }
}

// helper: escape a string for insertion into DOM
function escapeHtml(s) {
  if (!s && s !== 0) return "";
  return String(s)
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#39;");
}

// Load default tab
window.addEventListener("load", () => showSection("requests"));
