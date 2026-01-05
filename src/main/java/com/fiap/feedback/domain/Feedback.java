package com.fiap.feedback.domain;

import io.quarkus.hibernate.orm.panache.PanacheEntity;

import jakarta.persistence.Entity;
import jakarta.persistence.PrePersist;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;


@Entity
@Getter
@Setter
public class Feedback extends PanacheEntity {

    private String aluno;
    private Integer nota;
    private String comentario;
    private  boolean urgente;
    private LocalDateTime criadoEm;

    @PrePersist
    void onCreate() {
        this.criadoEm = LocalDateTime.now();
    }
}
