package com.tardus.schedulerbackend.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Properties;

@Configuration
public class MailConfig {
    
    private static final Logger logger = LoggerFactory.getLogger(MailConfig.class);
    
    @Value("${spring.mail.host:}")
    private String host;
    
    @Value("${spring.mail.port:587}")
    private int port;
    
    @Value("${spring.mail.username:}")
    private String username;
    
    @Value("${spring.mail.password:}")
    private String password;
    
    @Value("${app.mail.from:noreply@tardusinc.com}")
    private String fromEmail;
    
    @Bean
    @Primary
    public JavaMailSender javaMailSender() {
        // Only create mail sender if credentials are provided
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            logger.warn("========================================");
            logger.warn("Email service is NOT CONFIGURED");
            logger.warn("========================================");
            logger.warn("To enable email sending, set these environment variables:");
            logger.warn("  MAIL_USERNAME=your-email@gmail.com");
            logger.warn("  MAIL_PASSWORD=your-app-password");
            logger.warn("  MAIL_FROM=your-email@gmail.com (optional)");
            logger.warn("Email notifications will be logged to console instead.");
            logger.warn("========================================");
            return null;
        }
        
        if (host == null || host.trim().isEmpty()) {
            logger.warn("Email host is not configured. Defaulting to smtp.gmail.com");
            host = "smtp.gmail.com";
        }
        
        logger.info("Configuring email service with host: {}, port: {}, username: {}", host, port, username);
        
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();
        mailSender.setHost(host);
        mailSender.setPort(port);
        mailSender.setUsername(username);
        mailSender.setPassword(password);
        
        Properties props = mailSender.getJavaMailProperties();
        props.put("mail.transport.protocol", "smtp");
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.starttls.required", "true");
        props.put("mail.debug", "false");
        
        logger.info("Email service configured successfully. From address: {}", fromEmail);
        logger.info("SMTP Host: {}, Port: {}", host, port);
        
        return mailSender;
    }
}

