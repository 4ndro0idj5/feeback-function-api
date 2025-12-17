package com.fiap.feedback.function;

import com.fiap.feedback.domain.Feedback;
import com.fiap.feedback.service.FeedbackService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;
import jakarta.inject.Inject;

import java.util.Optional;

public class FeedbackFunction {

    @Inject
    FeedbackService service;

    private final ObjectMapper mapper = new ObjectMapper();

    @FunctionName("feedback")
    public HttpResponseMessage run(
            @HttpTrigger(
                    name = "req",
                    methods = {HttpMethod.POST},
                    authLevel = AuthorizationLevel.ANONYMOUS
            )
            HttpRequestMessage<Optional<Feedback>> request,

            @QueueOutput(
                    name = "outputQueue",
                    queueName = "feedback-urgente",
                    connection = "AzureWebJobsStorage"
            )
            OutputBinding<String> output,

            final ExecutionContext context
    ) {

        Feedback feedback = request.getBody().orElse(null);

        if (feedback == null) {
            return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                    .body("Payload inválido")
                    .build();
        }

        try {
            // 1️⃣ Persiste no banco
            Feedback salvo = service.salvar(feedback);
            context.getLogger().info("💾 Feedback salvo para o aluno: " + salvo.getAluno());

            // 2️⃣ Se for urgente, envia para a fila
            if (salvo.isUrgente()) {
                output.setValue(mapper.writeValueAsString(salvo));
                context.getLogger().info("🚨 Feedback urgente enviado para fila (aluno: " + salvo.getAluno() + ")");
            }

        } catch (Exception e) {
            context.getLogger().severe("❌ Erro ao processar feedback: " + e.getMessage());
            e.printStackTrace();
            return request.createResponseBuilder(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Erro ao processar feedback")
                    .build();
        }

        return request.createResponseBuilder(HttpStatus.OK)
                .body("Feedback recebido")
                .build();
    }
}

