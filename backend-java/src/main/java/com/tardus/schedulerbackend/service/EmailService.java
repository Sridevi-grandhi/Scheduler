package com.tardus.schedulerbackend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class EmailService {
    
    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    
    @Autowired(required = false)
    private JavaMailSender mailSender;
    
    @Value("${app.mail.from:noreply@tardusinc.com}")
    private String fromEmail;
    
    public void sendApplicationConfirmation(String applicantName, String applicantEmail, String jobTitle, String officeLocation) {
        String subject = "Application Received - " + jobTitle;
        String body = buildApplicationConfirmationEmail(applicantName, jobTitle, officeLocation);
        String applicationDate = LocalDateTime.now().format(DateTimeFormatter.ofPattern("MMMM dd, yyyy 'at' h:mm a"));
        
        logger.info("Attempting to send application confirmation email to: {}", applicantEmail);
        
        // Try to send actual email if mail sender is configured
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(applicantEmail);
                message.setSubject(subject);
                message.setText(body.replace("{APPLICATION_DATE}", applicationDate));
                
                logger.debug("Sending email - From: {}, To: {}, Subject: {}", fromEmail, applicantEmail, subject);
                mailSender.send(message);
                
                logger.info("=== EMAIL SENT SUCCESSFULLY ===");
                logger.info("To: {}", applicantEmail);
                logger.info("Subject: {}", subject);
                logger.info("Application Date: {}", applicationDate);
                logger.info("========================");
            } catch (Exception e) {
                logger.error("=== EMAIL SEND FAILED ===");
                logger.error("To: {}", applicantEmail);
                logger.error("Error: {}", e.getMessage());
                logger.error("Full stack trace:", e);
                logger.error("Make sure MAIL_USERNAME and MAIL_PASSWORD are set correctly.");
                logger.error("========================");
                // Fall back to logging
                logEmailContent(applicantEmail, subject, body, applicationDate);
            }
        } else {
            // If email is not configured, just log
            logger.warn("=== EMAIL SERVICE NOT CONFIGURED ===");
            logger.warn("JavaMailSender bean is null. Email credentials may not be set.");
            logger.warn("To enable email sending, set the following environment variables:");
            logger.warn("  - MAIL_USERNAME (your email or SMTP username)");
            logger.warn("  - MAIL_PASSWORD (your email password or app password)");
            logger.warn("  - MAIL_FROM (sender email address, optional)");
            logger.warn("Email content will be logged below instead:");
            logEmailContent(applicantEmail, subject, body, applicationDate);
        }
    }
    
    private void logEmailContent(String applicantEmail, String subject, String body, String applicationDate) {
        logger.info("=== EMAIL NOTIFICATION (LOGGED - Email not configured) ===");
        logger.info("To: {}", applicantEmail);
        logger.info("Subject: {}", subject);
        if (applicationDate != null) {
            logger.info("Application Date: {}", applicationDate);
            logger.info("Body:\n{}", body.replace("{APPLICATION_DATE}", applicationDate));
        } else {
            logger.info("Body:\n{}", body);
        }
        logger.info("========================");
    }
    
    public void sendStatusUpdate(String applicantName, String applicantEmail, String jobTitle, String status) {
        String subject = "Application Status Update - " + jobTitle;
        String body = buildStatusUpdateEmail(applicantName, jobTitle, status);
        
        logger.info("Attempting to send status update email to: {}", applicantEmail);
        
        // Try to send actual email if mail sender is configured
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(applicantEmail);
                message.setSubject(subject);
                message.setText(body);
                
                logger.debug("Sending status update email - From: {}, To: {}, Subject: {}", fromEmail, applicantEmail, subject);
                mailSender.send(message);
                
                logger.info("=== STATUS UPDATE EMAIL SENT SUCCESSFULLY ===");
                logger.info("To: {}", applicantEmail);
                logger.info("Subject: {}", subject);
                logger.info("Status: {}", status);
                logger.info("========================");
            } catch (Exception e) {
                logger.error("=== STATUS UPDATE EMAIL SEND FAILED ===");
                logger.error("To: {}", applicantEmail);
                logger.error("Error: {}", e.getMessage());
                logger.error("Full stack trace:", e);
                logger.error("========================");
                // Fall back to logging
                logEmailContent(applicantEmail, subject, body, null);
            }
        } else {
            // If email is not configured, just log
            logger.warn("Email service not configured. Status update email will be logged only.");
            logEmailContent(applicantEmail, subject, body, null);
        }
    }
    
    public void sendStatusUpdateWithDetails(String applicantName, String applicantEmail, String jobTitle, 
                                          String status, String interviewDate, String meetingLink) {
        String subject = "Application Status Update - " + jobTitle;
        String body = buildStatusUpdateEmailWithDetails(applicantName, jobTitle, status, interviewDate, meetingLink);
        
        logger.info("Attempting to send status update email with details to: {}", applicantEmail);
        
        // Try to send actual email if mail sender is configured
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(applicantEmail);
                message.setSubject(subject);
                message.setText(body);
                
                logger.debug("Sending status update email - From: {}, To: {}, Subject: {}", fromEmail, applicantEmail, subject);
                mailSender.send(message);
                
                logger.info("=== STATUS UPDATE EMAIL SENT SUCCESSFULLY ===");
                logger.info("To: {}", applicantEmail);
                logger.info("Subject: {}", subject);
                logger.info("Status: {}", status);
                logger.info("========================");
            } catch (Exception e) {
                logger.error("=== STATUS UPDATE EMAIL SEND FAILED ===");
                logger.error("To: {}", applicantEmail);
                logger.error("Error: {}", e.getMessage());
                logger.error("Full stack trace:", e);
                logger.error("========================");
                // Fall back to logging
                logEmailContent(applicantEmail, subject, body, null);
            }
        } else {
            // If email is not configured, just log
            logger.warn("Email service not configured. Status update email will be logged only.");
            logEmailContent(applicantEmail, subject, body, null);
        }
    }
    
    public void sendInterviewScheduled(String applicantName, String applicantEmail, String jobTitle, 
                                     String interviewDate, String interviewTime, String meetingLink) {
        String subject = "Interview Scheduled - " + jobTitle;
        String body = buildInterviewScheduledEmail(applicantName, jobTitle, interviewDate, interviewTime, meetingLink);
        
        logger.info("Attempting to send interview scheduled email to: {}", applicantEmail);
        
        // Try to send actual email if mail sender is configured
        if (mailSender != null) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(fromEmail);
                message.setTo(applicantEmail);
                message.setSubject(subject);
                message.setText(body);
                
                logger.debug("Sending interview scheduled email - From: {}, To: {}, Subject: {}", fromEmail, applicantEmail, subject);
                mailSender.send(message);
                
                logger.info("=== INTERVIEW SCHEDULED EMAIL SENT SUCCESSFULLY ===");
                logger.info("To: {}", applicantEmail);
                logger.info("Subject: {}", subject);
                logger.info("========================");
            } catch (Exception e) {
                logger.error("=== INTERVIEW SCHEDULED EMAIL SEND FAILED ===");
                logger.error("To: {}", applicantEmail);
                logger.error("Error: {}", e.getMessage());
                logger.error("Full stack trace:", e);
                logger.error("========================");
                // Fall back to logging
                logEmailContent(applicantEmail, subject, body, null);
            }
        } else {
            // If email is not configured, just log
            logger.warn("Email service not configured. Interview scheduled email will be logged only.");
            logEmailContent(applicantEmail, subject, body, null);
        }
    }
    
    private String buildApplicationConfirmationEmail(String applicantName, String jobTitle, String officeLocation) {
        // Extract location from job title if it contains location (format: "Job Title – Location")
        String location = officeLocation;
        if (location == null || location.isEmpty()) {
            // Try to extract from job title (e.g., "Software Engineer – Irving, TX")
            if (jobTitle != null && jobTitle.contains("–")) {
                String[] parts = jobTitle.split("–", 2);
                if (parts.length == 2) {
                    location = parts[1].trim();
                }
            }
            if (location == null || location.isEmpty()) {
                location = "Not specified";
            }
        }
        
        return String.format("""
            Dear %s,
            
            Thank you for applying to TARDUS Inc.!
            
            We have successfully received your job application. Here are the details:
            
            Job Title: %s
            Location: %s
            Application Date: {APPLICATION_DATE}
            
            Your application is now under review by our hiring team. We will contact you within 5-7 business days with an update on your application status.
            
            In the meantime, you can track your application status on our careers page.
            
            Thank you for your interest in joining our team!
            
            Best regards,
            TARDUS Inc. Hiring Team
            
            ---
            This is an automated message. Please do not reply to this email.
            """, applicantName, jobTitle, location);
    }
    
    private String buildStatusUpdateEmail(String applicantName, String jobTitle, String status) {
        return String.format("""
            Dear %s,
            
            We have an update on your application for the position of:
            %s
            
            Status: %s
            
            %s
            
            Best regards,
            TARDUS Inc. Hiring Team
            
            ---
            This is an automated message. Please do not reply to this email.
            """, applicantName, jobTitle, status, getStatusMessage(status));
    }
    
    private String buildInterviewScheduledEmail(String applicantName, String jobTitle, String interviewDate, 
                                              String interviewTime, String meetingLink) {
        return String.format("""
            Dear %s,
            
            Great news! We would like to schedule an interview with you for the position of:
            %s
            
            Interview Details:
            Date: %s
            Time: %s
            Meeting Link: %s
            
            Please confirm your availability by replying to this email or contacting our HR team.
            
            We look forward to speaking with you!
            
            Best regards,
            TARDUS Inc. Hiring Team
            
            ---
            This is an automated message. Please do not reply to this email.
            """, applicantName, jobTitle, interviewDate, interviewTime, meetingLink);
    }
    
    private String getStatusMessage(String status) {
        return switch (status.toLowerCase()) {
            case "under review" -> "Your application is currently being reviewed by our hiring team. We will contact you soon with next steps.";
            case "shortlisted" -> "Congratulations! You have been shortlisted for this position. We will contact you soon to schedule the next steps in our hiring process.";
            case "interview scheduled" -> "Your interview has been scheduled. Please check your email for interview details and meeting link.";
            case "rejected" -> "Thank you for your interest in TARDUS Inc. Unfortunately, we have decided to move forward with other candidates for this position. We encourage you to apply for other opportunities that match your skills.";
            default -> "Your application status has been updated. Please contact our HR team if you have any questions.";
        };
    }
    
    private String buildStatusUpdateEmailWithDetails(String applicantName, String jobTitle, String status, 
                                                    String interviewDate, String meetingLink) {
        return String.format("""
            Dear %s,
            
            We have an update on your application for the position of:
            %s
            
            Status: %s
            """, applicantName, jobTitle, status) +
            (interviewDate != null ? "\nInterview Date: " + interviewDate + "\n" : "") +
            (meetingLink != null && !meetingLink.isEmpty() ? "Meeting Link: " + meetingLink + "\n" : "") +
            String.format("""
            
            %s
            
            Best regards,
            TARDUS Inc. Hiring Team
            
            ---
            This is an automated message. Please do not reply to this email.
            """, getStatusMessage(status));
    }
}
