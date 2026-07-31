package com.pharmacy.service;

import com.pharmacy.dto.EmailRequest;
import com.pharmacy.entity.Drug;
import com.pharmacy.entity.EmailAudit;
import com.pharmacy.entity.Order;
import com.pharmacy.entity.OrderItem;
import com.pharmacy.entity.Pharmacy;
import com.pharmacy.entity.User;
import com.pharmacy.repository.EmailAuditRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.mail.MailException;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import java.io.File;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

/**
 * Email service for sending various pharmacy system notifications.
 * Handles order confirmations, alerts, and administrative notifications.
 * All sends are asynchronous with retry logic and audit trail.
 */
@Service
@Slf4j
@Transactional
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Autowired
    private EmailTemplateService emailTemplateService;

    @Autowired
    private EmailAuditRepository emailAuditRepository;

    @Value("${app.email.enabled:true}")
    private boolean emailEnabled;

    @Value("${app.email.from:noreply@pharmacy.com}")
    private String fromAddress;

    @Value("${app.email.from-name:Pharmacy Management System}")
    private String fromName;

    @Value("${app.email.replyto:support@pharmacy.com}")
    private String replyToAddress;

    @Value("${app.email.base-url:http://localhost:3000}")
    private String baseUrl;

    @Value("${app.email.retry-max-attempts:3}")
    private int maxRetryAttempts;

    private static final Pattern EMAIL_PATTERN = 
        Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * Send order confirmation email
     */
    @Async("emailExecutor")
    public void sendOrderConfirmation(User user, Order order) {
        try {
            if (!emailEnabled || user == null || user.getEmail() == null) {
                log.warn("Email sending disabled or invalid recipient for order confirmation");
                return;
            }

            Map<String, Object> variables = new HashMap<>();
            variables.put("userName", user.getFirstname() + " " + user.getLastname());
            variables.put("orderId", order.getId());
            variables.put("orderDate", formatDate(order.getCreatedAt()));
            variables.put("totalAmount", formatCurrency(order.getTotalPrice()));
            variables.put("orderStatus", order.getStatus());

            // Add order items
            StringBuilder itemsHtml = new StringBuilder();
            for (OrderItem item : order.getItems()) {
                itemsHtml.append(String.format(
                    "<tr><td>%s</td><td>%d</td><td>$%.2f</td><td>$%.2f</td></tr>",
                    item.getDrug().getName(),
                    item.getQuantity(),
                    item.getUnitPrice(),
                    item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity()))
                ));
            }
            variables.put("orderItems", itemsHtml.toString());
            variables.put("deliveryDate", formatDate(order.getCreatedAt()));
            variables.put("trackingLink", baseUrl + "/orders/" + order.getId());

            sendEmailWithTemplate(
                user.getEmail(),
                "Order Confirmation #" + order.getId(),
                "order-confirmation",
                variables,
                EmailAudit.EmailMessageType.ORDER_CONFIRMATION
            );

            log.info("Order confirmation email sent to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Error sending order confirmation email to: {}", 
                user.getEmail(), e);
        }
    }

    /**
     * Send low stock alert email
     */
    @Async("emailExecutor")
    public void sendLowStockAlert(Drug drug, Pharmacy pharmacy, int currentQty) {
        try {
            if (!emailEnabled || pharmacy == null || pharmacy.getEmail() == null) {
                log.warn("Email sending disabled or invalid recipient for low stock alert");
                return;
            }

            Map<String, Object> variables = new HashMap<>();
            variables.put("pharmacyName", pharmacy.getName());
            variables.put("drugName", drug.getName());
            variables.put("currentQuantity", currentQty);
            variables.put("minimumThreshold", 0);
            variables.put("drugId", drug.getId());
            variables.put("reorderLink", baseUrl + "/inventory/reorder?drugId=" + drug.getId());

            sendEmailWithTemplate(
                pharmacy.getEmail(),
                "Low Stock Alert: " + drug.getName(),
                "low-stock-alert",
                variables,
                EmailAudit.EmailMessageType.LOW_STOCK_ALERT
            );

            log.info("Low stock alert sent to pharmacy: {}", pharmacy.getName());

        } catch (Exception e) {
            log.error("Error sending low stock alert to pharmacy: {}", 
                pharmacy.getName(), e);
        }
    }

    /**
     * Send out of stock alert email
     */
    @Async("emailExecutor")
    public void sendOutOfStockAlert(Drug drug, Pharmacy pharmacy) {
        try {
            if (!emailEnabled || pharmacy == null || pharmacy.getEmail() == null) {
                log.warn("Email sending disabled or invalid recipient for out of stock alert");
                return;
            }

            Map<String, Object> variables = new HashMap<>();
            variables.put("pharmacyName", pharmacy.getName());
            variables.put("drugName", drug.getName());
            variables.put("drugCode", drug.getName());
            variables.put("supplier", drug.getSupplier() != null ? 
                drug.getSupplier().getName() : "Unknown");

            sendEmailWithTemplate(
                pharmacy.getEmail(),
                "URGENT: Out of Stock - " + drug.getName(),
                "out-of-stock-alert",
                variables,
                EmailAudit.EmailMessageType.OUT_OF_STOCK_ALERT
            );

            log.info("Out of stock alert sent to pharmacy: {}", pharmacy.getName());

        } catch (Exception e) {
            log.error("Error sending out of stock alert to pharmacy: {}", 
                pharmacy.getName(), e);
        }
    }

    /**
     * Send expiry warning email
     */
    @Async("emailExecutor")
    public void sendExpiryWarning(Drug drug, Pharmacy pharmacy) {
        try {
            if (!emailEnabled || pharmacy == null || pharmacy.getEmail() == null) {
                log.warn("Email sending disabled or invalid recipient for expiry warning");
                return;
            }

            long daysRemaining = calculateDaysRemaining(drug.getExpiryDate().atStartOfDay());

            Map<String, Object> variables = new HashMap<>();
            variables.put("pharmacyName", pharmacy.getName());
            variables.put("drugName", drug.getName());
            variables.put("expiryDate", formatDate(drug.getExpiryDate().atStartOfDay()));
            variables.put("daysRemaining", daysRemaining);
            variables.put("drugId", drug.getId());

            sendEmailWithTemplate(
                pharmacy.getEmail(),
                "Expiry Warning: " + drug.getName() + " expires in " + daysRemaining + " days",
                "expiry-warning",
                variables,
                EmailAudit.EmailMessageType.EXPIRY_WARNING
            );

            log.info("Expiry warning sent to pharmacy: {}", pharmacy.getName());

        } catch (Exception e) {
            log.error("Error sending expiry warning to pharmacy: {}", 
                pharmacy.getName(), e);
        }
    }

    /**
     * Send registration confirmation email
     */
    @Async("emailExecutor")
    public void sendRegistrationConfirmation(User user) {
        try {
            if (!emailEnabled || user == null || user.getEmail() == null) {
                log.warn("Email sending disabled or invalid recipient for registration");
                return;
            }

            Map<String, Object> variables = new HashMap<>();
            variables.put("userName", user.getFirstname());
            variables.put("userEmail", user.getEmail());
            variables.put("registrationDate", formatDate(LocalDateTime.now()));
            variables.put("accountStatus", user.getStatus());
            variables.put("dashboardUrl", baseUrl + "/dashboard");

            sendEmailWithTemplate(
                user.getEmail(),
                "Welcome to Pharmacy Management System",
                "registration-confirmation",
                variables,
                EmailAudit.EmailMessageType.REGISTRATION_CONFIRMATION
            );

            log.info("Registration confirmation email sent to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Error sending registration confirmation to: {}", 
                user.getEmail(), e);
        }
    }

    /**
     * Send password reset link email
     */
    @Async("emailExecutor")
    public void sendPasswordResetLink(User user, String resetToken) {
        try {
            if (!emailEnabled || user == null || user.getEmail() == null) {
                log.warn("Email sending disabled or invalid recipient for password reset");
                return;
            }

            Map<String, Object> variables = new HashMap<>();
            variables.put("userName", user.getFirstname());
            variables.put("resetLink", baseUrl + "/reset-password?token=" + resetToken);
            variables.put("expiryMinutes", 15);
            variables.put("requestTime", formatDateTime(LocalDateTime.now()));

            sendEmailWithTemplate(
                user.getEmail(),
                "Password Reset Request",
                "password-reset",
                variables,
                EmailAudit.EmailMessageType.PASSWORD_RESET
            );

            log.info("Password reset email sent to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Error sending password reset email to: {}", 
                user.getEmail(), e);
        }
    }

    /**
     * Send user approval/rejection notification
     */
    @Async("emailExecutor")
    public void sendApprovalNotification(User user, boolean approved) {
        try {
            if (!emailEnabled || user == null || user.getEmail() == null) {
                log.warn("Email sending disabled or invalid recipient for approval notification");
                return;
            }

            Map<String, Object> variables = new HashMap<>();
            variables.put("userName", user.getFirstname());
            variables.put("approved", approved);
            variables.put("status", approved ? "APPROVED" : "REJECTED");
            variables.put("message", approved ? 
                "Your account has been approved and is now active." :
                "Your account application was not approved at this time.");
            variables.put("loginUrl", baseUrl + "/login");

            String templateName = approved ? "approval-notification" : "rejection-notification";
            String subject = approved ? "Account Approved" : "Account Application Status";

            sendEmailWithTemplate(
                user.getEmail(),
                subject,
                templateName,
                variables,
                EmailAudit.EmailMessageType.APPROVAL_NOTIFICATION
            );

            log.info("Approval notification sent to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Error sending approval notification to: {}", 
                user.getEmail(), e);
        }
    }

    /**
     * Send auto-reorder notification
     */
    @Async("emailExecutor")
    public void sendAutoReorderNotification(Object supplierOrder) {
        try {
            if (!emailEnabled) {
                log.warn("Email sending disabled for auto-reorder notification");
                return;
            }

            // This will need to be adapted based on actual SupplierOrder entity
            Map<String, Object> variables = new HashMap<>();
            variables.put("orderId", "AUTO_" + System.currentTimeMillis());
            variables.put("createdDate", formatDateTime(LocalDateTime.now()));

            log.info("Auto-reorder notification processed");

        } catch (Exception e) {
            log.error("Error sending auto-reorder notification", e);
        }
    }

    /**
     * Send generic welcome email
     */
    @Async("emailExecutor")
    public void sendWelcomeEmail(User user) {
        try {
            if (!emailEnabled || user == null || user.getEmail() == null) {
                log.warn("Email sending disabled or invalid recipient for welcome email");
                return;
            }

            Map<String, Object> variables = new HashMap<>();
            variables.put("userName", user.getFirstname());
            variables.put("dashboardUrl", baseUrl + "/dashboard");
            variables.put("documentationUrl", baseUrl + "/docs");
            variables.put("supportEmail", replyToAddress);

            sendEmailWithTemplate(
                user.getEmail(),
                "Welcome to Our Pharmacy System",
                "welcome-email",
                variables,
                EmailAudit.EmailMessageType.WELCOME_EMAIL
            );

            log.info("Welcome email sent to: {}", user.getEmail());

        } catch (Exception e) {
            log.error("Error sending welcome email to: {}", 
                user.getEmail(), e);
        }
    }

    /**
     * Send email using template with retry logic
     */
    @Retryable(
        retryFor = {MailException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 2000, multiplier = 2.0)
    )
    private void sendEmailWithTemplate(String to, String subject, String templateName,
                                      Map<String, Object> variables,
                                      EmailAudit.EmailMessageType messageType) {
        if (!isValidEmail(to)) {
            log.error("Invalid email address: {}", to);
            return;
        }

        try {
            EmailRequest request = emailTemplateService.buildEmailRequest(
                templateName, subject, to, variables
            );

            sendEmail(request, messageType);

        } catch (Exception e) {
            log.error("Error building or sending email with template: {}", templateName, e);
            throw new RuntimeException("Failed to send email", e);
        }
    }

    /**
     * Send email (HTML or plain text)
     */
    public void sendEmail(EmailRequest request, EmailAudit.EmailMessageType messageType) {
        if (request == null || !request.isValid()) {
            log.error("Invalid email request");
            return;
        }

        if (!isValidEmail(request.getTo())) {
            log.error("Invalid recipient email: {}", request.getTo());
            return;
        }

        EmailAudit audit = null;
        try {
            // Create audit record
            audit = EmailAudit.builder()
                .recipientEmail(request.getTo())
                .subject(request.getSubject())
                .messageType(messageType)
                .status(EmailAudit.EmailStatus.SENDING)
                .templateName(request.getTemplateName())
                .attemptCount(0)
                .build();

            if (request.isHtml()) {
                sendHtmlEmail(request);
            } else {
                sendPlainTextEmail(request);
            }

            // Mark as sent
            audit.setStatus(EmailAudit.EmailStatus.SENT);
            audit.setSentAt(LocalDateTime.now());
            audit.setAttemptCount(audit.getAttemptCount() + 1);

            log.info("Email sent successfully to: {}", request.getTo());

        } catch (MailException e) {
            log.error("Mail exception while sending email to: {}", request.getTo(), e);

            if (audit != null) {
                audit.setStatus(EmailAudit.EmailStatus.FAILED);
                audit.setLastError(e.getMessage());
                audit.setAttemptCount(audit.getAttemptCount() + 1);
            }

            throw e;

        } catch (Exception e) {
            log.error("Unexpected error sending email to: {}", request.getTo(), e);

            if (audit != null) {
                audit.setStatus(EmailAudit.EmailStatus.FAILED);
                audit.setLastError(e.getMessage());
                audit.setAttemptCount(audit.getAttemptCount() + 1);
            }

            throw new RuntimeException("Failed to send email", e);

        } finally {
            // Save audit record
            if (audit != null) {
                emailAuditRepository.save(audit);
            }
        }
    }

    /**
     * Send HTML email with MIME support
     */
    private void sendHtmlEmail(EmailRequest request) throws MessagingException, UnsupportedEncodingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom(fromAddress, fromName);
        helper.setTo(request.getTo());
        helper.setSubject(request.getSubject());
        helper.setText(request.getHtmlBody(), true);

        if (request.getCcRecipients() != null) {
            helper.setCc(request.getCcRecipients());
        }

        if (request.getBccRecipients() != null) {
            helper.setBcc(request.getBccRecipients());
        }

        if (request.getReplyTo() != null) {
            helper.setReplyTo(request.getReplyTo());
        } else {
            helper.setReplyTo(replyToAddress);
        }

        // Add attachments if any
        if (request.getAttachmentPaths() != null) {
            for (String filePath : request.getAttachmentPaths()) {
                File file = new File(filePath);
                if (file.exists()) {
                    helper.addAttachment(file.getName(), new FileSystemResource(file));
                } else {
                    log.warn("Attachment file not found: {}", filePath);
                }
            }
        }

        mailSender.send(message);
    }

    /**
     * Send plain text email
     */
    private void sendPlainTextEmail(EmailRequest request) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromAddress);
        message.setTo(request.getTo());
        message.setSubject(request.getSubject());
        message.setText(request.getBody());

        if (request.getCcRecipients() != null) {
            message.setCc(request.getCcRecipients());
        }

        if (request.getBccRecipients() != null) {
            message.setBcc(request.getBccRecipients());
        }

        if (request.getReplyTo() != null) {
            message.setReplyTo(request.getReplyTo());
        }

        mailSender.send(message);
    }

    /**
     * Validate email format
     */
    private boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email).matches();
    }

    /**
     * Format date for display
     */
    private String formatDate(LocalDateTime date) {
        if (date == null) return "";
        return date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy"));
    }

    /**
     * Format date and time for display
     */
    private String formatDateTime(LocalDateTime date) {
        if (date == null) return "";
        return date.format(DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm:ss"));
    }

    /**
     * Format currency for display
     */
    private String formatCurrency(BigDecimal amount) {
        if (amount == null) return "$0.00";
        return String.format("$%.2f", amount);
    }

    /**
     * Calculate days remaining until expiry
     */
    private long calculateDaysRemaining(LocalDateTime expiryDate) {
        if (expiryDate == null) return 0;
        return java.time.temporal.ChronoUnit.DAYS.between(LocalDateTime.now(), expiryDate);
    }

    /**
     * Send password reset email with full URL
     */
    @Async("emailExecutor")
    public void sendPasswordResetEmail(String email, String firstName, String resetUrl, int expiryMinutes) {
        try {
            if (!emailEnabled || email == null || email.isEmpty()) {
                log.warn("Email sending disabled or invalid recipient for password reset");
                return;
            }

            Map<String, Object> variables = new HashMap<>();
            variables.put("userName", firstName);
            variables.put("resetLink", resetUrl);
            variables.put("expiryMinutes", expiryMinutes);
            variables.put("requestTime", formatDateTime(LocalDateTime.now()));
            variables.put("expiryTime", formatDateTime(LocalDateTime.now().plusMinutes(expiryMinutes)));

            sendEmailWithTemplate(
                email,
                "Password Reset Request",
                "password-reset",
                variables,
                EmailAudit.EmailMessageType.PASSWORD_RESET
            );

            log.info("Password reset email sent to: {}", email);

        } catch (Exception e) {
            log.error("Error sending password reset email to: {}", email, e);
        }
    }

    /**
     * Send notification to admin users
     */
    @Async("emailExecutor")
    public void sendAdminNotification(String subject, String message) {
        try {
            if (!emailEnabled) {
                log.warn("Email sending disabled for admin notification");
                return;
            }

            // In production, fetch admin emails from database
            String adminEmail = "admin@pharmacy.com";
            
            EmailRequest request = EmailRequest.builder()
                    .to(adminEmail)
                    .subject(subject)
                    .body(message)
                    .htmlBody("<p>" + message.replace("\n", "<br/>") + "</p>")
                    .build();

            sendEmailWithRetry(request, EmailAudit.EmailMessageType.GENERAL_NOTIFICATION);
            log.info("Admin notification sent: {}", subject);

        } catch (Exception e) {
            log.error("Error sending admin notification: {}", subject, e);
        }
    }

    /**
     * Send urgent notification to admin users
     */
    @Async("emailExecutor")
    public void sendUrgentAdminNotification(String subject, String message) {
        try {
            if (!emailEnabled) {
                log.warn("Email sending disabled for urgent admin notification");
                return;
            }

            // In production, fetch admin emails from database
            String adminEmail = "admin@pharmacy.com";
            
            String urgentMessage = "⚠️ URGENT: " + message;
            
            EmailRequest request = EmailRequest.builder()
                    .to(adminEmail)
                    .subject("🚨 " + subject)
                    .body(urgentMessage)
                    .htmlBody("<h2 style='color:red;'>⚠️ URGENT</h2><p>" + 
                            urgentMessage.replace("\n", "<br/>") + "</p>")
                    .build();

            sendEmailWithRetry(request, EmailAudit.EmailMessageType.GENERAL_NOTIFICATION);
            log.warn("URGENT admin notification sent: {}", subject);

        } catch (Exception e) {
            log.error("Error sending urgent admin notification: {}", subject, e);
        }
    }

    /**
     * Send email with retry logic
     */
    @Retryable(
        retryFor = {MailException.class},
        maxAttempts = 3,
        backoff = @Backoff(delay = 2000, multiplier = 2.0)
    )
    private void sendEmailWithRetry(EmailRequest request, EmailAudit.EmailMessageType messageType) {
        try {
            EmailAudit audit = EmailAudit.builder()
                    .recipientEmail(request.getTo())
                    .subject(request.getSubject())
                    .messageType(messageType)
                    .status(EmailAudit.EmailStatus.QUEUED)
                    .build();

            if (request.getHtmlBody() != null && !request.getHtmlBody().isEmpty()) {
                sendHtmlEmail(request);
            } else {
                sendPlainTextEmail(request);
            }

            audit.setStatus(EmailAudit.EmailStatus.SENT);
            audit.setSentAt(LocalDateTime.now());
            audit.setAttemptCount(audit.getAttemptCount() + 1);

            log.info("Email sent successfully to: {}", request.getTo());

        } catch (MailException e) {
            log.error("Mail exception while sending email to: {}", request.getTo(), e);
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error sending email to: {}", request.getTo(), e);
            throw new RuntimeException("Failed to send email", e);
        }
    }
}




