package com.BtechProject.controller;

import com.BtechProject.QnaEntry;
import com.BtechProject.model.Qna;

import com.BtechProject.repo.QnaRepository;
import com.BtechProject.service.AuthService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
//@RequestMapping("/auth") // kept under /auth for compatibility with your frontend
@CrossOrigin(origins = "*") // dev only; tighten in production
public class QnaController {
//    @Autowired
//    private final QnaRepository qnaRepository;
//    @Autowired
//    private final AuthService authService; // optional; used if you want to check/block users

    /* ------------------------
       Public (frontend) APIs
       - Compatibility endpoints kept at /auth/question and /auth/answer
       - New QnA endpoints under /auth/qna/*
       ------------------------ */

    /**
     * Compatibility: return a random question (id + question)
     * GET /auth/question
     * //
     */
//    @GetMapping("/question")
//    public ResponseEntity<?> getRandomQuestionCompat() {
//        return getRandomQuestionInternal();
//    }
//
//    /**
//     * Compatibility: verify answer by questionId
//     * POST /auth/answer
//     * Body: { "username": "...", "questionId": 5, "answer": "..." }
//     */
//    @PostMapping("/answer")
//    public ResponseEntity<?> verifyAnswerCompat(@RequestBody VerifyRequest req) {
//        return verifyAnswerInternal(req);
//    }
//
//    /* ------------------------
//       Dedicated QnA endpoints
//       ------------------------ */
//
//    /**
//     * GET /auth/qna/random
//     * Returns: { id: <long>, question: "<text>" }
//     */
//    @GetMapping("/qna/random")
//    public ResponseEntity<?> getRandomQuestion() {
//        return getRandomQuestionInternal();
//    }
//
//    /**
//     * GET /auth/qna/{id}
//     * Returns the question (without answer).
//     */
//    @GetMapping("/qna/{username}")
//    public ResponseEntity<?> getById(@PathVariable("username") String username) {
//        Optional<Qna> q = qnaRepository.findById(username);
//        if (q.isEmpty()) {
//            return ResponseEntity.status(404).body(Map.of("error", "Question not found"));
//        }
//        Qna qna = q.get();
//        return ResponseEntity.ok(Map.of("question", qna.getQuestion()));
//    }
//
//    /**
//     * POST /auth/qna/verify
//     * Body: { "username":"...", "questionId": 5, "answer":"..." }
//     * Returns 200 if correct, 401 if incorrect.
//     */
//    @PostMapping("/qna/verify")
//    public ResponseEntity<?> verifyAnswer(@RequestBody VerifyRequest req) {
//        return verifyAnswerInternal(req);
//    }
//
//    /**
//     * POST /auth/qna
//     * Create a new QnA entry (admin/test endpoint).
//     * Body: { "question":"...", "answer":"..." }
//     * Returns 201 with Location header.
//     */
//    @PostMapping("/qna")
//    public ResponseEntity<?> createQna(@RequestBody CreateQnaRequest req) {
//        if (req == null || req.getQuestion() == null || req.getAnswer() == null) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Missing question or answer"));
//        }
//
//        Qna q = Qna.builder()
//                .question(req.getQuestion())
//                .answer(req.getAnswer())
//                .build();
//
//        Qna saved = qnaRepository.save(q);
//        URI location = URI.create(String.format("/auth/qna/%d"));
//        return ResponseEntity.created(location).body(Map.of( "question", saved.getQuestion()));
//    }
//
//
//    /* ------------------------
//       Internal helpers
//       ------------------------ */
//
//    // pick a random question (internal shared logic)
//    private ResponseEntity<?> getRandomQuestionInternal() {
//        List<Qna> all = qnaRepository.findAll();
//        if (all.isEmpty()) {
//            return ResponseEntity.status(404).body(Map.of("error", "No questions available"));
//        }
//        // simple random pick
//        int idx = new Random().nextInt(all.size());
//        Qna qna = all.get(idx);
//        return ResponseEntity.ok(Map.of("question", qna.getQuestion()));
//    }
//
//    // internal verify implementation (used by both /answer and /qna/verify)
//    private ResponseEntity<?> verifyAnswerInternal(VerifyRequest req) {
//        if (req == null || req.getUsername() == null || req.getAnswer() == null) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Missing fields"));
//        }
//
//        Optional<Qna> qOpt = qnaRepository.findById(req.getUsername());
//        if (qOpt.isEmpty()) {
//            return ResponseEntity.status(404).body(Map.of("error", "Question not found"));
//        }
//        Qna q = qOpt.get();
//
//        // Simple comparison (case-insensitive, trimmed)
//        String expected = Optional.ofNullable(q.getAnswer()).orElse("").trim();
//        String provided = req.getAnswer().trim();
//
//        boolean ok = expected.equalsIgnoreCase(provided);
//
//        if (ok) {
//            return ResponseEntity.ok(Map.of("message", "Answer correct"));
//        } else {
//            // Optionally: if too many attempts tracked on frontend, frontend calls /auth/block
//            // Or you could call authService.blockUser(req.getUsername()) here in certain conditions.
//            return ResponseEntity.status(401).body(Map.of("error", "Incorrect answer"));
//        }
//    }
//
//    /* ------------------------
//       DTOs
//       ------------------------ */
//    @Data
//    static class VerifyRequest {
//        private String username;
//        private String question;
//        private String answer;
//    }
//
//    @Data
//    static class CreateQnaRequest {
//        private String question;
//        private String answer;
//    }


    // username -> list of QnaEntry (up to 3)












//    private final Map<String, List<QnaEntry>> userQuestions = new ConcurrentHashMap<>();
//    private final Random random = new Random();
//
//    public QnaController() {
//        // Demo users
//        userQuestions.put("alice", new ArrayList<>(List.of(
//                new QnaEntry("What is your favorite color?", "blue"),
//                new QnaEntry("What is your pet's name?", "fluffy"),
//                new QnaEntry("What city were you born in?", "delhi")
//        )));
//
//        userQuestions.put("bob", new ArrayList<>(List.of(
//                new QnaEntry("What is your best friend's name?", "charlie"),
//                new QnaEntry("What is your favorite food?", "pizza"),
//                new QnaEntry("What was the name of your first school?", "greenwood")
//        )));
//    }
//
//    // GET /auth/qna/{username} -> random question from that user
//    @GetMapping("/qna/{username}")
//    public ResponseEntity<?> getRandomQuestion(@PathVariable String username) {
//        List<QnaEntry> list = userQuestions.get(username);
//        if (list == null || list.isEmpty()) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                    .body(Map.of("error", "No questions for user"));
//        }
//        QnaEntry pick = list.get(random.nextInt(list.size()));
//        return ResponseEntity.ok(Map.of("question", pick.getQuestion()));
//    }
//
//    // POST /auth/qna/{username} -> add a new QnA (max 3)
//    @PostMapping("/qna/{username}")
//    public ResponseEntity<?> addQuestion(@PathVariable String username,
//                                         @RequestBody Map<String, String> payload) {
//        String question = payload.get("question");
//        String answer = payload.get("answer");
//        if (question == null || answer == null || question.isBlank() || answer.isBlank()) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Both question and answer required"));
//        }
//
//        userQuestions.putIfAbsent(username, new ArrayList<>());
//        List<QnaEntry> list = userQuestions.get(username);
//        if (list.size() >= 3) {
//            return ResponseEntity.badRequest().body(Map.of("error", "Max 3 questions allowed"));
//        }
//
//        list.add(new QnaEntry(question, answer));
//        return ResponseEntity.ok(Map.of("message", "Question added"));
//    }
//
//    // POST /auth/qna/verify -> verify submitted answer
//    @PostMapping("/qna/verify")
//    public ResponseEntity<?> verifyAnswer(@RequestBody Map<String, String> payload) {
//        String username = payload.get("username");
//        String question = payload.get("question");
//        String answer = payload.get("answer");
//
//        if (username == null || question == null || answer == null) {
//            return ResponseEntity.badRequest()
//                    .body(Map.of("error", "username, question, answer required"));
//        }
//
//        List<QnaEntry> list = userQuestions.get(username);
//        if (list == null) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                    .body(Map.of("error", "No questions for user"));
//        }
//
//        for (QnaEntry q : list) {
//            if (q.getQuestion().equals(question)) {
//                if (q.getAnswer().equalsIgnoreCase(answer.trim())) {
//                    return ResponseEntity.ok(Map.of("status", "success"));
//                } else {
//                    return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                            .body(Map.of("status", "incorrect"));
//                }
//            }
//        }
//
//        return ResponseEntity.status(HttpStatus.NOT_FOUND)
//                .body(Map.of("error", "Question not found"));
//    }
//
//    // Dummy endpoint for blocking user
//    @PostMapping("/block")
//    public ResponseEntity<?> blockUser(@RequestBody Map<String, String> payload) {
//        String username = payload.get("username");
//        return ResponseEntity.ok(Map.of("message", username + " blocked (demo only)"));
//    }
//
//
//    // Inner class to store QnA
//    private static class QnaEntry {
//        private final String question;
//        private final String answer;
//
//        public QnaEntry(String question, String answer) {
//            this.question = question;
//            this.answer = answer;
//        }
//        public String getQuestion() { return question; }
//        public String getAnswer() { return answer; }
//    }

}