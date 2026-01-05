package com.fiap.feedback.dto;

public record FeedbackInputDTO(
        String aluno,
        Integer nota,
        String comentario,
        boolean urgente
) {}