import React, { createContext, useContext, useState, useCallback } from 'react';
import api from '../api/axios';

const AuthContext = createContext(null);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(() => {
    const stored = localStorage.getItem('user');
    return stored ? JSON.parse(stored) : null;
  });
  const [error, setError] = useState('');

  const persistSession = (data) => {
    localStorage.setItem('token', data.token);
    localStorage.setItem('user', JSON.stringify({ email: data.email, fullName: data.fullName, role: data.role }));
    setUser({ email: data.email, fullName: data.fullName, role: data.role });
  };

  const register = useCallback(async ({ fullName, email, password }) => {
    setError('');
    try {
      const { data } = await api.post('/auth/register', { fullName, email, password });
      persistSession(data);
      return { success: true };
    } catch (err) {
      const message = err.response?.data?.message || 'Registration failed. Please try again.';
      const fieldErrors = err.response?.data?.fieldErrors;
      setError(message);
      return { success: false, message, fieldErrors };
    }
  }, []);

  const login = useCallback(async ({ email, password }) => {
    setError('');
    try {
      const { data } = await api.post('/auth/login', { email, password });
      persistSession(data);
      return { success: true };
    } catch (err) {
      const message = err.response?.data?.message || 'Invalid email or password.';
      setError(message);
      return { success: false, message };
    }
  }, []);

  const logout = useCallback(() => {
    localStorage.removeItem('token');
    localStorage.removeItem('user');
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, error, register, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
}

export function useAuth() {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error('useAuth must be used within an AuthProvider');
  return ctx;
}
