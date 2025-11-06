package com.BtechProject.service;


import com.BtechProject.model.Qna;
import com.BtechProject.repo.QnaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class QnaService {

    @Autowired
    private final QnaRepository qnaRepository;
    private final Random rnd = new Random();

    /**
     * Return a random Qna row (id + question + answer). Caller should not expose 'answer'.
     */
    @Transactional(readOnly = true)
    public Optional<Qna> getRandomQuestion() {
        List<Qna> all = qnaRepository.findAll();
        if (all.isEmpty()) return Optional.empty();
        int idx = rnd.nextInt(all.size());
        return Optional.of(all.get(idx));
    }

    @Transactional(readOnly = true)
    public Optional<Qna> getById(String username) {
        if (username == null) return Optional.empty();
        return qnaRepository.findById(username);
    }

    /**
     * Verify the provided answer for questionId.
     * Comparison: trimmed, case-insensitive.
     */
    @Transactional(readOnly = true)
    public boolean verifyAnswer(String questionId, String providedAnswer) {
        if (questionId == null || providedAnswer == null) return false;
        return qnaRepository.findById(questionId)
                .map(q -> {
                    String expected = q.getAnswer() == null ? "" : q.getAnswer().trim();
                    String provided = providedAnswer.trim();
                    return expected.equalsIgnoreCase(provided);
                })
                .orElse(false);
    }

    @Transactional
    public Qna createQna(String question, String answer) {
        if (question == null) question = "";
        if (answer == null) answer = "";
        Qna q = Qna.builder()
                .question(question)
                .answer(answer)
                .build();
        return qnaRepository.save(q);
    }

    @Transactional
    public boolean deleteById(String id) {
        if (id == null) return false;
        if (!qnaRepository.existsById(id)) return false;
        qnaRepository.deleteById(id);
        return true;
    }

    @Transactional(readOnly = true)
    public List<Qna> getAll() {
        return qnaRepository.findAll();
    }
}
