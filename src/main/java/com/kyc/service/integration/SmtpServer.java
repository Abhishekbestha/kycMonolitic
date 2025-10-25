package com.kyc.service.integration;

import com.kyc.model.telcomm.EmailDetails;
import com.kyc.service.sql.MassProperties;

import javax.mail.*;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeMessage;
import java.util.Properties;

public class SmtpServer {

    public static boolean sendEmail(EmailDetails emailDetails) {
        try {
            MassProperties massProperties = MassProperties.getConfigurations();
            // SMTP server properties
            String smtpHost = massProperties.getSMTP_HOST();
            String smtpPort = massProperties.getSMTP_PORT();
            String mailUsername = massProperties.getSMTP_USERNAME();
            String mailPassword = massProperties.getSMTP_PASSWORD();

            // Set the properties
            Properties props = new Properties();
            props.put("mail.smtp.host", smtpHost);
            props.put("mail.smtp.port", smtpPort);
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");

            // Create an authenticator
            Authenticator authenticator = new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(mailUsername, mailPassword);
                }
            };

            // Create a mail session
            Session session = Session.getInstance(props, authenticator);

            // Create a message
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(mailUsername, emailDetails.getMailSenderName()));

            InternetAddress[] recipientAddresses = new InternetAddress[emailDetails.getToAddress().size()];
            for (int i = 0; i < emailDetails.getToAddress().size(); i++) {
                recipientAddresses[i] = new InternetAddress(emailDetails.getToAddress().get(i));
            }

            message.setRecipients(Message.RecipientType.TO, recipientAddresses);
            message.setSubject(emailDetails.getMailSubject());
            message.setContent(emailDetails.getMailBody(), "text/html");

            // Send the message
            Transport.send(message);

            return true; // ✅ success

        } catch (Exception e) {

            return false; // ❌ failure
        }
    }

}
