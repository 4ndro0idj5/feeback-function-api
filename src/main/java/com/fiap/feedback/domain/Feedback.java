package com.fiap.feedback.domain;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class Feedback extends PanacheEntity {

    public String aluno;
    public Integer nota;
    public String comentario;
    public boolean urgente;
}
