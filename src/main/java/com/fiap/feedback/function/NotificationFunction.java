package com.fiap.feedback.function;

import com.azure.communication.email.*;
import com.azure.communication.email.models.*;
import com.azure.core.util.polling.PollResponse;
import com.azure.core.util.polling.SyncPoller;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fiap.feedback.dto.FeedbackDTO;
import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;

import java.time.format.DateTimeFormatter;

public class NotificationFunction {

    private final ObjectMapper mapper = new ObjectMapper()
            .registerModule(new JavaTimeModule())
            .configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);


    private static final String CONNECTION_STRING =
            System.getenv("ACS_CONNECTION_STRING");

    private static final String SENDER =
            System.getenv("EMAIL_SENDER");

    private static final String DESTINATARIO =
            System.getenv("EMAIL_TO");

    @FunctionName("notification")
    public void run(
            @QueueTrigger(
                    name = "msg",
                    queueName = "feedback-urgente",
                    connection = "AzureWebJobsStorage"
            )
            String message,
            final ExecutionContext context
    ) {

        try {

            FeedbackDTO dto =
                    mapper.readValue(message, FeedbackDTO.class);

            context.getLogger().info("📨 Evento de feedback urgente recebido");
            context.getLogger().info("Aluno: " + dto.aluno());


            enviarEmail(dto, context);

        } catch (Exception e) {
            context.getLogger().severe("❌ Erro ao processar notificação: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void enviarEmail(
            FeedbackDTO dto,
            ExecutionContext context
    ) {

        try {
            EmailClient emailClient = new EmailClientBuilder()
                    .connectionString(CONNECTION_STRING)
                    .buildClient();

            EmailAddress destinatario =
                    new EmailAddress(DESTINATARIO);

            String dataFormatada = dto.criadoEm().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));

            String assunto = "🚨 Feedback urgente recebido";

            String corpoHtml = """
                <html>
                    <body style="font-family: sans-serif; line-height: 1.6;">
                        <h2 style="color: #d9534f;">🚨 Feedback Urgente</h2>
                        <p>
                            O aluno %s  em  %s relatou: %s
                    </body>
                </html>
                """.formatted(
                                dto.aluno(),
                                dataFormatada,
                                dto.comentario()
                        );

            EmailMessage emailMessage = new EmailMessage()
                    .setSenderAddress(SENDER)
                    .setToRecipients(destinatario)
                    .setSubject(assunto)
                    .setBodyHtml(corpoHtml);

            context.getLogger().info("✉️ Enviando e-mail de notificação...");

            SyncPoller<EmailSendResult, EmailSendResult> poller =
                    emailClient.beginSend(emailMessage, null);

            PollResponse<EmailSendResult> result =
                    poller.waitForCompletion();

            context.getLogger().info(
                    "✅ E-mail enviado com sucesso. Status: " +
                            result.getValue().getStatus()
            );

        } catch (Exception e) {
            context.getLogger().severe("❌ Falha ao enviar e-mail: " + e.getMessage());
            e.printStackTrace();
        }
    }
}