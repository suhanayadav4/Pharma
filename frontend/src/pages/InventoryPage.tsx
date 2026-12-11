import { useEffect, useState, type FormEvent } from 'react';
import axios from 'axios';
import api from '../api/client';

interface Batch {
  id: string;
  batchNumber: string;
  medicineId: string;
  expiryDate: string;
  quantityAvailable: number;
  purchasePrice: number;
  status: string;
}

export default function InventoryPage() {
  const [batches, setBatches] = useState<Batch[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [message, setMessage] = useState('');
  const [showForm, setShowForm] = useState(false);
  const [form, setForm] = useState({
    medicineId: '00000000-0000-0000-0000-000000000101',
    batchNumber: '',
    manufacturingDate: new Date().toISOString().slice(0, 10),
    expiryDate: '',
    purchasePrice: '28.50',
    mrp: '38.20',
    sellingPrice: '38.20',
    quantity: '100',
    rackLocation: ''
  });

  const load = () => api.get('/inventory/batches')
    .then(r => setBatches(r.data?.data || []))
    .catch(error => {
      const status = axios.isAxiosError(error) ? error.response?.status : undefined;
      setError(status
        ? `Could not load inventory (HTTP ${status}). Check the backend logs.`
        : 'Could not reach the backend. Confirm it is running on port 8082.');
    })
    .finally(() => setLoading(false));

  useEffect(() => { load(); }, []);

  const createBatch = async (event: FormEvent) => {
    event.preventDefault();
    setMessage('');
    try {
      await api.post('/inventory/batches', {
        medicineId: form.medicineId, batchNumber: form.batchNumber,
        manufacturingDate: form.manufacturingDate, expiryDate: form.expiryDate,
        purchasePrice: Number(form.purchasePrice), mrp: Number(form.mrp), sellingPrice: Number(form.sellingPrice),
        quantity: Number(form.quantity), storageCondition: 'ROOM_TEMPERATURE', rackLocation: form.rackLocation
      });
      setMessage('Inventory batch created successfully.');
      setShowForm(false);
      setForm({ ...form, batchNumber: '', expiryDate: '' });
      load();
    } catch (e: any) {
      setMessage(e?.response?.data?.message || 'Could not create batch.');
    }
  };

  const statusColor: Record<string, string> = {
    ACTIVE: '#10b981', RECALLED: '#ef4444', QUARANTINED: '#f59e0b',
    EXPIRED: '#94a3b8', DAMAGED: '#f97316',
  };

  return (
    <div className="page">
      <div className="page-heading">
        <div>
          <span className="eyebrow">Batch-level operations</span>
          <h1>Inventory</h1>
        </div>
        <button className="primary-button" onClick={() => setShowForm(value => !value)}>
          {showForm ? 'Close' : '+ Add batch'}
        </button>
      </div>

      {message && <div className="alert">{message}</div>}

      {showForm && (
        <form className="panel inventory-form" onSubmit={createBatch}>
          <h2>Add a batch</h2>
          <div className="form-grid">
            <label>
              Medicine ID
              <input
                value={form.medicineId}
                onChange={e => setForm({ ...form, medicineId: e.target.value })}
                required
              />
            </label>
            <label>
              Batch number
              <input
                value={form.batchNumber}
                onChange={e => setForm({ ...form, batchNumber: e.target.value })}
                placeholder="BATCH-2026-001"
                required
              />
            </label>
            <label>
              Manufacturing date
              <input
                type="date"
                value={form.manufacturingDate}
                onChange={e => setForm({ ...form, manufacturingDate: e.target.value })}
                required
              />
            </label>
            <label>
              Expiry date
              <input
                type="date"
                value={form.expiryDate}
                onChange={e => setForm({ ...form, expiryDate: e.target.value })}
                required
              />
            </label>
            <label>
              Purchase price
              <input
                type="number"
                step="0.01"
                value={form.purchasePrice}
                onChange={e => setForm({ ...form, purchasePrice: e.target.value })}
                required
              />
            </label>
            <label>
              MRP
              <input
                type="number"
                step="0.01"
                value={form.mrp}
                onChange={e => setForm({ ...form, mrp: e.target.value })}
                required
              />
            </label>
            <label>
              Selling price
              <input
                type="number"
                step="0.01"
                value={form.sellingPrice}
                onChange={e => setForm({ ...form, sellingPrice: e.target.value })}
                required
              />
            </label>
            <label>
              Quantity
              <input
                type="number"
                min="1"
                value={form.quantity}
                onChange={e => setForm({ ...form, quantity: e.target.value })}
                required
              />
            </label>
            <label>
              Rack location
              <input
                value={form.rackLocation}
                onChange={e => setForm({ ...form, rackLocation: e.target.value })}
                placeholder="A-01"
              />
            </label>
          </div>
          <button className="primary-button">Create batch</button>
        </form>
      )}

      {loading && <div className="empty">Loading batches...</div>}
      {error && <div className="alert error">{error}</div>}
      {!loading && !error && (
        <div className="panel table-panel">
          <div className="table-toolbar">
            <h2>Inventory batches</h2>
            <span className="muted">{batches.length} batches</span>
          </div>
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  {['Batch #', 'Medicine', 'Expiry', 'Available', 'Cost', 'Status'].map(h => <th key={h}>{h}</th>)}
                </tr>
              </thead>
              <tbody>
                {batches.length === 0 ? (
                  <tr>
                    <td colSpan={6}>
                      <div className="empty">No batches found.</div>
                    </td>
                  </tr>
                ) : batches.map(b => (
                  <tr key={b.id}>
                    <td className="mono"><strong>{b.batchNumber}</strong></td>
                    <td className="mono muted">{b.medicineId?.slice(0, 12)}...</td>
                    <td>{b.expiryDate}</td>
                    <td><strong>{b.quantityAvailable}</strong></td>
                    <td>₹{b.purchasePrice?.toFixed(2)}</td>
                    <td>
                      <span className="badge" style={{
                        background: `${statusColor[b.status] || '#94a3b8'}20`,
                        color: statusColor[b.status] || '#94a3b8'
                      }}>
                        {b.status}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
