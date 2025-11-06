package com.BtechProject.model;


import jakarta.persistence.*;
import lombok.Data;
import org.springframework.stereotype.Component;

@Data
@Entity
@Table(name="allowedips")
public class Allowedips {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;
    @Column(name="username")
    private String username;
    @Column(name="ip1")
    private String ip1;
    @Column(name="ip2")
    private String ip2;
    @Column(name="ip3")
    private String ip3;

}
