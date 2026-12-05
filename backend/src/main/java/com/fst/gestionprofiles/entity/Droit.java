package com.fst.gestionprofiles.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "droits")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Droit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String nom;

    private String description;
}
