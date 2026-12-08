import React, { createContext, useCallback, useContext, useEffect, useState } from 'react';
import { apiRequest, BACKEND_ORIGIN, getStoredToken, setStoredToken } from '../api/client';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [authConfig, setAuthConfig] = useState({
    backendReachable: true,
    googleOAuthConfigured: true,
    oauthLoginUrl: '/oauth2/authorization/google',
  });
  const [loading, setLoading] = useState(true);

  const loadSession = useCallback(async () => {
    setLoading(true);
    try {
      const cfg = await apiRequest('/api/auth/config');
      setAuthConfig({ ...cfg, backendReachable: true });
    } catch {
      setAuthConfig({
        backendReachable: false,
        googleOAuthConfigured: false,
        oauthLoginUrl: '/oauth2/authorization/google',
      });
    }

    const token = getStoredToken();
    if (!token) {
      setUser(null);
      setLoading(false);
      return;
    }

    try {
      const profile = await apiRequest('/api/auth/me');
      setUser(profile);
    } catch {
      setStoredToken('');
      setUser(null);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => {
    loadSession();
  }, [loadSession]);

  const completeOAuthLogin = useCallback(async (token) => {
    setStoredToken(token);
    const profile = await apiRequest('/api/auth/me');
    setUser(profile);
    return profile;
  }, []);

  const startGoogleLogin = useCallback(() => {
    window.location.href = `${BACKEND_ORIGIN}${authConfig.oauthLoginUrl || '/oauth2/authorization/google'}`;
  }, [authConfig]);

  const logout = useCallback(() => {
    setStoredToken('');
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider
      value={{
        user,
        authConfig,
        loading,
        startGoogleLogin,
        completeOAuthLogin,
        logout,
        reloadSession: loadSession,
      }}
    >
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) {
    throw new Error('useAuth must be used inside AuthProvider');
  }
  return ctx;
}
