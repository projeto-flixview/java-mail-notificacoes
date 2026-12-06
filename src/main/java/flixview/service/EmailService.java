
package flixview.service;

import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

import java.util.Properties;

public class EmailService {

    public void enviarEmail(String destinatario, String assunto, String mensagem)
            throws MessagingException {

        String host = System.getenv("SMTP_HOST");
        String porta = System.getenv("SMTP_PORT");
        String usuario = System.getenv("SMTP_USER");
        String senha = System.getenv("SMTP_PASSWORD");
        String remetente = System.getenv("SMTP_FROM");

        if (host == null || host.isBlank()
                || porta == null || porta.isBlank()
                || usuario == null || usuario.isBlank()
                || senha == null || senha.isBlank()) {

            throw new IllegalStateException(
                    "As variáveis de ambiente SMTP não foram configuradas corretamente."
            );
        }

        if (remetente == null || remetente.isBlank()) {
            remetente = usuario;
        }

        Properties propriedades = new Properties();

        propriedades.put("mail.smtp.host", host);
        propriedades.put("mail.smtp.port", porta);
        propriedades.put("mail.smtp.auth", "true");
        propriedades.put("mail.smtp.starttls.enable", "true");
        propriedades.put("mail.smtp.starttls.required", "true");

        propriedades.put("mail.smtp.connectiontimeout", "10000");
        propriedades.put("mail.smtp.timeout", "10000");
        propriedades.put("mail.smtp.writetimeout", "10000");

        Session sessao = Session.getInstance(propriedades,
                new jakarta.mail.Authenticator() {
                    @Override
                    protected PasswordAuthentication getPasswordAuthentication() {
                        return new PasswordAuthentication(usuario, senha);
                    }
                });

        MimeMessage email = new MimeMessage(sessao);

        email.setFrom(new InternetAddress(remetente));
        email.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(destinatario)
        );

        email.setSubject(assunto, "UTF-8");
        email.setText(mensagem, "UTF-8");

        Transport.send(email);
    }
}
