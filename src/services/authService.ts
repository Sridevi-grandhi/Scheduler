// Authentication service for handling user login, signup, and token management

export interface User {
  id: number;
  email: string;
  fullName: string;
  emailVerified: boolean;
  createdAt: string;
  lastLogin?: string;
}

export interface LoginRequest {
  email: string;
  password: string;
  rememberMe?: boolean;
}

export interface SignupRequest {
  fullName: string;
  email: string;
  password: string;
  confirmPassword: string;
}

export interface AuthResponse {
  token: string;
  refreshToken: string;
  type: string;
  email: string;
  fullName: string;
  emailVerified: boolean;
}

export interface ApiError {
  message: string;
  status?: number;
}

class AuthService {
  private baseUrl = `${import.meta.env.VITE_API_URL || 'http://localhost:8080'}/api/auth`;
  private tokenKey = 'auth_token';
  private refreshTokenKey = 'refresh_token';
  private userKey = 'user_data';

  // Get stored token
  getToken(): string | null {
    const rememberMe = localStorage.getItem('remember_me') === 'true';
    const storage = rememberMe ? localStorage : sessionStorage;
    return storage.getItem(this.tokenKey);
  }

  // Get stored refresh token
  getRefreshToken(): string | null {
    const rememberMe = localStorage.getItem('remember_me') === 'true';
    const storage = rememberMe ? localStorage : sessionStorage;
    return storage.getItem(this.refreshTokenKey);
  }

  // Get stored user data
  getUser(): User | null {
    const rememberMe = localStorage.getItem('remember_me') === 'true';
    const storage = rememberMe ? localStorage : sessionStorage;
    const userData = storage.getItem(this.userKey);
    return userData ? JSON.parse(userData) : null;
  }

  // Store authentication data
  private setAuthData(authResponse: AuthResponse, rememberMe: boolean = false): void {
    const storage = rememberMe ? localStorage : sessionStorage;
    
    storage.setItem(this.tokenKey, authResponse.token);
    storage.setItem(this.refreshTokenKey, authResponse.refreshToken);
    
    const userData: User = {
      id: 0, // Will be updated from /me endpoint
      email: authResponse.email,
      fullName: authResponse.fullName,
      emailVerified: authResponse.emailVerified,
      createdAt: new Date().toISOString(),
    };
    storage.setItem(this.userKey, JSON.stringify(userData));
    
    // Store remember me preference
    localStorage.setItem('remember_me', rememberMe.toString());
  }

  // Clear authentication data
  clearAuthData(): void {
    localStorage.removeItem(this.tokenKey);
    localStorage.removeItem(this.refreshTokenKey);
    localStorage.removeItem(this.userKey);
    localStorage.removeItem('remember_me');
    sessionStorage.removeItem(this.tokenKey);
    sessionStorage.removeItem(this.refreshTokenKey);
    sessionStorage.removeItem(this.userKey);
  }

  // Check if user is authenticated
  isAuthenticated(): boolean {
    const token = this.getToken();
    if (!token) return false;

    try {
      // Check if token is expired
      const payload = JSON.parse(atob(token.split('.')[1]));
      const currentTime = Date.now() / 1000;
      return payload.exp > currentTime;
    } catch {
      return false;
    }
  }

  // Get authorization header
  getAuthHeader(): { Authorization: string } | {} {
    const token = this.getToken();
    return token ? { Authorization: `Bearer ${token}` } : {};
  }

  // Make authenticated request
  private async makeRequest<T>(
    endpoint: string,
    options: RequestInit = {}
  ): Promise<T> {
    const url = `${this.baseUrl}${endpoint}`;
    const headers = {
      'Content-Type': 'application/json',
      ...this.getAuthHeader(),
      ...options.headers,
    };

    const response = await fetch(url, {
      ...options,
      headers,
    });

    if (!response.ok) {
      const errorData = await response.json().catch(() => ({ message: 'Network error' }));
      throw new Error(errorData.message || `HTTP ${response.status}`);
    }

    return response.json();
  }

  // Sign up new user
  async signup(userData: SignupRequest): Promise<AuthResponse> {
    const response = await this.makeRequest<AuthResponse>('/signup', {
      method: 'POST',
      body: JSON.stringify(userData),
    });

    this.setAuthData(response, true); // Always remember signup
    return response;
  }

  // Login user
  async login(credentials: LoginRequest): Promise<AuthResponse> {
    const response = await this.makeRequest<AuthResponse>('/login', {
      method: 'POST',
      body: JSON.stringify(credentials),
    });

    this.setAuthData(response, credentials.rememberMe || false);
    return response;
  }

  // Logout user
  async logout(): Promise<void> {
    try {
      await this.makeRequest('/logout', {
        method: 'POST',
      });
    } catch (error) {
      console.warn('Logout request failed:', error);
    } finally {
      this.clearAuthData();
    }
  }

  // Get current user info
  async getCurrentUser(): Promise<User> {
    const response = await this.makeRequest<User>('/me');
    
    // Update stored user data
    const rememberMe = localStorage.getItem('remember_me') === 'true';
    const storage = rememberMe ? localStorage : sessionStorage;
    storage.setItem(this.userKey, JSON.stringify(response));
    return response;
  }

  // Refresh token
  async refreshToken(): Promise<AuthResponse> {
    const refreshToken = this.getRefreshToken();
    if (!refreshToken) {
      throw new Error('No refresh token available');
    }

    const response = await fetch(`${this.baseUrl}/refresh`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ refreshToken }),
    });

    if (!response.ok) {
      this.clearAuthData();
      throw new Error('Token refresh failed');
    }

    const authResponse = await response.json();
    this.setAuthData(authResponse);
    return authResponse;
  }

  // Validate token and refresh if needed
  async validateAndRefreshToken(): Promise<boolean> {
    if (!this.isAuthenticated()) {
      return false;
    }

    try {
      await this.getCurrentUser();
      return true;
    } catch (error) {
      try {
        await this.refreshToken();
        return true;
      } catch (refreshError) {
        this.clearAuthData();
        return false;
      }
    }
  }
}

export const authService = new AuthService();
