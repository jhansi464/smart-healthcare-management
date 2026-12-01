import { useEffect, useState } from 'react';

// Calls the backend and adds the JWT token. Throws an Error with the backend's message on failure.
export async function api(path, { method = 'GET', body } = {}) {
  const token = localStorage.getItem('token');
  const res = await fetch(path, {
    method,
    headers: { 'Content-Type': 'application/json', ...(token ? { Authorization: 'Bearer ' + token } : {}) },
    body: body ? JSON.stringify(body) : undefined,
  });
  if (res.status === 204) return null;
  if (res.status === 401 && !path.startsWith('/api/auth')) {
    localStorage.removeItem('token');
    window.location.href = '/login';
  }
  const data = await res.json().catch(() => null);
  if (!res.ok) {
    const details = data && data.details ? ': ' + Object.values(data.details).join(', ') : '';
    throw new Error((data && data.message ? data.message : 'Request failed') + details);
  }
  return data;
}

// Loads a list from the API and lets the page reload it after changes
export function useData(path) {
  const [data, setData] = useState([]);
  const [error, setError] = useState('');
  const reload = () => api(path).then(setData).catch((e) => setError(e.message));
  useEffect(() => { reload(); }, [path]);
  return { data, error, setError, reload };
}
