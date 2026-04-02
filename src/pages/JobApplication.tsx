import { useEffect, useMemo, useState } from 'react';
import { TextInput } from '../components/inputs/TextInput';
import { FileInput } from '../components/inputs/FileInput';
import { Dropdown } from '../components/Dropdown';
import { Button } from '../components/Button';
import { applicationService, JobApplicationData } from '../services/applicationService';
import { useAuth } from '../contexts/AuthContext';

type Office = { id: string; label: string; lat: number; lng: number };
const OFFICES: Office[] = [
  { id: 'irving', label: 'Irving, TX', lat: 32.8140, lng: -96.9489 },
  { id: 'mckinney', label: 'McKinney, TX', lat: 33.1976, lng: -96.6153 },
  { id: 'santa-clara', label: 'Santa Clara, CA', lat: 37.3541, lng: -121.9552 },
  { id: 'tampa', label: 'Tampa, FL', lat: 27.9506, lng: -82.4572 },
  { id: 'pittsburgh', label: 'Pittsburgh, PA', lat: 40.4406, lng: -79.9959 },
];

function haversineMiles(a: { lat: number; lng: number }, b: { lat: number; lng: number }) {
  const R = 3958.8; // miles
  const dLat = (b.lat - a.lat) * Math.PI / 180;
  const dLng = (b.lng - a.lng) * Math.PI / 180;
  const lat1 = a.lat * Math.PI / 180;
  const lat2 = b.lat * Math.PI / 180;
  const sinDLat = Math.sin(dLat / 2);
  const sinDLng = Math.sin(dLng / 2);
  const h = sinDLat * sinDLat + Math.cos(lat1) * Math.cos(lat2) * sinDLng * sinDLng;
  return 2 * R * Math.asin(Math.min(1, Math.sqrt(h)));
}

export function JobApplication() {
  const { user, isAuthenticated } = useAuth();
  
  // Static job openings data (sample)
  const jobOpenings = [
    {
      title: 'Software Engineer – Irving, TX',
      meta: 'Full-time • Posted: Oct 10, 2025',
      description: 'Build scalable APIs and backend systems.'
    },
    {
      title: 'DevOps Engineer – Irving, TX',
      meta: 'Full-time • Posted: Oct 12, 2025',
      description: 'Implement CI/CD pipelines and manage cloud infrastructure.'
    },
    {
      title: 'AI Research Engineer – McKinney, TX',
      meta: 'Full-time • Posted: Oct 13, 2025',
      description: 'Develop machine learning models and prototypes.'
    },
    {
      title: 'UI/UX Designer – Tampa, FL',
      meta: 'Full-time • Posted: Oct 9, 2025',
      description: 'Design intuitive interfaces for web and mobile.'
    },
    {
      title: 'Data Analyst – Tampa, FL',
      meta: 'Full-time • Posted: Oct 8, 2025',
      description: 'Analyze business data and generate reports.'
    },
    {
      title: 'Frontend Developer – Pittsburgh, PA',
      meta: 'Full-time • Posted: Oct 11, 2025',
      description: 'Build responsive web pages using React and TypeScript.'
    },
    {
      title: 'AI Research Engineer – Santa Clara, CA',
      meta: 'Full-time • Posted: Oct 6, 2025',
      description: 'Develop machine learning models and prototypes.'
    },
    {
      title: 'Data Scientist – Santa Clara, CA',
      meta: 'Full-time • Posted: Oct 11, 2025',
      description: 'Build predictive models and AI-driven analytics solutions.'
    },
  ];

  // Removed placeholder data - now using real data from backend

  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phone, setPhone] = useState('');
  const [address, setAddress] = useState('');
  const [resume, setResume] = useState<File | null>(null);
  const [submitted, setSubmitted] = useState(false);
  const [selectedJob, setSelectedJob] = useState<{title: string, meta: string, description: string} | null>(null);
  const [nearestOfficeId, setNearestOfficeId] = useState<string>('irving');
  const [officeId, setOfficeId] = useState<string>('irving');
  const [userChangedOffice, setUserChangedOffice] = useState(false);
  const [geoError, setGeoError] = useState<string | null>(null);
  const [geocoding, setGeocoding] = useState(false);
  const [applications, setApplications] = useState<JobApplicationData[]>([]);
  const [loading, setLoading] = useState(false);

  // Load user applications on component mount (only when authenticated)
  useEffect(() => {
    const loadApplications = async () => {
      // Only load if user is authenticated
      if (!isAuthenticated || (!user?.id && !user?.email)) {
        setApplications([]);
        return;
      }
      
      setLoading(true);
      try {
        let userApplications;
        if (user?.id) {
          userApplications = await applicationService.getUserApplications(user.id);
        } else if (user?.email) {
          // Fallback to email-based lookup
          userApplications = await applicationService.getUserApplicationsByEmail(user.email);
        } else {
          setApplications([]);
          return;
        }
        setApplications(userApplications);
      } catch (error) {
        console.error('Failed to load applications:', error);
        setApplications([]);
      } finally {
        setLoading(false);
      }
    };

    loadApplications();
  }, [isAuthenticated, user?.id, user?.email]);

  // Connect to SSE for real-time updates
  useEffect(() => {
    // Only connect if user is authenticated
    if (!isAuthenticated || !user?.id && !user?.email) {
      return;
    }

    const eventSource = new EventSource(
      `${import.meta.env.VITE_API_URL || 'http://localhost:8080'}/api/application-updates?${user?.id ? `userId=${user.id}` : `email=${encodeURIComponent(user.email || '')}`}`
    );

    eventSource.addEventListener('connected', () => {
      console.log('SSE connection established for application updates');
    });

    eventSource.addEventListener('application-update', (event) => {
      try {
        const updatedApplication = JSON.parse(event.data);
        
        // Update the applications list with the new data
        setApplications((prevApplications) => {
          const index = prevApplications.findIndex(
            (app) => app.id === updatedApplication.id
          );
          
          if (index >= 0) {
            // Update existing application
            const updated = [...prevApplications];
            updated[index] = updatedApplication;
            return updated;
          } else {
            // Add new application
            return [updatedApplication, ...prevApplications];
          }
        });
        
        console.log('Application update received:', updatedApplication);
      } catch (error) {
        console.error('Failed to parse application update:', error);
      }
    });

    eventSource.onerror = (error) => {
      console.error('SSE connection error:', error);
      eventSource.close();
    };

    return () => {
      // Close SSE connection when user logs out or component unmounts
      eventSource.close();
    };
  }, [isAuthenticated, user?.id, user?.email]);

  // Clear all state when user logs out
  useEffect(() => {
    if (!isAuthenticated || !user) {
      // Clear all form fields
      setName('');
      setEmail('');
      setPhone('');
      setAddress('');
      setResume(null);
      setSubmitted(false);
      setSelectedJob(null);
      setApplications([]);
      setLoading(false);
      setGeoError(null);
      setGeocoding(false);
    }
  }, [isAuthenticated, user]);

  // Pre-fill form with user data when available
  useEffect(() => {
    if (isAuthenticated && user) {
      if (user.fullName && !name) {
        setName(user.fullName);
      }
      if (user.email && !email) {
        setEmail(user.email);
      }
    }
  }, [user, isAuthenticated, name, email]);

  function onApplyNow(job: {title: string, meta: string, description: string}) {
    setSelectedJob(job);
    const el = document.getElementById('job-application-form');
    if (el) {
      el.scrollIntoView({ behavior: 'smooth', block: 'start' });
    }
  }

  const selectedOffice = useMemo(() => {
    return OFFICES.find(o => o.id === officeId) ?? OFFICES[0];
  }, [officeId]);

  useEffect(() => {
    const key = import.meta.env.VITE_GOOGLE_MAPS_API_KEY as string | undefined;
    const query = address.trim();
    if (!query || query.length < 4) {
      setGeoError(null);
      setGeocoding(false);
      return;
    }
    let cancelled = false;
    setGeocoding(true);
    const timeout = setTimeout(async () => {
      try {
        if (!key) throw new Error('Missing Google Maps API key');
        const url = `https://maps.googleapis.com/maps/api/geocode/json?address=${encodeURIComponent(query)}&key=${key}`;
        const res = await fetch(url);
        const data = await res.json();
        if (cancelled) return;
        if (data.status !== 'OK' || !data.results?.[0]?.geometry?.location) {
          throw new Error('Address not found');
        }
        const { lat, lng } = data.results[0].geometry.location as { lat: number; lng: number };
        // Compute nearest
        let nearestId = OFFICES[0].id;
        let nearestDist = Infinity;
        for (const office of OFFICES) {
          const d = haversineMiles({ lat, lng }, { lat: office.lat, lng: office.lng });
          if (d < nearestDist) {
            nearestDist = d;
            nearestId = office.id;
          }
        }
        setNearestOfficeId(nearestId);
        if (!userChangedOffice) setOfficeId(nearestId);
        setGeoError(null);
      } catch (e: any) {
        setGeoError(e?.message || 'Failed to resolve address');
      } finally {
        if (!cancelled) setGeocoding(false);
      }
    }, 500);
    return () => { cancelled = true; clearTimeout(timeout); };
  }, [address, userChangedOffice]);

  async function onSubmit(e: React.FormEvent) {
    e.preventDefault();
    
    if (!user?.id) {
      alert('Please log in to submit an application.');
      return;
    }
    
    try {
      // Create application data
      const applicationData = {
        userId: user.id,
        jobTitle: selectedJob?.title || '',
        company: 'TARDUS Inc.',
        applicantName: name,
        applicantEmail: email,
        applicantPhone: phone,
        coverLetter: `I am interested in the ${selectedJob?.title} position at ${selectedOffice.label}. ${selectedJob?.description}`,
        resumeUrl: resume ? resume.name : 'No resume uploaded'
      };

      // Submit application using the application service
      const result = await applicationService.submitApplication(applicationData);
      console.log('Application submitted successfully:', result);
      
      // Refresh applications list
      let userApplications;
      if (user?.id) {
        userApplications = await applicationService.getUserApplications(user.id);
      } else if (user?.email) {
        userApplications = await applicationService.getUserApplicationsByEmail(user.email);
      }
      if (userApplications) {
        setApplications(userApplications);
      }
      
      setSubmitted(true);
      
      // Reset form
      setName('');
      setEmail('');
      setPhone('');
      setAddress('');
      setResume(null);
      setSelectedJob(null);
    } catch (error) {
      console.error('Error submitting application:', error);
      alert('Error submitting application. Please try again.');
    }
  }

  return (
    <div className="max-w-6xl mx-auto px-4 sm:px-6 lg:px-8 py-10">
      {/* Careers Header Sections */}
      <div className="grid grid-cols-1 lg:grid-cols-2 gap-6">
        {/* Left: Job Openings */}
        <section className="bg-white">
          <h3 className="text-xl font-semibold text-black">💼 Job Openings</h3>
          <p className="text-gray-600 mt-1">Explore exciting career opportunities at TARDUS Inc.</p>

          <div className="mt-4 space-y-5">
            {jobOpenings.map((job, idx) => (
              <div key={idx} className="bg-white border border-gray-200 rounded-xl shadow-sm p-5">
                <div className="flex items-start justify-between">
                  <div>
                    <div className="text-base font-semibold text-gray-900">{job.title}</div>
                    <div className="mt-1 text-sm text-gray-600">
                      <span className="inline-flex items-center">
                        {/* briefcase + calendar icons via emoji for simplicity */}
                        <span className="mr-2">🧑‍💼</span>
                        {job.meta}
                      </span>
                    </div>
                  </div>
                </div>
                <p className="mt-3 text-sm text-gray-700">{job.description}</p>
                <div className="mt-4">
                  <button onClick={() => onApplyNow(job)} className="inline-flex items-center px-4 py-2 rounded-md text-sm font-medium text-white bg-[#1a4fdc] hover:bg-[#153fb0] transition-colors">
                    Apply Now
                  </button>
                </div>
              </div>
            ))}
          </div>
        </section>

        {/* Right: My Application Status - Only show when user is logged in */}
        {isAuthenticated && user && (
          <section className="bg-white">
            <h3 className="text-xl font-semibold text-black">📊 My Application Status</h3>
            <p className="text-gray-600 mt-1">Track your recent job applications and their progress.</p>

            <div className="mt-4 space-y-5">
            {loading ? (
              <div className="bg-white border border-gray-200 rounded-xl shadow-sm p-8 text-center">
                <div className="text-gray-500 mb-4">
                  <svg className="animate-spin mx-auto h-8 w-8 text-gray-400" fill="none" viewBox="0 0 24 24">
                    <circle className="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" strokeWidth="4"></circle>
                    <path className="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8V0C5.373 0 0 5.373 0 12h4zm2 5.291A7.962 7.962 0 014 12H0c0 3.042 1.135 5.824 3 7.938l3-2.647z"></path>
                  </svg>
                </div>
                <p className="text-sm text-gray-600">Loading applications...</p>
              </div>
            ) : applications.length === 0 ? (
              // Empty state before any applications
              <div className="bg-white border border-gray-200 rounded-xl shadow-sm p-8 text-center">
                <div className="text-gray-500 mb-4">
                  <svg className="mx-auto h-12 w-12 text-gray-400" fill="none" viewBox="0 0 24 24" stroke="currentColor">
                    <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M9 12h6m-6 4h6m2 5H7a2 2 0 01-2-2V5a2 2 0 012-2h5.586a1 1 0 01.707.293l5.414 5.414a1 1 0 01.293.707V19a2 2 0 01-2 2z" />
                  </svg>
                </div>
                <h4 className="text-lg font-medium text-gray-900 mb-2">You haven't submitted any applications yet.</h4>
                <p className="text-sm text-gray-600 mb-4">Apply to a job to track your application status here.</p>
                <button 
                  onClick={() => {
                    const el = document.querySelector('.grid-cols-1.lg\\:grid-cols-2');
                    if (el) {
                      el.scrollIntoView({ behavior: 'smooth', block: 'start' });
                    }
                  }}
                  className="inline-flex items-center px-4 py-2 rounded-md text-sm font-medium text-white bg-[#1a4fdc] hover:bg-[#153fb0] transition-colors"
                >
                  Browse Jobs
                </button>
              </div>
            ) : (
              // Show actual applications from backend
              applications.map((application) => (
                <div key={application.id} className="bg-white border border-gray-200 rounded-xl shadow-sm p-5">
                  <div className="text-base font-semibold text-gray-900">{application.jobTitle}</div>
                  <div className="text-sm text-gray-600 mt-1">{application.company}</div>
                  <div className="mt-2 text-sm text-gray-700">
                    <span className="font-medium">Status:</span> 
                    <span className={`ml-2 px-2 py-1 rounded-full text-xs font-medium ${
                      application.status === 'SUBMITTED' ? 'bg-blue-100 text-blue-800' :
                      application.status === 'UNDER_REVIEW' ? 'bg-yellow-100 text-yellow-800' :
                      application.status === 'SHORTLISTED' ? 'bg-green-100 text-green-800' :
                      application.status === 'INTERVIEW_SCHEDULED' ? 'bg-purple-100 text-purple-800' :
                      application.status === 'ACCEPTED' ? 'bg-green-100 text-green-800' :
                      application.status === 'REJECTED' ? 'bg-red-100 text-red-800' :
                      'bg-gray-100 text-gray-800'
                    }`}>
                      {application.status.replace('_', ' ')}
                    </span>
                  </div>
                  <div className="text-sm text-gray-700">
                    <span className="font-medium">Applied:</span> {new Date(application.createdAt || '').toLocaleDateString('en-US', { 
                      year: 'numeric', 
                      month: 'short', 
                      day: 'numeric' 
                    })}
                  </div>
                  {application.interviewDate && (
                    <div className="text-sm text-gray-700">
                      <span className="font-medium">Interview:</span> {new Date(application.interviewDate).toLocaleDateString('en-US', { 
                        year: 'numeric', 
                        month: 'short', 
                        day: 'numeric',
                        hour: '2-digit',
                        minute: '2-digit'
                      })}
                    </div>
                  )}
                  {application.meetingLink && (
                    <div className="text-sm text-gray-700">
                      <span className="font-medium">Meeting:</span> 
                      <a href={application.meetingLink} target="_blank" rel="noopener noreferrer" className="ml-1 text-blue-600 hover:underline">
                        Join Meeting
                      </a>
                    </div>
                  )}
                  <div className="mt-4 flex items-center gap-2">
                    <button className="px-3 py-2 rounded-md text-sm font-medium text-gray-700 border border-gray-300 hover:bg-gray-100 transition-colors">
                      Withdraw
                    </button>
                    <button className="px-3 py-2 rounded-md text-sm font-medium text-white bg-[#1a4fdc] hover:bg-[#153fb0] transition-colors">
                      View Details
                    </button>
                  </div>
                </div>
              ))
            )}
          </div>
        </section>
        )}
      </div>

      {/* Existing Job Application Form - unchanged, placed below sections */}
      <h2 className="text-2xl font-semibold text-gray-900 mt-10">Job Application</h2>
      <p className="text-gray-600 mt-1">Join xyz at Tardus Inc.</p>
      <form id="job-application-form" onSubmit={onSubmit} className="mt-6 space-y-4">
        <TextInput label="Name" value={name} onChange={(e) => setName(e.target.value)} required />
        <TextInput label="Email" type="email" value={email} onChange={(e) => setEmail(e.target.value)} required />
        <TextInput label="Phone" value={phone} onChange={(e) => setPhone(e.target.value)} required />
        <TextInput label="Address" value={address} onChange={(e) => { setAddress(e.target.value); setUserChangedOffice(false); }} placeholder="Enter your address" required />
        <div>
          <Dropdown
            label="Office Location"
            value={OFFICES.find(o => o.id === officeId)?.label || ''}
            onChange={(label) => { const o = OFFICES.find(x => x.label === label); if (o) { setOfficeId(o.id); setUserChangedOffice(true); } }}
            options={OFFICES.map(o => ({ id: o.id, label: o.label, isNearest: o.id === nearestOfficeId }))}
            placeholder="Select office"
          />
          <div className="mt-1 text-xs">
            {geocoding && <span className="text-gray-500">Detecting nearest office…</span>}
            {!geocoding && !geoError && address && (
              <span className="text-gray-600">Suggested nearest: {OFFICES.find(o => o.id === nearestOfficeId)?.label}</span>
            )}
            {geoError && <span className="text-red-600">{geoError}</span>}
          </div>
        </div>
        <FileInput label="Resume" onChange={(e) => setResume(e.target.files?.[0] ?? null)} required />
        <div className="pt-2">
          <Button type="submit">Submit Application</Button>
        </div>
      </form>

      {submitted && (
        <div className="mt-8 rounded-lg border bg-green-50 border-green-200 p-4">
          <div className="font-semibold text-green-800">Application Submitted!</div>
          <div className="text-sm text-green-900 mt-1">
            Thank you, {name || 'Applicant'}. We routed your application to our {selectedOffice.label} office.
          </div>
          {resume && <div className="text-xs text-green-900 mt-1">Attached: {resume.name}</div>}
        </div>
      )}
    </div>
  );
}


