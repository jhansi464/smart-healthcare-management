import { useState } from 'react';
import { api, useData } from '../api';
import { useAuth } from '../AuthContext';

export default function Doctors() {
  const { user } = useAuth();
  const isAdmin = user.role === 'ROLE_ADMIN';
  const [spec, setSpec] = useState('');
  const { data, error, setError, reload } = useData('/api/doctors' + (spec ? '?specialization=' + encodeURIComponent(spec) : ''));
  const hospitals = useData('/api/hospitals').data;
  const empty = { name: '', specialization: '', phone: '', hospitalId: '' };
  const [f, setF] = useState(empty);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const add = async (e) => {
    e.preventDefault();
    try { await api('/api/doctors', { method: 'POST', body: { ...f, hospitalId: Number(f.hospitalId) } }); setF(empty); setError(''); reload(); }
    catch (err) { setError(err.message); }
  };
  const remove = async (id) => {
    if (!confirm('Delete this doctor?')) return;
    try { await api('/api/doctors/' + id, { method: 'DELETE' }); reload(); } catch (err) { setError(err.message); }
  };

  return (
    <>
      <h2>Doctors</h2>
      {error && <p className="error">{error}</p>}
      <input className="filter" placeholder="Filter by specialization (e.g. Cardiology)" value={spec} onChange={(e) => setSpec(e.target.value)} />
      {isAdmin && (
        <form className="card row" onSubmit={add}>
          <input placeholder="Name" value={f.name} onChange={set('name')} required />
          <input placeholder="Specialization" value={f.specialization} onChange={set('specialization')} required />
          <input placeholder="Phone" value={f.phone} onChange={set('phone')} />
          <select value={f.hospitalId} onChange={set('hospitalId')} required>
            <option value="">Hospital...</option>
            {hospitals.map((h) => <option key={h.id} value={h.id}>{h.name}</option>)}
          </select>
          <button className="btn">Add</button>
        </form>
      )}
      <div className="table-wrap"><table>
        <thead><tr><th>Name</th><th>Specialization</th><th>Hospital</th><th>Phone</th>{isAdmin && <th></th>}</tr></thead>
        <tbody>
          {data.map((d) => (
            <tr key={d.id}><td>{d.name}</td><td>{d.specialization}</td><td>{d.hospitalName}</td><td>{d.phone}</td>
              {isAdmin && <td><button className="btn small danger" onClick={() => remove(d.id)}>Delete</button></td>}</tr>
          ))}
          {data.length === 0 && <tr><td colSpan="5" className="muted">No doctors found</td></tr>}
        </tbody>
      </table></div>
    </>
  );
}
