package com.tardus.schedulerbackend.employee;

import com.tardus.schedulerbackend.service.EmailService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.util.StringUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/api/employees")
@Validated
public class EmployeeController {

    private final EmployeeRepository repository;
    private final EmailService emailService;

    public EmployeeController(EmployeeRepository repository, EmailService emailService) {
        this.repository = repository;
        this.emailService = emailService;
    }

    @PostMapping(consumes = {"multipart/form-data", "application/x-www-form-urlencoded"})
    public ResponseEntity<?> createEmployee(
            @RequestParam String name,
            @RequestParam String email,
            @RequestParam String phone,
            @RequestParam String address,
            @RequestParam String officeLocation,
            @RequestParam(value = "jobTitle", required = false) String jobTitle,
            @RequestParam(value = "jobDescription", required = false) String jobDescription,
            @RequestParam(value = "resume", required = false) MultipartFile resume
    ) throws IOException {
        if (StringUtils.hasText(name) && StringUtils.hasText(email) && StringUtils.hasText(phone)
                && StringUtils.hasText(address) && StringUtils.hasText(officeLocation)) {

            Employee employee = new Employee();
            employee.setName(name);
            employee.setEmail(email);
            employee.setPhone(phone);
            employee.setAddress(address);
            employee.setOfficeLocation(officeLocation);
            employee.setJobTitle(jobTitle != null ? jobTitle : "Not specified");
            employee.setJobDescription(jobDescription != null ? jobDescription : "");
            employee.setAppliedDate(LocalDateTime.now());
            
            if (resume != null && !resume.isEmpty()) {
                employee.setResumeData(resume.getBytes());
                employee.setResumeContentType(resume.getContentType());
                String original = resume.getOriginalFilename() == null ? "file" : resume.getOriginalFilename();
                employee.setResumeFilename(original);
            }

            Employee saved = repository.save(employee);
            
            // Send confirmation email
            emailService.sendApplicationConfirmation(
                saved.getName(), 
                saved.getEmail(), 
                saved.getJobTitle(), 
                saved.getOfficeLocation()
            );

            return ResponseEntity.status(201).body(Map.of(
                    "success", true,
                    "id", saved.getId(),
                    "officeLocation", saved.getOfficeLocation()
            ));
        }
        return ResponseEntity.badRequest().body(Map.of("error", "Missing required fields"));
    }

    @GetMapping("/{id}/resume")
    public ResponseEntity<byte[]> downloadResume(@PathVariable Long id) {
        return repository.findById(id)
                .filter(e -> e.getResumeData() != null)
                .map(e -> ResponseEntity.ok()
                        .contentType(MediaType.parseMediaType(e.getResumeContentType() != null ? e.getResumeContentType() : "application/octet-stream"))
                        .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + (e.getResumeFilename() != null ? e.getResumeFilename() : "resume") + "\"")
                        .body(e.getResumeData()))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<?> updateApplicationStatus(
            @PathVariable Long id,
            @RequestParam String status
    ) {
        return repository.findById(id)
                .map(employee -> {
                    employee.setApplicationStatus(status);
                    Employee saved = repository.save(employee);
                    
                    // Send status update email
                    emailService.sendStatusUpdate(
                        saved.getName(),
                        saved.getEmail(),
                        saved.getJobTitle(),
                        saved.getApplicationStatus()
                    );
                    
                    return ResponseEntity.ok(Map.of(
                        "success", true,
                        "id", saved.getId(),
                        "status", saved.getApplicationStatus()
                    ));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @PostMapping("/{id}/interview")
    public ResponseEntity<?> scheduleInterview(
            @PathVariable Long id,
            @RequestParam String interviewDate,
            @RequestParam String interviewTime,
            @RequestParam String meetingLink
    ) {
        return repository.findById(id)
                .map(employee -> {
                    // Update status to interview scheduled
                    employee.setApplicationStatus("Interview Scheduled");
                    Employee saved = repository.save(employee);
                    
                    // Send interview scheduled email
                    emailService.sendInterviewScheduled(
                        saved.getName(),
                        saved.getEmail(),
                        saved.getJobTitle(),
                        interviewDate,
                        interviewTime,
                        meetingLink
                    );
                    
                    return ResponseEntity.ok(Map.of(
                        "success", true,
                        "id", saved.getId(),
                        "status", saved.getApplicationStatus(),
                        "interviewDate", interviewDate,
                        "interviewTime", interviewTime
                    ));
                })
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}


