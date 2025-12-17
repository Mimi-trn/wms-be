package com.facenet.wms.config;

import com.facenet.wms.service.KeycloakService;
import com.facenet.wms.service.dto.DataMailDTO;
import jakarta.mail.*;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.thymeleaf.spring6.SpringTemplateEngine;

import java.util.Properties;

@Configuration
public class MailConfig {
    @Autowired
    SpringTemplateEngine templateEngine;

    @Value("${mail.smtp.email}")
    private String email;
    @Value("${mail.smtp.password}")
    private String password;
    @Autowired
    public KeycloakService keycloakService;
    @Value("${mail.group}")
    private String mailConfigGroup;
    @Value("${mail.smtp.auth}")
    private Boolean auth;
    @Value("${mail.smtp.starttls.enable}")
    private Boolean starttls;
    @Value("${mail.smtp.ssl.enable}")
    private Boolean sslEnable;
    @Value("${mail.smtp.host}")
    private String host;
    @Value("${mail.smtp.port}")
    private String port;
    @Value("${mail.smtp.ssl.protocols}")
    private String sslProtocols;
    @Value("${mail.smtp.ssl.trust}")
    private String sslTrust;

    private Session session;

//    @Bean
//    public JavaMailSender getJavaMailSender() {
//        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
//        mailSender.setHost(host);
//        mailSender.setPort(port);
//
//        mailSender.setUsername(email);
//        mailSender.setPassword(password);
//        mailSender.setDefaultEncoding("UTF-8");
//
//        Properties props = mailSender.getJavaMailProperties();
//        props.put("mail.smtp.auth", "true");
//        props.put("mail.smtp.starttls.enable", "true");
//        props.put("mail.smtp.ssl.trust", "smtp.gmail.com");
//        props.put("mail.smtp.ssl.enable", isSSL);
//        props.put("mail.smtp.from", email);
//        props.put("mail.debug", "true");
//        props.put("mail.smtp.host", "mail.facenet.vn");
//        props.put("mail.smtp.port", "port");
//
//        try {
//            Session session = Session.getInstance(props,
//                new Authenticator() {
//                    protected PasswordAuthentication getPasswordAuthentication() {
//                        return new PasswordAuthentication("tungbq@facenet.vn", "Facenet@123");
//                    }
//                });
//        } catch (Exception e) {
//            throw new RuntimeException(e);
//        }
//        return mailSender;
//    }
public void loginAndSendNotification(DataMailDTO dataMail) {
    Properties props = new Properties();
    props.put("mail.smtp.auth", false);
    props.put("mail.smtp.starttls.enable", true);
    props.put("mail.smtp.ssl.enable", false);
    props.put("mail.smtp.ssl.protocols", "TLSv1.2");
    props.put("mail.smtp.ssl.trust", "smtp-relay.gmail.com");
    props.put("mail.smtp.host", "smtp-relay.gmail.com");
    props.put("mail.smtp.port", "25");

    try {
        Session session = Session.getInstance(props);
        Message msg = new MimeMessage(session);

        msg.setFrom(new InternetAddress("tungbq@facenet.vn"));
        String toEmailsString = String.join(", ", dataMail.getTo());
        String ccEmailsString = String.join(", ", dataMail.getCc());
        msg.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmailsString));
        msg.setRecipients(Message.RecipientType.CC, InternetAddress.parse(ccEmailsString));
        msg.setSubject(dataMail.getSubject());
        msg.setText(dataMail.getContent());

        Transport.send(msg);

    } catch (Exception e) {
        throw new RuntimeException(e);
    }
}

}
