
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

                boolean reservado;

                try {

                    reservado = notificacaoDAO.marcarComoEnviando(
                            notificacao.getId()
                    );

                } catch (SQLException e) {

                    System.err.println(
                            "Erro ao reservar notificação: " + notificacao.getId()
                    );

                    e.printStackTrace();
                    continue;
                }

                if (!reservado) {
                    continue;
                }

                try {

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

                } catch (MessagingException | IllegalStateException |
                         IllegalArgumentException | IOException e) {

                    registrarFalha(notificacao, e);
                    continue;
                }

                try {

                    notificacaoDAO.marcarComoEnviado(notificacao.getId());

                    System.out.println(
                            "Notificação enviada para: " + notificacao.getEmail()
                    );

                } catch (SQLException e) {

                    System.err.println(
                            "O e-mail pode ter sido enviado, mas não foi possível "
                                    + "atualizar seu status no banco. ID: "
                                    + notificacao.getId()
                    );

                    e.printStackTrace();
                }
            }

        } catch (SQLException e) {

            System.err.println("Erro ao consultar ou recuperar a fila de notificações.");
            e.printStackTrace();
        }
    }

    private void registrarFalha(Notificacao notificacao, Exception erro) {

        System.err.println(
                "Erro ao enviar notificação para: " + notificacao.getEmail()
        );

        erro.printStackTrace();

        try {

            notificacaoDAO.marcarComoFalha(notificacao.getId());

        } catch (SQLException e) {

            System.err.println(
                    "Não foi possível registrar a falha da notificação: "
                            + notificacao.getId()
            );

            e.printStackTrace();
        }
    }
}
