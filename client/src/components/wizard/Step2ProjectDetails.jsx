import PropTypes from 'prop-types';

const PROJECT_TYPES = [
  { value: 'RENTAL_HOUSING',        label: 'Rental Housing',             desc: 'Multifamily or single-family rental units' },
  { value: 'OWNER_OCCUPIED',        label: 'Owner-Occupied Housing',     desc: 'Homeownership assistance programs' },
  { value: 'MIXED_USE',             label: 'Mixed-Use Development',      desc: 'Combined residential and commercial' },
  { value: 'SPECIAL_NEEDS',         label: 'Special Needs Housing',      desc: 'Supportive and transitional housing' },
  { value: 'HOMELESS_SHELTER',      label: 'Homeless/Emergency Shelter', desc: 'Emergency shelter and transitional facilities' },
  { value: 'COMMUNITY_FACILITIES',  label: 'Community Facilities',       desc: 'Non-residential community infrastructure' },
];

const POPULATION_SERVED = [
  'Low-Income Households (≤ 80% AMI)',
  'Very Low-Income Households (≤ 50% AMI)',
  'Extremely Low-Income (≤ 30% AMI)',
  'Homeless Individuals/Families',
  'Elderly Residents (62+)',
  'Persons with Disabilities',
  'Veterans',
  'Domestic Violence Survivors',
];

export default function Step2ProjectDetails({ data, onChange, errors }) {
  const set = (key) => (e) => onChange({ ...data, [key]: e.target.value });

  const togglePop = (pop) => {
    const current = data.populationsServed ?? [];
    const updated  = current.includes(pop)
      ? current.filter(p => p !== pop)
      : [...current, pop];
    onChange({ ...data, populationsServed: updated });
  };

  return (
    <div className="wiz-form">
      <div className="wiz-info-card">
        <div className="wiz-info-card__icon">🏗️</div>
        <div>
          Describe the housing or community development project that will benefit from this set-aside
          reservation. Accurate project details ensure expedited review.
        </div>
      </div>

      <div className="wiz-section-label">Project Overview</div>

      <div className={`wiz-field${errors.projectName ? ' wiz-field--error' : ''}`}>
        <label className="wiz-label">Project Name <span className="req">*</span></label>
        <input
          className="wiz-input"
          type="text"
          value={data.projectName ?? ''}
          onChange={set('projectName')}
          placeholder="e.g. Riverside Affordable Housing Phase II"
        />
        {errors.projectName && <div className="wiz-error-msg">⚠ {errors.projectName}</div>}
      </div>

      <div className={`wiz-field${errors.projectType ? ' wiz-field--error' : ''}`}>
        <label className="wiz-label">Project Type <span className="req">*</span></label>
        <div className="wiz-check-group">
          {PROJECT_TYPES.map(pt => (
            <label key={pt.value} className="wiz-check-item">
              <input
                type="radio"
                name="projectType"
                value={pt.value}
                checked={data.projectType === pt.value}
                onChange={() => onChange({ ...data, projectType: pt.value })}
              />
              <div>
                <div className="wiz-check-item__label">{pt.label}</div>
                <div className="wiz-check-item__sub">{pt.desc}</div>
              </div>
            </label>
          ))}
        </div>
        {errors.projectType && <div className="wiz-error-msg">⚠ {errors.projectType}</div>}
      </div>

      <div className={`wiz-field${errors.projectDescription ? ' wiz-field--error' : ''}`}>
        <label className="wiz-label">Project Description <span className="req">*</span></label>
        <textarea
          className="wiz-textarea"
          rows={4}
          value={data.projectDescription ?? ''}
          onChange={set('projectDescription')}
          placeholder="Briefly describe the project scope, objectives, and intended beneficiaries…"
        />
        <div className="wiz-hint">
          {(data.projectDescription ?? '').length} / 1000 characters
        </div>
        {errors.projectDescription && <div className="wiz-error-msg">⚠ {errors.projectDescription}</div>}
      </div>

      <hr className="wiz-section-divider" />
      <div className="wiz-section-label">Project Location</div>

      <div className="wiz-field">
        <label className="wiz-label">Project Address / Location</label>
        <input
          className="wiz-input"
          type="text"
          value={data.projectAddress ?? ''}
          onChange={set('projectAddress')}
          placeholder="123 Community Ave, Springfield, IL 62701"
        />
      </div>

      <div className="wiz-row">
        <div className="wiz-field">
          <label className="wiz-label">County</label>
          <input className="wiz-input" type="text" value={data.projectCounty ?? ''} onChange={set('projectCounty')} placeholder="Sangamon County" />
        </div>
        <div className="wiz-field">
          <label className="wiz-label">Congressional District</label>
          <input className="wiz-input" type="text" value={data.congressionalDistrict ?? ''} onChange={set('congressionalDistrict')} placeholder="IL-13" />
        </div>
      </div>

      <hr className="wiz-section-divider" />
      <div className="wiz-section-label">Project Scope</div>

      <div className="wiz-row">
        <div className={`wiz-field${errors.totalUnits ? ' wiz-field--error' : ''}`}>
          <label className="wiz-label">Total Units / Beds <span className="req">*</span></label>
          <input
            className="wiz-input"
            type="number"
            min="1"
            value={data.totalUnits ?? ''}
            onChange={set('totalUnits')}
            placeholder="e.g. 48"
          />
          {errors.totalUnits && <div className="wiz-error-msg">⚠ {errors.totalUnits}</div>}
        </div>
        <div className="wiz-field">
          <label className="wiz-label">Set-Aside Units (Affordable)</label>
          <input
            className="wiz-input"
            type="number"
            min="1"
            value={data.setAsideUnits ?? ''}
            onChange={set('setAsideUnits')}
            placeholder="e.g. 24"
          />
        </div>
      </div>

      <div className="wiz-row">
        <div className="wiz-field">
          <label className="wiz-label">Expected Start Date</label>
          <input className="wiz-input" type="date" value={data.startDate ?? ''} onChange={set('startDate')} />
        </div>
        <div className="wiz-field">
          <label className="wiz-label">Expected Completion Date</label>
          <input className="wiz-input" type="date" value={data.completionDate ?? ''} onChange={set('completionDate')} />
        </div>
      </div>

      <hr className="wiz-section-divider" />
      <div className="wiz-section-label">Population Served (check all that apply)</div>

      <div className="wiz-check-group">
        {POPULATION_SERVED.map(pop => (
          <label key={pop} className="wiz-check-item">
            <input
              type="checkbox"
              checked={(data.populationsServed ?? []).includes(pop)}
              onChange={() => togglePop(pop)}
            />
            <div className="wiz-check-item__label">{pop}</div>
          </label>
        ))}
      </div>
    </div>
  );
}

Step2ProjectDetails.propTypes = {
  data:     PropTypes.object.isRequired,
  onChange: PropTypes.func.isRequired,
  errors:   PropTypes.object.isRequired,
};
