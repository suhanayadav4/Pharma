interface Props {
  role: string;
}

export default function AccountStatusPage({ role }: Props) {
  const rejected = role === 'PHARMACIST_REJECTED';

  return (
    <div className="page">
      <section className="panel">
        <span className="eyebrow">Pharmacist access</span>
        <h1>{rejected ? 'Application not approved' : 'Application under review'}</h1>
        <p>
          {rejected
            ? 'Your pharmacist access request was not approved. Contact the pharmacy or platform administrator for assistance.'
            : 'Your pharmacist registration is awaiting administrator review. Pharmacy workspace features will become available after approval.'}
        </p>
      </section>
    </div>
  );
}
