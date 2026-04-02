package com.tardus.schedulerbackend.application;

import com.tardus.schedulerbackend.application.dto.JobApplicationRequest;
import com.tardus.schedulerbackend.application.dto.JobApplicationResponse;
import com.tardus.schedulerbackend.service.EmailService;
import com.tardus.schedulerbackend.user.User;
import com.tardus.schedulerbackend.user.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.validation.Valid;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/applications")
@CrossOrigin(origins = "http://localhost:5173")
public class JobApplicationController {
    
    private static final Logger logger = LoggerFactory.getLogger(JobApplicationController.class);
    
    @Autowired
    private JobApplicationRepository applicationRepository;
    
    @Autowired
    private EmailService emailService;
    
    @Autowired
    private ApplicationUpdateService updateService;
    
    @Autowired
    private UserRepository userRepository;
    
    @PostMapping
    public ResponseEntity<JobApplicationResponse> submitApplication(
            @Valid @RequestBody JobApplicationRequest request,
            Authentication authentication) {
        try {
            // Get authenticated user's email
            String authenticatedUserEmail = getAuthenticatedUserEmail(authentication);
            if (authenticatedUserEmail == null) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "User not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            }
            
            // Get authenticated user details
            User authenticatedUser = userRepository.findByEmail(authenticatedUserEmail)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
            
            JobApplication application = new JobApplication(
                request.getUserId(),
                request.getJobTitle(),
                request.getCompany(),
                request.getApplicantName(),
                request.getApplicantEmail(), // Keep form email for records
                request.getApplicantPhone(),
                request.getCoverLetter(),
                request.getResumeUrl()
            );
            
            JobApplication savedApplication = applicationRepository.save(application);
            
            // Extract location from job title or cover letter
            String location = extractLocation(request.getJobTitle(), request.getCoverLetter());
            
            // Send confirmation email to authenticated user's email (not form email)
            // This ensures emails go to the logged-in user's account email, not the form email
            logger.info("Sending application confirmation email to authenticated user: {}", authenticatedUserEmail);
            emailService.sendApplicationConfirmation(
                authenticatedUser.getFullName(), // Use authenticated user's name
                authenticatedUserEmail, // Use authenticated user's email (from account, not form)
                request.getJobTitle(),
                location
            );
            
            // Notify via SSE
            updateService.notifyApplicationUpdate(
                savedApplication.getUserId(),
                authenticatedUserEmail, // Use authenticated user's email
                savedApplication
            );
            
            JobApplicationResponse response = convertToResponse(savedApplication);
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            logger.error("Error submitting application: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to submit application: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    @GetMapping
    public ResponseEntity<List<JobApplicationResponse>> getApplications(
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String email) {
        try {
            List<JobApplication> applications;
            
            if (userId != null) {
                applications = applicationRepository.findByUserIdOrderByCreatedAtDesc(userId);
            } else if (email != null) {
                applications = applicationRepository.findByApplicantEmailOrderByCreatedAtDesc(email);
            } else {
                return ResponseEntity.badRequest().build();
            }
            
            List<JobApplicationResponse> responses = applications.stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
            
            return ResponseEntity.ok(responses);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<JobApplicationResponse> getApplication(@PathVariable Long id) {
        try {
            JobApplication application = applicationRepository.findById(id).orElse(null);
            if (application == null) {
                return ResponseEntity.notFound().build();
            }
            
            JobApplicationResponse response = convertToResponse(application);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    @PutMapping("/{id}/status")
    public ResponseEntity<JobApplicationResponse> updateStatus(
            @PathVariable Long id,
            @RequestParam ApplicationStatus status,
            @RequestParam(required = false) LocalDateTime interviewDate,
            @RequestParam(required = false) String meetingLink,
            @RequestParam(required = false) String notes,
            Authentication authentication) {
        try {
            // Get authenticated user's email
            String authenticatedUserEmail = getAuthenticatedUserEmail(authentication);
            if (authenticatedUserEmail == null) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "User not authenticated");
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(null);
            }
            
            // Get authenticated user details
            User authenticatedUser = userRepository.findByEmail(authenticatedUserEmail)
                .orElseThrow(() -> new RuntimeException("Authenticated user not found"));
            
            JobApplication application = applicationRepository.findById(id).orElse(null);
            if (application == null) {
                return ResponseEntity.notFound().build();
            }
            
            ApplicationStatus oldStatus = application.getStatus();
            application.setStatus(status);
            
            if (interviewDate != null) {
                application.setInterviewDate(interviewDate);
            }
            if (meetingLink != null) {
                application.setMeetingLink(meetingLink);
            }
            if (notes != null) {
                application.setNotes(notes);
            }
            
            JobApplication savedApplication = applicationRepository.save(application);
            
            // Send email notification for ALL status changes
            // Get the application owner's email from their account (logged-in user)
            String recipientEmail = authenticatedUserEmail;
            String recipientName = authenticatedUser.getFullName();
            
            // If application has a userId, get that user's email from their account
            // This ensures we use the logged-in user's account email, not any form email
            if (application.getUserId() != null) {
                User applicationOwner = userRepository.findById(application.getUserId()).orElse(null);
                if (applicationOwner != null) {
                    recipientEmail = applicationOwner.getEmail(); // Use account email from database
                    recipientName = applicationOwner.getFullName();
                    logger.info("Status changed from {} to {}. Sending email to application owner: {}", 
                        oldStatus, status, recipientEmail);
                } else {
                    logger.warn("Application owner not found for userId: {}, using authenticated user email", application.getUserId());
                }
            } else {
                logger.info("Status changed from {} to {}. Sending email to authenticated user: {}", 
                    oldStatus, status, recipientEmail);
            }
            
            // Send appropriate email based on status and available details
            // Always send email for ANY status change
            if (status == ApplicationStatus.INTERVIEW_SCHEDULED && interviewDate != null && meetingLink != null) {
                // Special handling for interview scheduled with details
                emailService.sendInterviewScheduled(
                    recipientName,
                    recipientEmail, // User's account email, not form email
                    application.getJobTitle(),
                    interviewDate.toString(),
                    interviewDate.toString(),
                    meetingLink
                );
            } else if (interviewDate != null || meetingLink != null) {
                // Status update with additional details
                emailService.sendStatusUpdateWithDetails(
                    recipientName,
                    recipientEmail, // User's account email, not form email
                    application.getJobTitle(),
                    status.toString(),
                    interviewDate != null ? interviewDate.toString() : null,
                    meetingLink
                );
            } else {
                // Standard status update for all other status changes
                // This covers: SUBMITTED, UNDER_REVIEW, SHORTLISTED, ACCEPTED, REJECTED, WITHDRAWN, INTERVIEWED
                emailService.sendStatusUpdate(
                    recipientName,
                    recipientEmail, // User's account email, not form email
                    application.getJobTitle(),
                    status.toString()
                );
            }
            
            // Notify via SSE (use recipient email for status updates)
            updateService.notifyApplicationUpdate(
                savedApplication.getUserId(),
                recipientEmail, // Use application owner's email
                savedApplication
            );
            
            JobApplicationResponse response = convertToResponse(savedApplication);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Error updating application status: {}", e.getMessage(), e);
            Map<String, String> error = new HashMap<>();
            error.put("message", "Failed to update application status: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }
    
    /**
     * Helper method to get authenticated user's email from Authentication object
     * This extracts the email from the JWT token/authentication context
     * Returns the logged-in user's account email, not any form-submitted email
     */
    private String getAuthenticatedUserEmail(Authentication authentication) {
        if (authentication == null) {
            logger.warn("Authentication object is null - user not authenticated");
            return null;
        }
        // Authentication.getName() returns the username (email in our case)
        String email = authentication.getName();
        logger.debug("Extracted authenticated user email: {}", email);
        return email;
    }
    
    private String extractLocation(String jobTitle, String coverLetter) {
        // Try to extract from job title first (format: "Job Title – Location")
        if (jobTitle != null && jobTitle.contains("–")) {
            String[] parts = jobTitle.split("–", 2);
            if (parts.length == 2) {
                String location = parts[1].trim();
                if (!location.isEmpty()) {
                    return location;
                }
            }
        }
        
        // Try to extract from cover letter (format: "at {Location}")
        if (coverLetter != null && coverLetter.contains(" at ")) {
            String[] parts = coverLetter.split(" at ");
            if (parts.length >= 2) {
                String locationPart = parts[1].split("\\.")[0].trim();
                if (!locationPart.isEmpty()) {
                    return locationPart;
                }
            }
        }
        
        // Default fallback
        return null; // EmailService will handle null and extract from job title
    }
    
    private JobApplicationResponse convertToResponse(JobApplication application) {
        return new JobApplicationResponse(
            application.getId(),
            application.getUserId(),
            application.getJobTitle(),
            application.getCompany(),
            application.getApplicantName(),
            application.getApplicantEmail(),
            application.getApplicantPhone(),
            application.getCoverLetter(),
            application.getResumeUrl(),
            application.getStatus(),
            application.getInterviewDate(),
            application.getMeetingLink(),
            application.getNotes(),
            application.getCreatedAt(),
            application.getUpdatedAt()
        );
    }
}

