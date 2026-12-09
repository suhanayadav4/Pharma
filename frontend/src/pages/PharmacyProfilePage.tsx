import { useEffect, useState, type FormEvent } from 'react';
import api from '../api/client';

interface DirectorySettings {
  directoryListed: boolean;
  onlineDeliveryEnabled: boolean;
  latitude: string;
  longitude: string;
  openingHours: string;
  website: string;
}

const emptySettings: DirectorySettings = {
  directoryListed: false,
  onlineDeliveryEnabled: false,
  latitude: '',
  longitude: '',
  openingHours: '',
  website: '',
};

export default function PharmacyProfilePage() {
  const [settings, setSettings] = useState(emptySettings);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  useEffect(() => {
    api.get('/pharmacies/current')
      .then(response => {
        const pharmacy = response.data?.data;
        if (pharmacy) {
          setSettings({
            directoryListed: Boolean(pharmacy.directoryListed),
            onlineDeliveryEnabled: Boolean(pharmacy.onlineDeliveryEnabled),
            latitude: pharmacy.latitude?.toString() || '',
            longitude: pharmacy.longitude?.toString() || '',
            openingHours: pharmacy.openingHours || '',
            website: pharmacy.website || '',
          });
        }
      })
      .catch(() => setError('Could not load pharmacy profile. Sign in with a pharmacy administrator account.'))
      .finally(() => setLoading(false));
  }, []);

  const save = async (event: FormEvent) => {
    event.preventDefault();
    setSaving(true);
    setMessage('');
    setError('');
    try {
      await api.put('/pharmacies/current/directory', {
        directoryListed: settings.directoryListed,
        onlineDeliveryEnabled: settings.onlineDeliveryEnabled,
        latitude: settings.latitude ? Number(settings.latitude) : null,
        longitude: settings.longitude ? Number(settings.longitude) : null,
        openingHours: settings.openingHours.trim() || null,
        website: settings.website.trim() || null,
      });
      setMessage('Public pharmacy listing settings saved.');
    } catch (requestError) {
      const responseMessage = (requestError as { response?: { data?: { message?: string } } })?.response?.data?.message;
      setError(responseMessage || 'Could not save pharmacy listing settings.');
    } finally {
      setSaving(false);
    }
  };

  return (
    <div className="page">
      <div className="page-heading"><div><span className="eyebrow">Pharmacy settings</span><h1>Public listing & delivery</h1></div></div>
      <p className="customer-intro">Choose what customers can see. Only listed pharmacies appear in customer location and medicine-availability searches. We never publish inventory quantities or prices.</p>
      {message && <div className="alert">{message}</div>}
      {error && <div className="alert error">{error}</div>}
      {loading ? <div className="empty">Loading pharmacy profile…</div> : (
        <form className="panel pharmacy-settings-form" onSubmit={save}>
          <label className="setting-toggle">
            <span><strong>Show pharmacy in customer directory</strong><small>Publishes the pharmacy name, phone, address, location, and hours.</small></span>
            <input type="checkbox" checked={settings.directoryListed} onChange={event => setSettings({ ...settings, directoryListed: event.target.checked, onlineDeliveryEnabled: event.target.checked && settings.onlineDeliveryEnabled })} />
          </label>
          <label className="setting-toggle">
            <span><strong>Online delivery available</strong><small>Customers can see delivery availability and contact the pharmacy directly.</small></span>
            <input type="checkbox" checked={settings.onlineDeliveryEnabled} disabled={!settings.directoryListed} onChange={event => setSettings({ ...settings, onlineDeliveryEnabled: event.target.checked })} />
          </label>
          <div className="form-grid">
            <label>Latitude<input type="number" step="any" min="-90" max="90" value={settings.latitude} onChange={event => setSettings({ ...settings, latitude: event.target.value })} required={settings.directoryListed} /></label>
            <label>Longitude<input type="number" step="any" min="-180" max="180" value={settings.longitude} onChange={event => setSettings({ ...settings, longitude: event.target.value })} required={settings.directoryListed} /></label>
            <label>Opening hours<input maxLength={255} value={settings.openingHours} onChange={event => setSettings({ ...settings, openingHours: event.target.value })} placeholder="Mon-Sat 09:00-21:00" /></label>
            <label>Website<input type="url" maxLength={255} value={settings.website} onChange={event => setSettings({ ...settings, website: event.target.value })} placeholder="https://example.com" /></label>
          </div>
          <button className="primary-button" disabled={saving}>{saving ? 'Saving…' : 'Save listing settings'}</button>
        </form>
      )}
    </div>
  );
}
