import { useEffect, useState } from 'react';
import api from '../api/client';

interface Overview {
  systemStatus: string;
  activePharmacies: number;
  totalUsers: number;
  medicineCatalogueEntries: number;
  trackedBatches: number;
  recalledBatches: number;
  recallNotices: number;
  manufacturerApplications: number;
}

interface PharmacySummary {
  pharmacyId: string;
  name: string;
  city: string;
  state: string;
  status: string;
}

interface ManufacturerApplication {
  userId: string;
  companyName: string;
  licenseNumber: string;
}

interface PharmacistApplication {
  userId: string;
  fullName: string;
  email: string;
  licenseNumber: string;
  pharmacyName: string;
  city: string;
}

interface AdminUser {
  userId: string;
  fullName: string;
  email: string;
  phone?: string;
  role: string;
  status: string;
  licenseNumber?: string;
  licenseIssuer?: string;
  licenseExpiry?: string;
  pharmacistCouncil?: string;
  pharmacistQualification?: string;
  pharmacyName?: string;
  pharmacyLicenseNumber?: string;
  pharmacyAddress?: string;
  pharmacyCity?: string;
  pharmacyState?: string;
  manufacturerName?: string;
  manufacturerAddress?: string;
  manufacturerCity?: string;
  manufacturerState?: string;
  representativeName?: string;
  representativeTitle?: string;
  licenseDocumentAvailable: boolean;
}

const EMPTY_ADMIN_ACCOUNT = { fullName: '', email: '', phone: '', password: '' };

export default function AdminPage() {
  const [overview, setOverview] = useState<Overview | null>(null);
  const [pharmacies, setPharmacies] = useState<PharmacySummary[]>([]);
  const [applications, setApplications] = useState<ManufacturerApplication[]>([]);
  const [pharmacistApplications, setPharmacistApplications] = useState<PharmacistApplication[]>([]);
  const [users, setUsers] = useState<AdminUser[]>([]);
  const [userSearch, setUserSearch] = useState('');
  const [adminAccount, setAdminAccount] = useState(EMPTY_ADMIN_ACCOUNT);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [actionMessage, setActionMessage] = useState('');

  const fetchAdminData = () => {
    Promise.all([
      api.get('/admin/overview'),
      api.get('/admin/pharmacies'),
      api.get('/admin/manufacturer-applications'),
      api.get('/admin/pharmacist-applications'),
      api.get('/admin/users'),
    ]).then(([overviewResponse, pharmacyResponse, applicationResponse, pharmacistResponse, usersResponse]) => {
      setOverview(overviewResponse.data?.data || null);
      setPharmacies(pharmacyResponse.data?.data || []);
      setApplications(applicationResponse.data?.data || []);
      setPharmacistApplications(pharmacistResponse.data?.data || []);
      setUsers(usersResponse.data?.data || []);
    }).catch(() => setError('Could not load platform administration data. Sign in with a system administrator account and confirm the backend is available.'))
      .finally(() => setLoading(false));
  };

  const load = () => {
    setLoading(true);
    setError('');
    fetchAdminData();
  };

  useEffect(() => { fetchAdminData(); }, []);

  const updatePharmacyStatus = async (pharmacy: PharmacySummary) => {
    const status = pharmacy.status === 'ACTIVE' ? 'SUSPENDED' : 'ACTIVE';
    setActionMessage('');
    try {
      const response = await api.patch(`/admin/pharmacies/${pharmacy.pharmacyId}/status`, null, { params: { status } });
      const updated: PharmacySummary = response.data?.data;
      setPharmacies(current => current.map(item => item.pharmacyId === pharmacy.pharmacyId ? updated : item));
      setActionMessage(`${pharmacy.name} is now ${status.toLowerCase()}.`);
      load();
    } catch {
      setActionMessage('Unable to update pharmacy status. No changes were made.');
    }
  };

  const reviewApplication = async (application: ManufacturerApplication, approve: boolean) => {
    setActionMessage('');
    try {
      await api.post(`/admin/manufacturer-applications/${application.userId}/review`, null, { params: { approve } });
      setApplications(current => current.filter(item => item.userId !== application.userId));
      setActionMessage(`${application.companyName} application ${approve ? 'approved' : 'rejected'}.`);
      load();
    } catch {
      setActionMessage(`Unable to ${approve ? 'approve' : 'reject'} this application. No changes were made.`);
    }
  };

  const reviewPharmacist = async (application: PharmacistApplication, approve: boolean) => {
    setActionMessage('');
    try {
      await api.post(`/admin/pharmacist-applications/${application.userId}/review`, null, { params: { approve } });
      setPharmacistApplications(current => current.filter(item => item.userId !== application.userId));
      setActionMessage(`${application.fullName}'s pharmacist application ${approve ? 'approved' : 'rejected'}.`);
      load();
    } catch {
      setActionMessage(`Unable to ${approve ? 'approve' : 'reject'} this pharmacist application. No changes were made.`);
    }
  };

  const createAdminAccount = async (event: React.FormEvent) => {
    event.preventDefault();
    setActionMessage('');
    try {
      const response = await api.post('/admin/accounts', adminAccount);
      setActionMessage(`System administrator account created for ${response.data?.data?.email || adminAccount.email}.`);
      setAdminAccount(EMPTY_ADMIN_ACCOUNT);
      load();
    } catch (requestError: any) {
      setActionMessage(requestError?.response?.data?.message || 'Unable to create the system administrator account.');
    }
  };

  const downloadLicenseDocument = async (user: AdminUser) => {
    setActionMessage('');
    try {
      const response = await api.get(`/admin/users/${user.userId}/license-document`, { responseType: 'blob' });
      const url = URL.createObjectURL(response.data);
      const link = document.createElement('a');
      link.href = url;
      const contentType = response.headers['content-type'];
      const extension = contentType === 'application/pdf' ? '.pdf' : contentType === 'image/jpeg' ? '.jpg' : '.png';
      link.download = `${user.fullName.replace(/[^a-z0-9-_]/gi, '_')}-licence-document${extension}`;
      document.body.appendChild(link);
      link.click();
      link.remove();
      window.setTimeout(() => URL.revokeObjectURL(url), 1000);
    } catch {
      setActionMessage(`Unable to retrieve ${user.fullName}'s licence document.`);
    }
  };

  const visibleUsers = users.filter(user => [
    user.fullName,
    user.email,
    user.phone,
    user.role,
    user.status,
    user.manufacturerName,
    user.pharmacyName,
    user.licenseNumber,
  ].some(value => value?.toLowerCase().includes(userSearch.trim().toLowerCase())));

  const cards = overview ? [
    ['Platform status', overview.systemStatus, 'PS'],
    ['Active pharmacies', overview.activePharmacies, 'AP'],
    ['Accounts', overview.totalUsers, 'UA'],
    ['Medicine catalogue', overview.medicineCatalogueEntries, 'MC'],
    ['Tracked batches', overview.trackedBatches, 'TB'],
    ['Recall notices', overview.recallNotices, 'RN'],
    ['Blocked batches', overview.recalledBatches, 'BB'],
    ['Manufacturer reviews', overview.manufacturerApplications, 'MR'],
  ] : [];

  return (
    <div className="page admin-page">
      <div className="admin-page-heading">
        <div>
          <span className="eyebrow">Platform control center</span>
          <h1>Administration</h1>
          <p>Monitor organizations, approve professional access, and manage platform accounts.</p>
        </div>
        <button className="admin-refresh-button" onClick={load} disabled={loading}>
          <span aria-hidden="true">↻</span>{loading ? 'Refreshing…' : 'Refresh data'}
        </button>
      </div>

      <div className="admin-health-strip">
        <div className="admin-health-icon" aria-hidden="true">PG</div>
        <div>
          <strong>PharmaGuard platform</strong>
          <span>{overview?.systemStatus || 'Checking system status'} · Last updated just now</span>
        </div>
        <span className="admin-live-pill"><i /> Operational</span>
      </div>

      {error && <div className="alert error">{error}</div>}
      {actionMessage && <div className="alert">{actionMessage}</div>}
      {loading && !overview ? <div className="empty">Loading platform overview…</div> : (
        <div className="stats-grid admin-stats">
          {cards.map(([label, value, icon]) => (
            <div className="stat-card admin-stat-card" key={label as string}>
              <div className="admin-stat-icon">{icon}</div>
              <div><span>{label}</span><strong>{value}</strong></div>
              <small>Live</small>
            </div>
          ))}
        </div>
      )}
      <div className="grid two admin-panels">
        <section className="panel">
          <div className="customer-section-heading"><h2>Pharmacy organizations</h2><span className="muted">{pharmacies.length} total</span></div>
          {pharmacies.length === 0 ? <div className="empty">{loading ? 'Loading…' : 'No pharmacy organizations are available.'}</div> : (
            <div className="data-list">{pharmacies.map(pharmacy => (
              <div className="data-row" key={pharmacy.pharmacyId}>
                <span><strong>{pharmacy.name}</strong><small>{pharmacy.city}, {pharmacy.state}</small></span>
                <span className="row-actions"><span className="badge">{pharmacy.status}</span><button className="small" onClick={() => updatePharmacyStatus(pharmacy)}>{pharmacy.status === 'ACTIVE' ? 'Suspend' : 'Activate'}</button></span>
              </div>
            ))}</div>
          )}
        </section>
        <section className="panel">
          <div className="customer-section-heading"><h2>Manufacturer access reviews</h2><span className="muted">{applications.length} pending</span></div>
          {applications.length === 0 ? <div className="empty">{loading ? 'Loading…' : 'No pending applications.'}</div> : (
            <div className="data-list">{applications.map(application => (
              <div className="data-row" key={application.userId}>
                <span><strong>{application.companyName}</strong><small>Licence: {application.licenseNumber || 'Not provided'}</small></span>
                <span className="row-actions"><button className="small success" onClick={() => reviewApplication(application, true)}>Approve</button><button className="small danger" onClick={() => reviewApplication(application, false)}>Reject</button></span>
              </div>
            ))}</div>
          )}
        </section>
      </div>
      <section className="panel admin-account-panel">
        <div className="customer-section-heading"><h2>Create a system administrator account</h2></div>
        <p className="muted">Only authenticated system administrators can create another administrator account.</p>
        <form className="admin-account-form" onSubmit={createAdminAccount}>
          <label>Full name<input value={adminAccount.fullName} onChange={event => setAdminAccount(current => ({ ...current, fullName: event.target.value }))} maxLength={150} required /></label>
          <label>Email<input type="email" value={adminAccount.email} onChange={event => setAdminAccount(current => ({ ...current, email: event.target.value }))} maxLength={150} required /></label>
          <label>Phone<input type="tel" value={adminAccount.phone} onChange={event => setAdminAccount(current => ({ ...current, phone: event.target.value }))} maxLength={30} /></label>
          <label>Temporary password<input type="password" value={adminAccount.password} onChange={event => setAdminAccount(current => ({ ...current, password: event.target.value }))} minLength={8} maxLength={72} required /></label>
          <button className="primary-button" disabled={loading}>Create admin account</button>
        </form>
      </section>
      <section className="panel admin-panels">
        <div className="customer-section-heading"><h2>Pharmacist access requests</h2><span className="muted">{pharmacistApplications.length} pending</span></div>
        {pharmacistApplications.length === 0 ? <div className="empty">{loading ? 'Loading…' : 'No pending pharmacist applications.'}</div> : (
          <div className="data-list">{pharmacistApplications.map(application => (
            <div className="data-row" key={application.userId}>
              <span><strong>{application.fullName}</strong><small>{application.email} · {application.pharmacyName}, {application.city}</small><small>Registration / licence: {application.licenseNumber || 'Not provided'}</small></span>
              <span className="row-actions"><button className="small success" onClick={() => reviewPharmacist(application, true)}>Approve</button><button className="small danger" onClick={() => reviewPharmacist(application, false)}>Reject</button></span>
            </div>
          ))}</div>
        )}
      </section>
      <section className="panel admin-user-panel">
        <div className="customer-section-heading">
          <div><h2>Platform accounts</h2><p className="muted">Customer, pharmacist, and manufacturer accounts and submitted credentials.</p></div>
          <span className="muted">{visibleUsers.length} of {users.length}</span>
        </div>
        <label className="admin-user-search">Search accounts
          <input value={userSearch} onChange={event => setUserSearch(event.target.value)} placeholder="Name, email, role, licence, or organization" />
        </label>
        {visibleUsers.length === 0 ? <div className="empty">{loading ? 'Loading accounts…' : users.length ? 'No accounts match this search.' : 'No user accounts are available.'}</div> : (
          <div className="data-list">{visibleUsers.map(user => (
            <article className="admin-user-row" key={user.userId}>
              <div className="admin-user-heading">
                <span><strong>{user.fullName}</strong><small>{user.email}{user.phone ? ` · ${user.phone}` : ''}</small></span>
                <span className="row-actions"><span className="badge">{user.status}</span><span className="badge">{user.role}</span></span>
              </div>
              <div className="admin-user-details">
                {user.pharmacyName && <span><strong>Pharmacy:</strong> {[user.pharmacyName, user.pharmacyAddress, user.pharmacyCity, user.pharmacyState].filter(Boolean).join(', ')}</span>}
                {user.pharmacyLicenseNumber && <span><strong>Pharmacy licence:</strong> {user.pharmacyLicenseNumber}</span>}
                {user.manufacturerName && <span><strong>Manufacturer:</strong> {[user.manufacturerName, user.manufacturerAddress, user.manufacturerCity, user.manufacturerState].filter(Boolean).join(', ')}</span>}
                {user.licenseNumber && <span><strong>Professional licence:</strong> {user.licenseNumber}{user.licenseIssuer ? ` · ${user.licenseIssuer}` : ''}{user.licenseExpiry ? ` · Expires ${user.licenseExpiry}` : ''}</span>}
                {user.pharmacistCouncil && <span><strong>Pharmacy council:</strong> {user.pharmacistCouncil}</span>}
                {user.pharmacistQualification && <span><strong>Qualification:</strong> {user.pharmacistQualification}</span>}
                {user.representativeName && <span><strong>Authorized representative:</strong> {user.representativeName}{user.representativeTitle ? ` · ${user.representativeTitle}` : ''}</span>}
                {user.licenseDocumentAvailable && <button className="small" onClick={() => downloadLicenseDocument(user)}>Download licence document</button>}
              </div>
            </article>
          ))}</div>
        )}
      </section>
      <section className="panel admin-audit-note">
        <h2>Privacy & audit controls</h2>
        <p>Pharmacy status changes and manufacturer-access reviews are audit logged. Private patient, prescription, staff contact, and per-pharmacy financial records are not included in this administrator view.</p>
      </section>
    </div>
  );
}