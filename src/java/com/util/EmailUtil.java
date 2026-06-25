package com.util;

import java.util.Properties;
import javax.mail.*;
import javax.mail.internet.*;

public class EmailUtil {

    private static final String FROM_EMAIL = "collegeportal68@gmail.com";
    private static final String APP_PASSWORD = "nfikgvmdemqkmfzq";

    public static void sendEmail(String to, String subject, String text)
            throws MessagingException {

        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", "smtp.gmail.com");
        props.put("mail.smtp.port", "587");

        Session session = Session.getInstance(props,
            new Authenticator() {
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
                }
            });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(FROM_EMAIL));
        message.setRecipients(
                Message.RecipientType.TO,
                InternetAddress.parse(to));
        message.setSubject(subject);
        message.setText(text);

        Transport.send(message);
    }
    
    public static void sendEmailWithAttachment(
        String to,
        String subject,
        String body,
        byte[] attachment,
        String fileName
) throws Exception {

    Properties props = new Properties();
    props.put("mail.smtp.auth", "true");
    props.put("mail.smtp.starttls.enable", "true");
    props.put("mail.smtp.host", "smtp.gmail.com");
    props.put("mail.smtp.port", "587");

    Session session = Session.getInstance(props,
        new Authenticator() {
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(FROM_EMAIL, APP_PASSWORD);
            }
        });

    Message message = new MimeMessage(session);
    message.setFrom(new InternetAddress(FROM_EMAIL));
    message.setRecipients(
        Message.RecipientType.TO,
        InternetAddress.parse(to)
    );
    message.setSubject(subject);

    // Email body
    MimeBodyPart textPart = new MimeBodyPart();
    textPart.setText(body);

    // PDF attachment
    MimeBodyPart pdfPart = new MimeBodyPart();
    pdfPart.setFileName(fileName);
    pdfPart.setContent(attachment, "application/pdf");

    Multipart multipart = new MimeMultipart();
    multipart.addBodyPart(textPart);
    multipart.addBodyPart(pdfPart);

    message.setContent(multipart);

    Transport.send(message);
}

}
