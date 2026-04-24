import { useState } from 'react';
import './InitiateStep1Page.css';

const EMPTY = {
  memberNumber:      '',
  memberName:        '',
  memberType:        '',
  memberAddress:     '',
  memberCity:        '',
  memberState:       '',
  memberZip:         '',
  projectName:       '',
  projectDescription:'',
  projectAddress:    '',
  projectCity:       '',
  projectState:      '',
  projectZip:        '',
  projectCounty:     '',
};

const MEMBER_TYPES = [
  { value: '', label: 'Select member type...' },
  { value: 'commercial_bank',  label: 'Commercial Bank' },
  { value: 'credit_union',     label: 'Credit Union' },
  { value: 'insurance',        label: 'Insurance Company' },
  { value: 'savings_bank',     label: 'Savings Bank' },
  { value: 'community_dev',    label: 'Community Development FI' },
];

const US_STATES = [
  '','AL','AK','AZ','AR','CA','CO','CT','DE','FL','GA',
  'HI','ID','IL','IN','IA','KS','KY','LA','ME','MD',
  'MA','MI','MN','MS','MO','MT','NE','NV','NH','NJ',
  'NM','NY','NC','ND','OH','OK','OR','PA','RI','SC',
  'SD','TN','TX','UT','VT','VA','WA','WV','WI','WY',
];

function Field({ label, required, error, children }) {
  return (
    <div className={`s1-field${error ? ' s1-field--error' : ''}`}>
      <label className="s1-field__label">
        {label}
        {required && <span className="s1-field__required">*</span>}
      </label>
      {children}
      {error && <span className="s1-field__error-msg">{error}</span>}
    </div>
  );
}

function Input({ name, value, onChange, onBlur, placeholder, maxLength, type = 'text' }) {
  return (
    <input
      className="s1-input"
      type={type}
      name={name}
      value={value}
      onChange={onChange}
      onBlur={onBlur}
      placeholder={placeholder}
      maxLength={maxLength}
      autoComplete="off"
    />
  );
}

function Select({ name, value, onChange, options }) {
  return (
    <select className="s1-select" name={name} value={value} onChange={onChange}>
      {options.map(o => (
        <option key={o.value ?? o} value={o.value ?? o}>
          {(o.label ?? o) || 'Select...'}

        </option>
      ))}
    </select>
  );
}

function validate(f) {
  const e = {};
  if (!f.memberNumber.trim())       e.memberNumber       = 'Member number is required';
  if (!f.memberName.trim())         e.memberName         = 'Member name is required';
  if (!f.memberType)                e.memberType         = 'Please select a member type';
  if (!f.memberAddress.trim())      e.memberAddress      = 'Address is required';
  if (!f.memberCity.trim())         e.memberCity         = 'City is required';
  if (!f.memberState)               e.memberState        = 'State is required';
  if (!f.memberZip.trim())          e.memberZip          = 'ZIP code is required';
  else if (!/^\d{5}(-\d{4})?$/.test(f.memberZip.trim())) e.memberZip = 'Enter a valid ZIP (e.g. 12345)';
  if (!f.projectName.trim())        e.projectName        = 'Project name is required';
  if (!f.projectDescription.trim()) e.projectDescription = 'Project description is required';
  if (!f.projectAddress.trim())     e.projectAddress     = 'Project address is required';
  if (!f.projectCity.trim())        e.projectCity        = 'Project city is required';
  if (!f.projectState)              e.projectState       = 'Project state is required';
  if (!f.projectZip.trim())         e.projectZip         = 'Project ZIP is required';
  else if (!/^\d{5}(-\d{4})?$/.test(f.projectZip.trim())) e.projectZip = 'Enter a valid ZIP (e.g. 12345)';
  if (!f.projectCounty.trim())      e.projectCounty      = 'County is required';
  return e;
}

export default function InitiateStep1Page({ onContinue, onCancel, savedData }) {
  const [form,   setForm]   = useState(savedData ?? EMPTY);
  const [errors, setErrors] = useState({});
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
      const firstErrEl = document.querySelector('.s1-field--error .s1-input, .s1-field--error .s1-select, .s1-field--error .s1-textarea');
      firstErrEl?.scrollIntoView({ behavior: 'smooth', block: 'center' });
      firstErrEl?.focus();
    }
  }

  const err = (name) => touched[name] ? errors[name] : undefined;

  return (
    <div className="s1-page">

      {/* ── Progress Bar ── */}
      <div className="s1-progress">
        <div className="s1-progress__track">
          <div className="s1-progress__step s1-progress__step--active">
            <div className="s1-progress__circle">
              <span className="s1-progress__num">1</span>
            </div>
            <span className="s1-progress__label">Member &amp; Project Info</span>
          </div>
          <div className="s1-progress__line" />
          <div className="s1-progress__step">
            <div className="s1-progress__circle s1-progress__circle--inactive">
              <span className="s1-progress__num">2</span>
            </div>
            <span className="s1-progress__label s1-progress__label--inactive">Financial &amp; Contact</span>
          </div>
          <div className="s1-progress__line s1-progress__line--inactive" />
          <div className="s1-progress__step">
            <div className="s1-progress__circle s1-progress__circle--inactive">
              <span className="s1-progress__num">3</span>
            </div>
            <span className="s1-progress__label s1-progress__label--inactive">Review &amp; Submit</span>
          </div>
        </div>
      </div>

      <form className="s1-form" onSubmit={handleSubmit} noValidate>

        {/* ── Section 1: Member Information ── */}
        <div className="s1-card">
          <div className="s1-card__header">
            <div className="s1-card__icon">🏦</div>
            <div>
              <h2 className="s1-card__title">Member Information</h2>
              <p className="s1-card__subtitle">Enter the FHLB member institution details</p>
            </div>
          </div>

          <div className="s1-grid s1-grid--2">
            <Field label="Member Number" required error={err('memberNumber')}>
              <Input name="memberNumber" value={form.memberNumber}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. MBR-00123" maxLength={20} />
            </Field>

            <Field label="Member Institution Name" required error={err('memberName')}>
              <Input name="memberName" value={form.memberName}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. First Community Bank" maxLength={100} />
            </Field>
          </div>

          <div className="s1-grid s1-grid--1">
            <Field label="Member Type" required error={err('memberType')}>
              <Select name="memberType" value={form.memberType}
                onChange={handleChange}
                options={MEMBER_TYPES} />
            </Field>
          </div>

          <div className="s1-grid s1-grid--1">
            <Field label="Street Address" required error={err('memberAddress')}>
              <Input name="memberAddress" value={form.memberAddress}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 123 Main Street" maxLength={200} />
            </Field>
          </div>

          <div className="s1-grid s1-grid--3">
            <Field label="City" required error={err('memberCity')}>
              <Input name="memberCity" value={form.memberCity}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Atlanta" maxLength={100} />
            </Field>

            <Field label="State" required error={err('memberState')}>
              <Select name="memberState" value={form.memberState}
                onChange={handleChange}
                options={US_STATES.map(s => ({ value: s, label: s || 'Select state...' }))} />
            </Field>

            <Field label="ZIP Code" required error={err('memberZip')}>
              <Input name="memberZip" value={form.memberZip}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 30301" maxLength={10} />
            </Field>
          </div>
        </div>

        {/* ── Section 2: Project Information ── */}
        <div className="s1-card">
          <div className="s1-card__header">
            <div className="s1-card__icon">🏗️</div>
            <div>
              <h2 className="s1-card__title">Project Information</h2>
              <p className="s1-card__subtitle">Provide details about the affordable housing project</p>
            </div>
          </div>

          <div className="s1-grid s1-grid--1">
            <Field label="Project Name" required error={err('projectName')}>
              <Input name="projectName" value={form.projectName}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Maple Grove Affordable Housing" maxLength={200} />
            </Field>
          </div>

          <div className="s1-grid s1-grid--1">
            <Field label="Project Description" required error={err('projectDescription')}>
              <textarea
                className="s1-textarea"
                name="projectDescription"
                value={form.projectDescription}
                onChange={handleChange}
                onBlur={handleBlur}
                placeholder="Describe the project scope, goals, and target beneficiaries..."
                rows={4}
                maxLength={1000}
              />
              <span className="s1-char-count">{form.projectDescription.length}/1000</span>
            </Field>
          </div>

          <div className="s1-grid s1-grid--1">
            <Field label="Project Street Address" required error={err('projectAddress')}>
              <Input name="projectAddress" value={form.projectAddress}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 456 Oak Avenue" maxLength={200} />
            </Field>
          </div>

          <div className="s1-grid s1-grid--4">
            <Field label="City" required error={err('projectCity')}>
              <Input name="projectCity" value={form.projectCity}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Atlanta" maxLength={100} />
            </Field>

            <Field label="State" required error={err('projectState')}>
              <Select name="projectState" value={form.projectState}
                onChange={handleChange}
                options={US_STATES.map(s => ({ value: s, label: s || 'Select state...' }))} />
            </Field>

            <Field label="ZIP Code" required error={err('projectZip')}>
              <Input name="projectZip" value={form.projectZip}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 30301" maxLength={10} />
            </Field>

            <Field label="County" required error={err('projectCounty')}>
              <Input name="projectCounty" value={form.projectCounty}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Fulton" maxLength={100} />
            </Field>
          </div>
        </div>

        {/* ── Actions ── */}
        <div className="s1-actions">
          <button type="button" className="s1-btn s1-btn--ghost" onClick={onCancel}>
            ✕ Cancel
          </button>
          <button type="submit" className="s1-btn s1-btn--primary">
            Save &amp; Continue →
          </button>
        </div>

      </form>
    </div>
  );
}
