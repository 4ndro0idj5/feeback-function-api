package com.fiap.feedback.function;

import com.fiap.feedback.domain.Feedback;
import com.fiap.feedback.service.FeedbackService;
import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;
import jakarta.inject.Inject;

import java.util.Optional;

public class FeedbackFunction {

    @Inject
    FeedbackService service;

    @FunctionName("feedback")
    public HttpResponseMessage run(
            @HttpTrigger(
                    name = "req",
                    methods = {HttpMethod.POST},
                    authLevel = AuthorizationLevel.ANONYMOUS
            )
            HttpRequestMessage<Optional<Feedback>> request,
            ExecutionContext context
    ) {

        Feedback feedback = request.getBody().orElse(null);

        if (feedback == null) {
            return request.createResponseBuilder(HttpStatus.BAD_REQUEST)
                    .body("Payload inválido")
                    .build();
        }

        service.processar(feedback);

        return request.createResponseBuilder(HttpStatus.OK)
                .body("Feedback recebido")
                .build();
    }
}
