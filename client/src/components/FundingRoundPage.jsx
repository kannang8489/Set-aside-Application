import { useState, useEffect } from 'react';
import PropTypes from 'prop-types';
import { Button } from './atoms/index.js';
import {
  getAllFundingRounds,
  getReservationsByFundingRound,
} from '../services/reservationService.js';
import './FundingRoundPage.css';

function fmtDate(d) {
  if (!d) return '—';
  return new Date(d).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric' });
}

function fmtCurrency(n) {
  if (n == null || n === '') return '—';
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(n);
}

function resolveStatus(round) {
  if (!round) return 'UNKNOWN';
  const now   = Date.now();
  const open  = round.openDate  ? new Date(round.openDate).getTime()  : null;
  const close = round.closeDate ? new Date(round.closeDate).getTime() : null;
  if (round.status === 'CANCELLED') return 'CANCELLED';
  if (open  && now < open)  return 'UPCOMING';
  if (close && now > close) return 'CLOSED';
  if (open  && close)       return 'OPEN';
  return round.status ?? 'UNKNOWN';
}

const ROUND_STATUS_META = {
  OPEN:      { label: 'Open',      cls: 'frp-badge frp-badge--open',      pulse: true  },
  CLOSED:    { label: 'Closed',    cls: 'frp-badge frp-badge--closed',    pulse: false },
  UPCOMING:  { label: 'Upcoming',  cls: 'frp-badge frp-badge--upcoming',  pulse: false },
  CANCELLED: { label: 'Cancelled', cls: 'frp-badge frp-badge--cancelled', pulse: false },
  UNKNOWN:   { label: 'Unknown',   cls: 'frp-badge frp-badge--closed',    pulse: false },
};

const RES_STATUS_META = {
  DRAFT:        { cls: 'frp-res-badge frp-res-badge--draft',     label: 'Draft'      },
  SUBMITTED:    { cls: 'frp-res-badge frp-res-badge--submitted', label: 'Submitted'  },
  UNDER_REVIEW: { cls: 'frp-res-badge frp-res-badge--review',    label: 'In Review'  },
  APPROVED:     { cls: 'frp-res-badge frp-res-badge--approved',  label: 'Approved'   },
  REJECTED:     { cls: 'frp-res-badge frp-res-badge--rejected',  label: 'Rejected'   },
  WITHDRAWN:    { cls: 'frp-res-badge frp-res-badge--closed',    label: 'Withdrawn'  },
};

function RoundStatusBadge({ status }) {
  const meta = ROUND_STATUS_META[status] ?? ROUND_STATUS_META.UNKNOWN;
  return <span className={meta.cls}>{meta.pulse && <span className="frp-badge__dot" />}{meta.label}</span>;
}

function ResBadge({ status }) {
  const key  = (status ?? 'DRAFT').toUpperCase();
  const meta = RES_STATUS_META[key] ?? RES_STATUS_META.DRAFT;
  return <span className={meta.cls}>{meta.label}</span>;
}

function BudgetProgressBar({ totalBudget, totalAllocated }) {
  const pct = totalBudget > 0 ? Math.min(100, Math.round((totalAllocated / totalBudget) * 100)) : 0;
  const remaining = (totalBudget ?? 0) - (totalAllocated ?? 0);
  return (
    <div className="frp-progress">
      <div className="frp-progress__labels"><span>Allocated: <strong>{fmtCurrency(totalAllocated)}</strong></span><span>Remaining: <strong>{fmtCurrency(remaining)}</strong></span></div>
      <div className="frp-progress__track"><div className={`frp-progress__fill${pct >= 100 ? ' frp-progress__fill--full' : ''}`} style={{ width: `${pct}%` }} /></div>
    </div>
  );
}

function RoundDetailCard({ round, onInitiateNew, onViewMyReservations }) {
  const status = resolveStatus(round);
  return (
    <div className="frp-compact-detail">
      <div className="frp-compact-detail__row">
        <div className="frp-compact-detail__cell">
          <div className="frp-compact-detail__label">Status</div>
          <div className="frp-compact-detail__value">
            <RoundStatusBadge status={status} />
          </div>
        </div>
        <div className="frp-compact-detail__cell">
          <div className="frp-compact-detail__label">Open Date</div>
          <div className="frp-compact-detail__value">{fmtDate(round.openDate)}</div>
        </div>
        <div className="frp-compact-detail__cell">
          <div className="frp-compact-detail__label">Close Date</div>
          <div className="frp-compact-detail__value">{fmtDate(round.closeDate)}</div>
        </div>
        <div className="frp-compact-detail__cell">
          <div className="frp-compact-detail__label">Total Budget</div>
          <div className="frp-compact-detail__value frp-compact-detail__value--strong">
            {fmtCurrency(round.totalBudget)}
          </div>
        </div>
        <div className="frp-compact-detail__cell">
          <div className="frp-compact-detail__label">Reservations</div>
          <div className="frp-compact-detail__value">
            {round.reservationCount ?? 0}
          </div>
        </div>
        <div className="frp-compact-detail__actions">
          {status === 'OPEN' && (
            <Button size="sm" onClick={() => onInitiateNew(round)}>
              + New
            </Button>
          )}
          <Button size="sm" variant="secondary" onClick={onViewMyReservations}>
            My Reservations
          </Button>
        </div>
      </div>
      {round.totalBudget > 0 && (
        <div className="frp-compact-detail__progress">
          <BudgetProgressBar totalBudget={round.totalBudget} totalAllocated={round.totalAllocated ?? 0} />
        </div>
      )}
    </div>
  );
}

function ReservationsTable({ roundId, onViewReservation }) {
  const [rows, setRows] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const statusFilter = 'ALL';

  useEffect(() => {
    if (!roundId) return;
    let cancelled = false;
    (async () => {
      setLoading(true);
      try {
        const data = await getReservationsByFundingRound(roundId);
        if (!cancelled) { setRows(Array.isArray(data) ? data : []); setLoading(false); }
      } catch { if (!cancelled) { setRows([]); setLoading(false); } }
    })();
    return () => { cancelled = true; };
  }, [roundId]);

  const filtered = rows.filter(r => {
    const matchStatus = statusFilter === 'ALL' || (r.status ?? 'DRAFT').toUpperCase() === statusFilter;
    const q = search.toLowerCase();
    const matchSearch = !q || String(r.id).includes(q) || (r.institutionName ?? '').toLowerCase().includes(q) || (r.projectName ?? '').toLowerCase().includes(q);
    return matchStatus && matchSearch;
  });

  return (
    <div className="frp-table-section">
      <div className="frp-table-section__header">
        <div className="frp-table-section__title-wrap"><h3 className="frp-table-section__title">Reservations</h3></div>
        <div className="frp-table-section__controls">
          <div className="frp-search"><input className="frp-search__input" type="text" placeholder="Search..." value={search} onChange={e => setSearch(e.target.value)} /></div>
        </div>
      </div>
      <div className="frp-table-wrap">
        {loading ? <div className="frp-table-state">Loading...</div> : (
          <table className="frp-table">
            <thead><tr><th>ID</th><th>Institution</th><th>Project</th><th>Amount</th><th>Status</th></tr></thead>
            <tbody>
              {filtered.map(r => (
                <tr key={r.id} onClick={() => { console.log('Row clicked, reservation ID:', r.id); onViewReservation(r.id); }} style={{ cursor: 'pointer' }}>
                  <td>#{r.id}</td>
                  <td>{r.institutionName}</td>
                  <td>{r.projectName}</td>
                  <td>{fmtCurrency(r.amountRequested)}</td>
                  <td><ResBadge status={r.status} /></td>
                </tr>
              ))}
            </tbody>
          </table>
        )}
      </div>
    </div>
  );
}

export default function FundingRoundPage({ onInitiateNew, onViewReservation, onViewMyReservations }) {
  const [rounds, setRounds] = useState([]);
  const [selectedRoundId, setSelectedRoundId] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    (async () => {
      setLoading(true);
      try {
        const data = await getAllFundingRounds();
        setRounds(data);
        if (data.length > 0) setSelectedRoundId(data[0].id);
      } catch (err) {
        console.error('Failed to load funding rounds:', err);
      } finally {
        setLoading(false);
      }
    })();
  }, []);

  const selectedRound = rounds.find(r => r.id === selectedRoundId);

  return (
    <div className="frp-page">
      <div className="frp-page__header">
        <div className="frp-page__heading">
          <h1 className="frp-page__title">Funding Rounds</h1>
          <p className="frp-page__subtitle">Manage reservations and track budgets</p>
        </div>

        <div className="frp-selector-container">
          <div className="frp-selector">
            <div className="frp-selector__control-wrap">
              <select 
                className="frp-selector__select"
                value={selectedRoundId ?? ''} 
                onChange={e => setSelectedRoundId(Number(e.target.value))}
              >
                {rounds.map(r => (
                  <option key={r.id} value={r.id}>
                    FY {r.fiscalYear} - {r.name}
                  </option>
                ))}
              </select>
              <span className="frp-selector__chevron">▼</span>
            </div>
          </div>
        </div>
      </div>

      {loading ? (
        <div className="frp-table-state"><div className="frp-spinner" /> Loading...</div>
      ) : selectedRound ? (
        <div className="frp-main-content">
          <RoundDetailCard 
            round={selectedRound} 
            onInitiateNew={onInitiateNew} 
            onViewMyReservations={onViewMyReservations} 
          />
          <div className="frp-section-divider">
            <span className="frp-section-divider__label">Round Reservations</span>
          </div>
          <ReservationsTable roundId={selectedRoundId} onViewReservation={onViewReservation} />
        </div>
      ) : (
        <div className="frp-selector__hint">No funding rounds found.</div>
      )}
    </div>
  );
}

FundingRoundPage.propTypes = {
  onInitiateNew: PropTypes.func.isRequired,
  onViewReservation: PropTypes.func.isRequired,
  onViewMyReservations: PropTypes.func,
};

ReservationsTable.propTypes = {
  roundId: PropTypes.number,
  onViewReservation: PropTypes.func.isRequired,
};

RoundDetailCard.propTypes = {
  round: PropTypes.object.isRequired,
  onInitiateNew: PropTypes.func.isRequired,
  onViewMyReservations: PropTypes.func,
};

RoundStatusBadge.propTypes = {
  status: PropTypes.string.isRequired,
};

ResBadge.propTypes = {
  status: PropTypes.string,
};

BudgetProgressBar.propTypes = {
  totalBudget: PropTypes.number,
  totalAllocated: PropTypes.number,
};
