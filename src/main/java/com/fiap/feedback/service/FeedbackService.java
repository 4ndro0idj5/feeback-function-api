package com.fiap.feedback.service;

import com.fiap.feedback.domain.Feedback;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class FeedbackService {


    @Transactional
    public Feedback salvar(Feedback feedback) {

        feedback.persist();
        return feedback;

    }
}

