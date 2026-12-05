package flixview;

import flixview.service.NotificacaoService;

public class Aplicacao {

    private static final long INTERVALO_PROCESSAMENTO_MS = 5 * 60 * 1000L;

    public static void main(String[] args) {

        NotificacaoService notificacaoService = new NotificacaoService();

        System.out.println("Serviço de notificações iniciado!");

        while (true) {

            try {

                notificacaoService.processarNotificacoes();

                Thread.sleep(INTERVALO_PROCESSAMENTO_MS);

            } catch (InterruptedException e) {

                System.out.println("Serviço de notificações encerrado.");

                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}
