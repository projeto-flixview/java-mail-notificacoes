
package flixview.config;

import flixview.service.NotificacaoService;

import java.sql.SQLException;

public class TesteNotificacao {

    public static void main(String[] args) throws SQLException {

        NotificacaoService notificacaoService = new NotificacaoService();

        notificacaoService.processarNotificacoes();
    }
}
