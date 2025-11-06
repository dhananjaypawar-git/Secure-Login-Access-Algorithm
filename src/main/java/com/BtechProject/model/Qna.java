package com.BtechProject.model;


import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "QnA")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Qna {



    @Id
    @Column(name="username")
    private String username;

    @Column(name="question")
    private String question;

    // NOTE: plain text for demo only
    @Column(nullable = false, length = 1000)
    private String answer;
}
