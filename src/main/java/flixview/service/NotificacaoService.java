
package flixview.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import flixview.model.Notificacao;
import flixview.repository.NotificacaoDAO;
import jakarta.mail.MessagingException;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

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

                    StringBuilder mensagem = new StringBuilder();

                    Iterator<Map.Entry<String, JsonNode>> campos =
                            payload.fields();

                    while (campos.hasNext()) {

                        Map.Entry<String, JsonNode> campo = campos.next();

                        String valor;

                        if (campo.getValue().isNull()) {
                            valor = "Não informado";
                        } else if (campo.getValue().isContainerNode()) {
                            valor = campo.getValue().toString();
                        } else {
                            valor = campo.getValue().asText();
                        }

                        mensagem.append(campo.getKey())
                                .append(": ")
                                .append(valor)
                                .append("\n\n");
                    }

                    if (mensagem.isEmpty()) {
                        throw new IllegalArgumentException(
                                "O conteúdo da notificação está vazio."
                        );
                    }

                    emailService.enviarEmail(
                            notificacao.getEmail(),
                            notificacao.getAssunto(),
                            mensagem.toString()
                    );

                    notificacaoDAO.marcarComoEnviado(notificacao.getId());

                    System.out.println(
                            "Notificação enviada para: " + notificacao.getEmail()
                    );

                } catch (MessagingException | IllegalStateException |
                         IllegalArgumentException | IOException e) {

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