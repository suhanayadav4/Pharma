import { useEffect, useState } from 'react';
import api from '../api/client';

interface TempLog {
  id: string;
  locationName: string;
  temperatureCelsius: number;
  minThreshold: number;
  maxThreshold: number;
  excursion: boolean;
  loggedAt: string;
  loggedBy: string;
}

export default function StoragePage() {
  const [logs, setLogs] = useState<TempLog[]>([]);
  const [loading, setLoading] = useState(true);
  const [form, setForm] = useState({ location: '', temp: '', minT: '2', maxT: '8', loggedBy: 'Staff' });
  const [submitting, setSubmitting] = useState(false);

  const fetchLogs = () => {
    api.get('/storage/temperature-logs')
      .then(r => { setLogs(r.data?.data || []); setLoading(false); })
      .catch(() => setLoading(false));
  };

  useEffect(() => { fetchLogs(); }, []);

  const submit = async (e: React.FormEvent) => {
    e.preventDefault();
    setSubmitting(true);
    try {
      await api.post(`/storage/temperature-logs?location=${encodeURIComponent(form.location)}&temperatureCelsius=${form.temp}&minThreshold=${form.minT}&maxThreshold=${form.maxT}&loggedBy=${encodeURIComponent(form.loggedBy)}`);
      fetchLogs();
      setForm({ ...form, temp: '' });
    } catch {}
    setSubmitting(false);
  };

  return (
    <div style={{ padding: '2rem' }}>
      <h1 style={{ fontSize: 24, fontWeight: 700, color: '#1e293b', marginBottom: '0.25rem' }}>
        🌡️ Cold Chain & Storage Monitoring
      </h1>
      <p style={{ color: '#64748b', marginBottom: '1.5rem' }}>
        Log temperatures • Detect excursions • Track compliance incidents
      </p>

      {/* Log Temperature Form */}
      <div style={{ background: '#fff', borderRadius: 12, padding: '1.5rem', boxShadow: '0 1px 3px rgba(0,0,0,.08)', marginBottom: '1.5rem' }}>
        <h2 style={{ fontSize: 15, fontWeight: 600, color: '#1e293b', marginBottom: '1rem' }}>Log Temperature Reading</h2>
        <form onSubmit={submit} style={{ display: 'flex', gap: '0.75rem', flexWrap: 'wrap', alignItems: 'flex-end' }}>
          {[
            { label: 'Location', key: 'location', placeholder: 'e.g. Cold Room A' },
            { label: 'Temperature (°C)', key: 'temp', placeholder: 'e.g. 5.2' },
            { label: 'Min Threshold', key: 'minT', placeholder: '2' },
            { label: 'Max Threshold', key: 'maxT', placeholder: '8' },
            { label: 'Logged By', key: 'loggedBy', placeholder: 'Staff name' },
          ].map(f => (
            <div key={f.key}>
              <label style={{ fontSize: 12, color: '#475569', display: 'block', marginBottom: 4 }}>{f.label}</label>
              <input
                value={(form as any)[f.key]}
                onChange={e => setForm({ ...form, [f.key]: e.target.value })}
                placeholder={f.placeholder}
                required={f.key === 'location' || f.key === 'temp'}
                style={{ padding: '0.5rem 0.75rem', border: '1px solid #d1d5db', borderRadius: 6, fontSize: 14, width: 140 }}
              />
            </div>
          ))}
          <button type="submit" disabled={submitting}
            style={{ padding: '0.5rem 1.25rem', background: '#2563eb', color: '#fff', border: 'none', borderRadius: 6, cursor: 'pointer', fontSize: 14 }}>
            {submitting ? 'Logging...' : 'Log Reading'}
          </button>
        </form>
      </div>

      {/* Logs Table */}
      <div style={{ background: '#fff', borderRadius: 12, boxShadow: '0 1px 3px rgba(0,0,0,.08)', overflow: 'hidden' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
          <thead>
            <tr style={{ background: '#f8fafc', borderBottom: '1px solid #e2e8f0' }}>
              {['Location', 'Temp (°C)', 'Range', 'Logged At', 'By', 'Status'].map(h => (
                <th key={h} style={{ padding: '0.75rem 1rem', textAlign: 'left', fontWeight: 600, color: '#475569', fontSize: 12 }}>{h}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={6} style={{ padding: '2rem', textAlign: 'center', color: '#94a3b8' }}>Loading...</td></tr>
            ) : logs.length === 0 ? (
              <tr><td colSpan={6} style={{ padding: '2rem', textAlign: 'center', color: '#94a3b8' }}>No temperature logs yet. Use the form above.</td></tr>
            ) : logs.map(l => (
              <tr key={l.id} style={{ borderBottom: '1px solid #f1f5f9', background: l.excursion ? '#fef2f2' : '#fff' }}>
                <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>{l.locationName}</td>
                <td style={{ padding: '0.75rem 1rem', fontWeight: 700, color: l.excursion ? '#dc2626' : '#10b981' }}>{l.temperatureCelsius}°C</td>
                <td style={{ padding: '0.75rem 1rem', color: '#64748b' }}>{l.minThreshold}–{l.maxThreshold}°C</td>
                <td style={{ padding: '0.75rem 1rem', fontSize: 12 }}>{new Date(l.loggedAt).toLocaleString()}</td>
                <td style={{ padding: '0.75rem 1rem' }}>{l.loggedBy}</td>
                <td style={{ padding: '0.75rem 1rem' }}>
                  {l.excursion
                    ? <span style={{ background: '#fef2f2', color: '#dc2626', padding: '2px 10px', borderRadius: 20, fontSize: 12, fontWeight: 600 }}>⚠️ EXCURSION</span>
                    : <span style={{ background: '#f0fdf4', color: '#10b981', padding: '2px 10px', borderRadius: 20, fontSize: 12, fontWeight: 600 }}>✅ NORMAL</span>}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
