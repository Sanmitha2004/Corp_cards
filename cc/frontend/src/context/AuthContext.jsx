import React, { createContext, useContext, useState, useCallback } from 'react';
import { authApi } from '../api';

const AuthContext = createContext(null);

export const AuthProvider = ({ children }) => {
  const [user, setUser] = useState(() => {
    try { return JSON.parse(localStorage.getItem('cc_user')); } catch { return null; }
  });

  const login = useCallback(async (email, password) => {
    const res = await authApi.login({ email, password });
    const { data } = res.data;
    localStorage.setItem('cc_token', data.accessToken);
    localStorage.setItem('cc_user', JSON.stringify(data));
    setUser(data);
    return data;
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('cc_token');
    localStorage.removeItem('cc_user');
    setUser(null);
    window.location.href = '/login';
  }, []);

  const hasRole = useCallback((...roles) => {
    return user && roles.some(r => r === user.role);
  }, [user]);

  return (
    <AuthContext.Provider value={{ user, login, logout, hasRole, isLoggedIn: !!user }}>
      {children}
    </AuthContext.Provider>
  );
};

export const useAuth = () => {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within AuthProvider');
  return ctx;
};
