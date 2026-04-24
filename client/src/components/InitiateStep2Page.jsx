import { useState } from 'react';
import './InitiateStep2Page.css';

const EMPTY = {
  // Financial
  requestedAmount:      '',
  subsidyType:          '',
  totalDevelopmentCost: '',
  numberOfUnits:        '',
  affordableUnits:      '',
  amiPercent:           '',
  // Sponsor
  sponsorName:          '',
  sponsorType:          '',
  sponsorEin:           '',
  // Primary Contact
  contactFirstName:     '',
  contactLastName:      '',
  contactTitle:         '',
  contactEmail:         '',
  contactPhone:         '',
  // Additional
  constructionType:     '',
  expectedStartDate:    '',
  expectedEndDate:      '',
  notes:                '',
};

const SUBSIDY_TYPES = [
  { value: '',                  label: 'Select subsidy type...' },
  { value: 'rental',            label: 'Rental Housing' },
  { value: 'ownership',         label: 'Homeownership' },
  { value: 'mixed',             label: 'Mixed-Use' },
  { value: 'special_needs',     label: 'Special Needs Housing' },
  { value: 'transitional',      label: 'Transitional Housing' },
];

const SPONSOR_TYPES = [
  { value: '',              label: 'Select sponsor type...' },
  { value: 'nonprofit',     label: 'Non-Profit Organization' },
  { value: 'forprofit',     label: 'For-Profit Developer' },
  { value: 'government',    label: 'Government Entity' },
  { value: 'housing_auth',  label: 'Housing Authority' },
  { value: 'cdc',           label: 'Community Development Corp' },
];

const CONSTRUCTION_TYPES = [
  { value: '',               label: 'Select construction type...' },
  { value: 'new_construction', label: 'New Construction' },
  { value: 'rehabilitation',   label: 'Rehabilitation' },
  { value: 'acquisition',      label: 'Acquisition Only' },
  { value: 'acq_rehab',        label: 'Acquisition + Rehabilitation' },
  { value: 'adaptive_reuse',   label: 'Adaptive Reuse' },
];

function Field({ label, required, error, hint, children }) {
  return (
    <div className={`s2-field${error ? ' s2-field--error' : ''}`}>
      <label className="s2-field__label">
        {label}
        {required && <span className="s2-field__required">*</span>}
      </label>
      {children}
      {hint && !error && <span className="s2-field__hint">{hint}</span>}
      {error && <span className="s2-field__error-msg">{error}</span>}
    </div>
  );
}

function Input({ name, value, onChange, onBlur, placeholder, maxLength, type = 'text', prefix }) {
  if (prefix) {
    return (
      <div className="s2-input-group">
        <span className="s2-input-group__prefix">{prefix}</span>
        <input
          className="s2-input s2-input--prefixed"
          type={type} name={name} value={value}
          onChange={onChange} onBlur={onBlur}
          placeholder={placeholder} maxLength={maxLength}
          autoComplete="off"
        />
      </div>
    );
  }
  return (
    <input
      className="s2-input"
      type={type} name={name} value={value}
      onChange={onChange} onBlur={onBlur}
      placeholder={placeholder} maxLength={maxLength}
      autoComplete="off"
    />
  );
}

function Select({ name, value, onChange, options }) {
  return (
    <select className="s2-select" name={name} value={value} onChange={onChange}>
      {options.map(o => (
        <option key={o.value} value={o.value}>{o.label}</option>
      ))}
    </select>
  );
}

function validate(f) {
  const e = {};
  if (!f.requestedAmount.trim())      e.requestedAmount      = 'Requested amount is required';
  else if (isNaN(Number(f.requestedAmount.replace(/,/g, ''))) || Number(f.requestedAmount.replace(/,/g, '')) <= 0)
                                       e.requestedAmount      = 'Enter a valid dollar amount';
  if (!f.subsidyType)                  e.subsidyType          = 'Please select a subsidy type';
  if (!f.totalDevelopmentCost.trim())  e.totalDevelopmentCost = 'Total development cost is required';
  else if (isNaN(Number(f.totalDevelopmentCost.replace(/,/g, ''))))
                                       e.totalDevelopmentCost = 'Enter a valid dollar amount';
  if (!f.numberOfUnits.trim())         e.numberOfUnits        = 'Number of units is required';
  else if (isNaN(Number(f.numberOfUnits)) || Number(f.numberOfUnits) < 1)
                                       e.numberOfUnits        = 'Must be at least 1 unit';
  if (!f.affordableUnits.trim())       e.affordableUnits      = 'Number of affordable units is required';
  else if (Number(f.affordableUnits) > Number(f.numberOfUnits))
                                       e.affordableUnits      = 'Cannot exceed total units';
  if (!f.amiPercent.trim())            e.amiPercent           = 'AMI percentage is required';
  else if (Number(f.amiPercent) < 1 || Number(f.amiPercent) > 100)
                                       e.amiPercent           = 'Must be between 1 and 100';
  if (!f.sponsorName.trim())           e.sponsorName          = 'Sponsor name is required';
  if (!f.sponsorType)                  e.sponsorType          = 'Please select a sponsor type';
  if (!f.sponsorEin.trim())            e.sponsorEin           = 'EIN / Tax ID is required';
  else if (!/^\d{2}-\d{7}$/.test(f.sponsorEin.trim()))
                                       e.sponsorEin           = 'Format: XX-XXXXXXX';
  if (!f.contactFirstName.trim())      e.contactFirstName     = 'First name is required';
  if (!f.contactLastName.trim())       e.contactLastName      = 'Last name is required';
  if (!f.contactEmail.trim())          e.contactEmail         = 'Email is required';
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(f.contactEmail))
                                       e.contactEmail         = 'Enter a valid email address';
  if (!f.contactPhone.trim())          e.contactPhone         = 'Phone number is required';
  else if (!/^[\d\s()\-+.]{7,20}$/.test(f.contactPhone))
                                       e.contactPhone         = 'Enter a valid phone number';
  if (!f.constructionType)             e.constructionType     = 'Please select a construction type';
  if (!f.expectedStartDate)            e.expectedStartDate    = 'Expected start date is required';
  if (!f.expectedEndDate)              e.expectedEndDate      = 'Expected end date is required';
  else if (f.expectedStartDate && f.expectedEndDate <= f.expectedStartDate)
                                       e.expectedEndDate      = 'End date must be after start date';
  return e;
}

export default function InitiateStep2Page({ onContinue, onBack, savedData, loading = false }) {
  const [form,    setForm]    = useState(savedData ?? EMPTY);
  const [errors,  setErrors]  = useState({});
  const [touched, setTouched] = useState({});

  function handleChange(e) {
    const { name, value } = e.target;
    setForm(prev => ({ ...prev, [name]: value }));
    if (touched[name]) {
      const newErrors = validate({ ...form, [name]: value });
      setErrors(prev => ({ ...prev, [name]: newErrors[name] }));
    }
  }

  function handleBlur(e) {
    const { name } = e.target;
    setTouched(prev => ({ ...prev, [name]: true }));
    const newErrors = validate(form);
    setErrors(prev => ({ ...prev, [name]: newErrors[name] }));
  }

  function handleSubmit(e) {
    e.preventDefault();
    const allTouched = Object.keys(EMPTY).reduce((a, k) => ({ ...a, [k]: true }), {});
    setTouched(allTouched);
    const errs = validate(form);
    setErrors(errs);
    if (Object.keys(errs).length === 0) {
      onContinue(form);
    } else {
      const firstErrEl = document.querySelector('.s2-field--error .s2-input, .s2-field--error .s2-select, .s2-field--error .s2-textarea');
      firstErrEl?.scrollIntoView({ behavior: 'smooth', block: 'center' });
      firstErrEl?.focus();
    }
  }

  const err = (name) => touched[name] ? errors[name] : undefined;

  return (
    <div className="s2-page">

      {/* ── Progress Bar ── */}
      <div className="s2-progress">
        <div className="s2-progress__track">

          <div className="s2-progress__step">
            <div className="s2-progress__circle s2-progress__circle--done">
              <span className="s2-progress__check">✓</span>
            </div>
            <span className="s2-progress__label s2-progress__label--done">Member &amp; Project Info</span>
          </div>

          <div className="s2-progress__line" />

          <div className="s2-progress__step">
            <div className="s2-progress__circle">
              <span className="s2-progress__num">2</span>
            </div>
            <span className="s2-progress__label">Financial &amp; Contact</span>
          </div>

          <div className="s2-progress__line s2-progress__line--inactive" />

          <div className="s2-progress__step">
            <div className="s2-progress__circle s2-progress__circle--inactive">
              <span className="s2-progress__num">3</span>
            </div>
            <span className="s2-progress__label s2-progress__label--inactive">Review &amp; Submit</span>
          </div>

        </div>
      </div>

      <form className="s2-form" onSubmit={handleSubmit} noValidate>

        {/* ── Section 1: Financial Details ── */}
        <div className="s2-card">
          <div className="s2-card__header">
            <div className="s2-card__icon">💰</div>
            <div>
              <h2 className="s2-card__title">Financial Details</h2>
              <p className="s2-card__subtitle">Provide funding amounts and unit breakdown</p>
            </div>
          </div>

          <div className="s2-grid s2-grid--2">
            <Field label="AHP Subsidy Requested" required error={err('requestedAmount')}>
              <Input name="requestedAmount" value={form.requestedAmount}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 750000" maxLength={15} prefix="$" />
            </Field>

            <Field label="Total Development Cost" required error={err('totalDevelopmentCost')}>
              <Input name="totalDevelopmentCost" value={form.totalDevelopmentCost}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 4500000" maxLength={15} prefix="$" />
            </Field>
          </div>

          <div className="s2-grid s2-grid--1">
            <Field label="Subsidy Type" required error={err('subsidyType')}>
              <Select name="subsidyType" value={form.subsidyType}
                onChange={handleChange}
                options={SUBSIDY_TYPES} />
            </Field>
          </div>

          <div className="s2-grid s2-grid--3">
            <Field label="Total Units" required error={err('numberOfUnits')}>
              <Input name="numberOfUnits" value={form.numberOfUnits}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 48" maxLength={5} type="number" />
            </Field>

            <Field label="Affordable Units" required error={err('affordableUnits')}>
              <Input name="affordableUnits" value={form.affordableUnits}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 48" maxLength={5} type="number" />
            </Field>

            <Field label="AMI Target %" required error={err('amiPercent')}
              hint="Area Median Income percentage (e.g. 60 = 60% AMI)">
              <Input name="amiPercent" value={form.amiPercent}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 60" maxLength={3} type="number" />
            </Field>
          </div>
        </div>

        {/* ── Section 2: Sponsor / Developer ── */}
        <div className="s2-card">
          <div className="s2-card__header">
            <div className="s2-card__icon">🏢</div>
            <div>
              <h2 className="s2-card__title">Sponsor / Developer Information</h2>
              <p className="s2-card__subtitle">Details about the project sponsor or developer organization</p>
            </div>
          </div>

          <div className="s2-grid s2-grid--2">
            <Field label="Sponsor Organization Name" required error={err('sponsorName')}>
              <Input name="sponsorName" value={form.sponsorName}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Habitat for Humanity" maxLength={200} />
            </Field>

            <Field label="Sponsor Type" required error={err('sponsorType')}>
              <Select name="sponsorType" value={form.sponsorType}
                onChange={handleChange}
                options={SPONSOR_TYPES} />
            </Field>
          </div>

          <div className="s2-grid s2-grid--1">
            <Field label="EIN / Federal Tax ID" required error={err('sponsorEin')}
              hint="Format: XX-XXXXXXX">
              <Input name="sponsorEin" value={form.sponsorEin}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 12-3456789" maxLength={10} />
            </Field>
          </div>
        </div>

        {/* ── Section 3: Primary Contact ── */}
        <div className="s2-card">
          <div className="s2-card__header">
            <div className="s2-card__icon">👤</div>
            <div>
              <h2 className="s2-card__title">Primary Contact</h2>
              <p className="s2-card__subtitle">Main point of contact for this reservation</p>
            </div>
          </div>

          <div className="s2-grid s2-grid--2">
            <Field label="First Name" required error={err('contactFirstName')}>
              <Input name="contactFirstName" value={form.contactFirstName}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Sarah" maxLength={100} />
            </Field>

            <Field label="Last Name" required error={err('contactLastName')}>
              <Input name="contactLastName" value={form.contactLastName}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Johnson" maxLength={100} />
            </Field>
          </div>

          <div className="s2-grid s2-grid--1">
            <Field label="Title / Position" error={err('contactTitle')}>
              <Input name="contactTitle" value={form.contactTitle}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Housing Development Manager" maxLength={150} />
            </Field>
          </div>

          <div className="s2-grid s2-grid--2">
            <Field label="Email Address" required error={err('contactEmail')}>
              <Input name="contactEmail" value={form.contactEmail}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. sarah.johnson@org.com" maxLength={150} type="email" />
            </Field>

            <Field label="Phone Number" required error={err('contactPhone')}>
              <Input name="contactPhone" value={form.contactPhone}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. (404) 555-0123" maxLength={20} type="tel" />
            </Field>
          </div>
        </div>

        {/* ── Section 4: Construction & Timeline ── */}
        <div className="s2-card">
          <div className="s2-card__header">
            <div className="s2-card__icon">📅</div>
            <div>
              <h2 className="s2-card__title">Construction &amp; Timeline</h2>
              <p className="s2-card__subtitle">Project construction details and expected schedule</p>
            </div>
          </div>

          <div className="s2-grid s2-grid--1">
            <Field label="Construction Type" required error={err('constructionType')}>
              <Select name="constructionType" value={form.constructionType}
                onChange={handleChange}
                options={CONSTRUCTION_TYPES} />
            </Field>
          </div>

          <div className="s2-grid s2-grid--2">
            <Field label="Expected Start Date" required error={err('expectedStartDate')}>
              <Input name="expectedStartDate" value={form.expectedStartDate}
                onChange={handleChange} onBlur={handleBlur}
                type="date" />
            </Field>

            <Field label="Expected Completion Date" required error={err('expectedEndDate')}>
              <Input name="expectedEndDate" value={form.expectedEndDate}
                onChange={handleChange} onBlur={handleBlur}
                type="date" />
            </Field>
          </div>

          <div className="s2-grid s2-grid--1">
            <Field label="Additional Notes" error={err('notes')}>
              <textarea
                className="s2-textarea"
                name="notes"
                value={form.notes}
                onChange={handleChange}
                placeholder="Any additional information relevant to this reservation request..."
                rows={4}
                maxLength={1000}
              />
              <span className="s2-char-count">{form.notes.length}/1000</span>
            </Field>
          </div>
        </div>

        {/* ── Actions ── */}
        <div className="s2-actions">
          <button type="button" className="s2-btn s2-btn--ghost" onClick={onBack}>
            ← Back
          </button>
          <button type="submit" className="s2-btn s2-btn--primary" disabled={loading}>
            {loading ? '⏳ Saving…' : '🚀 Initiate Reservation'}
          </button>
        </div>

      </form>
    </div>
  );
}
