import './PlaceholderPage.css';

export default function PlaceholderPage({ screenNumber, title, icon, description, onBack }) {
  return (
    <div className="ph-page">

      {/* ── Header ── */}
      <div className="ph-header">
        <div className="ph-header__left">
          <button className="ph-back-btn" onClick={onBack}>
            ← Back to Reservation
          </button>
        </div>
        <div className="ph-header__step">
          <span className="ph-header__step-label">Step {screenNumber} of 5</span>
        </div>
      </div>

      {/* ── Progress ── */}
      <div className="ph-progress">
        {[1,2,3,4,5].map(n => (
          <div key={n} className="ph-progress__item">
            <div className={`ph-progress__dot${
              n < screenNumber  ? ' ph-progress__dot--done' :
              n === screenNumber ? ' ph-progress__dot--active' : ''
            }`}>
              {n < screenNumber ? '✓' : n}
            </div>
            <span className={`ph-progress__label${
              n === screenNumber ? ' ph-progress__label--active' : ''
            }`}>
              {n === 1 ? 'Member & Project' :
               n === 2 ? 'Financial & Contact' :
               n === 3 ? 'Feasibility' :
               n === 4 ? 'Scoring' : 'Review'}
            </span>
            {n < 5 && <div className={`ph-progress__line${
              n < screenNumber ? ' ph-progress__line--done' : ''
            }`} />}
          </div>
        ))}
      </div>

      {/* ── Placeholder Card ── */}
      <div className="ph-card">
        <div className="ph-card__icon">{icon}</div>
        <h2 className="ph-card__title">Step {screenNumber}: {title}</h2>
        <p className="ph-card__desc">{description}</p>

        <div className="ph-card__badge">
          🚧 Coming Soon — Placeholder
        </div>

        <div className="ph-card__fields">
          {[1,2,3,4,5,6].map(i => (
            <div key={i} className="ph-card__field-mock">
              <div className="ph-card__field-label" />
              <div className="ph-card__field-input" />
            </div>
          ))}
        </div>

        <div className="ph-card__footer">
          <button className="ph-btn ph-btn--ghost" onClick={onBack}>
            ← Back to Reservation
          </button>
          <button className="ph-btn ph-btn--disabled" disabled>
            Save & Continue → (Coming Soon)
          </button>
        </div>
      </div>

    </div>
  );
}
