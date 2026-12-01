import { useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export default function Login() {
  const { user, login } = useAuth();
  const [f, setF] = useState({ username: '', password: '' });
  const [error, setError] = useState('');
  if (user) return <Navigate to="/" />;
  const submit = async (e) => {
    e.preventDefault();
    try { await login('/api/auth/login', f); } catch (err) { setError(err.message); }
  };
  return (
    <form className="card auth" onSubmit={submit}>
      <h2>Login</h2>
      {error && <p className="error">{error}</p>}
      <input placeholder="Username" value={f.username} onChange={(e) => setF({ ...f, username: e.target.value })} required />
      <input type="password" placeholder="Password" value={f.password} onChange={(e) => setF({ ...f, password: e.target.value })} required />
      <button className="btn">Login</button>
      <p>New patient? <Link to="/register">Create an account</Link></p>
    </form>
  );
}
