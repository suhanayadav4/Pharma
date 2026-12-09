import { useEffect, useState } from 'react';
import Dashboard from './pages/Dashboard';
import InventoryPage from './pages/InventoryPage';
import DrugTracePage from './pages/DrugTracePage';
import ExpiryPage from './pages/ExpiryPage';
import CopilotPage from './pages/CopilotPage';
import StoragePage from './pages/StoragePage';
import NetworkPage from './pages/NetworkPage';
import RxCheckPage from './pages/RxCheckPage';
import InventoryTruthPage from './pages/InventoryTruthPage';
import LoginPage from './pages/LoginPage';
import api from './api/client';
import CustomerPage from './pages/CustomerPage';
import ManufacturerPage from './pages/ManufacturerPage';
import PharmacyProfilePage from './pages/PharmacyProfilePage';
import AdminPage from './pages/AdminPage';
import AccountStatusPage from './pages/AccountStatusPage';
import AdminLoginPage from './pages/AdminLoginPage';

type Page = 'dashboard' | 'inventory' | 'drugtrace' | 'rxcheck' | 'expiry' | 'truth' | 'copilot' | 'storage' | 'network' | 'customer' | 'manufacturer' | 'pharmacy-profile' | 'admin' | 'access-status';

function normalizeRole(role: string) {
  const normalized = role.replace(/^ROLE_/, '').toUpperCase();
  if (normalized === 'SYSTEM_ADMIN') return 'ADMIN';
  return normalized;
}

function homePageForRole(role: string): Page {
  if (role === 'ADMIN') return 'admin';
  if (role === 'CUSTOMER') return 'customer';
  if (role === 'MANUFACTURER' || role === 'MANUFACTURER_PENDING' || role === 'MANUFACTURER_REJECTED') return 'manufacturer';
  if (role === 'PHARMACIST_PENDING' || role === 'PHARMACIST_REJECTED') return 'access-status';
  return 'dashboard';
}

const NAV_ITEMS: { id: Page; label: string; icon: string }[] = [
  { id: 'dashboard', label: 'Dashboard', icon: '⌂' },
  { id: 'inventory', label: 'Inventory', icon: '▦' },
  { id: 'drugtrace', label: 'DrugTrace', icon: '⚠' },
  { id: 'rxcheck', label: 'RxCheck', icon: 'Rx' },
  { id: 'expiry', label: 'Expiry Risk', icon: '◷' },
  { id: 'truth', label: 'Stock Truth', icon: '≠' },
  { id: 'storage', label: 'Cold Chain', icon: '°' },
  { id: 'network', label: 'Network', icon: '⌘' },
  { id: 'copilot', label: 'AI Copilot', icon: '✦' },
  { id: 'pharmacy-profile', label: 'Public Listing', icon: '⚙' },
  { id: 'customer', label: 'Customer', icon: '👤' },
  { id: 'manufacturer', label: 'Manufacturer', icon: '🏭' },
  { id: 'admin', label: 'Administration', icon: '⚙' },
];

export default function App() {
  const [page, setPage] = useState<Page>(() => homePageForRole(normalizeRole(localStorage.getItem('pharmaguard_role') || 'STAFF')));
  const [authenticated, setAuthenticated] = useState(Boolean(localStorage.getItem('pharmaguard_token')));
  const [profileName, setProfileName] = useState(localStorage.getItem('pharmaguard_name') || 'Guest');
  const [profileRole, setProfileRole] = useState(normalizeRole(localStorage.getItem('pharmaguard_role') || 'STAFF'));
  const [mobileMenu, setMobileMenu] = useState(false);
  const [adminRoute, setAdminRoute] = useState(window.location.pathname.startsWith('/admin'));

  useEffect(() => {
    const handleRouteChange = () => setAdminRoute(window.location.pathname.startsWith('/admin'));
    window.addEventListener('popstate', handleRouteChange);
    return () => window.removeEventListener('popstate', handleRouteChange);
  }, []);

  useEffect(() => {
    if (!authenticated) return;
    api.get('/auth/me').then(response => {
      const profile = response.data?.data;
      if (profile?.fullName) {
        setProfileName(profile.fullName);
        localStorage.setItem('pharmaguard_name', profile.fullName);
      }
      if (profile?.roles?.length) {
        const role = normalizeRole(profile.roles[0]);
        setProfileRole(role);
        setPage(homePageForRole(role));
        localStorage.setItem('pharmaguard_role', role);
      }
    }).catch(() => undefined);
  }, [authenticated]);

  if (adminRoute && (!authenticated || profileRole !== 'ADMIN')) {
    return <AdminLoginPage onAuthenticated={(name, role) => {
      const workspaceRole = normalizeRole(role);
      setProfileName(name);
      setProfileRole(workspaceRole);
      setPage('admin');
      setAuthenticated(true);
    }} />;
  }

  if (!authenticated) {
    return <LoginPage onAuthenticated={(name, role) => {
      const workspaceRole = normalizeRole(role);
      setProfileName(name);
      setProfileRole(workspaceRole);
      setPage(homePageForRole(workspaceRole));
      setAuthenticated(true);
    }} />;
  }

  const renderPage = () => {
    switch (page) {
      case 'inventory': return <InventoryPage />;
      case 'drugtrace': return <DrugTracePage />;
      case 'rxcheck': return <RxCheckPage />;
      case 'expiry': return <ExpiryPage />;
      case 'truth': return <InventoryTruthPage />;
      case 'storage': return <StoragePage />;
      case 'network': return <NetworkPage />;
      case 'copilot': return <CopilotPage />;
      case 'customer': return <CustomerPage />;
      case 'manufacturer': return <ManufacturerPage role={profileRole} />;
      case 'pharmacy-profile': return <PharmacyProfilePage />;
      case 'admin': return <AdminPage />;
      case 'access-status': return <AccountStatusPage role={profileRole} />;
      default: return <Dashboard role={profileRole} onNavigate={setPage} />;
    }
  };

  const logout = () => {
    localStorage.removeItem('pharmaguard_token');
    localStorage.removeItem('pharmaguard_name');
    localStorage.removeItem('pharmaguard_role');
    if (adminRoute) {
      window.history.replaceState({}, '', '/admin');
      setProfileName('Guest');
      setProfileRole('STAFF');
    }
    setAuthenticated(false);
  };

  return (
    <div className="app-shell">
      <aside className={`sidebar ${mobileMenu ? 'sidebar-open' : ''}`}>
        <div className="brand">
          <span className="brand-mark">PG</span>
          <div><strong>PharmaGuard</strong><small>360 Risk Platform</small></div>
        </div>
        <nav>
          {NAV_ITEMS.filter(item => {
            if (profileRole === 'ADMIN') return item.id === 'admin';
            if (profileRole === 'CUSTOMER') return item.id === 'customer';
            if (profileRole === 'MANUFACTURER' || profileRole === 'MANUFACTURER_PENDING' || profileRole === 'MANUFACTURER_REJECTED') return item.id === 'manufacturer';
            if (profileRole === 'PHARMACIST_PENDING' || profileRole === 'PHARMACIST_REJECTED') return false;
            if (profileRole === 'PHARMACY_ADMIN') return item.id !== 'customer' && item.id !== 'manufacturer';
            return item.id !== 'customer' && item.id !== 'manufacturer' && item.id !== 'pharmacy-profile';
          }).map(item => (
            <button key={item.id} className={`nav-item ${page === item.id ? 'active' : ''}`} onClick={() => { setPage(item.id); setMobileMenu(false); }}>
              <span className="nav-icon">{item.icon}</span>{item.label}
            </button>
          ))}
        </nav>
        <div className="profile-card">
          <div className="avatar">{profileName.charAt(0).toUpperCase()}</div>
          <div className="profile-info"><strong>{profileName}</strong><small>{profileRole}</small></div>
          <button onClick={logout} className="icon-button" title="Logout">↪</button>
        </div>
      </aside>
      {mobileMenu && <button className="mobile-backdrop" aria-label="Close menu" onClick={() => setMobileMenu(false)} />}
      <main className="main-content">
        <header className="topbar">
          <button className="menu-button" onClick={() => setMobileMenu(value => !value)}>☰</button>
          <div><span className="status-dot" /> Backend connected</div>
          <span className="topbar-date">{new Intl.DateTimeFormat('en-IN', { dateStyle: 'medium' }).format(new Date())}</span>
        </header>
        {renderPage()}
      </main>
    </div>
  );
}
