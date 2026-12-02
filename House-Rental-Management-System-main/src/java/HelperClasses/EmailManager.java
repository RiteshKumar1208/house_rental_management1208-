/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package HelperClasses;

import java.io.File;
import java.util.Properties;
import javax.mail.Authenticator;
import javax.mail.Message;
import javax.mail.PasswordAuthentication;
import javax.mail.Session;
import javax.mail.Transport;
import javax.mail.internet.InternetAddress;
import javax.mail.internet.MimeBodyPart;
import javax.mail.internet.MimeMessage;
import javax.mail.internet.MimeMultipart;



public class EmailManager {

    /**
     * Sends an email.
     *
     * SMTP credentials were previously hard-coded in the source code
     * (a serious security issue). They are now read from system
     * properties / environment variables:
     *
     *   mail.smtp.user    - SMTP account user name
     *   mail.smtp.password- SMTP account password / app password
     *   mail.smtp.debug   - "true" to enable mail debug output
     */
    public static void sentEmail(String from, String to, String subject, String message, boolean attachment, String attachmentPath) {
        final String smtpUser = getConfig("mail.smtp.user", "temp@gmail.com");
        final String smtpPassword = getConfig("mail.smtp.password", "");

        Properties properties = System.getProperties();
        properties.put("mail.smtp.host", getConfig("mail.smtp.host", "smtp.gmail.com"));
        properties.put("mail.smtp.port", getConfig("mail.smtp.port", "465"));
        properties.put("mail.smtp.ssl.enable", "true");
        properties.put("mail.smtp.ssl.trust", "*");
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.protocol", "smtp");

        // never enable mail debug in production unless explicitly configured
        properties.put("mail.debug", getConfig("mail.smtp.debug", "false"));

        System.out.println("TO : " + to + " From : " + from + " Subject : " + subject);
        if (smtpPassword == null || smtpPassword.isEmpty()) {
            System.out.println("SMTP password not configured - mail not sent!");
            return;
        }
        //step 1 get the session object
        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(smtpUser, smtpPassword);
            }

        });

        session.setDebug("true".equalsIgnoreCase(getConfig("mail.smtp.debug", "false")));

        //step 2 set message
        MimeMessage mimeMessage = new MimeMessage(session);
        try {
            mimeMessage.setFrom(new InternetAddress(from));
            mimeMessage.addRecipient(Message.RecipientType.TO, new InternetAddress(to));
            mimeMessage.setSubject(subject);
            if (attachment) {
                //if attachemt is attach
                MimeMultipart mimeMultipart = new MimeMultipart();

                MimeBodyPart text = new MimeBodyPart();
                MimeBodyPart file = new MimeBodyPart();
                try {
                    text.setText(message);
                    file.attachFile(new File(attachmentPath));
                    mimeMultipart.addBodyPart(text);
                    mimeMultipart.addBodyPart(file);
                    //set tyhe message
                    mimeMessage.setContent(mimeMultipart);
                } catch (Exception e) {
                    e.printStackTrace();
                }

            } else {
                //simple text message
                mimeMessage.setContent(message, "text/html");
            }


            //step 3 sent Message
            Transport.send(mimeMessage);
            System.out.println("Message successfuly sent........");

        } catch (Exception e) {
            System.out.println("message not sent");
            e.printStackTrace();
        }
    }

    private static String getConfig(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isEmpty()) {
            value = System.getenv(key);
        }
        return (value == null || value.isEmpty()) ? defaultValue : value;
    }


}
