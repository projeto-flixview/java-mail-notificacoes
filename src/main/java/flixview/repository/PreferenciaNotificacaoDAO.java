package flixview.repository;

import flixview.config.ConexaoBanco;
import flixview.model.PreferenciaNotificacao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class PreferenciaNotificacaoDAO {

    public PreferenciaNotificacao buscarPorUsuario(Integer idUsuario) throws SQLException {

        String sql = """
                SELECT *
                FROM dashboard_notification_preferences
                WHERE idUsuario = ?
                """;

        try (Connection conexao = ConexaoBanco.conectar();
             PreparedStatement consulta = conexao.prepareStatement(sql)) {

            consulta.setInt(1, idUsuario);

            try (ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {

                    PreferenciaNotificacao preferencia = new PreferenciaNotificacao();

                    preferencia.setIdUsuario(resultado.getInt("idUsuario"));
                    preferencia.setProcessamentoConcluido(resultado.getBoolean("processamento_concluido"));
                    preferencia.setFalhaProcessamento(resultado.getBoolean("falha_processamento"));
                    preferencia.setCatalogoAtualizado(resultado.getBoolean("catalogo_atualizado"));
                    preferencia.setInsightPositivo(resultado.getBoolean("insight_positivo"));
                    preferencia.setInsightAlerta(resultado.getBoolean("insight_alerta"));
                    preferencia.setInsightRisco(resultado.getBoolean("insight_risco"));
                    preferencia.setInsightOportunidade(resultado.getBoolean("insight_oportunidade"));

                    return preferencia;
                }
            }
        }

        return null;
    }
}
