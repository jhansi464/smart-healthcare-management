import { useState } from 'react';
import { api, useData } from '../api';
import { useAuth } from '../AuthContext';

export default function Appointments() {
  const { user } = useAuth();
  const role = user.role;
  const { data, error, setError, reload } = useData(role === 'ROLE_ADMIN' ? '/api/appointments' : '/api/appointments/my');
  const doctors = useData('/api/doctors').data;
  const [f, setF] = useState({ doctorId: '', appointmentTime: '', reason: '' });
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const book = async (e) => {
    e.preventDefault();
    try {
      await api('/api/appointments', { method: 'POST', body: {
        patientId: user.patientId, doctorId: Number(f.doctorId), appointmentTime: f.appointmentTime + ':00', reason: f.reason } });
      setF({ doctorId: '', appointmentTime: '', reason: '' }); setError(''); reload();
    } catch (err) { setError(err.message); }
  };
  const setStatus = async (id, status) => {
    try { await api(`/api/appointments/${id}/status?status=${status}`, { method: 'PATCH' }); setError(''); reload(); }
    catch (err) { setError(err.message); }
  };
  const remove = async (id) => {
    if (!confirm('Delete this appointment?')) return;
    try { await api('/api/appointments/' + id, { method: 'DELETE' }); reload(); } catch (err) { setError(err.message); }
  };

  return (
    <>
      <h2>Appointments</h2>
      {error && <p className="error">{error}</p>}
      {role === 'ROLE_PATIENT' && (
        <form className="card row" onSubmit={book}>
          <select value={f.doctorId} onChange={set('doctorId')} required>
            <option value="">Choose doctor...</option>
            {doctors.map((d) => <option key={d.id} value={d.id}>{d.name} - {d.specialization}</option>)}
          </select>
          <input type="datetime-local" value={f.appointmentTime} onChange={set('appointmentTime')} required />
          <input placeholder="Reason" value={f.reason} onChange={set('reason')} />
          <button className="btn">Book</button>
        </form>
      )}
      <div className="table-wrap"><table>
        <thead><tr><th>When</th><th>Patient</th><th>Doctor</th><th>Reason</th><th>Status</th><th></th></tr></thead>
        <tbody>
          {data.map((a) => (
            <tr key={a.id}>
              <td>{a.appointmentTime.replace('T', ' ').slice(0, 16)}</td><td>{a.patientName}</td><td>{a.doctorName}</td><td>{a.reason}</td>
              <td><span className={'badge ' + a.status}>{a.status}</span></td>
              <td className="actions">
                {a.status === 'SCHEDULED' && role !== 'ROLE_PATIENT' && <button className="btn small" onClick={() => setStatus(a.id, 'COMPLETED')}>Complete</button>}
                {a.status === 'SCHEDULED' && <button className="btn small danger" onClick={() => setStatus(a.id, 'CANCELLED')}>Cancel</button>}
                {role === 'ROLE_ADMIN' && <button className="btn small ghost" onClick={() => remove(a.id)}>Delete</button>}
              </td>
            </tr>
          ))}
          {data.length === 0 && <tr><td colSpan="6" className="muted">No appointments yet</td></tr>}
        </tbody>
      </table></div>
    </>
  );
}
