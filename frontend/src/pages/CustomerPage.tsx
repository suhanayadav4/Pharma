import { useState, type FormEvent } from 'react';
import api from '../api/client';

interface Pharmacy {
  pharmacyId: string;
  name: string;
  phone: string;
  address: string;
  city: string;
  state: string;
  latitude: number;
  longitude: number;
  openingHours?: string;
  website?: string;
  onlineDeliveryEnabled: boolean;
  medicineAvailable: boolean;
  distanceKm?: number;
}

interface Medicine {
  id: string;
  brandName?: string;
  genericName?: string;
  strength?: string;
  dosageForm?: string;
  regulatorySchedule?: string;
}

function mapUrl(latitude: number, longitude: number, apiKey: string) {
  const query = encodeURIComponent(`pharmacies near ${latitude},${longitude}`);
  return `https://www.google.com/maps/embed/v1/search?key=${encodeURIComponent(apiKey)}&q=${query}&center=${latitude},${longitude}&zoom=13`;
}

function googleMapsSearchUrl(latitude: number, longitude: number) {
  return `https://www.google.com/maps/search/?api=1&query=pharmacies%20near%20${latitude}%2C${longitude}`;
}

export default function CustomerPage() {
  const mapsApiKey = import.meta.env.VITE_GOOGLE_MAPS_API_KEY;
  const [location, setLocation] = useState<{ latitude: number; longitude: number } | null>(null);
  const [pharmacies, setPharmacies] = useState<Pharmacy[]>([]);
  const [medicine, setMedicine] = useState('');
  const [medicineInfo, setMedicineInfo] = useState<Medicine | null>(null);
  const [searching, setSearching] = useState(false);
  const [error, setError] = useState('');
  const [searched, setSearched] = useState(false);

  const loadPharmacies = async (latitude: number, longitude: number, medicineId?: string) => {
    const path = medicineId ? '/pharmacies/directory/availability' : '/pharmacies/directory';
    const response = await api.get(path, { params: { latitude, longitude, radiusKm: 20, ...(medicineId ? { medicineId } : {}) } });
    setPharmacies(response.data?.data || []);
  };

  const locateNearby = () => {
    setError('');
    if (!navigator.geolocation) {
      setError('Location services are unavailable in this browser.');
      return;
    }

    setSearching(true);
    navigator.geolocation.getCurrentPosition(async position => {
      const currentLocation = {
        latitude: position.coords.latitude,
        longitude: position.coords.longitude,
      };
      setLocation(currentLocation);
      try {
        await loadPharmacies(currentLocation.latitude, currentLocation.longitude, medicineInfo?.id);
        setSearched(Boolean(medicineInfo));
      } catch {
        setError('Could not load directory-listed pharmacies. Please try again later.');
      } finally {
        setSearching(false);
      }
    }, locationError => {
      setSearching(false);
      setError(locationError.message || 'Allow location access to find nearby pharmacies.');
    }, { enableHighAccuracy: false, timeout: 10000 });
  };

  const searchMedicine = async (event: FormEvent) => {
    event.preventDefault();
    setError('');
    setMedicineInfo(null);
    setSearched(true);
    setSearching(true);
    try {
      const response = await api.get('/medicines/search', { params: { q: medicine.trim() } });
      const matches: Medicine[] = response.data?.data || [];
      if (!matches.length) {
        setPharmacies([]);
        setError('No matching medicine was found in the catalogue.');
        return;
      }
      setMedicineInfo(matches[0]);
      const params = location ? { latitude: location.latitude, longitude: location.longitude, radiusKm: 20 } : { radiusKm: 100 };
      const availability = await api.get('/pharmacies/directory/availability', {
        params: { ...params, medicineId: matches[0].id },
      });
      setPharmacies(availability.data?.data || []);
    } catch {
      setError('Could not check medicine availability. Please try again later.');
    } finally {
      setSearching(false);
    }
  };

  const pharmacyResults = (
    <div className="nearby-list">
      <h3>{medicineInfo ? `Availability: ${medicineInfo.brandName || medicineInfo.genericName}` : 'Nearby medical stores'}</h3>
      {searched && medicineInfo && <p className="muted">{medicineInfo.strength} {medicineInfo.dosageForm} · {medicineInfo.regulatorySchedule || 'Schedule not listed'}</p>}
      {!pharmacies.length ? (
        <div className="empty">{searched ? 'No listed pharmacy reported this medicine as available.' : 'No directory-listed pharmacies found nearby.'}</div>
      ) : pharmacies.map(pharmacy => (
        <article className="nearby-pharmacy" key={pharmacy.pharmacyId}>
          <div className="nearby-pharmacy-title">
            <strong>{pharmacy.name}</strong>
            {medicineInfo && <span className="badge available-badge">Available</span>}
          </div>
          <span>{[pharmacy.address, pharmacy.city, pharmacy.state].filter(Boolean).join(', ')}</span>
          {pharmacy.distanceKm !== undefined && <span>{pharmacy.distanceKm.toFixed(1)} km away</span>}
          <span>{pharmacy.openingHours || 'Call to confirm opening hours'}</span>
          <div className="nearby-links">
            {pharmacy.phone && <a href={`tel:${pharmacy.phone}`}>Call store</a>}
            <a href={`https://www.google.com/maps/dir/?api=1&destination=${pharmacy.latitude}%2C${pharmacy.longitude}`} target="_blank" rel="noreferrer">Directions</a>
            {pharmacy.website && <a href={pharmacy.website} target="_blank" rel="noreferrer">Website</a>}
          </div>
          <span className={pharmacy.onlineDeliveryEnabled ? 'delivery-available' : 'delivery-unavailable'}>
            {pharmacy.onlineDeliveryEnabled ? 'Online delivery available' : 'No online delivery listed'}
          </span>
          <small>Call to confirm current stock and delivery coverage.</small>
        </article>
      ))}
    </div>
  );

  return (
    <div className="page customer-page">
      <div className="page-heading">
        <div><span className="eyebrow">Nearby medical stores</span><h1>Find a pharmacy</h1></div>
      </div>

      <section className="panel customer-map-panel">
        <div className="customer-section-heading">
          <div>
            <h2>Pharmacies near you</h2>
            <p className="muted">Share your location to see nearby listed pharmacies, hours, and delivery options.</p>
          </div>
          <button className="primary-button" onClick={locateNearby} disabled={searching}>
            {searching ? 'Searching…' : 'Use my location'}
          </button>
        </div>
        {error && <div className="alert error">{error}</div>}
        <div className="customer-map-layout">
          {location && mapsApiKey ? (
            <iframe className="pharmacy-map" title="Google Maps showing nearby pharmacies" src={mapUrl(location.latitude, location.longitude, mapsApiKey)} loading="lazy" referrerPolicy="strict-origin-when-cross-origin" />
          ) : location ? (
            <div className="map-placeholder">
              <span aria-hidden="true">⌖</span>
              <strong>Google Maps key is not configured</strong>
              <small>Set VITE_GOOGLE_MAPS_API_KEY in the frontend environment to embed the map.</small>
              <a href={googleMapsSearchUrl(location.latitude, location.longitude)} target="_blank" rel="noreferrer">Open nearby pharmacies in Google Maps</a>
            </div>
          ) : (
            <div className="map-placeholder"><span aria-hidden="true">⌖</span><strong>Find nearby pharmacies on the map</strong><small>Location is shared only when you choose “Use my location”.</small></div>
          )}
          {pharmacyResults}
        </div>
        <small className="map-attribution">Google Maps shows nearby places. PharmaGuard pharmacy listings are opt-in and should be confirmed directly.</small>
      </section>

      <section className="panel customer-search-panel">
        <h2>Check medicine availability</h2>
        <form className="eligibility-check" onSubmit={searchMedicine}>
          <input value={medicine} onChange={event => setMedicine(event.target.value)} placeholder="Enter medicine or generic name" required />
          <button className="primary-button" disabled={searching}>{searching ? 'Checking…' : 'Check availability'}</button>
        </form>
        <p className="muted">Availability is shown only for pharmacies that opted into the public directory. Stock is not reserved; call the pharmacy before visiting.</p>
      </section>
    </div>
  );
}
