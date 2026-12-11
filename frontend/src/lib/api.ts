import axios, { AxiosError } from "axios";

export const API_BASE_URL = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080";
export const TOKEN_STORAGE_KEY = "event_platform_jwt";

export interface OrganizationProfile {
  id: string;
  name: string;
  email: string;
  phone?: string | null;
  logoUrl?: string | null;
  description?: string | null;
  role: "ORG" | "ADMIN";
  isActive: boolean;
  createdAt: string;
}

export interface AuthPayload {
  token: string;
  tokenType: string;
  expiresInMs: number;
  organization: OrganizationProfile;
}

export interface LoginPayload {
  email: string;
  password: string;
}

export interface RegisterPayload {
  name: string;
  email: string;
  password: string;
  phone?: string;
  description?: string;
  logoUrl?: string;
}
export interface TicketCategory { id: string; name: string; description?: string; totalQuantity: number; bookedCount: number; remainingSeats?: number; price?: number }
export interface EventSummary { id: string; title: string; slug: string; category?: string; eventDate?: string; status: string; logoUrl?: string; bannerUrl?: string; maxCapacity?: number; totalBookedCount: number; totalTicketCapacity: number; ticketCategories: TicketCategory[] }
export interface EventDetail extends EventSummary { description?: string; mode?: string; venueDetails?: string; organizerName?: string; contactEmail?: string; contactPhone?: string; bannerUrl?: string; logoUrl?: string; regStartAt?: string; regEndAt?: string; pageConfig: Record<string, any>; formSchema: Record<string, any>[] }
export interface DashboardData { totalEvents: number; activeEvents: number; totalRegistrations: number; upcomingEvents: EventSummary[]; pastEvents: EventSummary[]; recentRegistrations: any[] }

export interface ApiErrorBody {
  timestamp?: string;
  status?: number;
  error?: string;
  message?: string;
  path?: string;
  fieldErrors?: Record<string, string>;
}

export function getStoredToken(): string | null {
  return localStorage.getItem(TOKEN_STORAGE_KEY);
}

export function setStoredToken(token: string): void {
  localStorage.setItem(TOKEN_STORAGE_KEY, token);
}

export function clearStoredToken(): void {
  localStorage.removeItem(TOKEN_STORAGE_KEY);
}

export const AUTH_UNAUTHORIZED_EVENT = "event-platform:unauthorized";

export const apiClient = axios.create({
  baseURL: API_BASE_URL,
  headers: {
    "Content-Type": "application/json",
  },
});

apiClient.interceptors.request.use((config) => {
  const token = getStoredToken();
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

apiClient.interceptors.response.use(
  (response) => response,
  (error: AxiosError<ApiErrorBody>) => {
    const status = error.response?.status;
    const requestUrl = error.config?.url ?? "";
    const isAuthAttempt =
      requestUrl.includes("/api/auth/login") || requestUrl.includes("/api/auth/register");

    if (status === 401 && !isAuthAttempt) {
      clearStoredToken();
      window.dispatchEvent(new CustomEvent(AUTH_UNAUTHORIZED_EVENT));
    }

    return Promise.reject(error);
  }
);

export function extractApiErrorMessage(error: unknown, fallback = "Request failed"): string {
  if (axios.isAxiosError<ApiErrorBody>(error)) {
    const data = error.response?.data;
    if (data?.fieldErrors) {
      const firstFieldMsg = Object.values(data.fieldErrors)[0];
      if (firstFieldMsg) return firstFieldMsg;
    }
    if (data?.message) return data.message;
    if (error.message) return error.message;
  }
  if (error instanceof Error) {
    return error.message;
  }
  return fallback;
}
export const eventApi = { dashboard: () => apiClient.get<DashboardData>("/api/org/dashboard"), events: () => apiClient.get<EventSummary[]>("/api/org/events"), event: (id: string) => apiClient.get<EventDetail>(`/api/org/events/${id}`), create: (payload: any) => apiClient.post<EventDetail>("/api/org/events", payload), update: (id: string, payload: any) => apiClient.put<EventDetail>(`/api/org/events/${id}`, payload), status: (id: string, status: string) => apiClient.patch(`/api/org/events/${id}/status`, { status }), upload: (file: File) => { const body = new FormData(); body.append("file", file); return apiClient.post<{ url: string }>("/api/org/upload", body); }, registrations: (id: string) => apiClient.get<any[]>(`/api/org/events/${id}/registrations`), publicEvents: () => apiClient.get<EventSummary[]>("/api/public/events"), publicEvent: (slug: string) => apiClient.get<any>(`/api/public/events/${slug}`), register: (slug: string, payload: any) => apiClient.post<any>(`/api/public/events/${slug}/register`, payload) };
