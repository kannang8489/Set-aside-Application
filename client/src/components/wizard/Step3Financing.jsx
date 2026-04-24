import PropTypes from 'prop-types';

const SUBSIDY_TYPES = [
  { value: 'AHP_GRANT',          label: 'AHP Grant',                  desc: 'Affordable Housing Program competitive grant' },
  { value: 'SET_ASIDE_DIRECT',   label: 'Set-Aside Direct Subsidy',   desc: 'Direct subsidy through member institution' },
  { value: 'HOME_FUNDS',         label: 'HOME Investment Funds',      desc: 'Federal HOME program funds' },
  { value: 'LIHTC',              label: 'LIHTC Credits',              desc: 'Low-Income Housing Tax Credits' },
  { value: 'CDBG',               label: 'CDBG Funds',                 desc: 'Community Development Block Grant' },
];

function CurrencyInput({ value, onChange, placeholder, className }) {
  return (
    <div style={{ position: 'relative' }}>
      <span style={{
        position: 'absolute', left: '0.9rem', top: '50%', transform: 'translateY(-50%)',
        color: 'var(--color-text-dim)', fontSize: 'var(--font-size-sm)', pointerEvents: 'none',
      }}>$</span>
      <input
        className={className ?? 'wiz-input'}
        type="number"
        min="0"
        step="1000"
        value={value ?? ''}
        onChange={onChange}
        placeholder={placeholder ?? '0'}
        style={{ paddingLeft: '1.8rem' }}
      />
    </div>
  );
}

CurrencyInput.propTypes = { value: PropTypes.oneOfType([PropTypes.string, PropTypes.number]), onChange: PropTypes.func, placeholder: PropTypes.string, className: PropTypes.string };

export default function Step3Financing({ data, onChange, errors }) {
  const set = (key) => (e) => onChange({ ...data, [key]: e.target.value });

  const totalCost  = Number(data.totalProjectCost ?? 0);
  const requested  = Number(data.amountRequested ?? 0);
  const leverage   = totalCost > 0 && requested > 0 ? ((totalCost - requested) / requested).toFixed(2) : '—';

  const toggleSubsidy = (val) => {
    const current = data.subsidyTypes ?? [];
    const updated  = current.includes(val)
      ? current.filter(v => v !== val)
      : [...current, val];
    onChange({ ...data, subsidyTypes: updated });
  };

  return (
    <div className="wiz-form">
      <div className="wiz-info-card">
        <div className="wiz-info-card__icon">💰</div>
        <div>
          Provide the complete financing picture for the project. The requested set-aside amount must
          not exceed the per-project cap for this funding round. Leverage ratio = (Total Cost − Requested) ÷ Requested.
        </div>
      </div>

      <div className="wiz-section-label">Requested Set-Aside Amount</div>

      <div className="wiz-row">
        <div className={`wiz-field${errors.amountRequested ? ' wiz-field--error' : ''}`}>
          <label className="wiz-label">Amount Requested <span className="req">*</span></label>
          <CurrencyInput
            value={data.amountRequested}
            onChange={set('amountRequested')}
            placeholder="500000"
            className={`wiz-input${errors.amountRequested ? ' wiz-field--error' : ''}`}
          />
          <div className="wiz-hint">Maximum per-project cap: $1,000,000</div>
          {errors.amountRequested && <div className="wiz-error-msg">⚠ {errors.amountRequested}</div>}
        </div>
        <div className="wiz-field">
          <label className="wiz-label">Total Project Cost <span className="req">*</span></label>
          <CurrencyInput
            value={data.totalProjectCost}
            onChange={set('totalProjectCost')}
            placeholder="2000000"
          />
          <div className="wiz-hint">
            Leverage ratio: <strong style={{ color: 'var(--color-accent)' }}>{leverage}x</strong>
          </div>
        </div>
      </div>

      <div className="wiz-row">
        <div className="wiz-field">
          <label className="wiz-label">Set-Aside Percentage (%)</label>
          <input
            className="wiz-input"
            type="number"
            min="1" max="100"
            value={data.setAsidePercentage ?? ''}
            onChange={set('setAsidePercentage')}
            placeholder="e.g. 20"
          />
          <div className="wiz-hint">Percentage of project financed by FHLB set-aside</div>
        </div>
        <div className="wiz-field">
          <label className="wiz-label">Fiscal Year</label>
          <input
            className="wiz-input"
            type="number"
            min="2020" max="2099"
            value={data.fiscalYear ?? new Date().getFullYear()}
            onChange={set('fiscalYear')}
          />
        </div>
      </div>

      <hr className="wiz-section-divider" />
      <div className="wiz-section-label">Financing Sources</div>

      <div className="wiz-field">
        <label className="wiz-label">Subsidy / Funding Types (check all that apply) <span className="req">*</span></label>
        <div className="wiz-check-group">
          {SUBSIDY_TYPES.map(st => (
            <label key={st.value} className="wiz-check-item">
              <input
                type="checkbox"
                checked={(data.subsidyTypes ?? []).includes(st.value)}
                onChange={() => toggleSubsidy(st.value)}
              />
              <div>
                <div className="wiz-check-item__label">{st.label}</div>
                <div className="wiz-check-item__sub">{st.desc}</div>
              </div>
            </label>
          ))}
        </div>
        {errors.subsidyTypes && <div className="wiz-error-msg">⚠ {errors.subsidyTypes}</div>}
      </div>

      <hr className="wiz-section-divider" />
      <div className="wiz-section-label">Other Financing</div>

      <div className="wiz-row">
        <div className="wiz-field">
          <label className="wiz-label">Conventional Loan Amount</label>
          <CurrencyInput value={data.conventionalLoan} onChange={set('conventionalLoan')} placeholder="1000000" />
        </div>
        <div className="wiz-field">
          <label className="wiz-label">Equity / Owner Contribution</label>
          <CurrencyInput value={data.equityContribution} onChange={set('equityContribution')} placeholder="500000" />
        </div>
      </div>

      <div className="wiz-field">
        <label className="wiz-label">Additional Financing Notes</label>
        <textarea
          className="wiz-textarea"
          rows={3}
          value={data.financingNotes ?? ''}
          onChange={set('financingNotes')}
          placeholder="Describe any additional funding sources, grants, or special conditions…"
        />
      </div>
    </div>
  );
}

Step3Financing.propTypes = {
  data:     PropTypes.object.isRequired,
  onChange: PropTypes.func.isRequired,
  errors:   PropTypes.object.isRequired,
};
