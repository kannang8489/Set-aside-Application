import PropTypes from 'prop-types';

function fmtAmt(n) {
  if (!n && n !== 0) return '—';
  return '$' + Number(n).toLocaleString();
}

function fmtDate(d) {
  if (!d) return '—';
  return new Date(d).toLocaleDateString('en-US', { month: 'long', day: 'numeric', year: 'numeric' });
}

function ReviewSection({ icon, title, step, onEdit, children }) {
  return (
    <div className="review-section">
      <div className="review-section__head">
        <div className="review-section__title">
          <span>{icon}</span> {title}
        </div>
        <button className="review-section__edit" onClick={() => onEdit(step)}>✏ Edit</button>
      </div>
      <div className="review-rows">{children}</div>
    </div>
  );
}

ReviewSection.propTypes = {
  icon:     PropTypes.string.isRequired,
  title:    PropTypes.string.isRequired,
  step:     PropTypes.number.isRequired,
  onEdit:   PropTypes.func.isRequired,
  children: PropTypes.node.isRequired,
};

function RR({ label, value }) {
  return (
    <div className="review-row">
      <div className="review-row__label">{label}</div>
      <div className="review-row__value">{value || '—'}</div>
    </div>
  );
}
RR.propTypes = { label: PropTypes.string.isRequired, value: PropTypes.oneOfType([PropTypes.string, PropTypes.number]) };

export default function Step5Review({ data, round, onEdit, submitting, onSubmit }) {
  const d  = data;
  const s2 = d.step2 ?? {};
  const s3 = d.step3 ?? {};
  const s4 = d.step4 ?? {};

  const checks = s4.complianceChecks ?? {};
  const certifiedCount = Object.values(checks).filter(Boolean).length;

  return (
    <div className="wiz-form">
      <div className="wiz-info-card" style={{ marginBottom: 0 }}>
        <div className="wiz-info-card__icon">🔍</div>
        <div>
          Review all information before submitting. Once submitted, this reservation enters the review
          queue and cannot be modified. Use the <strong>Edit</strong> buttons to go back and make changes.
        </div>
      </div>

      <div className="review-grid">
        {/* Section 1 — Institution */}
        <ReviewSection icon="🏛" title="Institution &amp; Contact" step={0} onEdit={onEdit}>
          <RR label="Institution Name"  value={d.institutionName} />
          <RR label="FHLB Member ID"   value={d.fhlbMemberId} />
          <RR label="Institution Type" value={d.institutionType} />
          <RR label="Member Type"      value={d.memberType} />
          <RR label="Primary Contact"  value={`${d.contactFirstName ?? ''} ${d.contactLastName ?? ''}`.trim()} />
          <RR label="Email"            value={d.contactEmail} />
          <RR label="Phone"            value={d.contactPhone} />
          <RR label="Address"
            value={[
              d.addressStreet,
              d.addressCity,
              d.addressState,
              d.addressZip,
            ].filter(Boolean).join(', ')} />
        </ReviewSection>

        {/* Section 2 — Project */}
        <ReviewSection icon="🏗" title="Project Details" step={1} onEdit={onEdit}>
          <RR label="Project Name"     value={s2.projectName} />
          <RR label="Project Type"     value={s2.projectType} />
          <RR label="Location"         value={s2.projectAddress} />
          <RR label="Total Units"      value={s2.totalUnits} />
          <RR label="Set-Aside Units"  value={s2.setAsideUnits} />
          <RR label="Start Date"       value={fmtDate(s2.startDate)} />
          <RR label="Completion Date"  value={fmtDate(s2.completionDate)} />
          <RR label="Populations"
            value={(s2.populationsServed ?? []).join('; ') || '—'} />
        </ReviewSection>

        {/* Section 3 — Financing */}
        <ReviewSection icon="💵" title="Financing" step={2} onEdit={onEdit}>
          <RR label="Amount Requested"    value={fmtAmt(s3.amountRequested)} />
          <RR label="Total Project Cost"  value={fmtAmt(s3.totalProjectCost)} />
          <RR label="Set-Aside %"         value={s3.setAsidePercentage ? s3.setAsidePercentage + '%' : '—'} />
          <RR label="Conventional Loan"   value={fmtAmt(s3.conventionalLoan)} />
          <RR label="Equity Contribution" value={fmtAmt(s3.equityContribution)} />
          <RR label="Subsidy Types"
            value={(s3.subsidyTypes ?? []).join(', ') || '—'} />
        </ReviewSection>

        {/* Section 4 — Compliance */}
        <ReviewSection icon="📋" title="Compliance &amp; Certification" step={3} onEdit={onEdit}>
          <RR label="Items Certified"    value={`${certifiedCount} of 6`} />
          <RR label="Signatory Name"     value={s4.signatoryName} />
          <RR label="Signatory Title"    value={s4.signatoryTitle} />
          <RR label="Authorization Date" value={fmtDate(s4.authorizationDate)} />
        </ReviewSection>
      </div>

      {/* Funding round context */}
      <div style={{
        background: 'var(--color-bg-elevated)',
        border: '1px solid var(--color-border-subtle)',
        borderRadius: 'var(--radius-lg)',
        padding: 'var(--space-lg) var(--space-xl)',
        display: 'flex',
        gap: 'var(--space-xl)',
        flexWrap: 'wrap',
      }}>
        <div>
          <div style={{ fontSize: 'var(--font-size-xs)', color: 'var(--color-text-muted)', textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: 4 }}>Funding Round</div>
          <div style={{ fontWeight: 'var(--font-weight-semibold)', color: 'var(--color-text-primary)' }}>
            {round?.name ?? `FY ${round?.fiscalYear} Round`}
          </div>
        </div>
        <div>
          <div style={{ fontSize: 'var(--font-size-xs)', color: 'var(--color-text-muted)', textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: 4 }}>Closes</div>
          <div style={{ fontWeight: 'var(--font-weight-semibold)', color: 'var(--color-text-primary)' }}>
            {round?.closeDate ? new Date(round.closeDate).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' }) : '—'}
          </div>
        </div>
        <div>
          <div style={{ fontSize: 'var(--font-size-xs)', color: 'var(--color-text-muted)', textTransform: 'uppercase', letterSpacing: '0.05em', marginBottom: 4 }}>Amount Requested</div>
          <div style={{ fontWeight: 'var(--font-weight-bold)', color: 'var(--color-accent)', fontSize: 'var(--font-size-lg)' }}>
            {fmtAmt(s3.amountRequested)}
          </div>
        </div>
      </div>

      <div style={{
        display: 'flex', justifyContent: 'center', marginTop: 'var(--space-sm)',
      }}>
        <button
          onClick={onSubmit}
          disabled={submitting}
          style={{
            display: 'inline-flex', alignItems: 'center', gap: 'var(--space-sm)',
            padding: '0.85rem 2.5rem',
            background: submitting ? 'var(--color-text-dim)' : 'var(--color-primary)',
            color: '#fff', border: 'none', borderRadius: 'var(--radius-md)',
            font: 'var(--font-weight-semibold) var(--font-size-base) var(--font-family)',
            cursor: submitting ? 'not-allowed' : 'pointer',
            boxShadow: submitting ? 'none' : '0 4px 18px rgba(92,107,192,0.4)',
            transition: 'all var(--transition-fast)',
          }}
        >
          {submitting ? '⏳ Submitting…' : '🚀 Submit Reservation'}
        </button>
      </div>
    </div>
  );
}

Step5Review.propTypes = {
  data:       PropTypes.object.isRequired,
  round:      PropTypes.object,
  onEdit:     PropTypes.func.isRequired,
  submitting: PropTypes.bool,
  onSubmit:   PropTypes.func.isRequired,
};
