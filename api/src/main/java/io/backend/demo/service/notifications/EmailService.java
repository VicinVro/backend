package io.backend.demo.service.notifications;

import io.backend.demo.model.error.CustomException;
import io.backend.demo.utils.enums.ApplicationErrorCode;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.springframework.mail.javamail.JavaMailSender;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendEmail(String to, String subject, String text) {
        try {

            MimeMessage message = mailSender.createMimeMessage();

            message.setSubject(subject);
            MimeMessageHelper helper;
            helper = new MimeMessageHelper(message, true);
            helper.setTo(to);
            helper.setText(text, true);
            mailSender.send(message);
        } catch (MessagingException ex) {
            throw new CustomException("Error while sending email", ApplicationErrorCode.GENERIC_ERROR);
        }
    }

}
