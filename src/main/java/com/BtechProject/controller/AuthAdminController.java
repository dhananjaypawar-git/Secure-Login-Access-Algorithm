package com.BtechProject.controller;


import org.springframework.http.*;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

import java.net.NetworkInterface;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Prototype single controller for:
 * - user registration (pending requests)
 * - admin approve/reject workflow
 * - login + per-user random QnA + verify
 * - simple blocking logic
 *
 * IMPORTANT: Prototype only. Data stored in-memory (lost on restart). Plaintext passwords (replace with BCrypt for real apps).
 */
//@CrossOrigin(origins = "*") // DEV only: allow the browser to call the API from other ports
//@RestController
//@RequestMapping("/")
//public class AuthAdminController {
//
//    // ------------------------
//    // Simple in-memory models
//    // ------------------------
//    private static class PendingRequest {
//        public final String name;
//        public final String email;
//        public final String contact;
//        public final String aadhaar;
//        public final String username;
//        public final String password;
//        public final List<Map<String,String>> securityQuestions; // each: {question, answer}
//        public final List<String> allowedIps;
//
//        public PendingRequest(String name, String email, String contact, String aadhaar,
//                              String username, String password,
//                              List<Map<String,String>> securityQuestions, List<String> allowedIps) {
//            this.name = name; this.email = email; this.contact = contact; this.aadhaar = aadhaar;
//            this.username = username; this.password = password;
//            this.securityQuestions = securityQuestions == null ? new ArrayList<>() : securityQuestions;
//            this.allowedIps = allowedIps == null ? new ArrayList<>() : allowedIps;
//        }
//    }
//
//    private static class User {
//        public final String name;
//        public final String email;
//        public final String contact;
//        public final String aadhaar;
//        public final String username;
//        public String password; // plaintext for prototype
//        public final List<String> allowedIps = new ArrayList<>();
//        public boolean blocked = false;
//
//        public User(String name, String email, String contact, String aadhaar, String username, String password, List<String> allowedIps) {
//            this.name = name; this.email = email; this.contact = contact; this.aadhaar = aadhaar;
//            this.username = username; this.password = password;
//            if (allowedIps != null) this.allowedIps.addAll(allowedIps);
//        }
//    }
//
//    private static class QnaEntry {
//        private final String question;
//        private final String answer;
//        public QnaEntry(String q, String a) { this.question = q; this.answer = a; }
//        public String getQuestion() { return question; }
//        public String getAnswer() { return answer; }
//    }
//
//    // ------------------------
//    // In-memory stores
//    // ------------------------
//    // pending username -> PendingRequest
//    private final Map<String, PendingRequest> pendingRequests = new ConcurrentHashMap<>();
//
//    // approved users: username -> User
//    private final Map<String, User> users = new ConcurrentHashMap<>();
//
//    // approved user qna: username -> List<QnaEntry>
//    private final Map<String, List<QnaEntry>> userQuestions = new ConcurrentHashMap<>();
//
//    // login failures count to block after N attempts
//    private final Map<String, AtomicInteger> loginFailures = new ConcurrentHashMap<>();
//    private final int MAX_LOGIN_ATTEMPTS = 2;
//
//    // blocked ips (prototype)
//    private final Set<String> blockedIps = Collections.newSetFromMap(new ConcurrentHashMap<>());
//
//    private final Random rnd = new Random();
//
//    // ------------------------
//    // Demo data on startup
//    // ------------------------
//    public AuthAdminController() {
//        // create a sample approved user for testing
//        users.put("alice", new User("Alice A", "alice@example.com", "9999999999", "111122223333", "alice", "123", List.of("127.0.0.1")));
//        userQuestions.put("alice", new ArrayList<>(List.of(
//                new QnaEntry("What is your favorite color?", "blue"),
//                new QnaEntry("What is your pet's name?", "fluffy"),
//                new QnaEntry("What city were you born in?", "delhi")
//        )));
//
//        users.put("bob", new User("Bob B", "bob@example.com", "8888888888", "444455556666", "bob", "123", List.of()));
//        userQuestions.put("bob", new ArrayList<>(List.of(
//                new QnaEntry("What is your best friend's name?", "charlie"),
//                new QnaEntry("What is your favorite food?", "pizza"),
//                new QnaEntry("What was the name of your first school?", "greenwood")
//        )));
//    }
//
//    // ------------------------
//    // Utility: normalize JSON lists
//    // ------------------------
//    private List<Map<String,String>> safeQnaList(List<Map<String,String>> in) {
//        if (in == null) return new ArrayList<>();
//        return in;
//    }
//
//    // ------------------------
//    // Public endpoints
//    // ------------------------
//
//    /**
//     * POST /auth/register
//     * Request JSON:
//     * {
//     *   "name","email","contact","adharId","username","password",
//     *   "securityQuestions":[ {question,answer}, ... ],
//     *   "allowedIps":[ "1.2.3.4", ... ]
//     * }
//     *
//     * Adds to pendingRequests for admin review (no immediate approval).
//     */
//    @PostMapping(path = "/auth/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> registerUser(@RequestBody Map<String,Object> payload) {
//        String name = Objects.toString(payload.getOrDefault("name",""), "");
//        String email = Objects.toString(payload.getOrDefault("email",""), "");
//        String contact = Objects.toString(payload.getOrDefault("contact",""), "");
//        String aad = Objects.toString(payload.getOrDefault("adharId", payload.getOrDefault("aadhaar","")), "");
//        String username = Objects.toString(payload.getOrDefault("username",""), "");
//        String password = Objects.toString(payload.getOrDefault("password",""), "");
//
//        @SuppressWarnings("unchecked")
//        List<Map<String,String>> qna = (List<Map<String,String>>) payload.get("securityQuestions");
//
//        @SuppressWarnings("unchecked")
//        List<String> allowedIps = (List<String>) payload.get("allowedIps");
//
//        if (username.isBlank() || password.isBlank()) {
//            return ResponseEntity.badRequest().body(Map.of("error","username and password required"));
//        }
//
//        if (users.containsKey(username) || pendingRequests.containsKey(username)) {
//            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","username already exists or pending"));
//        }
//
//        PendingRequest req = new PendingRequest(name, email, contact, aad, username, password, safeQnaList(qna), allowedIps);
//        pendingRequests.put(username, req);
//
//        return ResponseEntity.ok(Map.of("message","Registration request submitted for admin approval"));
//    }
//
//    /**
//     * GET /auth/ip - prototype: return requesting IP
//     * In production, careful about X-Forwarded-For, proxies, etc.
//     */
//    @GetMapping(path = "/auth/ip", produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> getIp(HttpServletRequest request) {
//        String ip = request.getRemoteAddr();
//        return ResponseEntity.ok(Map.of("ip", ip));
//    }
//
//    /**
//     * POST /auth/login
//     * body: { username, password }
//     * Checks approved users map. Blocks after MAX_LOGIN_ATTEMPTS.
//     */
//    @PostMapping(path = "/auth/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> login(@RequestBody Map<String,String> payload) {
//        String username = Objects.toString(payload.getOrDefault("username",""), "").trim();
//        String password = Objects.toString(payload.getOrDefault("password",""), "");
//
//        if (username.isBlank() || password.isBlank()) {
//            return ResponseEntity.badRequest().body(Map.of("error","username and password required"));
//        }
//
//        User u = users.get(username);
//        if (u == null) {
//            // For prototype, return 401. In real app avoid exposing existence.
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Invalid credentials", "attemptsLeft", MAX_LOGIN_ATTEMPTS));
//        }
//        if (u.blocked) {
//            return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error","User is blocked"));
//        }
//
//        if (u.password.equals(password)) {
//            loginFailures.remove(username);
//            return ResponseEntity.ok(Map.of("message","Login successful"));
//        } else {
//            AtomicInteger cur = loginFailures.computeIfAbsent(username, k -> new AtomicInteger(0));
//            int attempts = cur.incrementAndGet();
//            int left = Math.max(0, MAX_LOGIN_ATTEMPTS - attempts);
//            if (attempts >= MAX_LOGIN_ATTEMPTS) {
//                u.blocked = true;
//                return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error","User blocked due to too many failed login attempts"));
//            }
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Invalid credentials", "attemptsLeft", left));
//        }
//    }
//
//    /**
//     * GET /auth/qna/{username}
//     * Return a random question for the approved user.
//     */
//    @GetMapping(path = "/auth/qna/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> getRandomQuestion(@PathVariable String username) {
//        User u = users.get(username);
//        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","User not found"));
//        if (u.blocked) return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error","User is blocked"));
//
//        List<QnaEntry> list = userQuestions.get(username);
//        if (list == null || list.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","No questions for user"));
//
//        QnaEntry pick = list.get(rnd.nextInt(list.size()));
//        return ResponseEntity.ok(Map.of("question", pick.getQuestion()));
//    }
//
//    /**
//     * POST /auth/qna/verify
//     * body: { username, question, answer }
//     */
//    @PostMapping(path = "/auth/qna/verify", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> verifyAnswer(@RequestBody Map<String,String> payload) {
//        String username = payload.get("username");
//        String question = payload.get("question");
//        String answer = payload.get("answer");
//        if (username == null || question == null || answer == null) {
//            return ResponseEntity.badRequest().body(Map.of("error","username, question, answer required"));
//        }
//        User u = users.get(username);
//        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","User not found"));
//        if (u.blocked) return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error","User is blocked"));
//
//        List<QnaEntry> list = userQuestions.get(username);
//        if (list == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","No questions for user"));
//
//        for (QnaEntry q : list) {
//            if (q.getQuestion().equals(question)) {
//                if (q.getAnswer().trim().equalsIgnoreCase(answer.trim())) {
//                    return ResponseEntity.ok(Map.of("status","success"));
//                } else {
//                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("status","incorrect"));
//                }
//            }
//        }
//        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Question not found"));
//    }
//
//    /**
//     * POST /auth/block  body: { username }
//     * Prototype: mark user blocked
//     */
//    @PostMapping(path = "/auth/block", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> blockUser(@RequestBody Map<String,String> payload) {
//        String username = payload.get("username");
//        if (username == null) return ResponseEntity.badRequest().body(Map.of("error","username required"));
//        User u = users.get(username);
//        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","User not found"));
//        u.blocked = true;
//        return ResponseEntity.ok(Map.of("message","User blocked"));
//    }
//
//    // ------------------------
//    // Admin endpoints
//    // ------------------------
//
//    /**
//     * GET /admin/requests -> return array of pending request objects
//     */
//    @GetMapping(path = "/admin/requests", produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> adminRequests() {
//        List<Map<String,Object>> out = new ArrayList<>();
//        for (PendingRequest r : pendingRequests.values()) {
//            Map<String,Object> m = new HashMap<>();
//            m.put("name", r.name);
//            m.put("email", r.email);
//            m.put("contact", r.contact);
//            m.put("adharId", r.aadhaar);
//            m.put("username", r.username);
//            m.put("securityQuestions", r.securityQuestions);
//            m.put("allowedIps", r.allowedIps);
//            out.add(m);
//        }
//        return ResponseEntity.ok(out);
//    }
//
//    /**
//     * POST /admin/approve  body: { username }
//     * Move pendingRequest -> approved users + copy QnA list
//     */
//    @PostMapping(path = "/admin/approve", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> adminApprove(@RequestBody Map<String,String> payload) {
//        String username = payload.get("username");
//        if (username == null) return ResponseEntity.badRequest().body(Map.of("error","username required"));
//        PendingRequest r = pendingRequests.remove(username);
//        if (r == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Request not found"));
//
//        // create approved user
//        User u = new User(r.name, r.email, r.contact, r.aadhaar, r.username, r.password, r.allowedIps);
//        users.put(username, u);
//
//        // copy QnA into userQuestions
//        List<QnaEntry> qlist = new ArrayList<>();
//        for (Map<String,String> q : r.securityQuestions) {
//            String qu = q.get("question");
//            String an = q.get("answer");
//            if (qu != null && an != null) qlist.add(new QnaEntry(qu, an));
//        }
//        userQuestions.put(username, qlist);
//
//        return ResponseEntity.ok(Map.of("message","User approved and added"));
//    }
//
//    /**
//     * POST /admin/reject body: { username }
//     * Remove from pending list (optionally add to blocked list)
//     */
//    @PostMapping(path = "/admin/reject", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> adminReject(@RequestBody Map<String,String> payload) {
//        String username = payload.get("username");
//        if (username == null) return ResponseEntity.badRequest().body(Map.of("error","username required"));
//        PendingRequest r = pendingRequests.remove(username);
//        if (r == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Request not found"));
//        // For prototype we'll NOT add to blocked users automatically; just acknowledge rejection
//        return ResponseEntity.ok(Map.of("message","Request rejected and removed"));
//    }
//
//    /**
//     * GET /admin/allowed-users -> list of approved users with allowedIps
//     */
//    @GetMapping(path = "/admin/allowed-users", produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> adminAllowedUsers() {
//        List<Map<String,Object>> out = new ArrayList<>();
//        for (User u : users.values()) {
//            Map<String,Object> m = new HashMap<>();
//            m.put("username", u.username);
//            m.put("allowedIps", u.allowedIps);
//            out.add(m);
//        }
//        return ResponseEntity.ok(out);
//    }
//
//    /**
//     * POST /admin/remove-user body: { username }
//     */
//    @PostMapping(path = "/admin/remove-user", consumes = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> adminRemoveUser(@RequestBody Map<String,String> payload) {
//        String username = payload.get("username");
//        if (username == null) return ResponseEntity.badRequest().body(Map.of("error","username required"));
//        users.remove(username);
//        userQuestions.remove(username);
//        return ResponseEntity.ok(Map.of("message","User removed"));
//    }
//
//    /**
//     * GET /admin/blocked-users -> returns blocked usernames and blocked IPs
//     */
//    @GetMapping(path = "/admin/blocked-users", produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> adminBlockedUsers() {
//        List<Map<String,String>> out = new ArrayList<>();
//        for (User u : users.values()) {
//            if (u.blocked) {
//                out.add(Map.of("username", u.username));
//            }
//        }
//        for (String bip : blockedIps) {
//            out.add(Map.of("ip", bip));
//        }
//        return ResponseEntity.ok(out);
//    }
//
//    /**
//     * POST /admin/unblock body: { id } where id is username or ip
//     */
//    @PostMapping(path = "/admin/unblock", consumes = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> adminUnblock(@RequestBody Map<String,String> payload) {
//        String id = payload.get("id");
//        if (id == null) return ResponseEntity.badRequest().body(Map.of("error","id required"));
//        User u = users.get(id);
//        if (u != null) {
//            u.blocked = false;
//            loginFailures.remove(id);
//        }
//        blockedIps.remove(id);
//        return ResponseEntity.ok(Map.of("message","Unblocked"));
//    }
//
//    // ------------------------
//    // Optional helper: create user directly (prototype)
//    // ------------------------
//    @PostMapping(path = "/auth/user", consumes = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> addUser(@RequestBody Map<String,String> payload) {
//        String username = payload.get("username");
//        String password = payload.get("password");
//        if (username == null || password == null) return ResponseEntity.badRequest().body(Map.of("error","username/password required"));
//        if (users.containsKey(username)) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","username exists"));
//        users.put(username, new User(payload.get("fullName"), payload.get("email"), payload.get("contact"), payload.get("aadhaar"), username, password, null));
//        return ResponseEntity.ok(Map.of("message","User added"));
//    }
//}


// UPDATED CONTROLLER


/**
 * Prototype controller with:
 *  - BCrypt password hashing
 *  - /auth/mac -> returns server machine MAC (for local prototype)
 *  - /auth/check-mac -> verify username vs provided mac
 *  - registration validation
 *
 * NOTE: For local demo only. Browsers cannot fetch client MACs in general.
 */
@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/")
public class AuthAdminController {

    // ------------------------
    // Models (same as before)
    // ------------------------
    private static class PendingRequest {
        public final String name, email, contact, aadhaar, username, password;
        public final List<Map<String,String>> securityQuestions;
        public final List<String> allowedIps; // will contain MAC strings in prototype

        public PendingRequest(String name, String email, String contact, String aadhaar,
                              String username, String password,
                              List<Map<String,String>> securityQuestions, List<String> allowedIps) {
            this.name = name; this.email = email; this.contact = contact; this.aadhaar = aadhaar;
            this.username = username; this.password = password;
            this.securityQuestions = securityQuestions == null ? new ArrayList<>() : securityQuestions;
            this.allowedIps = allowedIps == null ? new ArrayList<>() : allowedIps;
        }
    }

    private static class User {
        public final String name, email, contact, aadhaar, username;
        public String passwordHash; // store BCrypt hash
        public final List<String> allowedIps = new ArrayList<>(); // will hold MACs
        public boolean blocked = false;

        public User(String name, String email, String contact, String aadhaar, String username, String passwordHash, List<String> allowedIps) {
            this.name = name; this.email = email; this.contact = contact; this.aadhaar = aadhaar;
            this.username = username; this.passwordHash = passwordHash;
            if (allowedIps != null) this.allowedIps.addAll(allowedIps);
        }
    }

    private static class QnaEntry {
        private final String question;
        private final String answer;
        public QnaEntry(String q, String a) { this.question = q; this.answer = a; }
        public String getQuestion() { return question; }
        public String getAnswer() { return answer; }
    }

    // ------------------------
    // In-memory stores
    // ------------------------
    private final Map<String, PendingRequest> pendingRequests = new ConcurrentHashMap<>();
    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, List<QnaEntry>> userQuestions = new ConcurrentHashMap<>();
    private final Map<String, AtomicInteger> loginFailures = new ConcurrentHashMap<>();
    private final int MAX_LOGIN_ATTEMPTS = 2;
    private final Set<String> blockedIps = Collections.newSetFromMap(new ConcurrentHashMap<>());

    private final Random rnd = new Random();
    private final PasswordEncoder encoder = new BCryptPasswordEncoder(); // BCrypt

    // ------------------------
    // Constructor: demo data (hash sample passwords)
    // ------------------------
    public AuthAdminController() {
        // NOTE: store password **hashes**
        users.put("Ram", new User("Ram", "Ram@example.com", "9999999999", "111122223333", "Ram",
                encoder.encode("123"), List.of("A0-11-22-33-M4-55","S3-5G-2B-33-M4-55"))); // demo MAC format

        userQuestions.put("Ram", new ArrayList<>(List.of(
                new QnaEntry("What is your favorite color?", "blue"),
                new QnaEntry("What is your pet's name?", "fluffy"),
                new QnaEntry("What city were you born in?", "delhi")
        )));

        users.put("Shyam", new User("Shyam", "Shyam@example.com", "8888888888", "444455556666", "Shyam",
                encoder.encode("123"), List.of("33-F1-22-H3-T4-55")));
        userQuestions.put("Shyam", new ArrayList<>(List.of(
                new QnaEntry("What is your best friend's name?", "charlie"),
                new QnaEntry("What is your favorite food?", "pizza"),
                new QnaEntry("What was the name of your first school?", "greenwood")
        )));

        users.put("Radha", new User("Radha", "Radha@example.com", "7777777777", "111122225555", "Radha",
                encoder.encode("123"), List.of("V9-82-42-G3-B4-A5"))); // demo MAC format

        userQuestions.put("Radha", new ArrayList<>(List.of(
                new QnaEntry("What is your favorite color?", "blue"),
                new QnaEntry("What is your pet's name?", "fluffy"),
                new QnaEntry("What city were you born in?", "delhi")
        )));
    }

    // ------------------------
    // Helpers
    // ------------------------
    private List<Map<String,String>> safeQnaList(List<Map<String,String>> in) {
        return in == null ? new ArrayList<>() : in;
    }

    // Basic server-side validation for register inputs
    private Optional<String> validateRegistration(String name, String email, String contact, String aadhaar, String username, String password, List<Map<String,String>> qna) {
        if (name == null || name.isBlank()) return Optional.of("Name required");
        if (email == null || !email.matches("^[A-Za-z0-9._%+\\-]+@[A-Za-z0-9.\\-]+\\.[A-Za-z]{2,}$")) return Optional.of("Invalid email");
        if (contact == null || !contact.matches("^\\d{10}$")) return Optional.of("Contact must be 10 digits");
        if (aadhaar == null || !aadhaar.matches("^\\d{12}$")) return Optional.of("Aadhaar must be 12 digits");
        if (username == null || !username.matches("^[A-Za-z0-9._-]{3,30}$")) return Optional.of("Invalid username (3-30 alnum/._-)");
        if (password == null || password.length() < 6) return Optional.of("Password must be at least 6 characters");
        if (qna == null || qna.size() < 3) return Optional.of("Provide 3 security questions");
        for (Map<String,String> m : qna) {
            if (m.get("question") == null || m.get("question").isBlank()) return Optional.of("Every question must have text");
            if (m.get("answer") == null || m.get("answer").isBlank()) return Optional.of("Every question must have an answer");
        }
        return Optional.empty();
    }

    // ------------------------
    // New: Return server machine MAC (prototype)
    // GET /auth/mac
    // ------------------------
    @GetMapping(path = "/auth/mac", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getServerMac(HttpServletRequest request) {
        try {
            // retrieve first non-loopback MAC
            Enumeration<java.net.NetworkInterface> interfaces = NetworkInterface.getNetworkInterfaces();
            while (interfaces.hasMoreElements()) {
                NetworkInterface nif = interfaces.nextElement();
                if (nif.isLoopback() || nif.isVirtual() || !nif.isUp()) continue;
                byte[] mac = nif.getHardwareAddress();
                if (mac == null || mac.length == 0) continue;
                // format MAC like 00-11-22-33-44-55
                StringBuilder sb = new StringBuilder();
                for (int i = 0; i < mac.length; i++) {
                    sb.append(String.format("%02X%s", mac[i], (i < mac.length - 1) ? "-" : ""));
                }
                return ResponseEntity.ok(Map.of("mac", sb.toString()));
            }
        } catch (Exception e) {
            // ignore and fall through
        }
        // fallback default MAC for prototype if none found
        return ResponseEntity.ok(Map.of("mac", "00-00-00-00-00-00"));
    }

    // ------------------------
    // POST /auth/check-mac  body: { username, mac }
    // returns 200 if mac matches any allowed mac for user
    // ------------------------
    @PostMapping(path = "/auth/check-mac", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> checkMac(@RequestBody Map<String,String> payload) {
        String username = payload.get("username");
        String mac = payload.get("mac");
        if (username == null || mac == null) return ResponseEntity.badRequest().body(Map.of("error","username and mac required"));
        User u = users.get(username);
        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","User not found"));
        if (u.blocked) return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error","User is blocked"));
        // normalize mac to uppercase with dashes
        String norm = mac.trim().toUpperCase().replace(":", "-");
        for (String m : u.allowedIps) {
            if (m == null) continue;
            if (m.trim().toUpperCase().equals(norm)) {
                return ResponseEntity.ok(Map.of("ok", true));
            }
        }
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error","MAC mismatch"));
    }

    // ------------------------
    // Registration with server-side validation and password hashing
    // POST /auth/register
    // ------------------------
    @PostMapping(path = "/auth/register", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> registerUser(@RequestBody Map<String,Object> payload) {
        String name = Objects.toString(payload.getOrDefault("name",""), "");
        String email = Objects.toString(payload.getOrDefault("email",""), "");
        String contact = Objects.toString(payload.getOrDefault("contact",""), "");
        String aad = Objects.toString(payload.getOrDefault("adharId", payload.getOrDefault("aadhaar","")), "");
        String username = Objects.toString(payload.getOrDefault("username",""), "");
        String password = Objects.toString(payload.getOrDefault("password",""), "");

        @SuppressWarnings("unchecked")
        List<Map<String,String>> qna = (List<Map<String,String>>) payload.get("securityQuestions");
        @SuppressWarnings("unchecked")
        List<String> allowedIps = (List<String>) payload.get("allowedIps"); // will contain MAC strings

        Optional<String> err = validateRegistration(name, email, contact, aad, username, password, qna);
        if (err.isPresent()) return ResponseEntity.badRequest().body(Map.of("error", err.get()));

        if (users.containsKey(username) || pendingRequests.containsKey(username)) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","username already exists or pending"));
        }

        // Hash password before storing in pending request
        String hashed = encoder.encode(password);

        PendingRequest req = new PendingRequest(name, email, contact, aad, username, hashed, safeQnaList(qna), allowedIps);
        pendingRequests.put(username, req);
        return ResponseEntity.ok(Map.of("message","Registration request submitted for admin approval"));
    }

    // ------------------------
    // Login: verify credentials (BCrypt) and block after attempts
    // POST /auth/login
    // ------------------------
    @PostMapping(path = "/auth/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> login(@RequestBody Map<String,String> payload) {
        String username = Objects.toString(payload.getOrDefault("username",""), "").trim();
        String password = Objects.toString(payload.getOrDefault("password",""), "");

        if (username.isBlank() || password.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("error","username and password required"));
        }

        User u = users.get(username);
        if (u == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Invalid credentials", "attemptsLeft", MAX_LOGIN_ATTEMPTS));
        }
        if (u.blocked) {
            return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error","User is blocked"));
        }

        // BCrypt check
        if (encoder.matches(password, u.passwordHash)) {
            loginFailures.remove(username);
            return ResponseEntity.ok(Map.of("message","Login successful"));
        } else {
            AtomicInteger cur = loginFailures.computeIfAbsent(username, k -> new AtomicInteger(0));
            int attempts = cur.incrementAndGet();
            int left = Math.max(0, MAX_LOGIN_ATTEMPTS - attempts);
            if (attempts >= MAX_LOGIN_ATTEMPTS) {
                u.blocked = true;
                return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error","User blocked due to too many failed login attempts"));
            }
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error","Invalid credentials", "attemptsLeft", left));
        }
    }

    // ------------------------
    // The rest of your endpoints remain the same (qna, verify, admin approve/reject, etc.)
    // Note: when approving, copy hashed password from PendingRequest into User.passwordHash
    // ------------------------

    @GetMapping(path = "/auth/qna/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> getRandomQuestion(@PathVariable String username) {
        User u = users.get(username);
        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","User not found"));
        if (u.blocked) return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error","User is blocked"));
        List<QnaEntry> list = userQuestions.get(username);
        if (list == null || list.isEmpty()) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","No questions for user"));
        QnaEntry pick = list.get(rnd.nextInt(list.size()));
        return ResponseEntity.ok(Map.of("question", pick.getQuestion()));
    }

    @PostMapping(path = "/auth/qna/verify", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> verifyAnswer(@RequestBody Map<String,String> payload) {
        String username = payload.get("username");
        String question = payload.get("question");
        String answer = payload.get("answer");
        if (username == null || question == null || answer == null) {
            return ResponseEntity.badRequest().body(Map.of("error","username, question, answer required"));
        }
        User u = users.get(username);
        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","User not found"));
        if (u.blocked) return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error","User is blocked"));
        List<QnaEntry> list = userQuestions.get(username);
        if (list == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","No questions for user"));
        for (QnaEntry q : list) {
            if (q.getQuestion().equals(question)) {
                if (q.getAnswer().trim().equalsIgnoreCase(answer.trim())) {
                    return ResponseEntity.ok(Map.of("status","success"));
                } else {
                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("status","incorrect"));
                }
            }
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Question not found"));
    }

    @PostMapping(path = "/auth/block", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> blockUser(@RequestBody Map<String,String> payload) {
        String username = payload.get("username");
        if (username == null) return ResponseEntity.badRequest().body(Map.of("error","username required"));
        User u = users.get(username);
        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","User not found"));
        u.blocked = true;
        return ResponseEntity.ok(Map.of("message","User blocked"));
    }

    // --- admin endpoints (approve must copy hashed password from pending request)
    @GetMapping(path = "/admin/requests", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> adminRequests() {
        List<Map<String,Object>> out = new ArrayList<>();
        for (PendingRequest r : pendingRequests.values()) {
            Map<String,Object> m = new HashMap<>();
            m.put("name", r.name);
            m.put("email", r.email);
            m.put("contact", r.contact);
            m.put("adharId", r.aadhaar);
            m.put("username", r.username);
            m.put("securityQuestions", r.securityQuestions);
            m.put("allowedIps", r.allowedIps);
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }

    @PostMapping(path = "/admin/approve", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> adminApprove(@RequestBody Map<String,String> payload) {
        String username = payload.get("username");
        if (username == null) return ResponseEntity.badRequest().body(Map.of("error","username required"));
        PendingRequest r = pendingRequests.remove(username);
        if (r == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Request not found"));

        // NOTE: r.password already stored as hashed string (we hashed at registration)
        User u = new User(r.name, r.email, r.contact, r.aadhaar, r.username, r.password, r.allowedIps);
        users.put(username, u);

        List<QnaEntry> qlist = new ArrayList<>();
        for (Map<String,String> q : r.securityQuestions) {
            String qu = q.get("question");
            String an = q.get("answer");
            if (qu != null && an != null) qlist.add(new QnaEntry(qu, an));
        }
        userQuestions.put(username, qlist);
        return ResponseEntity.ok(Map.of("message","User approved and added"));
    }

    @PostMapping(path = "/admin/reject", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> adminReject(@RequestBody Map<String,String> payload) {
        String username = payload.get("username");
        if (username == null) return ResponseEntity.badRequest().body(Map.of("error","username required"));
        PendingRequest r = pendingRequests.remove(username);
        if (r == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","Request not found"));
        return ResponseEntity.ok(Map.of("message","Request rejected and removed"));
    }

    @GetMapping(path = "/admin/allowed-users", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> adminAllowedUsers() {
        List<Map<String,Object>> out = new ArrayList<>();
        for (User u : users.values()) {
            Map<String,Object> m = new HashMap<>();
            m.put("username", u.username);
            m.put("allowedIps", u.allowedIps);
            out.add(m);
        }
        return ResponseEntity.ok(out);
    }

    @PostMapping(path = "/admin/remove-user", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> adminRemoveUser(@RequestBody Map<String,String> payload) {
        String username = payload.get("username");
        if (username == null) return ResponseEntity.badRequest().body(Map.of("error","username required"));
        users.remove(username);
        userQuestions.remove(username);
        return ResponseEntity.ok(Map.of("message","User removed"));
    }

    @GetMapping(path = "/admin/blocked-users", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> adminBlockedUsers() {
        List<Map<String,String>> out = new ArrayList<>();
        for (User u : users.values()) {
            if (u.blocked) out.add(Map.of("username", u.username));
        }
        for (String bip : blockedIps) { out.add(Map.of("ip", bip)); }
        return ResponseEntity.ok(out);
    }

    @PostMapping(path = "/admin/unblock", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> adminUnblock(@RequestBody Map<String,String> payload) {
        String id = payload.get("id");
        if (id == null) return ResponseEntity.badRequest().body(Map.of("error","id required"));
        User u = users.get(id);
        if (u != null) {
            u.blocked = false;
            loginFailures.remove(id);
        }
        blockedIps.remove(id);
        return ResponseEntity.ok(Map.of("message","Unblocked"));
    }

    // Optional helper: add user directly (hash password)
    @PostMapping(path = "/auth/user", consumes = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<?> addUser(@RequestBody Map<String,String> payload) {
        String username = payload.get("username");
        String password = payload.get("password");
        if (username == null || password == null) return ResponseEntity.badRequest().body(Map.of("error","username/password required"));
        if (users.containsKey(username)) return ResponseEntity.status(HttpStatus.CONFLICT).body(Map.of("error","username exists"));
        users.put(username, new User(payload.get("fullName"), payload.get("email"), payload.get("contact"), payload.get("aadhaar"), username, encoder.encode(password), null));
        return ResponseEntity.ok(Map.of("message","User added"));
    }
}