package com.snloc.serviceImpl;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import com.snloc.service.EmailService;


@Service
public class EmailServiceImpl implements EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailServiceImpl.class);

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String senderEmail;

    @Override
    public void sendVerificationEmail(String to, String link) {
        logger.info("Envoi de l'email de vérification à {}", to);
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(senderEmail);
            message.setTo(to);
            message.setSubject("Vérification de votre compte");
            message.setText("Cliquez ici pour activer votre compte : " + link);
            mailSender.send(message);
            logger.info("Email de vérification envoyé à {}", to);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi de l'email de vérification à {}: {}", to, e.getMessage());
        }
    }

    @Override
    public void sendEmail(String to, String subject, String body) {
        logger.info("Envoi de l'email texte à {} avec sujet '{}'", to, subject);
        try {
            SimpleMailMessage mail = new SimpleMailMessage();
            mail.setFrom(senderEmail);
            mail.setTo(to);
            mail.setSubject(subject);
            mail.setText(body);
            mailSender.send(mail);
            logger.info("Email texte envoyé à {}", to);
        } catch (Exception e) {
            logger.error("Erreur lors de l'envoi du mail texte à {}: {}", to, e.getMessage());
        }
    }

    @Override
    public void sendHtmlEmail(String to, String subject, String htmlContent) {
        logger.info("Envoi de l'email HTML à {} avec sujet '{}'", to, subject);
        MimeMessage mimeMessage = mailSender.createMimeMessage();
        try {
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, true);
            helper.setFrom(senderEmail);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(htmlContent, true);
            mailSender.send(mimeMessage);
            logger.info("Email HTML envoyé à {}", to);
        } catch (MessagingException e) {
            logger.error("Erreur lors de l'envoi du mail HTML à {}: {}", to, e.getMessage());
        }
    }
}
