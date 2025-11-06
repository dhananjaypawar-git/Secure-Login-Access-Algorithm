package com.BtechProject.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "blockedips")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class BlockedIp {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")   // maps to table column "id"
    private Integer id;

    @Column(name = "Bip")
    private String bip;
}
