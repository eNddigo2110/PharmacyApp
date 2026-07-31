package com.pharmacy.service;

import com.pharmacy.dto.EmailRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.util.Locale;
import java.util.Map;

/**
 * Service for managing email templates.
 * Handles template loading, rendering with Thymeleaf,
 * and dynamic content injection.
 */
@Service
@Slf4j
public class EmailTemplateService {

    @Autowired
    private TemplateEngine emailTemplateEngine;

    /**
     * Render email template with variables
     *
     * @param templateName Template name (without .html)
     * @param variables Template variables for content injection
     * @return Rendered HTML content
     */
    public String renderTemplate(String templateName, Map<String, Object> variables) {
        try {
            Context context = new Context(Locale.ENGLISH);

            if (variables != null) {
                variables.forEach(context::setVariable);
            }

            // Add default variables
            addDefaultVariables(context);

            String rendered = emailTemplateEngine.process(templateName, context);

            log.debug("Template '{}' rendered successfully", templateName);
            return rendered;

        } catch (Exception e) {
            log.error("Error rendering template: {}", templateName, e);
            throw new RuntimeException("Failed to render email template: " + templateName, e);
        }
    }

    /**
     * Render email template with single variable
     */
    public String renderTemplate(String templateName, String varName, Object varValue) {
        Context context = new Context(Locale.ENGLISH);
        context.setVariable(varName, varValue);
        addDefaultVariables(context);

        return emailTemplateEngine.process(templateName, context);
    }

    /**
     * Add default variables available to all templates
     */
    private void addDefaultVariables(Context context) {
        context.setVariable("currentYear", java.time.Year.now().getValue());
        context.setVariable("pharmacyName", "Pharmacy Management System");
        context.setVariable("supportEmail", "support@pharmacy.com");
        context.setVariable("supportPhone", "+1-800-PHARMACY");
    }

    /**
     * Build email request from template
     *
     * @param templateName Template name
     * @param subject Email subject
     * @param recipientEmail Recipient email
     * @param variables Template variables
     * @return EmailRequest ready to send
     */
    public EmailRequest buildEmailRequest(String templateName, String subject, 
                                         String recipientEmail, Map<String, Object> variables) {
        String htmlContent = renderTemplate(templateName, variables);

        return EmailRequest.builder()
            .to(recipientEmail)
            .subject(subject)
            .htmlBody(htmlContent)
            .templateName(templateName)
            .templateVars(variables)
            .html(true)
            .async(true)
            .build();
    }

    /**
     * Validate template exists and is readable
     */
    public boolean templateExists(String templateName) {
        try {
            Context context = new Context(Locale.ENGLISH);
            emailTemplateEngine.process(templateName, context);
            return true;
        } catch (Exception e) {
            log.warn("Template not found or not readable: {}", templateName);
            return false;
        }
    }

    /**
     * Get template version / metadata
     */
    public String getTemplateVersion(String templateName) {
        return "1.0"; // Can be enhanced to read from metadata
    }

    /**
     * Verify template variables are properly replaced
     */
    public boolean verifyTemplateVariables(String templateName, Map<String, Object> variables) {
        try {
            String rendered = renderTemplate(templateName, variables);
            // Check for unreplaced template variables
            return !rendered.contains("${") && !rendered.contains("[[");
        } catch (Exception e) {
            log.error("Error verifying template variables", e);
            return false;
        }
    }
}
