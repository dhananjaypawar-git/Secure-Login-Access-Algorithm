package com.BtechProject.controller;

import com.BtechProject.model.UsernameAndPass;
import com.BtechProject.service.AuthService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;


@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
//public class AuthController {
//
//    @Autowired
//    private AuthService authService;
//
//    // POST /auth/login
////    @PostMapping("/login")
////    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
////        Optional<UsernameAndPass> user = authService.authenticate(req.getUsername(), req.getPassword());
////        System.out.println(req.username+" "+req.password);
////        if (user.isEmpty()) {
////            return ResponseEntity.status(401).body("Invalid username or password");
////        }
////
////        // ✅ Credentials matched → now frontend can continue to next step (IP verification)
////        return ResponseEntity.ok(Map.of("message", "Login successful", "username", user.get().getUsername()));
////    }
//
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody LoginRequest req) {
//        boolean valid = authService.matchUsernameAndPassword(req.getUsername(), req.getPassword());
//
//        if (!valid) {
//            return ResponseEntity.status(401).body("Invalid username or password");
//        }
//
//        return ResponseEntity.ok(Map.of("message", "Login successful", "username", req.getUsername()));
//    }
//
////    @GetMapping("/")
////    public List<UsernameAndPass> UP(){
////        return authService.getUP();
////    }
//
//    @Data
//    static class LoginRequest {
//        private String username;
//        private String password;
//    }
//}
public class AuthController {

    // Basic user record for prototype
//    private static class User {
//        String fullName;
//        String email;
//        String contact;
//        String aadhaar;
//        String username;
//        String password; // plaintext for prototype ONLY
//        boolean blocked = false;
//
//        User(String fullName, String email, String contact, String aadhaar, String username, String password) {
//            this.fullName = fullName;
//            this.email = email;
//            this.contact = contact;
//            this.aadhaar = aadhaar;
//            this.username = username;
//            this.password = password;
//        }
//    }
//
//    // Simple QnA pair
//    private static class QnaEntry {
//        private final String question;
//        private final String answer;
//        public QnaEntry(String q, String a) { this.question = q; this.answer = a; }
//        public String getQuestion() { return question; }
//        public String getAnswer() { return answer; }
//    }
//
//    // In-memory stores (prototype)
//    private final Map<String, User> users = new ConcurrentHashMap<>();
//    private final Map<String, List<QnaEntry>> userQuestions = new ConcurrentHashMap<>();
//
//    // Track login failed attempts (to block after 2 attempts)
//    private final Map<String, AtomicInteger> loginFailures = new ConcurrentHashMap<>();
//    private final int MAX_LOGIN_ATTEMPTS = 2;
//
//    private final Random rnd = new Random();
//
//    public AuthController() {
//        // --- demo users (username,password) ---
//        users.put("alice", new User("Alice A", "alice@example.com", "9999999999", "111122223333", "alice", "123"));
//        users.put("bob",   new User("Bob B",   "bob@example.com",   "8888888888", "444455556666", "bob",   "123"));
//
//        // --- demo questions (3 per user) ---
//        userQuestions.put("alice", new ArrayList<>(List.of(
//                new QnaEntry("What is your favorite color?", "blue"),
//                new QnaEntry("What is your pet's name?", "fluffy"),
//                new QnaEntry("What city were you born in?", "delhi")
//        )));
//        userQuestions.put("bob", new ArrayList<>(List.of(
//                new QnaEntry("What is your best friend's name?", "charlie"),
//                new QnaEntry("What is your favorite food?", "pizza"),
//                new QnaEntry("What was the name of your first school?", "greenwood")
//        )));
//    }
//
//    // --------------------------
//    // LOGIN - checks credentials
//    // --------------------------
//    // POST /auth/login
//    // Request JSON: { "username":"alice", "password":"alice123" }
//    // Responses:
//    //  200 OK  -> { "message":"Login successful" }
//    //  401     -> { "error":"Invalid credentials", "attemptsLeft":1 }
//    //  423     -> { "error":"User blocked" }
//    @PostMapping(value = "/login", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> login(@RequestBody Map<String,String> payload) {
//        String username = Optional.ofNullable(payload.get("username")).orElse("").trim();
//        String password = Optional.ofNullable(payload.get("password")).orElse("");
//
//        if (username.isEmpty() || password.isEmpty()) {
//            return ResponseEntity.badRequest().body(Map.of("error", "username and password required"));
//        }
//
//        User u = users.get(username);
//        if (u == null) {
//            // Do not leak which usernames exist in production; for prototype we return 401 plainly.
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials", "attemptsLeft", MAX_LOGIN_ATTEMPTS));
//        }
//
//        if (u.blocked) {
//            return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error", "User is blocked"));
//        }
//
//        if (u.password.equals(password)) {
//            // success - reset failure counter
//            loginFailures.remove(username);
//            return ResponseEntity.ok(Map.of("message", "Login successful"));
//        } else {
//            // increment failure
//            AtomicInteger cur = loginFailures.computeIfAbsent(username, k -> new AtomicInteger(0));
//            int attempts = cur.incrementAndGet();
//            int attemptsLeft = Math.max(0, MAX_LOGIN_ATTEMPTS - attempts);
//            if (attempts >= MAX_LOGIN_ATTEMPTS) {
//                // block user
//                u.blocked = true;
//                return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error", "User blocked due to too many failed login attempts"));
//            }
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Invalid credentials", "attemptsLeft", attemptsLeft));
//        }
//    }
//
//    // --------------------------
//    // GET random question for the given username
//    // --------------------------
//    // GET /auth/qna/{username} -> { "question": "..." }
//    @GetMapping(value = "/qna/{username}", produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> getRandomQuestion(@PathVariable String username) {
//        // check user exists and not blocked
//        User u = users.get(username);
//        if (u == null) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
//        }
//        if (u.blocked) {
//            return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error", "User is blocked"));
//        }
//
//        List<QnaEntry> list = userQuestions.get(username);
//        if (list == null || list.isEmpty()) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "No questions for user"));
//        }
//        QnaEntry pick = list.get(rnd.nextInt(list.size()));
//        return ResponseEntity.ok(Map.of("question", pick.getQuestion()));
//    }
//
//    // --------------------------
//    // Add a QnA for a user (max 3)
//    // --------------------------
//    // POST /auth/qna/{username}   body: {question, answer}
//    @PostMapping(value = "/qna/{username}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> addQuestion(@PathVariable String username, @RequestBody Map<String,String> payload) {
//        String question = payload.get("question");
//        String answer = payload.get("answer");
//        if (question == null || answer == null || question.isBlank() || answer.isBlank()) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Both question and answer required"));
//        }
//        userQuestions.putIfAbsent(username, new ArrayList<>());
//        List<QnaEntry> list = userQuestions.get(username);
//        if (list.size() >= 3) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Max 3 questions allowed"));
//        }
//        list.add(new QnaEntry(question, answer));
//        return ResponseEntity.ok(Map.of("message", "Question added"));
//    }
//
//    // --------------------------
//    // Verify answer for user+question
//    // --------------------------
//    // POST /auth/qna/verify  body: {username, question, answer}
//    // -> 200 {status:success}   OR 401 {status:incorrect}  OR 404/423
//    @PostMapping(value = "/qna/verify", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> verifyAnswer(@RequestBody Map<String,String> payload) {
//        String username = payload.get("username");
//        String question = payload.get("question");
//        String answer = payload.get("answer");
//        if (username == null || question == null || answer == null) {
//            return ResponseEntity.badRequest().body(Map.of("error", "username, question, answer required"));
//        }
//        User u = users.get(username);
//        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "User not found"));
//        if (u.blocked) return ResponseEntity.status(HttpStatus.LOCKED).body(Map.of("error", "User is blocked"));
//
//        List<QnaEntry> list = userQuestions.get(username);
//        if (list == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "No questions for user"));
//
//        for (QnaEntry q : list) {
//            if (q.getQuestion().equals(question)) {
//                if (q.getAnswer().trim().equalsIgnoreCase(answer.trim())) {
//                    return ResponseEntity.ok(Map.of("status", "success"));
//                } else {
//                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("status", "incorrect"));
//                }
//            }
//        }
//        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Question not found"));
//    }
//
//    // --------------------------
//    // Block user (frontend calls when needed) - prototype stub
//    // POST /auth/block { username }
//    // --------------------------
//    @PostMapping(value = "/block", consumes = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> blockUser(@RequestBody Map<String,String> payload) {
//        String username = payload.get("username");
//        if (username == null) return ResponseEntity.badRequest().body(Map.of("error","username required"));
//        User u = users.get(username);
//        if (u == null) return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error","user not found"));
//        u.blocked = true;
//        return ResponseEntity.ok(Map.of("message", "User blocked (prototype)"));
//    }
//
//    // --------------------------
//    // Optional: Add user endpoint (for prototype convenience)
//    // POST /auth/user  body: {fullName,email,contact,aadhaar,username,password}
//    // --------------------------
//    @PostMapping(value = "/user", consumes = MediaType.APPLICATION_JSON_VALUE)
//    public ResponseEntity<?> addUser(@RequestBody Map<String,String> payload) {
//        String fullName = payload.get("fullName");
//        String email = payload.get("email");
//        String contact = payload.get("contact");
//        String aadhaar = payload.get("aadhaar");
//        String username = payload.get("username");
//        String password = payload.get("password");
//        if (username == null || password == null || username.isBlank() || password.isBlank()) {
//            return ResponseEntity.badRequest().body(Map.of("error","username and password required"));
//        }
//        if (users.containsKey(username)) {
//            return ResponseEntity.badRequest().body(Map.of("error","username already exists"));
//        }
//        users.put(username, new User(fullName, email, contact, aadhaar, username, password));
//        return ResponseEntity.ok(Map.of("message","User added"));
//    }
}
