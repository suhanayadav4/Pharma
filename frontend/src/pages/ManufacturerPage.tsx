import { useEffect, useState } from 'react';
import api from '../api/client';

interface BatchTrace {
  medicineId: string;
  brandName: string;
  genericName: string;
  strength: string;
  regulatorySchedule: string;
  medicineStatus: string;
  batchNumber: string;
  manufacturingDate: string;
  expiryDate: string;
  batchStatus: string;
  batchClear: boolean;
  prescriptionRequired: boolean;
  eligibilityReason?: string;
  pharmacyName: string;
  city: string;
  state: string;
}

interface RecallNotice {
  id: string;
  noticeNumber?: string;
  issuingAuthority?: string;
  title?: string;
  description?: string;
  issueDate?: string;
  medicineName?: string;
  affectedBatches?: string[];
  severity?: string;
  status?: string;
}

export default function ManufacturerPage({ role = 'MANUFACTURER' }: { role?: string }) {
  const [batches, setBatches] = useState<BatchTrace[]>([]);
  const [notices, setNotices] = useState<RecallNotice[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    if (role !== 'MANUFACTURER') return;
    Promise.all([
      api.get('/manufacturer/traceability'),
      api.get('/drugtrace/notices'),
    ]).then(([batchResponse, noticeResponse]) => {
      setBatches(batchResponse.data?.data || []);
      setNotices(noticeResponse.data?.data || []);
    }).catch(() => setError('Could not load manufacturer traceability. Confirm this account has been verified and linked to its manufacturer record.'))
      .finally(() => setLoading(false));
  }, [role]);

  if (role === 'MANUFACTURER_PENDING' || role === 'MANUFACTURER_REJECTED') {
    return (
      <div className="page">
        <div className="page-heading"><div><span className="eyebrow">Manufacturer workspace</span><h1>Access review</h1></div></div>
        <section className="panel"><h2>{role === 'MANUFACTURER_PENDING' ? 'Verification in progress' : 'Application not approved'}</h2>
          <p>{role === 'MANUFACTURER_PENDING'
            ? 'A platform administrator must review your manufacturer licence before batch traceability is enabled.'
            : 'Manufacturer traceability access is not available for this account. Contact the platform administrator if you believe this is incorrect.'}</p>
        </section>
      </div>
    );
  }

  const ineligible = batches.filter(batch => !batch.batchClear);
  const recalledNumbers = new Set(notices.flatMap(notice => notice.affectedBatches || []).map(number => number.trim().toLowerCase()));
  const flagged = batches.filter(batch => !batch.batchClear || recalledNumbers.has(batch.batchNumber.trim().toLowerCase()));

  return (
    <div className="page manufacturer-page">
      <div className="page-heading">
        <div><span className="eyebrow">Manufacturer workspace</span><h1>Batch traceability & compliance</h1></div>
      </div>
      <p className="customer-intro">Trace your catalogue batches across pharmacies, identify blocked or expired products, and review recall notices. Customer identities, pharmacy prices, and sales data are not exposed.</p>
      {error && <div className="alert error">{error}</div>}
      <div className="stats-grid manufacturer-stats">
        <div className="stat-card"><span>Tracked batches</span><strong>{loading ? '…' : batches.length}</strong><small>Across registered pharmacies</small></div>
        <div className="stat-card"><span>Not sale eligible</span><strong>{loading ? '…' : ineligible.length}</strong><small>Expired, blocked, or inactive</small></div>
        <div className="stat-card"><span>Recall notices</span><strong>{loading ? '…' : notices.length}</strong><small>DrugTrace circulars</small></div>
        <div className="stat-card"><span>Flagged batches</span><strong>{loading ? '…' : flagged.length}</strong><small>Recall or eligibility review</small></div>
      </div>

      <div className="grid two manufacturer-content-grid">
        <section className="panel">
          <span className="eyebrow">Batch distribution</span><h2>Where batches are recorded</h2>
          {loading ? <div className="empty">Loading batch traceability…</div> : batches.length === 0 ? <div className="empty">No batches are currently linked to this manufacturer.</div> : (
            <div className="data-list">{batches.map((batch, index) => {
              const isRecalled = recalledNumbers.has(batch.batchNumber.trim().toLowerCase());
              return (
                <article className="manufacturer-notice" key={`${batch.medicineId}-${batch.batchNumber}-${index}`}>
                  <div className="manufacturer-notice-title">
                    <strong>{batch.brandName} · Batch {batch.batchNumber}</strong>
                    <span className={`badge ${batch.batchClear && !isRecalled ? 'available-badge' : 'risk-critical'}`}>
                      {isRecalled ? 'RECALL NOTICE' : batch.batchClear ? 'BATCH CLEAR' : 'BATCH BLOCKED'}
                    </span>
                  </div>
                  <small>{batch.genericName} {batch.strength} · Schedule {batch.regulatorySchedule}</small>
                  <small>Manufactured {batch.manufacturingDate} · Expires {batch.expiryDate}</small>
                  <small>{batch.pharmacyName} · {batch.city}, {batch.state}</small>
                  {batch.prescriptionRequired && <small className="manufacturer-warning">Prescription and pharmacist verification required for this schedule.</small>}
                  {batch.eligibilityReason && <small className="manufacturer-warning">{batch.eligibilityReason}</small>}
                  {!batch.batchClear && <small>Confirm the applicable regulatory notice and disposition with the responsible pharmacy.</small>}
                </article>
              );
            })}</div>
          )}
        </section>

        <section className="panel">
          <span className="eyebrow">DrugTrace & rules</span><h2>Recall and regulatory notices</h2>
          {loading ? <div className="empty">Loading notices…</div> : notices.length === 0 ? <div className="empty">No recall notices are currently available.</div> : (
            <div className="data-list">{notices.map(notice => (
              <article className="manufacturer-notice" key={notice.id}>
                <div className="manufacturer-notice-title"><strong>{notice.title || notice.medicineName || 'Recall notice'}</strong><span className="badge risk-critical">{notice.severity || notice.status || 'Notice'}</span></div>
                <small>{[notice.noticeNumber, notice.issuingAuthority, notice.issueDate].filter(Boolean).join(' • ')}</small>
                {notice.description && <p>{notice.description}</p>}
                {notice.affectedBatches?.length ? <small>Affected batches: {notice.affectedBatches.join(', ')}</small> : null}
              </article>
            ))}</div>
          )}
          <a className="resource-link" href="https://cdsco.gov.in/opencms/opencms/en/Acts-Rules/" target="_blank" rel="noreferrer">
            <span><strong>CDSCO — Acts & Rules</strong><small>Official regulatory publications and updates</small></span><span aria-hidden="true">↗</span>
          </a>
          <p className="muted manufacturer-disclaimer">A catalogue status or recall flag is an operational warning, not a legal determination. Verify current CDSCO/State Drug Controller notices before disposition.</p>
        </section>
      </div>
    </div>
  );
}
