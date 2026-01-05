package com.fiap.feedback.function;

import com.microsoft.azure.functions.*;
import com.microsoft.azure.functions.annotation.*;

import java.sql.*;
import java.time.LocalDateTime;

public class WeeklyReportFunction {

    @FunctionName("weekly-report")
    public void run(
            @TimerTrigger(
                    name = "weeklyReportTimer",
                    schedule = "0 25 19 * * 6"
            )
            String timerInfo,
            final ExecutionContext context
    ) {

        context.getLogger().info("📊 Iniciando relatório semanal de feedbacks");
        context.getLogger().info("Execução em: " + LocalDateTime.now());

        gerarRelatorio(context);
    }

    private void gerarRelatorio(ExecutionContext context) {

        String dbUrl = System.getenv("DB_URL");
        String dbUser = System.getenv("DB_USER");
        String dbPassword = System.getenv("DB_PASSWORD");

        try (Connection conn = DriverManager.getConnection(dbUrl, dbUser, dbPassword)) {

            // 1️⃣ Média das avaliações
            double mediaAvaliacoes = calcularMediaAvaliacoes(conn);

            // 2️⃣ Comentários mais recorrentes
            String comentarios = buscarComentariosRecorrentes(conn);

            // 3️⃣ Montar relatório
            String relatorio = """
                    ==============================
                    📊 RELATÓRIO SEMANAL DE FEEDBACK
                    ==============================

                    📈 Média das avaliações: %.2f

                    💬 Comentários mais recorrentes:
                    %s

                    Período analisado: últimos 7 dias
                    """.formatted(mediaAvaliacoes, comentarios);

            context.getLogger().info(relatorio);

        } catch (Exception e) {
            context.getLogger().severe("❌ Erro ao gerar relatório semanal: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private double calcularMediaAvaliacoes(Connection conn) throws SQLException {

        String sql = """
                SELECT COALESCE(AVG(nota), 0)
                FROM feedback
                WHERE criadoem >= now() - interval '7 days'
                """;

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            rs.next();
            return rs.getDouble(1);
        }
    }

    private String buscarComentariosRecorrentes(Connection conn) throws SQLException {

        String sql = """
                SELECT comentario, COUNT(*) AS qtd
                FROM feedback
                WHERE criadoem >= now() - interval '7 days'
                GROUP BY comentario
                ORDER BY qtd DESC
                LIMIT 5
                """;

        StringBuilder comentarios = new StringBuilder();

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                comentarios
                        .append("- ")
                        .append(rs.getString("comentario"))
                        .append(" (")
                        .append(rs.getInt("qtd"))
                        .append(")")
                        .append("\n");
            }
        }

        return comentarios.length() == 0
                ? "Nenhum comentário registrado no período."
                : comentarios.toString();
    }
}

