package com.fiap.feedback.service;

import com.fiap.feedback.domain.Feedback;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class FeedbackService {

    @Transactional
    public void processar(Feedback feedback) {

        feedback.persist();

        System.out.println("🚨 Feedback persistido no banco de dados!");

    }
}
