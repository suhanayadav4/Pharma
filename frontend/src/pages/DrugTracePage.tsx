import { useEffect, useState, type FormEvent } from 'react';
import api from '../api/client';

interface Notice {
  id: string;
  referenceNumber: string;
  issuingAuthority: string;
  noticeDate: string;
  status: string;
  rawContent?: string;
}

export default function DrugTracePage() {
  const [notices, setNotices] = useState<Notice[]>([]);
  const [loading, setLoading] = useState(true);
  const [showForm, setShowForm] = useState(false);
  const [message, setMessage] = useState('');
  const [form, setForm] = useState({
    referenceNumber: '',
    issuingAuthority: 'CDSCO',
    noticeDate: new Date().toISOString().slice(0, 10),
    medicineName: '',
    affectedBatches: '',
    severity: 'HIGH',
    rawContent: ''
  });
  const [checkBatch, setCheckBatch] = useState('');

  const load = () => api.get('/drugtrace/notices').then(r => setNotices(r.data?.data || [])).catch(() => setNotices([])).finally(() => setLoading(false));
  useEffect(() => { load(); }, []);

  const submit = async (event: FormEvent) => {
    event.preventDefault();
    setMessage('');
    try {
      await api.post('/drugtrace/notices', {
        noticeNumber: form.referenceNumber,
        issuingAuthority: form.issuingAuthority,
        title: `Recall notice: ${form.medicineName}`,
        description: form.rawContent || `Recall for ${form.medicineName}`,
        issueDate: form.noticeDate,
        medicineName: form.medicineName,
        affectedBatches: form.affectedBatches.split(',').map(value => value.trim()).filter(Boolean),
        severity: form.severity
      });
      setMessage('Recall notice processed and matching batches quarantined.');
      setShowForm(false);
      setForm({ ...form, referenceNumber: '', medicineName: '', affectedBatches: '', rawContent: '' });
      load();
    } catch (e: any) { setMessage(e?.response?.data?.message || 'Could not process recall notice.'); }
  };

  const checkEligibility = async () => {
    if (!checkBatch) return;
    try {
      const r = await api.post('/eligibility/check', { batchId: checkBatch });
      const d = r.data?.data;
      setMessage(d?.eligible ? 'Batch is eligible for sale.' : `Blocked: ${d?.reason || d?.blockReason || 'Compliance rule failed'}`);
    } catch (e: any) { setMessage(e?.response?.data?.message || 'Batch could not be validated.'); }
  };

  const statusColor: Record<string, string> = {
    PENDING: '#f59e0b', PROCESSED: '#10b981', MATCHED: '#ef4444', REJECTED: '#94a3b8', ACTIVE: '#ef4444'
  };

  return (
    <div className="page">
      <div className="page-heading">
        <div>
          <span className="eyebrow">Recall & traceability</span>
          <h1>DrugTrace</h1>
        </div>
        <button className="primary-button" onClick={() => setShowForm(v => !v)}>
          {showForm ? 'Close' : '+ Process notice'}
        </button>
      </div>
      {message && <div className="alert">{message}</div>}
      <div className="alert warning">
        Recalled or quarantined batches are hard-blocked by the backend Sales Eligibility Engine.
      </div>
      {showForm && (
        <form className="panel inventory-form" onSubmit={submit}>
          <h2>Ingest regulatory notice</h2>
          <div className="form-grid">
            <label>
              Reference number
              <input
                value={form.referenceNumber}
                onChange={e => setForm({ ...form, referenceNumber: e.target.value })}
                required
              />
            </label>
            <label>
              Issuing authority
              <input
                value={form.issuingAuthority}
                onChange={e => setForm({ ...form, issuingAuthority: e.target.value })}
                required
              />
            </label>
            <label>
              Notice date
              <input
                type="date"
                value={form.noticeDate}
                onChange={e => setForm({ ...form, noticeDate: e.target.value })}
                required
              />
            </label>
            <label>
              Medicine name
              <input
                value={form.medicineName}
                onChange={e => setForm({ ...form, medicineName: e.target.value })}
                required
              />
            </label>
            <label>
              Affected batch numbers
              <input
                value={form.affectedBatches}
                onChange={e => setForm({ ...form, affectedBatches: e.target.value })}
                placeholder="MOX-M2602, BATCH-001"
                required
              />
            </label>
            <label>
              Severity
              <select
                value={form.severity}
                onChange={e => setForm({ ...form, severity: e.target.value })}
              >
                <option>CRITICAL</option>
                <option>HIGH</option>
                <option>MEDIUM</option>
              </select>
            </label>
            <label className="full-field">
              Notice content
              <textarea
                rows={3}
                value={form.rawContent}
                onChange={e => setForm({ ...form, rawContent: e.target.value })}
              />
            </label>
          </div>
          <button className="primary-button">Process recall</button>
        </form>
      )}
      <section className="panel">
        <div className="table-toolbar">
          <h2>Regulatory notices</h2>
          <div className="eligibility-check">
            <input
              placeholder="Batch ID or batch number"
              value={checkBatch}
              onChange={e => setCheckBatch(e.target.value)}
            />
            <button className="secondary-button" onClick={checkEligibility}>
              Check sale
            </button>
          </div>
        </div>
        <div className="table-wrap">
          <table>
            <thead>
              <tr>
                {['Reference', 'Authority', 'Date', 'Status'].map(h => (
                  <th key={h}>{h}</th>
                ))}
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan={4}>
                    <div className="empty">Loading notices...</div>
                  </td>
                </tr>
              ) : notices.length === 0 ? (
                <tr>
                  <td colSpan={4}>
                    <div className="empty">No recall notices found.</div>
                  </td>
                </tr>
              ) : notices.map(n => (
                <tr key={n.id}>
                  <td className="mono">
                    <strong>{n.referenceNumber}</strong>
                  </td>
                  <td>{n.issuingAuthority}</td>
                  <td>{n.noticeDate}</td>
                  <td>
                    <span className="badge" style={{
                      background: `${statusColor[n.status] || '#94a3b8'}20`,
                      color: statusColor[n.status] || '#94a3b8'
                    }}>
                      {n.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>
    </div>
  );
}
