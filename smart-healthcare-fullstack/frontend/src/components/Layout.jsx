import { NavLink, Navigate, Outlet } from 'react-router-dom';
import { useAuth } from '../AuthContext';

export default function Layout() {
  const { user, loading, logout } = useAuth();
  if (loading) return <p className="center">Loading...</p>;
  if (!user) return <Navigate to="/login" />;
  const role = user.role.replace('ROLE_', '');
  return (
    <>
      <header className="nav">
        <b className="brand">Smart Healthcare</b>
        <nav>
          <NavLink to="/" end>Dashboard</NavLink>
          <NavLink to="/hospitals">Hospitals</NavLink>
          <NavLink to="/doctors">Doctors</NavLink>
          {role !== 'PATIENT' && <NavLink to="/patients">Patients</NavLink>}
          <NavLink to="/appointments">Appointments</NavLink>
        </nav>
        <span className="user">{user.username} <small>({role})</small> <button className="btn small" onClick={logout}>Logout</button></span>
      </header>
      <main className="page"><Outlet /></main>
    </>
  );
}
