package com.pharmacy.config;

import lombok.extern.slf4j.Slf4j;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Component;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.spring6.SpringTemplateEngine;
import org.thymeleaf.spring6.templateresolver.SpringResourceTemplateResolver;
import org.thymeleaf.templatemode.TemplateMode;

import java.util.Properties;
import java.util.concurrent.Executor;

/**
 * Configuration class for email services.
 * Handles JavaMailSender setup, Thymeleaf template engine configuration,
 * and regex expressions for email validation.
 */
@Configuration
@EnableAsync
@EnableScheduling
@Slf4j
public class EmailConfig {

    /**
     * Configure JavaMailSender for SMTP
     */
    @Bean
    public JavaMailSender mailSender(EmailProperties emailProperties) {
        JavaMailSenderImpl mailSender = new JavaMailSenderImpl();

        try {
            mailSender.setHost(emailProperties.getHost());
            mailSender.setPort(emailProperties.getPort());
            mailSender.setUsername(emailProperties.getUsername());
            mailSender.setPassword(emailProperties.getPassword());

            Properties props = mailSender.getJavaMailProperties();
            props.put("mail.smtp.auth", emailProperties.getSmtpAuth());
            props.put("mail.smtp.starttls.enable", emailProperties.getSmtpStarttlsEnable());
            props.put("mail.smtp.starttls.required", emailProperties.getSmtpStarttlsRequired());
            props.put("mail.smtp.connectiontimeout", emailProperties.getConnectionTimeout());
            props.put("mail.smtp.timeout", emailProperties.getTimeout());
            props.put("mail.smtp.writetimeout", emailProperties.getWriteTimeout());
            props.put("mail.smtp.socketFactory.port", emailProperties.getPort());
            props.put("mail.smtp.socketFactory.class", "javax.net.ssl.SSLSocketFactory");
            props.put("mail.smtp.socketFactory.fallback", "false");

            log.info("JavaMailSender configured for host: {}, port: {}", 
                emailProperties.getHost(), emailProperties.getPort());

            return mailSender;
        } catch (Exception e) {
            log.error("Error configuring JavaMailSender", e);
            throw new RuntimeException("Failed to configure email sender", e);
        }
    }

    /**
     * Configure Thymeleaf template engine for email templates
     */
    @Bean
    public TemplateEngine emailTemplateEngine() {
        SpringTemplateEngine templateEngine = new SpringTemplateEngine();

        SpringResourceTemplateResolver templateResolver = new SpringResourceTemplateResolver();
        templateResolver.setPrefix("classpath:/templates/email/");
        templateResolver.setSuffix(".html");
        templateResolver.setTemplateMode(TemplateMode.HTML);
        templateResolver.setCacheable(true);

        templateEngine.setTemplateResolver(templateResolver);

        log.info("Thymeleaf email template engine configured");
        return templateEngine;
    }

    /**
     * Configure async executor for email sending
     */
    @Bean(name = "emailExecutor")
    public Executor emailExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("email-");
        executor.initialize();
        return executor;
    }

    /**
     * Email configuration properties
     */
    @Component
    @ConfigurationProperties(prefix = "spring.mail")
    public static class EmailProperties {
        private String host;
        private int port;
        private String username;
        private String password;
        private String smtpAuth = "true";
        private String smtpStarttlsEnable = "true";
        private String smtpStarttlsRequired = "true";
        private int connectionTimeout = 5000;
        private int timeout = 5000;
        private int writeTimeout = 5000;

        // Getters and Setters
        public String getHost() {
            return host;
        }

        public void setHost(String host) {
            this.host = host;
        }

        public int getPort() {
            return port;
        }

        public void setPort(int port) {
            this.port = port;
        }

        public String getUsername() {
            return username;
        }

        public void setUsername(String username) {
            this.username = username;
        }

        public String getPassword() {
            return password;
        }

        public void setPassword(String password) {
            this.password = password;
        }

        public String getSmtpAuth() {
            return smtpAuth;
        }

        public void setSmtpAuth(String smtpAuth) {
            this.smtpAuth = smtpAuth;
        }

        public String getSmtpStarttlsEnable() {
            return smtpStarttlsEnable;
        }

        public void setSmtpStarttlsEnable(String smtpStarttlsEnable) {
            this.smtpStarttlsEnable = smtpStarttlsEnable;
        }

        public String getSmtpStarttlsRequired() {
            return smtpStarttlsRequired;
        }

        public void setSmtpStarttlsRequired(String smtpStarttlsRequired) {
            this.smtpStarttlsRequired = smtpStarttlsRequired;
        }

        public int getConnectionTimeout() {
            return connectionTimeout;
        }

        public void setConnectionTimeout(int connectionTimeout) {
            this.connectionTimeout = connectionTimeout;
        }

        public int getTimeout() {
            return timeout;
        }

        public void setTimeout(int timeout) {
            this.timeout = timeout;
        }

        public int getWriteTimeout() {
            return writeTimeout;
        }

        public void setWriteTimeout(int writeTimeout) {
            this.writeTimeout = writeTimeout;
        }
    }
}

