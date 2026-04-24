import { useState, useEffect, useCallback } from 'react';
import PropTypes from 'prop-types';
import { useAppState } from '../context/index.js';
import { Button } from './atoms/index.js';
import {
  getAllFundingRounds,
  getReservationsByFundingRound,
} from '../services/reservationService.js';
import './FundingRoundDashboard.css';

// ─── Helpers ─────────────────────────────────────────────────────────────────
function fmt(date) {
  if (!date) return '—';
  return new Date(date).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
}

function fmtAmt(n) {
  if (!n && n !== 0) return '—';
  if (n >= 1_000_000) return '$' + (n / 1_000_000).toFixed(1) + 'M';
  if (n >= 1_000)     return '$' + (n / 1_000).toFixed(0) + 'K';
  return '$' + n.toLocaleString();
}

function roundStatus(round) {
  const now = Date.now();
  const open  = round.openDate  ? new Date(round.openDate).getTime()  : null;
  const close = round.closeDate ? new Date(round.closeDate).getTime() : null;
  if (!open && !close) return round.status ?? 'UNKNOWN';
  if (open && now < open)  return 'UPCOMING';
  if (close && now > close) return 'CLOSED';
  return 'OPEN';
}

const STATUS_CLASS = {
  OPEN:     'badge badge--open',
  CLOSED:   'badge badge--closed',
  UPCOMING: 'badge badge--upcoming',
  UNKNOWN:  'badge badge--closed',
};

// ─── Reservation detail modal ─────────────────────────────────────────────────
function ReservationDetailPanel({ round, onClose, onNewReservation }) {
  const [reservations, setReservations] = useState([]);
  const [loading, setLoading]           = useState(true);
  const [error, setError]               = useState(null);

  useEffect(() => {
    let cancelled = false;
    (async () => {
      setLoading(true);
      try {
        const data = await getReservationsByFundingRound(round.id);
        if (!cancelled) {
          setReservations(data);
          setLoading(false);
        }
      } catch (err) {
        if (!cancelled) {
          setError(err.message);
          setLoading(false);
        }
      }
    })();
    return () => { cancelled = true; };
  }, [round.id]);

  const status = roundStatus(round);

  return (
    <div className="frd-detail-overlay" onClick={e => e.target === e.currentTarget && onClose()}>
      <div className="frd-detail-panel">
        <div className="frd-detail-panel__head">
          <div>
            <div className="frd-detail-panel__title">{round.name ?? `Funding Round ${round.fiscalYear}`}</div>
            <div style={{ marginTop: 4, display: 'flex', gap: 8, alignItems: 'center' }}>
              <span className={STATUS_CLASS[status] ?? 'badge'}>{status}</span>
              <span style={{ fontSize: 'var(--font-size-xs)', color: 'var(--color-text-muted)' }}>
                {fmt(round.openDate)} – {fmt(round.closeDate)}
              </span>
            </div>
          </div>
          <div style={{ display: 'flex', gap: 'var(--space-sm)', alignItems: 'center' }}>
            {status === 'OPEN' && (
              <Button size="sm" onClick={() => { onClose(); onNewReservation(round); }}>
                + New Reservation
              </Button>
            )}
            <button className="frd-detail-panel__close" onClick={onClose}>✕</button>
          </div>
        </div>

        <div className="frd-detail-panel__body">
          {loading && (
            <div style={{ textAlign: 'center', padding: 'var(--space-2xl)', color: 'var(--color-text-muted)' }}>
              <div style={{ fontSize: '2rem', marginBottom: 'var(--space-sm)' }}>⏳</div>
              Loading reservations…
            </div>
          )}
          {error && (
            <div style={{ color: 'var(--color-warning)', fontSize: 'var(--font-size-sm)', padding: 'var(--space-md)' }}>
              ⚠ {error} — showing empty state.
            </div>
          )}
          {!loading && !error && reservations.length === 0 && (
            <div className="frd-empty">
              <div className="frd-empty__icon">📭</div>
              <div className="frd-empty__title">No reservations yet</div>
              <div className="frd-empty__sub">
                {status === 'OPEN'
                  ? 'This funding round is open. Click "New Reservation" to begin.'
                  : 'No reservations were submitted for this funding round.'}
              </div>
            </div>
          )}
          {!loading && reservations.length > 0 && (
            <div style={{ overflowX: 'auto' }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Institution</th>
                    <th>Project</th>
                    <th>Amount Requested</th>
                    <th>Status</th>
                    <th>Submitted</th>
                  </tr>
                </thead>
                <tbody>
                  {reservations.map(r => (
                    <tr key={r.id}>
                      <td style={{ fontFamily: 'monospace', color: 'var(--color-text-muted)' }}>#{r.id}</td>
                      <td style={{ fontWeight: 'var(--font-weight-medium)', color: 'var(--color-text-primary)' }}>
                        {r.institutionName ?? '—'}
                      </td>
                      <td>{r.projectName ?? r.projectDescription ?? '—'}</td>
                      <td style={{ fontWeight: 'var(--font-weight-semibold)' }}>{fmtAmt(r.amountRequested)}</td>
                      <td>
                        <span className={`badge badge--${(r.status ?? 'draft').toLowerCase()}`}>
                          {r.status ?? 'DRAFT'}
                        </span>
                      </td>
                      <td style={{ color: 'var(--color-text-muted)' }}>{fmt(r.submittedAt)}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

ReservationDetailPanel.propTypes = {
  round:             PropTypes.object.isRequired,
  onClose:           PropTypes.func.isRequired,
  onNewReservation:  PropTypes.func.isRequired,
};

// ─── Funding Round Card ───────────────────────────────────────────────────────
function FundingRoundCard({ round, onViewDetails, onNewReservation }) {
  const status  = roundStatus(round);
  const pct     = round.totalAllocated && round.totalBudget
    ? Math.min(100, Math.round((round.totalAllocated / round.totalBudget) * 100))
    : 0;
  const resCount = round.reservationCount ?? 0;

  return (
    <div className={`frd-round-card${status === 'OPEN' ? ' frd-round-card--active' : status === 'CLOSED' ? ' frd-round-card--closed' : ''}`}>
      <div className="frd-round-card__head">
        <div>
          <div className="frd-round-card__year">FY {round.fiscalYear}</div>
          <div className="frd-round-card__name">{round.name ?? `Funding Round ${round.fiscalYear}`}</div>
        </div>
        <span className={STATUS_CLASS[status] ?? 'badge'}>{status}</span>
      </div>

      <div className="frd-round-card__body">
        <div className="frd-round-card__meta-row">
          <span className="frd-round-card__meta-label">Opens</span>
          <span>{fmt(round.openDate)}</span>
        </div>
        <div className="frd-round-card__meta-row">
          <span className="frd-round-card__meta-label">Closes</span>
          <span>{fmt(round.closeDate)}</span>
        </div>
        <div className="frd-round-card__meta-row">
          <span className="frd-round-card__meta-label">Budget</span>
          <span style={{ fontWeight: 'var(--font-weight-semibold)', color: 'var(--color-text-primary)' }}>
            {fmtAmt(round.totalBudget)}
          </span>
        </div>
        {round.totalBudget > 0 && (
          <div className="frd-round-card__progress-wrap">
            <div className="frd-round-card__progress-label">
              <span>Allocated</span>
              <span>{pct}%</span>
            </div>
            <div className="frd-round-card__progress-bar">
              <div className="frd-round-card__progress-fill" style={{ width: `${pct}%` }} />
            </div>
          </div>
        )}
      </div>

      <div className="frd-round-card__foot">
        <div className="frd-round-card__res-count">
          📋 {resCount} reservation{resCount !== 1 ? 's' : ''}
        </div>
        <div style={{ display: 'flex', gap: 'var(--space-xs)' }}>
          <Button size="sm" variant="secondary" onClick={() => onViewDetails(round)}>View Details</Button>
          {status === 'OPEN' && (
            <Button size="sm" onClick={() => onNewReservation(round)}>+ Reserve</Button>
          )}
        </div>
      </div>
    </div>
  );
}

FundingRoundCard.propTypes = {
  round:            PropTypes.object.isRequired,
  onViewDetails:    PropTypes.func.isRequired,
  onNewReservation: PropTypes.func.isRequired,
};

// ─── Main Dashboard ───────────────────────────────────────────────────────────
export default function FundingRoundDashboard({ onStartReservation }) {
  const { user: _user }       = useAppState();
  const [rounds, setRounds]   = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError]     = useState(null);
  const [filter, setFilter]   = useState('ALL');   // ALL | OPEN | CLOSED | UPCOMING
  const [detail, setDetail]   = useState(null);    // round being shown in detail panel

  const loadRounds = useCallback(async () => {
    setLoading(true);
    setError(null);
    try {
      const data = await getAllFundingRounds();
      setRounds(Array.isArray(data) ? data : []);
    } catch (err) {
      setError(err.message);
      // Use demo data so dashboard is still useful
      setRounds(DEMO_ROUNDS);
    } finally {
      setLoading(false);
    }
  }, []);

  useEffect(() => { loadRounds(); }, [loadRounds]);

  const activeRound = rounds.find(r => roundStatus(r) === 'OPEN');

  const displayed = filter === 'ALL'
    ? rounds
    : rounds.filter(r => roundStatus(r) === filter);

  const stats = {
    total:    rounds.length,
    open:     rounds.filter(r => roundStatus(r) === 'OPEN').length,
    closed:   rounds.filter(r => roundStatus(r) === 'CLOSED').length,
    upcoming: rounds.filter(r => roundStatus(r) === 'UPCOMING').length,
  };

  return (
    <div className="frd-wrap">
      {/* ── Hero banner ── */}
      <div className="frd-hero">
        <div className="frd-hero__content">
          <div className="frd-hero__eyebrow">Set-Aside Program</div>
          <div className="frd-hero__title">Funding Rounds &amp; Reservations</div>
          <div className="frd-hero__sub">
            All funding rounds are listed below — current, upcoming, and historical. During an open
            round, eligible members can initiate new reservations.
          </div>
          {activeRound
            ? <div className="frd-hero__badge frd-hero__badge--open">Round {activeRound.fiscalYear} is Open</div>
            : <div className="frd-hero__badge frd-hero__badge--none">No Active Round Right Now</div>
          }
        </div>
        <div className="frd-hero__action">
          <button
            className="frd-hero__cta"
            onClick={() => activeRound && onStartReservation(activeRound)}
            disabled={!activeRound}
            title={activeRound ? 'Start a new reservation' : 'No active funding round'}
          >
            ✦ Initiate Reservation
          </button>
        </div>
      </div>

      {/* ── Stats ── */}
      <div className="frd-stats">
        <div className="frd-stat">
          <div className="frd-stat__icon frd-stat__icon--primary">🏦</div>
          <div>
            <div className="frd-stat__label">Total Rounds</div>
            <div className="frd-stat__value">{stats.total}</div>
          </div>
        </div>
        <div className="frd-stat">
          <div className="frd-stat__icon frd-stat__icon--success">✅</div>
          <div>
            <div className="frd-stat__label">Open</div>
            <div className="frd-stat__value">{stats.open}</div>
          </div>
        </div>
        <div className="frd-stat">
          <div className="frd-stat__icon frd-stat__icon--warning">🔒</div>
          <div>
            <div className="frd-stat__label">Closed</div>
            <div className="frd-stat__value">{stats.closed}</div>
          </div>
        </div>
        <div className="frd-stat">
          <div className="frd-stat__icon frd-stat__icon--info">📅</div>
          <div>
            <div className="frd-stat__label">Upcoming</div>
            <div className="frd-stat__value">{stats.upcoming}</div>
          </div>
        </div>
      </div>

      {/* ── Round grid ── */}
      <div>
        <div className="frd-section-title">
          <div>
            <h2>All Funding Rounds</h2>
            <div className="frd-section-title__sub">
              {error && <span style={{ color: 'var(--color-warning)' }}>⚠ Showing demo data — API unavailable</span>}
            </div>
          </div>
          <div style={{ display: 'flex', gap: 'var(--space-md)', alignItems: 'center' }}>
            <div className="frd-filter-bar">
              {['ALL','OPEN','UPCOMING','CLOSED'].map(f => (
                <button
                  key={f}
                  className={`frd-filter-btn${filter === f ? ' frd-filter-btn--active' : ''}`}
                  onClick={() => setFilter(f)}
                >
                  {f}
                </button>
              ))}
            </div>
            <Button size="sm" variant="secondary" onClick={loadRounds} disabled={loading}>↻ Refresh</Button>
          </div>
        </div>

        {loading ? (
          <div className="frd-rounds-grid">
            {[1,2,3].map(i => (
              <div key={i} className="frd-skeleton">
                <div className="skeleton-line" style={{ height: 14, width: '40%' }} />
                <div className="skeleton-line" style={{ height: 20, width: '75%' }} />
                <div className="skeleton-line" style={{ height: 12, width: '60%' }} />
                <div className="skeleton-line" style={{ height: 12, width: '55%' }} />
                <div className="skeleton-line" style={{ height: 8,  width: '100%', marginTop: 8 }} />
              </div>
            ))}
          </div>
        ) : displayed.length === 0 ? (
          <div className="frd-empty">
            <div className="frd-empty__icon">📭</div>
            <div className="frd-empty__title">No funding rounds found</div>
            <div className="frd-empty__sub">Try changing the filter or refreshing the page.</div>
          </div>
        ) : (
          <div className="frd-rounds-grid">
            {displayed.map(round => (
              <FundingRoundCard
                key={round.id}
                round={round}
                onViewDetails={setDetail}
                onNewReservation={onStartReservation}
              />
            ))}
          </div>
        )}
      </div>

      {/* ── Detail modal ── */}
      {detail && (
        <ReservationDetailPanel
          round={detail}
          onClose={() => setDetail(null)}
          onNewReservation={(r) => { setDetail(null); onStartReservation(r); }}
        />
      )}
    </div>
  );
}

FundingRoundDashboard.propTypes = {
  onStartReservation: PropTypes.func.isRequired,
};

// ─── Demo data (fallback when API is unavailable) ──────────────────────────────
const DEMO_ROUNDS = [
  {
    id: 1,
    fiscalYear: 2025,
    name: 'FY 2025 Set-Aside Program',
    openDate:  new Date(Date.now() - 10 * 86400000).toISOString(),
    closeDate: new Date(Date.now() + 60 * 86400000).toISOString(),
    totalBudget: 5_000_000,
    totalAllocated: 1_200_000,
    reservationCount: 4,
    status: 'OPEN',
  },
  {
    id: 2,
    fiscalYear: 2024,
    name: 'FY 2024 Set-Aside Program',
    openDate:  '2024-01-15',
    closeDate: '2024-06-30',
    totalBudget: 4_500_000,
    totalAllocated: 4_500_000,
    reservationCount: 11,
    status: 'CLOSED',
  },
  {
    id: 3,
    fiscalYear: 2023,
    name: 'FY 2023 Set-Aside Program',
    openDate:  '2023-01-10',
    closeDate: '2023-07-15',
    totalBudget: 3_800_000,
    totalAllocated: 3_620_000,
    reservationCount: 9,
    status: 'CLOSED',
  },
  {
    id: 4,
    fiscalYear: 2026,
    name: 'FY 2026 Set-Aside Program',
    openDate:  new Date(Date.now() + 90 * 86400000).toISOString(),
    closeDate: new Date(Date.now() + 270 * 86400000).toISOString(),
    totalBudget: 6_000_000,
    totalAllocated: 0,
    reservationCount: 0,
    status: 'UPCOMING',
  },
];
