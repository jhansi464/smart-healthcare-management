import { useEffect, useState } from 'react';
import { api } from '../api';
import { useAuth } from '../AuthContext';

export default function Dashboard() {
  const { user } = useAuth();
  const [stats, setStats] = useState([]);
  const role = user.role;

  useEffect(() => {
    const count = (p) => api(p).then((d) => d.length).catch(() => 0);
    if (role === 'ROLE_ADMIN') {
      Promise.all([count('/api/hospitals'), count('/api/doctors'), count('/api/patients'), count('/api/appointments')])
        .then(([h, d, p, a]) => setStats([['Hospitals', h], ['Doctors', d], ['Patients', p], ['Appointments', a]]));
    } else {
      api('/api/appointments/my').then((list) => {
        const scheduled = list.filter((a) => a.status === 'SCHEDULED').length;
        setStats([['My appointments', list.length], ['Scheduled', scheduled], ['Completed', list.filter((a) => a.status === 'COMPLETED').length]]);
      }).catch(() => {});
    }
  }, [role]);

  return (
    <>
      <h2>Welcome, {user.username}</h2>
      <p className="muted">Signed in as {role.replace('ROLE_', '').toLowerCase()}.</p>
      <div className="stats">
        {stats.map(([label, n]) => <div className="card stat" key={label}><h1>{n}</h1><span>{label}</span></div>)}
      </div>
    </>
  );
}
