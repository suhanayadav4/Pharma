import { useEffect, useState } from 'react';
import api from '../api/client';

interface ExpiryAlert {
  batchId: string;
  medicineId: string;
  batchNumber: string;
  expiryDate: string;
  daysToExpiry: number;
  quantity: number;
  financialExposure: number;
  riskTier: string;
}

interface RecallBatch {
  batchNumber?: string;
  reason?: string;
  pharmacyId?: string;
}

interface Prescription {
  id: string;
  patientName: string;
  doctorName: string;
  status: string;
}

interface Batch {
  id: string;
  batchNumber: string;
  expiryDate: string;
  quantityAvailable: number;
  status: string;
}

const modules = [
  { page: 'inventory', name: 'Smart Inventory', desc: 'Batch-level stock management', icon: '📦' },
  { page: 'drugtrace', name: 'DrugTrace', desc: 'Recall & batch traceability', icon: '🚨' },
  { page: 'rxcheck', name: 'RxCheck', desc: 'Prescription compliance', icon: '📋' },
  { page: 'expiry', name: 'Expiry Intelligence', desc: 'Risk tiers & financial exposure', icon: '⏰' },
  { page: 'truth', name: 'Truth Engine', desc: 'Physical stock reconciliation', icon: '⚖️' },
  { page: 'storage', name: 'Cold Chain', desc: 'Temperature monitoring', icon: '🌡️' },
  { page: 'network', name: 'Pharmacy Network', desc: 'Opt-in transfers', icon: '🔗' },
  { page: 'copilot', name: 'AI Copilot', desc: 'Tenant-safe operational questions', icon: '🤖' },
];

export default function Dashboard({ onNavigate, role = 'PHARMACIST' }: { onNavigate?: (page: any) => void; role?: string }) {
  const [expiry, setExpiry] = useState<ExpiryAlert[]>([]);
  const [recalled, setRecalled] = useState<RecallBatch[]>([]);
  const [prescriptions, setPrescriptions] = useState<Prescription[]>([]);
  const [batches, setBatches] = useState<Batch[]>([]);
  const [loading, setLoading] = useState(true);
  const [errors, setErrors] = useState<string[]>([]);

  useEffect(() => {
    let active = true;
    Promise.allSettled([
      api.get('/expiry/alerts', { params: { withinDays: 90 } }),
      api.get('/drugtrace/recalled-batches'),
      api.get('/rxcheck/prescriptions'),
      api.get('/inventory/batches'),
    ]).then(results => {
      if (!active) return;
      const failures: string[] = [];
      const [expiryResult, recallResult, prescriptionResult, batchResult] = results;
      if (expiryResult.status === 'fulfilled') setExpiry(expiryResult.value.data?.data || []);
      else failures.push('expiry alerts');
      if (recallResult.status === 'fulfilled') setRecalled(recallResult.value.data?.data || []);
      else failures.push('recall batches');
      if (prescriptionResult.status === 'fulfilled') setPrescriptions(prescriptionResult.value.data?.data || []);
      else failures.push('prescriptions');
      if (batchResult.status === 'fulfilled') setBatches(batchResult.value.data?.data || []);
      else failures.push('inventory batches');
      setErrors(failures);
    }).finally(() => {
      if (active) setLoading(false);
    });
    return () => { active = false; };
  }, []);

  const pendingPrescriptions = prescriptions.filter(item => item.status === 'PENDING_VERIFICATION');
  const criticalExpiry = expiry.filter(item => item.riskTier === 'CRITICAL');
  const financialExposure = expiry.reduce((total, item) => total + item.financialExposure, 0);

  return (
    <div className="page pharmacist-dashboard">
      <div className="page-heading">
        <div><span className="eyebrow">{role === 'PHARMACY_ADMIN' ? 'Pharmacy administration' : 'Pharmacy operations'}</span><h1>Good day — here’s your pharmacy overview</h1></div>
      </div>
      <p className="customer-intro">Expiry, recall, prescription, and batch risk at a glance. Use the modules below to review and act on each item.</p>
      {errors.length > 0 && <div className="alert error">Some workspace data could not be loaded: {errors.join(', ')}. Check the backend logs for API errors, and confirm this account has the required pharmacy access.</div>}

      <div className="stats-grid pharmacy-stats">
        <button className="stat-card stat-action" onClick={() => onNavigate?.('expiry')}>
          <span>Near-expiry batches</span><strong>{loading ? '…' : expiry.length}</strong><small>{criticalExpiry.length} critical within 30 days</small>
        </button>
        <button className="stat-card stat-action" onClick={() => onNavigate?.('drugtrace')}>
          <span>Recalled / quarantined</span><strong>{loading ? '…' : recalled.length}</strong><small>Review DrugTrace immediately</small>
        </button>
        <button className="stat-card stat-action" onClick={() => onNavigate?.('rxcheck')}>
          <span>Pending Rx verification</span><strong>{loading ? '…' : pendingPrescriptions.length}</strong><small>Pharmacist review queue</small>
        </button>
        <button className="stat-card stat-action" onClick={() => onNavigate?.('inventory')}>
          <span>Active inventory batches</span><strong>{loading ? '…' : batches.length}</strong><small>Expiry exposure ₹{financialExposure.toLocaleString('en-IN', { maximumFractionDigits: 0 })}</small>
        </button>
      </div>

      <div className="grid two pharmacist-alert-grid">
        <section className="panel">
          <div className="customer-section-heading"><h2>Expiry alerts</h2><button className="text-button" onClick={() => onNavigate?.('expiry')}>View all</button></div>
          {loading ? <div className="empty">Loading alerts…</div> : expiry.length === 0 ? <div className="empty">No active near-expiry batches in the next 90 days.</div> : (
            <div className="data-list">{expiry.slice(0, 5).map(alert => (
              <button className="data-row data-row-button" key={alert.batchId} onClick={() => onNavigate?.('expiry')}>
                <span><strong>{alert.batchNumber}</strong><small>Medicine {alert.medicineId} · expires {alert.expiryDate} · {alert.daysToExpiry} days</small></span>
                <span className={`badge risk-${alert.riskTier.toLowerCase()}`}>{alert.riskTier}</span>
              </button>
            ))}</div>
          )}
        </section>
        <section className="panel">
          <div className="customer-section-heading"><h2>Recall / quarantine alerts</h2><button className="text-button" onClick={() => onNavigate?.('drugtrace')}>Open DrugTrace</button></div>
          {loading ? <div className="empty">Loading recall status…</div> : recalled.length === 0 ? <div className="empty">No recalled or quarantined batches reported.</div> : (
            <div className="data-list">{recalled.slice(0, 5).map((batch, index) => (
              <button className="data-row data-row-button" key={`${batch.batchNumber || 'batch'}-${index}`} onClick={() => onNavigate?.('drugtrace')}>
                <span><strong>{batch.batchNumber || 'Batch record'}</strong><small>{batch.reason || 'Flagged for review'}</small></span>
                <span className="badge risk-critical">BLOCKED</span>
              </button>
            ))}</div>
          )}
        </section>
      </div>

      <h2 className="module-section-title">Pharmacy modules</h2>
      <div className="module-grid">
        {modules.map(module => (
          <button key={module.page} className="module-card" onClick={() => onNavigate?.(module.page)}>
            <span>{module.icon}</span><strong>{module.name}</strong><small>{module.desc}</small>
          </button>
        ))}
      </div>
      <p className="muted dashboard-footnote">Risk indicators are operational prompts. Confirm the latest CDSCO notice and pharmacy-specific records before dispensing or changing stock.</p>
    </div>
  );
}
