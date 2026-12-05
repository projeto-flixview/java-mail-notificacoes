
package flixview.config;

import flixview.service.EmailService;

import jakarta.mail.MessagingException;

public class TesteEmail {

    public static void main(String[] args) {

        EmailService emailService = new EmailService();

        try {

            emailService.enviarEmail(
                    "flixview.suporte@gmail.com",
                    "Teste de envio - FlixView",
                    "Olá! Este é um teste de envio de e-mail do serviço JavaMail do FlixView."
            );

            System.out.println("E-mail enviado com sucesso!");

        } catch (MessagingException | IllegalStateException e) {

            System.out.println("Erro ao enviar o e-mail: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
