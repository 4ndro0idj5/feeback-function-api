package com.fiap.feedback.service;

import com.fiap.feedback.domain.Feedback;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class FeedbackService {


    @Transactional
    public Feedback salvar(Feedback feedback) {

        // 1️⃣ Persiste no banco
        feedback.persist();
        System.out.println("💾 Feedback salvo para o aluno: " + feedback.getAluno());
        return feedback;

    }
}

