import { useData } from '../api';

export default function Patients() {
  const { data, error } = useData('/api/patients');
  return (
    <>
      <h2>Patients</h2>
      {error && <p className="error">{error}</p>}
      <div className="table-wrap"><table>
        <thead><tr><th>Name</th><th>Age</th><th>Gender</th><th>Phone</th><th>Address</th></tr></thead>
        <tbody>
          {data.map((p) => <tr key={p.id}><td>{p.name}</td><td>{p.age}</td><td>{p.gender}</td><td>{p.phone}</td><td>{p.address}</td></tr>)}
          {data.length === 0 && <tr><td colSpan="5" className="muted">No patients yet</td></tr>}
        </tbody>
      </table></div>
    </>
  );
}
