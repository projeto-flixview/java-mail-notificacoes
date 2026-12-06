
package flixview.repository;

import flixview.config.ConexaoBanco;
import flixview.model.Notificacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NotificacaoDAO {

    public List<Notificacao> buscarPendentes(Integer limite) throws SQLException {

        String sql = """
                SELECT
                    n.id,
                    n.idUsuario,
                    u.email,
                    n.tipo,
                    n.categoria,
                    n.assunto,
                    n.payload,
                    n.tentativas
                FROM dashboard_notification_outbox n
                INNER JOIN usuario u ON n.idUsuario = u.idUsuario
                WHERE n.status = 'PENDENTE'
                  AND n.proxima_tentativa <= CURRENT_TIMESTAMP
                ORDER BY n.criado_em ASC
                LIMIT ?
                """;

        List<Notificacao> notificacoes = new ArrayList<>();

        try (Connection conexao = ConexaoBanco.conectar();
             PreparedStatement consulta = conexao.prepareStatement(sql)) {

            consulta.setInt(1, limite);

            try (ResultSet resultado = consulta.executeQuery()) {

                while (resultado.next()) {

                    Notificacao notificacao = new Notificacao();

                    notificacao.setId(resultado.getLong("id"));
                    notificacao.setIdUsuario(resultado.getInt("idUsuario"));
                    notificacao.setEmail(resultado.getString("email"));
                    notificacao.setTipo(resultado.getString("tipo"));
                    notificacao.setCategoria(resultado.getString("categoria"));
                    notificacao.setAssunto(resultado.getString("assunto"));
                    notificacao.setPayload(resultado.getString("payload"));
                    notificacao.setTentativas(resultado.getInt("tentativas"));

                    notificacoes.add(notificacao);
                }
            }
        }

        return notificacoes;
    }

    public boolean marcarComoEnviando(Long id) throws SQLException {

        String sql = """
                UPDATE dashboard_notification_outbox
                SET status = 'ENVIANDO',
                    proxima_tentativa = DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 10 MINUTE)
                WHERE id = ?
                  AND status = 'PENDENTE'
                  AND proxima_tentativa <= CURRENT_TIMESTAMP
                """;

        try (Connection conexao = ConexaoBanco.conectar();
             PreparedStatement consulta = conexao.prepareStatement(sql)) {

            consulta.setLong(1, id);

            int linhasAtualizadas = consulta.executeUpdate();

            return linhasAtualizadas == 1;
        }
    }

    public void marcarComoEnviado(Long id) throws SQLException {

        String sql = """
                UPDATE dashboard_notification_outbox
                SET status = 'ENVIADO',
                    enviado_em = CURRENT_TIMESTAMP
                WHERE id = ?
                  AND status = 'ENVIANDO'
                """;

        try (Connection conexao = ConexaoBanco.conectar();
             PreparedStatement consulta = conexao.prepareStatement(sql)) {

            consulta.setLong(1, id);
            consulta.executeUpdate();
        }
    }

    public void marcarComoFalha(Long id) throws SQLException {

        String sql = """
                UPDATE dashboard_notification_outbox
                SET status = CASE
                        WHEN tentativas + 1 >= 3 THEN 'FALHA'
                        ELSE 'PENDENTE'
                    END,
                    proxima_tentativa = CASE
                        WHEN tentativas = 0
                            THEN DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 1 MINUTE)
                        WHEN tentativas = 1
                            THEN DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 5 MINUTE)
                        ELSE CURRENT_TIMESTAMP
                    END,
                    tentativas = tentativas + 1
                WHERE id = ?
                  AND status = 'ENVIANDO'
                """;

        try (Connection conexao = ConexaoBanco.conectar();
             PreparedStatement consulta = conexao.prepareStatement(sql)) {

            consulta.setLong(1, id);
            consulta.executeUpdate();
        }
    }

    public void recuperarNotificacoesAbandonadas() throws SQLException {

        String sql = """
                UPDATE dashboard_notification_outbox
                SET status = CASE
                        WHEN tentativas + 1 >= 3 THEN 'FALHA'
                        ELSE 'PENDENTE'
                    END,
                    proxima_tentativa = CASE
                        WHEN tentativas = 0
                            THEN DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 1 MINUTE)
                        WHEN tentativas = 1
                            THEN DATE_ADD(CURRENT_TIMESTAMP, INTERVAL 5 MINUTE)
                        ELSE CURRENT_TIMESTAMP
                    END,
                    tentativas = tentativas + 1
                WHERE status = 'ENVIANDO'
                  AND proxima_tentativa <= CURRENT_TIMESTAMP
                """;

        try (Connection conexao = ConexaoBanco.conectar();
             PreparedStatement consulta = conexao.prepareStatement(sql)) {

            consulta.executeUpdate();
        }
    }
}
