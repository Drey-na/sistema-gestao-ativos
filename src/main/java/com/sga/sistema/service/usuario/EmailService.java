package com.sga.sistema.service.usuario;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

// Envia os e-mails de recuperação

@Service
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String remetente;

    public EmailService(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCodigoRecuperacao(String destinatario, String codigo) {
        SimpleMailMessage mensagem = new SimpleMailMessage();

        mensagem.setFrom(remetente);
        mensagem.setTo(destinatario);
        mensagem.setSubject("Recuperação de senha — SGA");
        mensagem.setText(
                "Foi solicitada uma redefinição de senha para sua conta.\n\n"
                + "Seu código é: " + codigo + "\n\n"
                + "Ele expira em 15 minutos. Se você não solicitou essa "
                + "alteração, ignore este e-mail.");

        mailSender.send(mensagem);
    }
}