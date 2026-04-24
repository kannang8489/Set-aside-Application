import { useState } from 'react';
import './ReservationStep3Page.css';

const EMPTY = {
  householdSize:       '',
  annualIncome:        '',
  incomeCategory:      '',
  primaryApplicant:    '',
  applicantDob:        '',
  applicantSsn:        '',
  employmentStatus:    '',
  employerName:        '',
  monthlyIncome:       '',
  otherIncomeSources:  '',
  currentHousingType:  '',
  monthlyRent:         '',
  housingVoucher:      '',
  specialNeeds:        '',
  householdNotes:      '',
};

const INCOME_CATEGORIES = [
  { value: '',               label: 'Select income category…' },
  { value: 'extremely_low',  label: 'Extremely Low Income (≤30% AMI)' },
  { value: 'very_low',       label: 'Very Low Income (31–50% AMI)' },
  { value: 'low',            label: 'Low Income (51–80% AMI)' },
  { value: 'moderate',       label: 'Moderate Income (81–120% AMI)' },
];

const EMPLOYMENT_STATUSES = [
  { value: '',            label: 'Select employment status…' },
  { value: 'employed',    label: 'Employed Full-Time' },
  { value: 'part_time',   label: 'Employed Part-Time' },
  { value: 'self',        label: 'Self-Employed' },
  { value: 'retired',     label: 'Retired' },
  { value: 'unemployed',  label: 'Unemployed' },
  { value: 'disability',  label: 'Disability / SSI' },
];

const HOUSING_TYPES = [
  { value: '',           label: 'Select current housing type…' },
  { value: 'renting',    label: 'Renting' },
  { value: 'owning',     label: 'Owning' },
  { value: 'sheltered',  label: 'Emergency Shelter' },
  { value: 'homeless',   label: 'Homeless / Unsheltered' },
  { value: 'shared',     label: 'Shared Housing' },
  { value: 'other',      label: 'Other' },
];

const VOUCHER_OPTIONS = [
  { value: '',    label: 'Select…' },
  { value: 'yes', label: 'Yes' },
  { value: 'no',  label: 'No' },
];

function Field({ label, required, error, hint, children }) {
  return (
    <div className={`s3-field${error ? ' s3-field--error' : ''}`}>
      <label className="s3-field__label">
        {label}
        {required && <span className="s3-field__required">*</span>}
      </label>
      {children}
      {hint && !error && <span className="s3-field__hint">{hint}</span>}
      {error && <span className="s3-field__error-msg">{error}</span>}
    </div>
  );
}

function Input({ name, value, onChange, onBlur, placeholder, maxLength, type = 'text', prefix }) {
  if (prefix) {
    return (
      <div className="s3-input-group">
        <span className="s3-input-group__prefix">{prefix}</span>
        <input className="s3-input s3-input--prefixed" type={type} name={name}
          value={value} onChange={onChange} onBlur={onBlur}
          placeholder={placeholder} maxLength={maxLength} autoComplete="off" />
      </div>
    );
  }
  return (
    <input className="s3-input" type={type} name={name} value={value}
      onChange={onChange} onBlur={onBlur}
      placeholder={placeholder} maxLength={maxLength} autoComplete="off" />
  );
}

function Select({ name, value, onChange, options }) {
  return (
    <select className="s3-select" name={name} value={value} onChange={onChange}>
      {options.map(o => <option key={o.value} value={o.value}>{o.label}</option>)}
    </select>
  );
}

function validate(f) {
  const e = {};
  if (!f.householdSize.trim())    e.householdSize    = 'Household size is required';
  else if (isNaN(Number(f.householdSize)) || Number(f.householdSize) < 1)
                                   e.householdSize    = 'Must be at least 1 person';
  if (!f.annualIncome.trim())      e.annualIncome     = 'Annual income is required';
  if (!f.incomeCategory)           e.incomeCategory   = 'Please select an income category';
  if (!f.primaryApplicant.trim())  e.primaryApplicant = 'Primary applicant name is required';
  if (!f.applicantDob)             e.applicantDob     = 'Date of birth is required';
  if (!f.employmentStatus)         e.employmentStatus = 'Employment status is required';
  if (!f.currentHousingType)       e.currentHousingType = 'Current housing type is required';
  return e;
}

export default function ReservationStep3Page({ onSave, onBack, savedData }) {
  const [form,    setForm]    = useState(savedData ?? EMPTY);
  const [errors,  setErrors]  = useState({});
  const [touched, setTouched] = useState({});
  const [saving,  setSaving]  = useState(false);

  function handleChange(e) {
    const { name, value } = e.target;
    setForm(prev => ({ ...prev, [name]: value }));
    if (touched[name]) {
      const errs = validate({ ...form, [name]: value });
      setErrors(prev => ({ ...prev, [name]: errs[name] }));
    }
  }

  function handleBlur(e) {
    const { name } = e.target;
    setTouched(prev => ({ ...prev, [name]: true }));
    const errs = validate(form);
    setErrors(prev => ({ ...prev, [name]: errs[name] }));
  }

  async function handleSubmit(e) {
    e.preventDefault();
    const allTouched = Object.keys(EMPTY).reduce((a, k) => ({ ...a, [k]: true }), {});
    setTouched(allTouched);
    const errs = validate(form);
    setErrors(errs);
    if (Object.keys(errs).length > 0) {
      document.querySelector('.s3-field--error input, .s3-field--error select')
        ?.scrollIntoView({ behavior: 'smooth', block: 'center' });
      return;
    }
    setSaving(true);
    try { await onSave(form); } finally { setSaving(false); }
  }

  const err = n => touched[n] ? errors[n] : undefined;

  return (
    <div className="s3-page">
      <form className="s3-form" onSubmit={handleSubmit} noValidate>

        {/* ── Household Composition ── */}
        <div className="s3-card">
          <div className="s3-card__header">
            <div className="s3-card__icon">👨‍👩‍👧‍👦</div>
            <div>
              <h2 className="s3-card__title">Household Composition</h2>
              <p className="s3-card__subtitle">Information about the household applying for housing assistance</p>
            </div>
          </div>

          <div className="s3-grid s3-grid--2">
            <Field label="Household Size" required error={err('householdSize')}>
              <Input name="householdSize" value={form.householdSize}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 4" type="number" maxLength={2} />
            </Field>
            <Field label="Income Category" required error={err('incomeCategory')}>
              <Select name="incomeCategory" value={form.incomeCategory}
                onChange={handleChange} options={INCOME_CATEGORIES} />
            </Field>
          </div>

          <div className="s3-grid s3-grid--2">
            <Field label="Annual Gross Income" required error={err('annualIncome')}
              hint="Combined gross income of all household members">
              <Input name="annualIncome" value={form.annualIncome}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 42000" prefix="$" maxLength={12} />
            </Field>
            <Field label="Monthly Gross Income" error={err('monthlyIncome')}>
              <Input name="monthlyIncome" value={form.monthlyIncome}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 3500" prefix="$" maxLength={10} />
            </Field>
          </div>
        </div>

        {/* ── Primary Applicant ── */}
        <div className="s3-card">
          <div className="s3-card__header">
            <div className="s3-card__icon">🪪</div>
            <div>
              <h2 className="s3-card__title">Primary Applicant</h2>
              <p className="s3-card__subtitle">Lead applicant personal details</p>
            </div>
          </div>

          <div className="s3-grid s3-grid--2">
            <Field label="Full Name" required error={err('primaryApplicant')}>
              <Input name="primaryApplicant" value={form.primaryApplicant}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Maria Gonzalez" maxLength={150} />
            </Field>
            <Field label="Date of Birth" required error={err('applicantDob')}>
              <Input name="applicantDob" value={form.applicantDob}
                onChange={handleChange} onBlur={handleBlur} type="date" />
            </Field>
          </div>

          <div className="s3-grid s3-grid--2">
            <Field label="SSN / Tax ID (last 4 digits)" error={err('applicantSsn')}
              hint="For identity verification only — stored encrypted">
              <Input name="applicantSsn" value={form.applicantSsn}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="XXXX" maxLength={4} type="password" />
            </Field>
            <Field label="Employment Status" required error={err('employmentStatus')}>
              <Select name="employmentStatus" value={form.employmentStatus}
                onChange={handleChange} options={EMPLOYMENT_STATUSES} />
            </Field>
          </div>

          <div className="s3-grid s3-grid--2">
            <Field label="Employer Name" error={err('employerName')}>
              <Input name="employerName" value={form.employerName}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Atlanta Metro Transit" maxLength={200} />
            </Field>
            <Field label="Other Income Sources" error={err('otherIncomeSources')}>
              <Input name="otherIncomeSources" value={form.otherIncomeSources}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Child support, SNAP, SSI" maxLength={300} />
            </Field>
          </div>
        </div>

        {/* ── Current Housing ── */}
        <div className="s3-card">
          <div className="s3-card__header">
            <div className="s3-card__icon">🏠</div>
            <div>
              <h2 className="s3-card__title">Current Housing Situation</h2>
              <p className="s3-card__subtitle">Applicant's current living arrangement</p>
            </div>
          </div>

          <div className="s3-grid s3-grid--2">
            <Field label="Current Housing Type" required error={err('currentHousingType')}>
              <Select name="currentHousingType" value={form.currentHousingType}
                onChange={handleChange} options={HOUSING_TYPES} />
            </Field>
            <Field label="Current Monthly Rent / Payment" error={err('monthlyRent')}>
              <Input name="monthlyRent" value={form.monthlyRent}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. 1200" prefix="$" maxLength={8} />
            </Field>
          </div>

          <div className="s3-grid s3-grid--2">
            <Field label="Housing Voucher (Section 8 / HCV)?" error={err('housingVoucher')}>
              <Select name="housingVoucher" value={form.housingVoucher}
                onChange={handleChange} options={VOUCHER_OPTIONS} />
            </Field>
            <Field label="Special Needs / Accessibility Requirements" error={err('specialNeeds')}>
              <Input name="specialNeeds" value={form.specialNeeds}
                onChange={handleChange} onBlur={handleBlur}
                placeholder="e.g. Wheelchair accessible unit required" maxLength={300} />
            </Field>
          </div>

          <div className="s3-grid s3-grid--1">
            <Field label="Additional Household Notes" error={err('householdNotes')}>
              <textarea className="s3-textarea" name="householdNotes"
                value={form.householdNotes} onChange={handleChange}
                placeholder="Any additional context about the household situation…"
                rows={3} maxLength={800} />
              <span className="s3-char-count">{form.householdNotes.length}/800</span>
            </Field>
          </div>
        </div>

        {/* ── Actions ── */}
        <div className="s3-actions">
          <button type="button" className="s3-btn s3-btn--ghost" onClick={onBack}>
            ← Back
          </button>
          <button type="submit" className="s3-btn s3-btn--primary" disabled={saving}>
            {saving ? '⏳ Saving…' : 'Save & Continue →'}
          </button>
        </div>

      </form>
    </div>
  );
}
