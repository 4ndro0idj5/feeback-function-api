package com.fiap.feedback.function;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fiap.feedback.domain.Feedback;
import com.fiap.feedback.dto.FeedbackDTO;
import com.fiap.feedback.dto.FeedbackInputDTO;
import com.fiap.feedback.service.FeedbackService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;
import jakarta.inject.Inject;



public class FeedbackFunction {

    @Inject
    FeedbackService service;

    private final ObjectMapper mapper = new ObjectMapper()
            .findAndRegisterModules();

    @FunctionName("feedback")
    public HttpResponseMessage run(
            @HttpTrigger(
                    name = "req",
                    methods = {HttpMethod.POST},
                    authLevel = AuthorizationLevel.ANONYMOUS
            )
            HttpRequestMessage<String> request,

            @QueueOutput(
                    name = "outputQueue",
                    queueName = "feedback-urgente",
                    connection = "AzureWebJobsStorage"
            )
            OutputBinding<String> output,

            final ExecutionContext context
    ) throws JsonProcessingException {

        FeedbackInputDTO input =
                mapper.readValue(request.getBody(), FeedbackInputDTO.class);

        Feedback feedback = new Feedback();
        feedback.setAluno(input.aluno());
        feedback.setNota(input.nota());
        feedback.setComentario(input.comentario());
        feedback.setUrgente(input.urgente());


        try {
            // 1️⃣ Persiste no banco
            Feedback salvo = service.salvar(feedback);
            context.getLogger().info(
                    "💾 Feedback salvo para o aluno: "
                            + salvo.getAluno()
                            + " em "
                            + salvo.getCriadoEm()
            );



            if (salvo.isUrgente()) {

                FeedbackDTO event =
                        new FeedbackDTO(
                                salvo.getAluno(),
                                salvo.getComentario(),
                                salvo.getCriadoEm()
                        );

                output.setValue(mapper.writeValueAsString(event));

                context.getLogger().info(
                        "🚨 Evento de feedback urgente publicado (aluno: " + salvo.getAluno() + ")"
                );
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
