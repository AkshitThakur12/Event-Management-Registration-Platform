import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useState,
  type ReactNode,
} from "react";
import {
  apiClient,
  AUTH_UNAUTHORIZED_EVENT,
  clearStoredToken,
  getStoredToken,
  setStoredToken,
  type AuthPayload,
  type LoginPayload,
  type OrganizationProfile,
  type RegisterPayload,
} from "@/lib/api";

interface AuthContextValue {
  organization: OrganizationProfile | null;
  token: string | null;
  isLoading: boolean;
  isAuthenticated: boolean;
  login: (payload: LoginPayload) => Promise<OrganizationProfile>;
  register: (payload: RegisterPayload) => Promise<OrganizationProfile>;
  logout: () => void;
  refreshOrganization: () => Promise<OrganizationProfile | null>;
}

const AuthContext = createContext<AuthContextValue | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [token, setToken] = useState<string | null>(() => getStoredToken());
  const [organization, setOrganization] = useState<OrganizationProfile | null>(null);
  const [isLoading, setIsLoading] = useState<boolean>(() => Boolean(getStoredToken()));

  const logout = useCallback(() => {
    clearStoredToken();
    setToken(null);
    setOrganization(null);
  }, []);

  const refreshOrganization = useCallback(async (): Promise<OrganizationProfile | null> => {
    const stored = getStoredToken();
    if (!stored) {
      setOrganization(null);
      setToken(null);
      setIsLoading(false);
      return null;
    }

    try {
      const response = await apiClient.get<OrganizationProfile>("/api/auth/me");
      setOrganization(response.data);
      setToken(stored);
      return response.data;
    } catch {
      logout();
      return null;
    } finally {
      setIsLoading(false);
    }
  }, [logout]);

  useEffect(() => {
    void refreshOrganization();
  }, [refreshOrganization]);

  useEffect(() => {
    const handleUnauthorized = () => logout();
    window.addEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized);
    return () => {
      window.removeEventListener(AUTH_UNAUTHORIZED_EVENT, handleUnauthorized);
    };
  }, [logout]);

  const login = useCallback(async (payload: LoginPayload): Promise<OrganizationProfile> => {
    const response = await apiClient.post<AuthPayload>("/api/auth/login", payload);
    setStoredToken(response.data.token);
    setToken(response.data.token);
    setOrganization(response.data.organization);
    return response.data.organization;
  }, []);

  const register = useCallback(async (payload: RegisterPayload): Promise<OrganizationProfile> => {
    const response = await apiClient.post<AuthPayload>("/api/auth/register", payload);
    setStoredToken(response.data.token);
    setToken(response.data.token);
    setOrganization(response.data.organization);
    return response.data.organization;
  }, []);

  const value = useMemo<AuthContextValue>(
    () => ({
      organization,
      token,
      isLoading,
      isAuthenticated: Boolean(organization && token),
      login,
      register,
      logout,
      refreshOrganization,
    }),
    [organization, token, isLoading, login, register, logout, refreshOrganization]
  );

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>;
}

export function useAuth(): AuthContextValue {
  const context = useContext(AuthContext);
  if (!context) {
    throw new Error("useAuth must be used within an AuthProvider");
  }
  return context;
}
