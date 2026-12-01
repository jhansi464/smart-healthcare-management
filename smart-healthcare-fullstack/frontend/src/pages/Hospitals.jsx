import { useState } from 'react';
import { api, useData } from '../api';
import { useAuth } from '../AuthContext';

export default function Hospitals() {
  const { user } = useAuth();
  const isAdmin = user.role === 'ROLE_ADMIN';
  const { data, error, setError, reload } = useData('/api/hospitals');
  const empty = { name: '', address: '', city: '', phone: '' };
  const [f, setF] = useState(empty);
  const set = (k) => (e) => setF({ ...f, [k]: e.target.value });

  const add = async (e) => {
    e.preventDefault();
    try { await api('/api/hospitals', { method: 'POST', body: f }); setF(empty); setError(''); reload(); }
    catch (err) { setError(err.message); }
  };
  const remove = async (id) => {
    if (!confirm('Delete this hospital?')) return;
    try { await api('/api/hospitals/' + id, { method: 'DELETE' }); reload(); } catch (err) { setError(err.message); }
  };

  return (
    <>
      <h2>Hospitals</h2>
      {error && <p className="error">{error}</p>}
      {isAdmin && (
        <form className="card row" onSubmit={add}>
          <input placeholder="Name" value={f.name} onChange={set('name')} required />
          <input placeholder="City" value={f.city} onChange={set('city')} />
          <input placeholder="Address" value={f.address} onChange={set('address')} />
          <input placeholder="Phone" value={f.phone} onChange={set('phone')} />
          <button className="btn">Add</button>
        </form>
      )}
      <div className="table-wrap"><table>
        <thead><tr><th>Name</th><th>City</th><th>Address</th><th>Phone</th>{isAdmin && <th></th>}</tr></thead>
        <tbody>
          {data.map((h) => (
            <tr key={h.id}><td>{h.name}</td><td>{h.city}</td><td>{h.address}</td><td>{h.phone}</td>
              {isAdmin && <td><button className="btn small danger" onClick={() => remove(h.id)}>Delete</button></td>}</tr>
          ))}
          {data.length === 0 && <tr><td colSpan="5" className="muted">No hospitals yet</td></tr>}
        </tbody>
      </table></div>
    </>
  );
}
