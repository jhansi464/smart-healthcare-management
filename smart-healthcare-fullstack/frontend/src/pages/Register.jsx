import { useState } from 'react';
import { Link, Navigate } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export default function Register() {
  const { user, login } = useAuth();
  const [f, setF] = useState({ username: '', email: '', password: '', fullName: '', age: '', gender: 'Female', phone: '', address: '' });
  const [error, setError] = useState('');
  if (user) return <Navigate to="/" />;
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });
  const submit = async (e) => {
    e.preventDefault();
    try { await login('/api/auth/register', { ...f, age: Number(f.age) }); } catch (err) { setError(err.message); }
  };
  return (
    <form className="card auth" onSubmit={submit}>
      <h2>Patient Registration</h2>
      {error && <p className="error">{error}</p>}
      <input placeholder="Username" value={f.username} onChange={set('username')} required />
      <input type="email" placeholder="Email" value={f.email} onChange={set('email')} required />
      <input type="password" placeholder="Password (min 6)" value={f.password} onChange={set('password')} required />
      <input placeholder="Full name" value={f.fullName} onChange={set('fullName')} required />
      <input type="number" placeholder="Age" value={f.age} onChange={set('age')} required />
      <select value={f.gender} onChange={set('gender')}><option>Female</option><option>Male</option><option>Other</option></select>
      <input placeholder="Phone" value={f.phone} onChange={set('phone')} />
      <input placeholder="Address" value={f.address} onChange={set('address')} />
      <button className="btn">Register</button>
      <p>Already registered? <Link to="/login">Login</Link></p>
    </form>
  );
}
