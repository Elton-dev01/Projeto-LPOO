package com.projetolpoo.service;

import java.util.Properties;

import com.projetolpoo.exception.EmailException;

import jakarta.mail.Authenticator;
import jakarta.mail.Message;
import jakarta.mail.MessagingException;
import jakarta.mail.PasswordAuthentication;
import jakarta.mail.Session;
import jakarta.mail.Transport;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;

public class EmailService {

    private static String requiredEnv(String key) {
        String value = System.getenv(key);
        if (value == null || value.isBlank()) {
            throw new EmailException("Configuração de e-mail ausente: " + key);
        }
        return value;
    }

    public String enviarEmail(String destinatario, String assunto, String mensagem) {

        final String remetenteEmail = requiredEnv("JULIUS_SMTP_USER");
        final String remetenteSenha = requiredEnv("JULIUS_SMTP_PASSWORD");
        final String smtpHost = requiredEnv("JULIUS_SMTP_HOST");
        final String smtpPort = System.getenv().getOrDefault("JULIUS_SMTP_PORT", "587");

        Properties props = new Properties();
        props.put("mail.smtp.host", smtpHost);
        props.put("mail.smtp.port", smtpPort);
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(remetenteEmail, remetenteSenha);
            }
        });

        try {
            MimeMessage message = new MimeMessage(session);
            message.setFrom(new InternetAddress(remetenteEmail));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(destinatario));
            message.setSubject(assunto);
            message.setText(mensagem);

            Transport.send(message);

            return "Email enviado";

        } catch (MessagingException me) {
            throw new EmailException("Não foi possível enviar o e-mail.", me);
        } catch (Exception e) {
            throw new EmailException("Não foi possível enviar o e-mail.", e);
        }
    }
}