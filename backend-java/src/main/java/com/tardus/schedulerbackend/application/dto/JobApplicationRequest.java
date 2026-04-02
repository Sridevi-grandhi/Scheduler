package com.tardus.schedulerbackend.application.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public class JobApplicationRequest {
    @NotNull
    private Long userId;
    
    @NotBlank
    private String jobTitle;
    
    @NotBlank
    private String company;
    
    @NotBlank
    private String applicantName;
    
    @NotBlank
    @Email
    private String applicantEmail;
    
    @NotBlank
    private String applicantPhone;
    
    @NotBlank
    private String coverLetter;
    
    @NotBlank
    private String resumeUrl;
    
    // Constructors
    public JobApplicationRequest() {}
    
    public JobApplicationRequest(Long userId, String jobTitle, String company, String applicantName, 
                               String applicantEmail, String applicantPhone, String coverLetter, String resumeUrl) {
        this.userId = userId;
        this.jobTitle = jobTitle;
        this.company = company;
        this.applicantName = applicantName;
        this.applicantEmail = applicantEmail;
        this.applicantPhone = applicantPhone;
        this.coverLetter = coverLetter;
        this.resumeUrl = resumeUrl;
    }
    
    // Getters and Setters
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    
    public String getJobTitle() { return jobTitle; }
    public void setJobTitle(String jobTitle) { this.jobTitle = jobTitle; }
    
    public String getCompany() { return company; }
    public void setCompany(String company) { this.company = company; }
    
    public String getApplicantName() { return applicantName; }
    public void setApplicantName(String applicantName) { this.applicantName = applicantName; }
    
    public String getApplicantEmail() { return applicantEmail; }
    public void setApplicantEmail(String applicantEmail) { this.applicantEmail = applicantEmail; }
    
    public String getApplicantPhone() { return applicantPhone; }
    public void setApplicantPhone(String applicantPhone) { this.applicantPhone = applicantPhone; }
    
    public String getCoverLetter() { return coverLetter; }
    public void setCoverLetter(String coverLetter) { this.coverLetter = coverLetter; }
    
    public String getResumeUrl() { return resumeUrl; }
    public void setResumeUrl(String resumeUrl) { this.resumeUrl = resumeUrl; }
}

