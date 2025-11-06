package com.BtechProject.model;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "Recived_Request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecivedRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "Name")
    private String name;

    @Column(name = "Email")
    private String email;

    @Column(name = "Contact")
    private String contact;

    @Column(name = "Aadhaar")
    private String aadhaar;

    @Column(name = "Username")
    private String username;

    @Column(name = "Allowed IPs")
    private String allowedIps;
}

