import { useState, type FormEvent } from 'react';
import axios from 'axios';
import api from '../api/client';

type Role = 'CUSTOMER' | 'PHARMACIST' | 'MANUFACTURER';
interface Props { onAuthenticated: (name: string, role: string) => void }

interface RegistrationForm {
  fullName: string;
  phone: string;
  companyName: string;
  pharmacistLicense: string;
  pharmacistCouncil: string;
  pharmacistQualification: string;
  pharmacistLicenseExpiry: string;
  pharmacyName: string;
  pharmacyLicenseNumber: string;
  pharmacyAddress: string;
  pharmacyCity: string;
  pharmacyState: string;
  pharmacyPostalCode: string;
  manufacturerLicense: string;
  manufacturerLicenseIssuer: string;
  manufacturerLicenseExpiry: string;
  manufacturerAddress: string;
  manufacturerCity: string;
  manufacturerState: string;
  manufacturerPostalCode: string;
  manufacturerCountry: string;
  representativeName: string;
  representativeTitle: string;
}

const EMPTY_FORM: RegistrationForm = {
  fullName: '',
  phone: '',
  companyName: '',
  pharmacistLicense: '',
  pharmacistCouncil: '',
  pharmacistQualification: '',
  pharmacistLicenseExpiry: '',
  pharmacyName: '',
  pharmacyLicenseNumber: '',
  pharmacyAddress: '',
  pharmacyCity: '',
  pharmacyState: '',
  pharmacyPostalCode: '',
  manufacturerLicense: '',
  manufacturerLicenseIssuer: '',
  manufacturerLicenseExpiry: '',
  manufacturerAddress: '',
  manufacturerCity: '',
  manufacturerState: '',
  manufacturerPostalCode: '',
  manufacturerCountry: '',
  representativeName: '',
  representativeTitle: '',
};

const ROLE_OPTIONS: { id: Role; title: string; desc: string; icon: string }[] = [
  { id: 'CUSTOMER', title: 'Customer', desc: 'Find nearby pharmacies and medicine availability', icon: 'C' },
  { id: 'PHARMACIST', title: 'Pharmacist', desc: 'Apply for verified pharmacy workspace access', icon: 'Rx' },
  { id: 'MANUFACTURER', title: 'Manufacturer', desc: 'Apply for a verified manufacturer workspace', icon: 'M' },
];

function requestError(error: unknown, fallback: string) {
  return axios.isAxiosError(error)
    ? error.response?.data?.message || fallback
    : error instanceof Error ? error.message : fallback;
}

export default function LoginPage({ onAuthenticated }: Props) {
  const [mode, setMode] = useState<'login' | 'register'>('login');
  const [step, setStep] = useState(1);
  const [role, setRole] = useState<Role>('CUSTOMER');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('');
  const [confirmPassword, setConfirmPassword] = useState('');
  const [licenseDocument, setLicenseDocument] = useState<File | null>(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [notice, setNotice] = useState('');
  const [form, setForm] = useState<RegistrationForm>(EMPTY_FORM);

  const update = (key: keyof RegistrationForm, value: string) => {
    setForm(current => ({ ...current, [key]: value }));
  };

  const continueFromIdentity = () => {
    const missingIdentity = !form.fullName.trim() || !email.trim()
      || (role !== 'CUSTOMER' && !form.phone.trim());
    if (missingIdentity) {
      setError(role === 'CUSTOMER'
        ? 'Enter your name and email to continue.'
        : 'Enter your name, mobile number, and email to continue.');
      return;
    }

    if (role === 'PHARMACIST') {
      const required = [
        form.pharmacyName,
        form.pharmacyLicenseNumber,
        form.pharmacyAddress,
        form.pharmacyCity,
        form.pharmacyState,
        form.pharmacyPostalCode,
        form.pharmacistLicense,
        form.pharmacistCouncil,
        form.pharmacistQualification,
        form.pharmacistLicenseExpiry,
      ];
      if (required.some(value => !value.trim())) {
        setError('Complete the pharmacy and professional registration details to continue.');
        return;
      }
    }

    if (role === 'MANUFACTURER') {
      const required = [
        form.companyName,
        form.manufacturerLicense,
        form.manufacturerLicenseIssuer,
        form.manufacturerLicenseExpiry,
        form.manufacturerAddress,
        form.manufacturerCity,
        form.manufacturerState,
        form.manufacturerPostalCode,
        form.manufacturerCountry,
        form.representativeName,
        form.representativeTitle,
      ];
      if (required.some(value => !value.trim())) {
        setError('Complete the manufacturer licence, registered address, and authorized representative details.');
        return;
      }
    }
    setError('');
    setStep(3);
  };

  const submitLogin = async (event: FormEvent) => {
    event.preventDefault();
    setLoading(true);
    setError('');
    setNotice('');
    try {
      const response = await api.post('/auth/login', { email, password });
      const data = response.data?.data;
      if (!data?.token) throw new Error('No authentication token returned');
      localStorage.setItem('pharmaguard_token', data.token);
      localStorage.setItem('pharmaguard_name', data.fullName || 'Pharmacy User');
      const resolvedRole = data.roles?.[0]?.replace('ROLE_', '') || 'STAFF';
      localStorage.setItem('pharmaguard_role', resolvedRole);
      onAuthenticated(data.fullName || 'Pharmacy User', resolvedRole);
    } catch (loginError: unknown) {
      setError(requestError(loginError, 'Sign in failed. Check your connection and account details.'));
    } finally {
      setLoading(false);
    }
  };

  const submitRegistration = async (event: FormEvent) => {
    event.preventDefault();
    if (password !== confirmPassword) {
      setError('The passwords do not match.');
      return;
    }
    if (role !== 'CUSTOMER' && !licenseDocument) {
      setError('Upload your current licence document to submit this application.');
      return;
    }

    setLoading(true);
    setError('');
    const request = {
      email: email.trim(),
      password,
      fullName: form.fullName.trim(),
      phone: form.phone.trim() || undefined,
      roleName: `ROLE_${role}`,
      ...(role === 'PHARMACIST' ? {
        pharmacistLicense: form.pharmacistLicense.trim(),
        pharmacistCouncil: form.pharmacistCouncil.trim(),
        pharmacistQualification: form.pharmacistQualification.trim(),
        pharmacistLicenseExpiry: form.pharmacistLicenseExpiry,
        pharmacyName: form.pharmacyName.trim(),
        pharmacyLicenseNumber: form.pharmacyLicenseNumber.trim(),
        pharmacyAddress: form.pharmacyAddress.trim(),
        pharmacyCity: form.pharmacyCity.trim(),
        pharmacyState: form.pharmacyState.trim(),
        pharmacyPostalCode: form.pharmacyPostalCode.trim(),
      } : {}),
      ...(role === 'MANUFACTURER' ? {
        companyName: form.companyName.trim(),
        manufacturerLicense: form.manufacturerLicense.trim(),
        manufacturerLicenseIssuer: form.manufacturerLicenseIssuer.trim(),
        manufacturerLicenseExpiry: form.manufacturerLicenseExpiry,
        manufacturerAddress: form.manufacturerAddress.trim(),
        manufacturerCity: form.manufacturerCity.trim(),
        manufacturerState: form.manufacturerState.trim(),
        manufacturerPostalCode: form.manufacturerPostalCode.trim(),
        manufacturerCountry: form.manufacturerCountry.trim(),
        representativeName: form.representativeName.trim(),
        representativeTitle: form.representativeTitle.trim(),
      } : {}),
    };

    try {
      const response = role === 'CUSTOMER'
        ? await api.post('/auth/register', request)
        : await api.post('/auth/register', (() => {
          const body = new FormData();
          body.append('request', new Blob([JSON.stringify(request)], { type: 'application/json' }));
          if (!licenseDocument) throw new Error('Upload your licence document to continue.');
          body.append('licenseDocument', licenseDocument);
          return body;
        })(), { headers: { 'Content-Type': 'multipart/form-data' } });

      const data = response.data?.data;
      const assignedRole = data?.roles?.[0]?.replace('ROLE_', '') || role;
      if (assignedRole.endsWith('_PENDING')) {
        setNotice(`Your ${role.toLowerCase()} application was submitted. Access remains pending until an administrator reviews and approves your credentials.`);
        setMode('login');
        setStep(1);
        setPassword('');
        setConfirmPassword('');
        setLicenseDocument(null);
        return;
      }
      if (!data?.token) throw new Error('Registration succeeded but no token was returned');
      localStorage.setItem('pharmaguard_token', data.token);
      localStorage.setItem('pharmaguard_name', data.fullName || form.fullName);
      localStorage.setItem('pharmaguard_role', assignedRole);
      onAuthenticated(data.fullName || form.fullName, assignedRole);
    } catch (registrationError: unknown) {
      setError(requestError(registrationError, 'Registration failed. Check your connection and try again.'));
    } finally {
      setLoading(false);
    }
  };

  const changeMode = (nextMode: 'login' | 'register') => {
    setMode(nextMode);
    setStep(1);
    setError('');
    setNotice('');
  };

  return (
    <div className="pharma-auth">
      <section className="auth-visual">
        <div className="auth-brand"><span className="brand-mark">PG</span><div><strong>PharmaGuard</strong><small>360 Compliance Network</small></div></div>
        <div className="auth-hero">
          <span className="auth-kicker">Authorized healthcare operations</span>
          <h1>Every medicine.<br /><em>Every safe decision.</em></h1>
          <p>Secure inventory, prescription verification, recall containment and regulatory traceability in one workspace.</p>
          <div className="auth-trust"><span>✓ Tenant isolated</span><span>✓ Audit ready</span><span>✓ Encrypted sign-in</span></div>
        </div>
      </section>

      <section className="auth-panel">
        <div className="auth-card">
          <div className="auth-tabs">
            <button type="button" className={mode === 'login' ? 'active' : ''} onClick={() => changeMode('login')}>Sign in</button>
            <button type="button" className={mode === 'register' ? 'active' : ''} onClick={() => changeMode('register')}>Create account</button>
          </div>
          {notice && <div className="alert">{notice}</div>}
          {error && <div className="alert error">{error}</div>}

          {mode === 'login' ? (
            <form onSubmit={submitLogin}>
              <span className="auth-eyebrow">Secure workspace</span><h2>Welcome back</h2><p className="auth-subtitle">Sign in to your authorized PharmaGuard account.</p>
              <label>Email address<input type="email" autoComplete="email" value={email} onChange={event => setEmail(event.target.value)} placeholder="name@organization.com" required /></label>
              <label>Password<input type="password" autoComplete="current-password" value={password} onChange={event => setPassword(event.target.value)} placeholder="Enter your password" required /></label>
              <button className="primary-button auth-submit" disabled={loading}>{loading ? 'Signing in…' : 'Sign in securely'}</button>
              <p className="auth-subtitle auth-review-note">Administrator access is available only to provisioned system-administrator accounts.</p>
            </form>
          ) : (
            <form onSubmit={submitRegistration}>
              <div className="step-progress"><span className={step >= 1 ? 'active' : ''}>1</span><i /><span className={step >= 2 ? 'active' : ''}>2</span><i /><span className={step >= 3 ? 'active' : ''}>3</span></div>
              {step === 1 && <>
                <span className="auth-eyebrow">Choose your role</span><h2>Create your account</h2>
                <div className="role-grid">{ROLE_OPTIONS.map(option => <button type="button" key={option.id} className={`role-option ${role === option.id ? 'selected' : ''}`} onClick={() => { setRole(option.id); setError(''); }}><span>{option.icon}</span><strong>{option.title}</strong><small>{option.desc}</small></button>)}</div>
                <p className="auth-subtitle">Pharmacist and manufacturer access requires licence details, supporting documents, and administrator review.</p>
                <button type="button" className="primary-button auth-submit" onClick={() => setStep(2)}>Continue</button>
              </>}

              {step === 2 && <>
                <span className="auth-eyebrow">{role === 'CUSTOMER' ? 'Basic information' : 'Applicant and organization details'}</span>
                <h2>{role === 'PHARMACIST' ? 'Pharmacy & pharmacist' : role === 'MANUFACTURER' ? 'Manufacturer details' : 'Tell us about you'}</h2>
                <div className="auth-form-grid">
                  <label>Full name<input value={form.fullName} onChange={event => update('fullName', event.target.value)} maxLength={150} required /></label>
                  {role !== 'CUSTOMER' && <label>Mobile number<input type="tel" value={form.phone} onChange={event => update('phone', event.target.value)} maxLength={30} required /></label>}
                  <label>Email address<input type="email" autoComplete="email" value={email} onChange={event => setEmail(event.target.value)} maxLength={150} required /></label>

                  {role === 'PHARMACIST' && <>
                    <label>Pharmacist registration number<input value={form.pharmacistLicense} onChange={event => update('pharmacistLicense', event.target.value)} maxLength={100} required /></label>
                    <label>Pharmacy council / registration authority<input value={form.pharmacistCouncil} onChange={event => update('pharmacistCouncil', event.target.value)} maxLength={150} required /></label>
                    <label>Professional qualification<input value={form.pharmacistQualification} onChange={event => update('pharmacistQualification', event.target.value)} maxLength={150} required /></label>
                    <label>Pharmacist licence expiry<input type="date" value={form.pharmacistLicenseExpiry} onChange={event => update('pharmacistLicenseExpiry', event.target.value)} required /></label>
                    <label>Pharmacy name<input value={form.pharmacyName} onChange={event => update('pharmacyName', event.target.value)} maxLength={200} required /></label>
                    <label>Pharmacy drug licence number<input value={form.pharmacyLicenseNumber} onChange={event => update('pharmacyLicenseNumber', event.target.value)} maxLength={100} required /></label>
                    <label className="form-field-wide">Pharmacy address<input value={form.pharmacyAddress} onChange={event => update('pharmacyAddress', event.target.value)} maxLength={255} required /></label>
                    <label>City<input value={form.pharmacyCity} onChange={event => update('pharmacyCity', event.target.value)} maxLength={100} required /></label>
                    <label>State / province<input value={form.pharmacyState} onChange={event => update('pharmacyState', event.target.value)} maxLength={100} required /></label>
                    <label>Postal code<input value={form.pharmacyPostalCode} onChange={event => update('pharmacyPostalCode', event.target.value)} maxLength={20} required /></label>
                  </>}

                  {role === 'MANUFACTURER' && <>
                    <label>Registered legal entity name<input value={form.companyName} onChange={event => update('companyName', event.target.value)} maxLength={200} required /></label>
                    <label>Manufacturing / drug licence number<input value={form.manufacturerLicense} onChange={event => update('manufacturerLicense', event.target.value)} maxLength={100} required /></label>
                    <label>Licence issuing authority<input value={form.manufacturerLicenseIssuer} onChange={event => update('manufacturerLicenseIssuer', event.target.value)} maxLength={150} required /></label>
                    <label>Licence expiry<input type="date" value={form.manufacturerLicenseExpiry} onChange={event => update('manufacturerLicenseExpiry', event.target.value)} required /></label>
                    <label className="form-field-wide">Registered address<input value={form.manufacturerAddress} onChange={event => update('manufacturerAddress', event.target.value)} maxLength={255} required /></label>
                    <label>City<input value={form.manufacturerCity} onChange={event => update('manufacturerCity', event.target.value)} maxLength={100} required /></label>
                    <label>State / province<input value={form.manufacturerState} onChange={event => update('manufacturerState', event.target.value)} maxLength={100} required /></label>
                    <label>Postal code<input value={form.manufacturerPostalCode} onChange={event => update('manufacturerPostalCode', event.target.value)} maxLength={20} required /></label>
                    <label>Country<input value={form.manufacturerCountry} onChange={event => update('manufacturerCountry', event.target.value)} maxLength={100} required /></label>
                    <label>Authorized representative name<input value={form.representativeName} onChange={event => update('representativeName', event.target.value)} maxLength={150} required /></label>
                    <label>Representative title / role<input value={form.representativeTitle} onChange={event => update('representativeTitle', event.target.value)} maxLength={100} required /></label>
                  </>}
                </div>
                <div className="step-actions"><button type="button" className="secondary-button" onClick={() => { setError(''); setStep(1); }}>Back</button><button type="button" className="primary-button" onClick={continueFromIdentity}>Continue</button></div>
              </>}

              {step === 3 && <>
                <span className="auth-eyebrow">Account security</span>
                <h2>{role === 'CUSTOMER' ? 'Create secure account' : 'Licence document & password'}</h2>
                {role !== 'CUSTOMER' && <label className="license-upload">Upload current licence document <small>PDF, JPEG or PNG; maximum 5 MB. Stored privately for administrator review.</small><input type="file" accept=".pdf,.jpg,.jpeg,.png,application/pdf,image/jpeg,image/png" onChange={event => setLicenseDocument(event.target.files?.[0] || null)} required /></label>}
                <div className="auth-form-grid">
                  <label>Password<input type="password" autoComplete="new-password" value={password} onChange={event => setPassword(event.target.value)} minLength={8} required /></label>
                  <label>Confirm password<input type="password" autoComplete="new-password" value={confirmPassword} onChange={event => setConfirmPassword(event.target.value)} minLength={8} required /></label>
                </div>
                <label className="consent"><input type="checkbox" required /><span>I confirm that the provided details are accurate and consent to account verification.</span></label>
                <div className="step-actions"><button type="button" className="secondary-button" onClick={() => { setError(''); setStep(2); }}>Back</button><button className="primary-button" disabled={loading}>{loading ? 'Submitting…' : role === 'CUSTOMER' ? 'Create account' : 'Submit for review'}</button></div>
              </>}
            </form>
          )}
        </div>
      </section>
    </div>
  );
}
