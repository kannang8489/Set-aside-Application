import { useState } from 'react';
import { parseReservationNotes } from '../services/reservationService';
import './ReservationStep5Page.css';

const fmt = val => {
  const n = parseFloat(String(val ?? '').replace(/[^0-9.]/g, ''));
  return isNaN(n) ? '—' : new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(n);
};

function ReviewRow({ label, value }) {
  return (
    <div className="s5-review-row">
      <span className="s5-review-label">{label}</span>
      <span className="s5-review-value">{value || '—'}</span>
    </div>
  );
}

function ReviewSection({ icon, title, children }) {
  return (
    <div className="s5-review-section">
      <div className="s5-review-section__header">
        <span className="s5-review-section__icon">{icon}</span>
        <h3 className="s5-review-section__title">{title}</h3>
      </div>
      <div className="s5-review-section__body">{children}</div>
    </div>
  );
}

const CERTIFICATIONS = [
  { key: 'accuracy',    text: 'I certify that all information provided in this application is true, accurate, and complete to the best of my knowledge.' },
  { key: 'eligibility', text: 'I certify that the applicant household meets the income eligibility requirements for the requested set-aside program.' },
  { key: 'docs',        text: 'I certify that all required documentation has been submitted or will be submitted prior to final approval.' },
  { key: 'consent',     text: 'I consent to the FHLB verifying the information provided, including income, employment, and credit history.' },
  { key: 'penalty',     text: 'I understand that providing false information may result in denial, termination of assistance, and potential legal penalties.' },
];

export default function ReservationStep5Page({ reservation, step1, step2, step3, step4, onSubmit, onBack, submitting }) {
  const [checked, setChecked] = useState({});
  const [sigName, setSigName] = useState('');
  const [sigDate, setSigDate] = useState(new Date().toISOString().split('T')[0]);
  const [error,   setError]   = useState(null);

  const allChecked = CERTIFICATIONS.every(c => checked[c.key]);

  function handleCheck(key) {
    setChecked(prev => ({ ...prev, [key]: !prev[key] }));
    setError(null);
  }

  function handleSubmit(e) {
    e.preventDefault();
    if (!allChecked)         { setError('Please check all certification statements before submitting.'); return; }
    if (!sigName.trim())     { setError('Please enter your full name as electronic signature.'); return; }
    if (!sigDate)            { setError('Please confirm the signature date.'); return; }
    onSubmit({ certifications: checked, sigName, sigDate });
  }

  const notes = parseReservationNotes(reservation?.notes);

  return (
    <div className="s5-page">
      <form className="s5-form" onSubmit={handleSubmit} noValidate>

        {/* ── Full Application Review ── */}
        <div className="s5-card">
          <div className="s5-card__header">
            <div className="s5-card__icon">📋</div>
            <div>
              <h2 className="s5-card__title">Application Review</h2>
              <p className="s5-card__subtitle">Review all information before final submission</p>
            </div>
          </div>

          <ReviewSection icon="🏦" title="Member & Institution">
            <ReviewRow label="Member Number"       value={notes.memberNumber  || step1?.memberNumber} />
            <ReviewRow label="Institution Name"    value={reservation?.institutionName || step1?.memberName} />
            <ReviewRow label="Member Type"         value={notes.memberType    || step1?.memberType} />
            <ReviewRow label="Member Address"      value={[notes.memberAddress, notes.memberCity, notes.memberState, notes.memberZip].filter(Boolean).join(', ')} />
          </ReviewSection>

          <ReviewSection icon="🏗️" title="Project Information">
            <ReviewRow label="Project Name"        value={notes.projectName        || step1?.projectName} />
            <ReviewRow label="Project Description" value={notes.projectDescription || step1?.projectDescription} />
            <ReviewRow label="Project Address"     value={[notes.projectAddress, notes.projectCity, notes.projectState, notes.projectZip].filter(Boolean).join(', ')} />
            <ReviewRow label="County"              value={notes.projectCounty      || step1?.projectCounty} />
          </ReviewSection>

          <ReviewSection icon="💰" title="Financial Details">
            <ReviewRow label="AHP Amount Requested"   value={fmt(reservation?.totalAmount || step2?.requestedAmount)} />
            <ReviewRow label="Total Development Cost" value={fmt(notes.totalDevelopmentCost || step2?.totalDevelopmentCost)} />
            <ReviewRow label="Subsidy Type"           value={notes.subsidyType || step2?.subsidyType} />
            <ReviewRow label="Total Units"            value={notes.numberOfUnits || step2?.numberOfUnits} />
            <ReviewRow label="Affordable Units"       value={notes.affordableUnits || step2?.affordableUnits} />
            <ReviewRow label="AMI Target"             value={notes.amiPercent ? `${notes.amiPercent}%` : (step2?.amiPercent ? `${step2.amiPercent}%` : '—')} />
          </ReviewSection>

          <ReviewSection icon="👤" title="Primary Contact">
            <ReviewRow label="Contact Name"   value={[notes.contactFirstName, notes.contactLastName].filter(Boolean).join(' ') || [step2?.contactFirstName, step2?.contactLastName].filter(Boolean).join(' ')} />
            <ReviewRow label="Title"          value={notes.contactTitle || step2?.contactTitle} />
            <ReviewRow label="Email"          value={notes.contactEmail || step2?.contactEmail} />
            <ReviewRow label="Phone"          value={notes.contactPhone || step2?.contactPhone} />
          </ReviewSection>

          <ReviewSection icon="📅" title="Construction & Timeline">
            <ReviewRow label="Construction Type" value={notes.constructionType   || step2?.constructionType} />
            <ReviewRow label="Expected Start"    value={notes.expectedStartDate  || step2?.expectedStartDate} />
            <ReviewRow label="Expected End"      value={notes.expectedEndDate    || step2?.expectedEndDate} />
          </ReviewSection>

          {step3 && (
            <ReviewSection icon="👨‍👩‍👧‍👦" title="Household Information">
              <ReviewRow label="Household Size"    value={step3.householdSize} />
              <ReviewRow label="Annual Income"     value={fmt(step3.annualIncome)} />
              <ReviewRow label="Income Category"   value={step3.incomeCategory} />
              <ReviewRow label="Primary Applicant" value={step3.primaryApplicant} />
              <ReviewRow label="Employment Status" value={step3.employmentStatus} />
              <ReviewRow label="Housing Type"      value={step3.currentHousingType} />
            </ReviewSection>
          )}

          {step4 && (
            <ReviewSection icon="📁" title="Documents">
              {Object.entries(step4.docStatus ?? {}).map(([key, val]) => (
                <ReviewRow key={key} label={key.replace(/([A-Z])/g, ' $1').replace(/^./, s => s.toUpperCase())} value={val} />
              ))}
              <ReviewRow label="Submission Method" value={step4.submissionMethod} />
            </ReviewSection>
          )}
        </div>

        {/* ── Certification & Signature ── */}
        <div className="s5-card">
          <div className="s5-card__header">
            <div className="s5-card__icon">✍️</div>
            <div>
              <h2 className="s5-card__title">Certification & Electronic Signature</h2>
              <p className="s5-card__subtitle">You must agree to all certifications before submitting</p>
            </div>
          </div>

          <div className="s5-cert-list">
            {CERTIFICATIONS.map(c => (
              <label key={c.key} className={`s5-cert-item ${checked[c.key] ? 's5-cert-item--checked' : ''}`}>
                <input type="checkbox" className="s5-cert-check"
                  checked={!!checked[c.key]} onChange={() => handleCheck(c.key)} />
                <span className="s5-cert-text">{c.text}</span>
              </label>
            ))}
          </div>

          <div className="s5-sig-grid">
            <div className="s5-sig-field">
              <label className="s5-sig-label">Electronic Signature (Full Legal Name) <span className="s5-required">*</span></label>
              <input className="s5-sig-input" type="text" value={sigName}
                onChange={e => { setSigName(e.target.value); setError(null); }}
                placeholder="Type your full legal name to sign" />
            </div>
            <div className="s5-sig-field">
              <label className="s5-sig-label">Signature Date <span className="s5-required">*</span></label>
              <input className="s5-sig-input" type="date" value={sigDate}
                onChange={e => setSigDate(e.target.value)} />
            </div>
          </div>

          {sigName && (
            <div className="s5-sig-preview">
              <span className="s5-sig-preview__text">{sigName}</span>
              <span className="s5-sig-preview__date">{sigDate}</span>
            </div>
          )}
        </div>

        {error && <div className="s5-error-banner">⚠️ {error}</div>}

        {/* ── Actions ── */}
        <div className="s5-actions">
          <button type="button" className="s5-btn s5-btn--ghost" onClick={onBack}>
            ← Back to Documents
          </button>
          <button type="submit" className="s5-btn s5-btn--submit" disabled={submitting || !allChecked}>
            {submitting ? '⏳ Submitting…' : '🚀 Submit Reservation'}
          </button>
        </div>

      </form>
    </div>
  );
}
