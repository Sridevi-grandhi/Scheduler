const API_BASE_URL = 'http://localhost:8080/api';

// Import auth service to get authentication headers
import { authService } from './authService';

export interface JobApplicationData {
  id?: number;
  userId: number;
  jobTitle: string;
  company: string;
  applicantName: string;
  applicantEmail: string;
  applicantPhone: string;
  coverLetter: string;
  resumeUrl: string;
  status: 'SUBMITTED' | 'UNDER_REVIEW' | 'SHORTLISTED' | 'INTERVIEW_SCHEDULED' | 'INTERVIEWED' | 'ACCEPTED' | 'REJECTED' | 'WITHDRAWN';
  interviewDate?: string;
  meetingLink?: string;
  notes?: string;
  createdAt?: string;
  updatedAt?: string;
}

export interface JobApplicationRequest {
  userId: number;
  jobTitle: string;
  company: string;
  applicantName: string;
  applicantEmail: string;
  applicantPhone: string;
  coverLetter: string;
  resumeUrl: string;
}

export const applicationService = {
  // Submit a new job application
  async submitApplication(application: JobApplicationRequest): Promise<JobApplicationData> {
    const response = await fetch(`${API_BASE_URL}/applications`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        ...authService.getAuthHeader(),
      },
      body: JSON.stringify(application),
    });

    if (!response.ok) {
      throw new Error('Failed to submit application');
    }

    return response.json();
  },

  // Get applications for a specific user
  async getUserApplications(userId: number): Promise<JobApplicationData[]> {
    const response = await fetch(`${API_BASE_URL}/applications?userId=${userId}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        ...authService.getAuthHeader(),
      },
    });

    if (!response.ok) {
      throw new Error('Failed to fetch applications');
    }

    return response.json();
  },

  // Get applications by email (fallback method)
  async getUserApplicationsByEmail(email: string): Promise<JobApplicationData[]> {
    const response = await fetch(`${API_BASE_URL}/applications?email=${encodeURIComponent(email)}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        ...authService.getAuthHeader(),
      },
    });

    if (!response.ok) {
      throw new Error('Failed to fetch applications');
    }

    return response.json();
  },

  // Get a specific application by ID
  async getApplication(id: number): Promise<JobApplicationData> {
    const response = await fetch(`${API_BASE_URL}/applications/${id}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
        ...authService.getAuthHeader(),
      },
    });

    if (!response.ok) {
      throw new Error('Failed to fetch application');
    }

    return response.json();
  },

  // Update application status (admin function)
  async updateApplicationStatus(
    id: number, 
    status: JobApplicationData['status'], 
    interviewDate?: string, 
    meetingLink?: string, 
    notes?: string
  ): Promise<JobApplicationData> {
    const params = new URLSearchParams({
      status,
      ...(interviewDate && { interviewDate }),
      ...(meetingLink && { meetingLink }),
      ...(notes && { notes }),
    });

    const response = await fetch(`${API_BASE_URL}/applications/${id}/status?${params}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
        ...authService.getAuthHeader(),
      },
    });

    if (!response.ok) {
      throw new Error('Failed to update application status');
    }

    return response.json();
  },
};
