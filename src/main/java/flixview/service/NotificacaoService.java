
package flixview.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import flixview.model.Notificacao;
import flixview.repository.NotificacaoDAO;
import jakarta.mail.MessagingException;

import java.sql.SQLException;
import java.util.List;

public class NotificacaoService {

    private final NotificacaoDAO notificacaoDAO;
    private final EmailService emailService;
    private final ObjectMapper objectMapper;

    public NotificacaoService() {
        this.notificacaoDAO = new NotificacaoDAO();
        this.emailService = new EmailService();
        this.objectMapper = new ObjectMapper();
    }

    public void processarNotificacoes() {

        try {

            notificacaoDAO.recuperarNotificacoesAbandonadas();

            List<Notificacao> notificacoes =
                    notificacaoDAO.buscarPendentes(10);

            for (Notificacao notificacao : notificacoes) {

                try {

                    boolean reservado = notificacaoDAO.marcarComoEnviando(
                            notificacao.getId()
                    );

                    if (!reservado) {
                        continue;
                    }

                    JsonNode payload = objectMapper.readTree(
                            notificacao.getPayload()
                    );

                    String mensagem = payload.path("mensagem").asText();

                    if (mensagem.isBlank()) {
                        throw new IllegalArgumentException(
                                "A notificação não possui uma mensagem."
                        );
                    }

                    emailService.enviarEmail(
                            notificacao.getEmail(),
                            notificacao.getAssunto(),
                            mensagem
                    );

                    notificacaoDAO.marcarComoEnviado(notificacao.getId());

                    System.out.println(
                            "Notificação enviada para: " + notificacao.getEmail()
                    );

                } catch (MessagingException | IllegalStateException |
                         IllegalArgumentException | java.io.IOException e) {

                    notificacaoDAO.marcarComoFalha(notificacao.getId());

                    System.out.println(
                            "Erro ao enviar notificação para: "
                                    + notificacao.getEmail()
                    );

                    e.printStackTrace();
                }
            }

        } catch (SQLException e) {

            System.out.println("Erro ao processar a fila de notificações.");
            e.printStackTrace();
        }
    }
}
