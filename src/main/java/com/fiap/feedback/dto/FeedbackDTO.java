package com.fiap.feedback.dto;

import java.time.LocalDateTime;

public record FeedbackDTO(
        String aluno,
        String comentario,
        LocalDateTime criadoEm
) {
}