package flixview;

import flixview.service.NotificacaoService;

public class Aplicacao {

    public static void main(String[] args) {

        NotificacaoService notificacaoService = new NotificacaoService();

        System.out.println("Serviço de notificações iniciado!");

        while (true) {

            try {

                notificacaoService.processarNotificacoes();

                Thread.sleep(30000);

            } catch (InterruptedException e) {

                System.out.println("Serviço de notificações encerrado.");

                Thread.currentThread().interrupt();
                break;
            }
        }
    }
}