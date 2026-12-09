import { useEffect, useState } from 'react';
import api from '../api/client';

interface ExpiryAlert {
  batchId: string;
  medicineId: string;
  batchNumber: string;
  expiryDate: string;
  daysToExpiry: number;
  quantity: number;
  purchasePrice: number;
  financialExposure: number;
  riskTier: string;
}

interface Summary {
  totalExposureRupees: number;
  byRiskTier: Record<string, number>;
  affectedBatches: number;
  withinDays: number;
}

export default function ExpiryPage() {
  const [alerts, setAlerts] = useState<ExpiryAlert[]>([]);
  const [summary, setSummary] = useState<Summary | null>(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    Promise.all([
      api.get('/expiry/alerts?withinDays=90'),
      api.get('/expiry/financial-exposure?withinDays=90'),
    ]).then(([alertsRes, summaryRes]) => {
      setAlerts(alertsRes.data?.data || []);
      setSummary(summaryRes.data?.data || null);
      setLoading(false);
    }).catch(() => setLoading(false));
  }, []);

  const tierColor: Record<string, string> = { CRITICAL: '#ef4444', HIGH: '#f59e0b', MEDIUM: '#f97316' };

  return (
    <div style={{ padding: '2rem' }}>
      <h1 style={{ fontSize: 24, fontWeight: 700, color: '#1e293b', marginBottom: '0.25rem' }}>
        ⏰ Expiry Risk & Financial Intelligence
      </h1>
      <p style={{ color: '#64748b', marginBottom: '1.5rem' }}>
        Near-expiry alerts • Financial exposure • Return eligibility
      </p>

      {summary && (
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: '1rem', marginBottom: '1.5rem' }}>
          <div style={{ background: '#fff', borderRadius: 12, padding: '1.25rem', boxShadow: '0 1px 3px rgba(0,0,0,.08)', borderLeft: '4px solid #ef4444' }}>
            <div style={{ fontSize: 24, fontWeight: 700, color: '#1e293b' }}>₹{summary.totalExposureRupees?.toFixed(0) || 0}</div>
            <div style={{ fontSize: 12, color: '#64748b' }}>Total Financial Exposure</div>
          </div>
          <div style={{ background: '#fff', borderRadius: 12, padding: '1.25rem', boxShadow: '0 1px 3px rgba(0,0,0,.08)', borderLeft: '4px solid #f59e0b' }}>
            <div style={{ fontSize: 24, fontWeight: 700, color: '#1e293b' }}>{summary.affectedBatches}</div>
            <div style={{ fontSize: 12, color: '#64748b' }}>Affected Batches (within {summary.withinDays}d)</div>
          </div>
          <div style={{ background: '#fff', borderRadius: 12, padding: '1.25rem', boxShadow: '0 1px 3px rgba(0,0,0,.08)', borderLeft: '4px solid #ef4444' }}>
            <div style={{ fontSize: 24, fontWeight: 700, color: '#ef4444' }}>{summary.byRiskTier?.CRITICAL || 0}</div>
            <div style={{ fontSize: 12, color: '#64748b' }}>CRITICAL (&lt;30 days)</div>
          </div>
        </div>
      )}

      <div style={{ background: '#fff', borderRadius: 12, boxShadow: '0 1px 3px rgba(0,0,0,.08)', overflow: 'hidden' }}>
        <div style={{ padding: '1rem 1.25rem', borderBottom: '1px solid #e2e8f0' }}>
          <h2 style={{ fontSize: 15, fontWeight: 600, color: '#1e293b' }}>Near-Expiry Batches (Next 90 Days)</h2>
        </div>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 14 }}>
          <thead>
            <tr style={{ background: '#f8fafc', borderBottom: '1px solid #e2e8f0' }}>
              {['Batch #', 'Days Left', 'Expiry Date', 'Qty', 'Unit Cost', 'Exposure (₹)', 'Risk'].map(h => (
                <th key={h} style={{ padding: '0.75rem 1rem', textAlign: 'left', fontWeight: 600, color: '#475569', fontSize: 12 }}>{h}</th>
              ))}
            </tr>
          </thead>
          <tbody>
            {loading ? (
              <tr><td colSpan={7} style={{ padding: '2rem', textAlign: 'center', color: '#94a3b8' }}>Loading...</td></tr>
            ) : alerts.length === 0 ? (
              <tr><td colSpan={7} style={{ padding: '2rem', textAlign: 'center', color: '#10b981' }}>
                ✅ No near-expiry batches in the next 90 days!
              </td></tr>
            ) : alerts.map(a => (
              <tr key={a.batchId} style={{ borderBottom: '1px solid #f1f5f9' }}>
                <td style={{ padding: '0.75rem 1rem', fontFamily: 'monospace', fontWeight: 600 }}>{a.batchNumber}</td>
                <td style={{ padding: '0.75rem 1rem', fontWeight: 700, color: tierColor[a.riskTier] }}>{a.daysToExpiry}d</td>
                <td style={{ padding: '0.75rem 1rem' }}>{a.expiryDate}</td>
                <td style={{ padding: '0.75rem 1rem' }}>{a.quantity}</td>
                <td style={{ padding: '0.75rem 1rem' }}>₹{a.purchasePrice?.toFixed(2)}</td>
                <td style={{ padding: '0.75rem 1rem', fontWeight: 600 }}>₹{a.financialExposure?.toFixed(0)}</td>
                <td style={{ padding: '0.75rem 1rem' }}>
                  <span style={{
                    background: (tierColor[a.riskTier] || '#94a3b8') + '20',
                    color: tierColor[a.riskTier] || '#94a3b8',
                    padding: '2px 10px', borderRadius: 20, fontSize: 12, fontWeight: 600
                  }}>{a.riskTier}</span>
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
