package com.BtechProject.repo;




import com.BtechProject.model.Qna;
import org.springframework.data.jpa.repository.JpaRepository;


public interface QnaRepository extends JpaRepository<Qna, String> {
//    Optional<Qna> getQuestionByUsername(String username);
    // nothing extra needed for now
}
