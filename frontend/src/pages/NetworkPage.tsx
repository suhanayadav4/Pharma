import { useEffect, useState } from 'react';
import api from '../api/client';

interface Listing {
  id: string;
  pharmacyId: string;
  medicineId: string;
  availableQuantity: number;
  askingPrice: number;
  active: boolean;
}

export default function NetworkPage() {
  const [listings, setListings] = useState<Listing[]>([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    api.get('/network/listings/search')
      .then(r => { setListings(r.data?.data || []); setLoading(false); })
      .catch(() => setLoading(false));
  }, []);

  return (
    <div style={{ padding: '2rem' }}>
      <h1 style={{ fontSize: 24, fontWeight: 700, color: '#1e293b', marginBottom: '0.25rem' }}>
        🔗 Multi-Pharmacy Network
      </h1>
      <p style={{ color: '#64748b', marginBottom: '1.5rem' }}>
        Browse shared stock listings • Request transfers • Track shipments
      </p>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: '1rem', marginBottom: '1.5rem' }}>
        {[
          { title: 'Transfer Flow', steps: ['REQUESTED', '→', 'APPROVED', '→', 'DISPATCHED', '→', 'RECEIVED'], color: '#3b82f6' },
          { title: 'Privacy Guarantee', desc: 'Only explicitly listed medicines are visible across the network. Customer and sales data remain private.', color: '#10b981' },
          { title: 'Demo Pharmacies', desc: 'Three simulated pharmacies: Apollo Medicals, MedPlus Wellness, Healing Touch Pharmacy', color: '#8b5cf6' },
        ].map((card, i) => (
          <div key={i} style={{ background: '#fff', borderRadius: 12, padding: '1.25rem', boxShadow: '0 1px 3px rgba(0,0,0,.08)', borderTop: `3px solid ${card.color}` }}>
            <h3 style={{ fontSize: 14, fontWeight: 600, color: '#1e293b', marginBottom: 8 }}>{card.title}</h3>
            {card.steps ? (
              <div style={{ display: 'flex', gap: 4, flexWrap: 'wrap', fontSize: 12 }}>
                {card.steps.map((s, j) => (
                  <span key={j} style={{
                    background: s === '→' ? 'transparent' : card.color + '20',
                    color: s === '→' ? '#94a3b8' : card.color,
                    padding: s === '→' ? 0 : '2px 8px',
                    borderRadius: 20, fontWeight: s === '→' ? 400 : 600
                  }}>{s}</span>
                ))}
              </div>
            ) : (
              <p style={{ fontSize: 12, color: '#64748b', margin: 0 }}>{card.desc}</p>
            )}
          </div>
        ))}
      </div>

      <div style={{ background: '#fff', borderRadius: 12, boxShadow: '0 1px 3px rgba(0,0,0,.08)', overflow: 'hidden' }}>
        <div style={{ padding: '1rem 1.25rem', borderBottom: '1px solid #e2e8f0' }}>
          <h2 style={{ fontSize: 15, fontWeight: 600, color: '#1e293b' }}>Active Network Listings</h2>
        </div>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
          <thead>
            <tr style={{ background: '#f8fafc', borderBottom: '1px solid #e2e8f0' }}>
              {['Pharmacy ID', 'Medicine ID', 'Available Qty', 'Asking Price', 'Status'].map(h => (
                <th key={h} style={{ padding: '0.75rem 1rem', textAlign: 'left', fontWeight: 600, color: '#475569', fontSize: 12 }}>{h}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={5} style={{ padding: '2rem', textAlign: 'center', color: '#94a3b8' }}>Loading...</td></tr>
            ) : listings.length === 0 ? (
              <tr><td colSpan={5} style={{ padding: '2rem', textAlign: 'center', color: '#94a3b8' }}>
                No listings yet. POST /api/v1/network/listings to publish stock.
              </td></tr>
            ) : listings.map(l => (
              <tr key={l.id} style={{ borderBottom: '1px solid #f1f5f9' }}>
                <td style={{ padding: '0.75rem 1rem', fontFamily: 'monospace', fontSize: 12 }}>{l.pharmacyId?.slice(0, 8)}...</td>
                <td style={{ padding: '0.75rem 1rem', fontFamily: 'monospace', fontSize: 12 }}>{l.medicineId?.slice(0, 8)}...</td>
                <td style={{ padding: '0.75rem 1rem', fontWeight: 700 }}>{l.availableQuantity}</td>
                <td style={{ padding: '0.75rem 1rem' }}>₹{l.askingPrice?.toFixed(2) || '—'}</td>
                <td style={{ padding: '0.75rem 1rem' }}>
                  <span style={{ background: l.active ? '#f0fdf4' : '#f1f5f9', color: l.active ? '#10b981' : '#94a3b8', padding: '2px 10px', borderRadius: 20, fontSize: 12, fontWeight: 600 }}>
                    {l.active ? 'ACTIVE' : 'INACTIVE'}
                  </span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>

      <div style={{ marginTop: '1.5rem', background: '#eff6ff', borderRadius: 8, padding: '1rem', fontSize: 13, color: '#1e40af' }}>
        <strong>API Endpoints:</strong><br />
        POST /api/v1/network/listings — Publish stock<br />
        GET /api/v1/network/listings/search?medicineId={'{id}'} — Search network<br />
        POST /api/v1/network/transfers/request — Request transfer<br />
        PATCH /api/v1/network/transfers/{'{id}'}/status — Update status (APPROVED/DISPATCHED/RECEIVED)
      </div>
    </div>
  );
}
