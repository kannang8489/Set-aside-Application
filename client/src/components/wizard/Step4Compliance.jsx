import PropTypes from 'prop-types';

const COMPLIANCE_ITEMS = [
  {
    id:    'eligibleSponsor',
    label: 'Eligible Sponsor Certification',
    desc:  'The sponsoring institution is an active FHLB member in good standing and has not been subject to any enforcement action in the past 24 months.',
  },
  {
    id:    'incomeTargeting',
    label: 'Income Targeting Requirements',
    desc:  'The project meets AHP income-targeting requirements: at least 20% of units reserved for households at or below 50% of AMI.',
  },
  {
    id:    'longTermRetention',
    label: 'Long-Term Affordability Retention',
    desc:  'The project is subject to a deed restriction or covenant ensuring affordability for a minimum of 15 years (rental) or 5 years (owner-occupied).',
  },
  {
    id:    'environmentalReview',
    label: 'Environmental Review Compliance',
    desc:  'An environmental review has been conducted or is underway in accordance with applicable federal and state requirements.',
  },
  {
    id:    'fairHousing',
    label: 'Fair Housing & Non-Discrimination',
    desc:  'The project complies with the Fair Housing Act, Title VI of the Civil Rights Act, Section 504 of the Rehabilitation Act, and all applicable non-discrimination requirements.',
  },
  {
    id:    'prevailingWage',
    label: 'Prevailing Wage / Davis-Bacon (if applicable)',
    desc:  'Where applicable, the project complies with prevailing wage requirements under the Davis-Bacon Act and related statutes.',
  },
];

export default function Step4Compliance({ data, onChange, errors }) {
  const toggleCheck = (id) => {
    const current = data.complianceChecks ?? {};
    onChange({ ...data, complianceChecks: { ...current, [id]: !current[id] } });
  };

  const checks = data.complianceChecks ?? {};
  const allChecked = COMPLIANCE_ITEMS.every(c => checks[c.id]);

  return (
    <div className="wiz-form">
      <div className="wiz-info-card">
        <div className="wiz-info-card__icon">📋</div>
        <div>
          Read each compliance statement carefully and check the box to certify your institution's
          agreement. All items must be certified before proceeding. By checking each box, an authorized
          representative of your institution acknowledges understanding and compliance.
        </div>
      </div>

      {!allChecked && errors.complianceChecks && (
        <div style={{
          background: 'var(--color-danger-subtle)', border: '1px solid var(--color-danger)',
          borderRadius: 'var(--radius-md)', padding: 'var(--space-sm) var(--space-md)',
          color: 'var(--color-danger)', fontSize: 'var(--font-size-sm)',
        }}>
          ⚠ {errors.complianceChecks}
        </div>
      )}

      <div className="wiz-section-label">Compliance Certifications</div>

      <div className="wiz-check-group">
        {COMPLIANCE_ITEMS.map(item => (
          <label
            key={item.id}
            className="wiz-check-item"
            style={checks[item.id] ? { borderColor: 'var(--color-success)', background: 'rgba(102,187,106,0.05)' } : {}}
          >
            <input
              type="checkbox"
              checked={!!checks[item.id]}
              onChange={() => toggleCheck(item.id)}
            />
            <div>
              <div className="wiz-check-item__label">{item.label}</div>
              <div className="wiz-check-item__sub">{item.desc}</div>
            </div>
          </label>
        ))}
      </div>

      <hr className="wiz-section-divider" />
      <div className="wiz-section-label">Supporting Documents</div>

      <div className="wiz-field">
        <label className="wiz-label">Document References / Notes</label>
        <textarea
          className="wiz-textarea"
          rows={4}
          value={data.documentNotes ?? ''}
          onChange={e => onChange({ ...data, documentNotes: e.target.value })}
          placeholder="List any documents attached, reference numbers, or notes relevant to compliance certifications…"
        />
      </div>

      <hr className="wiz-section-divider" />
      <div className="wiz-section-label">Authorized Signatory</div>

      <div className="wiz-row">
        <div className={`wiz-field${errors.signatoryName ? ' wiz-field--error' : ''}`}>
          <label className="wiz-label">Signatory Full Name <span className="req">*</span></label>
          <input
            className="wiz-input"
            type="text"
            value={data.signatoryName ?? ''}
            onChange={e => onChange({ ...data, signatoryName: e.target.value })}
            placeholder="John Doe"
          />
          {errors.signatoryName && <div className="wiz-error-msg">⚠ {errors.signatoryName}</div>}
        </div>
        <div className={`wiz-field${errors.signatoryTitle ? ' wiz-field--error' : ''}`}>
          <label className="wiz-label">Signatory Title <span className="req">*</span></label>
          <input
            className="wiz-input"
            type="text"
            value={data.signatoryTitle ?? ''}
            onChange={e => onChange({ ...data, signatoryTitle: e.target.value })}
            placeholder="President & CEO"
          />
          {errors.signatoryTitle && <div className="wiz-error-msg">⚠ {errors.signatoryTitle}</div>}
        </div>
      </div>

      <div className="wiz-field">
        <label className="wiz-label">Date of Authorization</label>
        <input
          className="wiz-input"
          type="date"
          value={data.authorizationDate ?? new Date().toISOString().split('T')[0]}
          onChange={e => onChange({ ...data, authorizationDate: e.target.value })}
          style={{ maxWidth: 220 }}
        />
      </div>

      {allChecked && (
        <div style={{
          background: 'var(--color-success-subtle)', border: '1px solid rgba(102,187,106,0.3)',
          borderRadius: 'var(--radius-md)', padding: 'var(--space-md) var(--space-lg)',
          color: 'var(--color-success)', fontSize: 'var(--font-size-sm)',
          display: 'flex', alignItems: 'center', gap: 'var(--space-sm)',
        }}>
          ✅ All compliance items certified. You may proceed to the final review.
        </div>
      )}
    </div>
  );
}

Step4Compliance.propTypes = {
  data:     PropTypes.object.isRequired,
  onChange: PropTypes.func.isRequired,
  errors:   PropTypes.object.isRequired,
};
