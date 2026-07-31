package com.pharmacy.dto;

import lombok.*;
import java.util.HashMap;
import java.util.Map;

/**
 * DTO for email requests.
 * Encapsulates all information needed to send an email.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EmailRequest {

    /**
     * Recipient email address
     */
    @NonNull
    private String to;

    /**
     * Email subject line
     */
    @NonNull
    private String subject;

    /**
     * Plain text email body
     */
    private String body;

    /**
     * HTML email body
     */
    private String htmlBody;

    /**
     * Template name (without .html extension)
     * If provided, will use template rendering instead of plain body
     */
    private String templateName;

    /**
     * Template variables for dynamic content injection
     */
    @Builder.Default
    private Map<String, Object> templateVars = new HashMap<>();

    /**
     * File paths for attachments
     */
    private String[] attachmentPaths;

    /**
     * Reply-to email address
     */
    private String replyTo;

    /**
     * CC recipients
     */
    private String[] ccRecipients;

    /**
     * BCC recipients
     */
    private String[] bccRecipients;

    /**
     * Email priority (LOW, NORMAL, HIGH)
     */
    @Builder.Default
    private EmailPriority priority = EmailPriority.NORMAL;

    /**
     * Whether this is an HTML email
     */
    @Builder.Default
    private boolean html = true;

    /**
     * Async send flag
     */
    @Builder.Default
    private boolean async = true;

    /**
     * Message type for audit tracking
     */
    private String messageType;

    public enum EmailPriority {
        LOW(5),
        NORMAL(3),
        HIGH(1);

        private final int value;

        EmailPriority(int value) {
            this.value = value;
        }

        public int getValue() {
            return value;
        }
    }

    /**
     * Add a template variable
     */
    public EmailRequest addVariable(String key, Object value) {
        if (this.templateVars == null) {
            this.templateVars = new HashMap<>();
        }
        this.templateVars.put(key, value);
        return this;
    }

    /**
     * Validate email request
     */
    public boolean isValid() {
        return to != null && !to.isEmpty() &&
               subject != null && !subject.isEmpty() &&
               ((body != null && !body.isEmpty()) ||
                (htmlBody != null && !htmlBody.isEmpty()) ||
                (templateName != null && !templateName.isEmpty()));
    }
}
