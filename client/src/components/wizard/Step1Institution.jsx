import PropTypes from 'prop-types';

const INSTITUTION_TYPES = [
  'Commercial Bank',
  'Credit Union',
  'Savings Institution',
  'Insurance Company',
  'Community Development Financial Institution (CDFI)',
  'Other',
];

const MEMBER_TYPES = [
  { value: 'COMMUNITY', label: 'Community Member', desc: 'Asset size ≤ $1.2 billion' },
  { value: 'STANDARD',  label: 'Standard Member',  desc: 'Asset size > $1.2 billion' },
];

export default function Step1Institution({ data, onChange, errors }) {
  const set = (key) => (e) => onChange({ ...data, [key]: e.target.value });

  return (
    <div className="wiz-form">
      <div className="wiz-info-card">
        <div className="wiz-info-card__icon">ℹ️</div>
        <div>
          Provide your institution's legal name and contact details as they appear on your FHLB
          membership agreement. All fields marked with <strong style={{ color: 'var(--color-danger)' }}>*</strong> are required.
        </div>
      </div>

      {/* Institution Identity */}
      <div className="wiz-section-label">Institution Identity</div>

      <div className={`wiz-field${errors.institutionName ? ' wiz-field--error' : ''}`}>
        <label className="wiz-label">Legal Institution Name <span className="req">*</span></label>
        <input
          className="wiz-input"
          type="text"
          value={data.institutionName ?? ''}
          onChange={set('institutionName')}
          placeholder="e.g. First National Community Bank"
        />
        {errors.institutionName && <div className="wiz-error-msg">⚠ {errors.institutionName}</div>}
      </div>

      <div className="wiz-row">
        <div className={`wiz-field${errors.institutionType ? ' wiz-field--error' : ''}`}>
          <label className="wiz-label">Institution Type <span className="req">*</span></label>
          <select className="wiz-select" value={data.institutionType ?? ''} onChange={set('institutionType')}>
            <option value="">Select type…</option>
            {INSTITUTION_TYPES.map(t => <option key={t} value={t}>{t}</option>)}
          </select>
          {errors.institutionType && <div className="wiz-error-msg">⚠ {errors.institutionType}</div>}
        </div>

        <div className={`wiz-field${errors.fhlbMemberId ? ' wiz-field--error' : ''}`}>
          <label className="wiz-label">FHLB Member ID <span className="req">*</span></label>
          <input
            className="wiz-input"
            type="text"
            value={data.fhlbMemberId ?? ''}
            onChange={set('fhlbMemberId')}
            placeholder="e.g. FHLB-12345"
          />
          {errors.fhlbMemberId && <div className="wiz-error-msg">⚠ {errors.fhlbMemberId}</div>}
        </div>
      </div>

      <div className="wiz-field">
        <label className="wiz-label">Member Type <span className="req">*</span></label>
        <div className="wiz-check-group">
          {MEMBER_TYPES.map(mt => (
            <label key={mt.value} className="wiz-check-item">
              <input
                type="radio"
                name="memberType"
                value={mt.value}
                checked={data.memberType === mt.value}
                onChange={() => onChange({ ...data, memberType: mt.value })}
              />
              <div>
                <div className="wiz-check-item__label">{mt.label}</div>
                <div className="wiz-check-item__sub">{mt.desc}</div>
              </div>
            </label>
          ))}
        </div>
      </div>

      <hr className="wiz-section-divider" />
      <div className="wiz-section-label">Primary Contact</div>

      <div className="wiz-row">
        <div className={`wiz-field${errors.contactFirstName ? ' wiz-field--error' : ''}`}>
          <label className="wiz-label">First Name <span className="req">*</span></label>
          <input
            className="wiz-input"
            type="text"
            value={data.contactFirstName ?? ''}
            onChange={set('contactFirstName')}
            placeholder="Jane"
          />
          {errors.contactFirstName && <div className="wiz-error-msg">⚠ {errors.contactFirstName}</div>}
        </div>
        <div className={`wiz-field${errors.contactLastName ? ' wiz-field--error' : ''}`}>
          <label className="wiz-label">Last Name <span className="req">*</span></label>
          <input
            className="wiz-input"
            type="text"
            value={data.contactLastName ?? ''}
            onChange={set('contactLastName')}
            placeholder="Smith"
          />
          {errors.contactLastName && <div className="wiz-error-msg">⚠ {errors.contactLastName}</div>}
        </div>
      </div>

      <div className="wiz-row">
        <div className={`wiz-field${errors.contactEmail ? ' wiz-field--error' : ''}`}>
          <label className="wiz-label">Email Address <span className="req">*</span></label>
          <input
            className="wiz-input"
            type="email"
            value={data.contactEmail ?? ''}
            onChange={set('contactEmail')}
            placeholder="jane.smith@bank.com"
          />
          {errors.contactEmail && <div className="wiz-error-msg">⚠ {errors.contactEmail}</div>}
        </div>
        <div className="wiz-field">
          <label className="wiz-label">Phone Number</label>
          <input
            className="wiz-input"
            type="tel"
            value={data.contactPhone ?? ''}
            onChange={set('contactPhone')}
            placeholder="(555) 000-0000"
          />
        </div>
      </div>

      <div className="wiz-field">
        <label className="wiz-label">Contact Title / Role</label>
        <input
          className="wiz-input"
          type="text"
          value={data.contactTitle ?? ''}
          onChange={set('contactTitle')}
          placeholder="e.g. Vice President, Community Lending"
        />
      </div>

      <hr className="wiz-section-divider" />
      <div className="wiz-section-label">Mailing Address</div>

      <div className="wiz-field">
        <label className="wiz-label">Street Address</label>
        <input
          className="wiz-input"
          type="text"
          value={data.addressStreet ?? ''}
          onChange={set('addressStreet')}
          placeholder="123 Main Street"
        />
      </div>

      <div className="wiz-row--3 wiz-row">
        <div className="wiz-field">
          <label className="wiz-label">City</label>
          <input className="wiz-input" type="text" value={data.addressCity ?? ''} onChange={set('addressCity')} placeholder="Springfield" />
        </div>
        <div className="wiz-field">
          <label className="wiz-label">State</label>
          <input className="wiz-input" type="text" value={data.addressState ?? ''} onChange={set('addressState')} placeholder="IL" maxLength={2} />
        </div>
        <div className="wiz-field">
          <label className="wiz-label">ZIP Code</label>
          <input className="wiz-input" type="text" value={data.addressZip ?? ''} onChange={set('addressZip')} placeholder="62701" maxLength={10} />
        </div>
      </div>
    </div>
  );
}

Step1Institution.propTypes = {
  data:     PropTypes.object.isRequired,
  onChange: PropTypes.func.isRequired,
  errors:   PropTypes.object.isRequired,
};
