package com.BtechProject.model;

import jakarta.persistence.*;
import lombok.*;

//import javax.persistence.*;
@Entity
@Table(name = "UsernameAndPass")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UsernameAndPass {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Integer userId;

    @Column(name="username",unique = true, nullable = false, length = 50)
    private String username;

    @Column(name="password",nullable = false, length = 255)
    private String password;  // 👉 store as BCrypt hash in production
}
