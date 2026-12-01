import { createContext, useContext, useEffect, useState } from 'react';
import { api } from './api';

const Ctx = createContext();
export const useAuth = () => useContext(Ctx);

export function AuthProvider({ children }) {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(true);

  const loadMe = async () => {
    if (!localStorage.getItem('token')) { setLoading(false); return; }
    try { setUser(await api('/api/me')); } catch { localStorage.removeItem('token'); setUser(null); }
    setLoading(false);
  };
  useEffect(() => { loadMe(); }, []);

  // path is /api/auth/login or /api/auth/register
  const login = async (path, body) => {
    const r = await api(path, { method: 'POST', body });
    localStorage.setItem('token', r.token);
    await loadMe();
  };
  const logout = () => { localStorage.removeItem('token'); setUser(null); };

  return <Ctx.Provider value={{ user, loading, login, logout }}>{children}</Ctx.Provider>;
}
