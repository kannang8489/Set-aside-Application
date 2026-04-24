import { useState, useEffect, useCallback } from 'react';
import {
  getApplicationsByMember,
  createApplication,
  submitApplication,
  deleteApplication,
} from '../services/applicationService';
import { parseReservationNotes } from '../services/reservationService';
import { useAppState } from '../context/index.js';
import { Button } from './atoms/index.js';
import './ApplicationDashboard.css';

// ─── New Application Modal ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
function NewApplicationModal({ onClose, onSubmit }) {
  const [form, setForm] = useState({
    institutionName:    '',
    totalAmount:        '',
    setAsidePercentage: '',
    fiscalYear:         new Date().getFullYear(),
  });
  const [loading, setLoading] = useState(false);
  const [error,   setError]   = useState('');

  const set = (key) => (e) => setForm((f) => ({ ...f, [key]: e.target.value }));

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    if (!form.institutionName.trim()) { setError('Institution name is required.'); return; }
    if (isNaN(form.totalAmount) || Number(form.totalAmount) <= 0) { setError('Enter a valid amount.'); return; }
    if (isNaN(form.setAsidePercentage) || Number(form.setAsidePercentage) <= 0) { setError('Enter a valid percentage.'); return; }
    setLoading(true);
    try {
      await onSubmit({
        institutionName:    form.institutionName.trim(),
        totalAmount:        Number(form.totalAmount),
        setAsidePercentage: Number(form.setAsidePercentage),
        fiscalYear:         Number(form.fiscalYear),
      });
      onClose();
    } catch (err) {
      setError(err.message || 'Failed to create application.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="modal-overlay" onClick={(e) => e.target === e.currentTarget && onClose()}>
      <div className="modal">
        <div className="modal__header">
          <h3 className="modal__title">New Set-Aside Application</h3>
          <button className="modal__close" onClick={onClose}>&times;</button>
        </div>

        {error && (
          <div style={{ background: 'var(--color-danger-subtle)', border: '1px solid var(--color-danger)',
            borderRadius: 'var(--radius-md)', padding: 'var(--space-sm) var(--space-md)',
            color: 'var(--color-danger)', fontSize: 'var(--font-size-sm)', marginBottom: 'var(--space-md)' }}>
            ⚠ {error}
          </div>
        )}

        <form className="modal__form" onSubmit={handleSubmit}>
          <div className="field">
            <label className="field__label">Institution Name <span className="field__required">*</span></label>
            <input className="field__input" type="text" value={form.institutionName}
              onChange={set('institutionName')} placeholder="e.g. First National Bank" required />
          </div>

          <div className="modal__form-row">
            <div className="field">
              <label className="field__label">Total Amount ($) <span className="field__required">*</span></label>
              <input className="field__input" type="number" value={form.totalAmount}
                onChange={set('totalAmount')} placeholder="e.g. 500000" min="1" required />
            </div>
            <div className="field">
              <label className="field__label">Set-Aside % <span className="field__required">*</span></label>
              <input className="field__input" type="number" value={form.setAsidePercentage}
                onChange={set('setAsidePercentage')} placeholder="e.g. 10" min="1" max="100" required />
            </div>
          </div>

          <div className="field">
            <label className="field__label">Fiscal Year</label>
            <input className="field__input" type="number" value={form.fiscalYear}
              onChange={set('fiscalYear')} min="2020" max="2099" />
          </div>

          <div className="modal__footer">
            <Button variant="secondary" size="sm" onClick={onClose} type="button">Cancel</Button>
            <Button variant="primary" size="sm" type="submit" disabled={loading}>
              {loading ? 'Creating…' : 'Create Draft'}
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
}

// ─── Main Dashboard ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
export default function ApplicationDashboard({ onViewReservation }) {
  const { user }              = useAppState();
  const [apps, setApps]       = useState([]);
  const [loading, setLoading] = useState(true);
  const [error,   setError]   = useState(null);
  const [showModal, setModal] = useState(false);
  const [actionId, setActionId] = useState(null);

  const loadApps = useCallback(async () => {
    if (!user) return;
    setLoading(true);
    try {
      const data = await getApplicationsByMember(user.username);
      setApps(data ?? []);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, [user]);

  useEffect(() => { loadApps(); }, [loadApps]);

  const handleCreate = useCallback(async (payload) => {
    await createApplication({ memberId: user.username, ...payload });
    await loadApps();
  }, [user, loadApps]);

  const handleSubmit = useCallback(async (id) => {
    setActionId(id);
    try {
      await submitApplication(id);
      await loadApps();
    } catch (err) {
      alert(err.message);
    } finally {
      setActionId(null);
    }
  }, [loadApps]);

  const handleDelete = useCallback(async (id) => {
    if (!window.confirm('Delete this draft application?')) return;
    setActionId(id);
    try {
      await deleteApplication(id);
      await loadApps();
    } catch (err) {
      alert(err.message);
    } finally {
      setActionId(null);
    }
  }, [loadApps]);

  // ─ Stat calculations ──
  const total     = apps.length;
  const drafts    = apps.filter(a => a.status === 'DRAFT').length;
  const submitted = apps.filter(a => a.status === 'SUBMITTED').length;
  const approved  = apps.filter(a => a.status === 'APPROVED').length;
  const totalAmt  = apps.reduce((s, a) => s + (a.totalAmount ?? 0), 0);

  return (
    <div className="dashboard-view">
      {/* ── Stats row ── */}
      <div className="stats-grid">
        <div className="stat-card">
          <div className="stat-card__icon stat-card__icon--primary">📋</div>
          <div className="stat-card__body">
            <div className="stat-card__label">Total Applications</div>
            <div className="stat-card__value">{total}</div>
            <div className="stat-card__delta">All time</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-card__icon stat-card__icon--warning">✏️</div>
          <div className="stat-card__body">
            <div className="stat-card__label">Drafts</div>
            <div className="stat-card__value">{drafts}</div>
            <div className="stat-card__delta">Pending submission</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-card__icon stat-card__icon--info">📤</div>
          <div className="stat-card__body">
            <div className="stat-card__label">Submitted</div>
            <div className="stat-card__value">{submitted}</div>
            <div className="stat-card__delta">Under review</div>
          </div>
        </div>
        <div className="stat-card">
          <div className="stat-card__icon stat-card__icon--success">💵</div>
          <div className="stat-card__body">
            <div className="stat-card__label">Total Amount</div>
            <div className="stat-card__value">
              ${totalAmt >= 1_000_000
                ? (totalAmt / 1_000_000).toFixed(1) + 'M'
                : totalAmt >= 1_000
                ? (totalAmt / 1_000).toFixed(0) + 'K'
                : totalAmt.toLocaleString()}
            </div>
            <div className="stat-card__delta">{approved} approved</div>
          </div>
        </div>
      </div>

      {/* ── Applications table panel ── */}
      <div className="panel">
        <div className="panel__header">
          <div>
            <div className="panel__title">Set-Aside Applications</div>
            <div className="panel__subtitle">
              Showing {total} application{total !== 1 ? 's' : ''} for {user?.username}
            </div>
          </div>
          <div style={{ display: 'flex', gap: 'var(--space-sm)' }}>
            <Button size="sm" variant="secondary" onClick={loadApps} disabled={loading}>
              ↻ Refresh
            </Button>
            <Button size="sm" onClick={() => setModal(true)}>
              + New Draft
            </Button>
          </div>
        </div>

        <div className="panel__body--table">
          {error && (
            <div style={{ padding: 'var(--space-md) var(--space-xl)',
              color: 'var(--color-danger)', fontSize: 'var(--font-size-sm)' }}>
              ⚠ {error}
            </div>
          )}

          {loading ? (
            <div className="data-table__empty">
              <div className="data-table__empty-icon">⏳</div>
              <div className="data-table__empty-text">Loading applications…</div>
            </div>
          ) : apps.length === 0 ? (
            <div className="data-table__empty">
              <div className="data-table__empty-icon">📫</div>
              <div className="data-table__empty-text">
                No applications yet. Click <strong>+ New Draft</strong> to create your first one.
              </div>
            </div>
          ) : (
            <div style={{ overflowX: 'auto' }}>
              <table className="data-table">
                <thead>
                  <tr>
                    <th>ID</th>
                    <th>Institution</th>
                    <th>Fiscal Year</th>
                    <th>Total Amount</th>
                    <th>Set-Aside %</th>
                    <th>Status</th>
                    <th>Notes</th>
                    <th>Actions</th>
                  </tr>
                </thead>
                <tbody>
                  {apps.map((app) => (
                    <tr key={app.id}>
                      <td style={{ color: 'var(--color-text-muted)', fontFamily: 'monospace' }}>
                        #{app.id}
                      </td>
                      <td style={{ fontWeight: 'var(--font-weight-medium)', color: 'var(--color-text-primary)' }}>
                        {app.institutionName ?? '—'}
                      </td>
                      <td>{app.fiscalYear}</td>
                      <td style={{ fontWeight: 'var(--font-weight-semibold)' }}>
                        ${(app.totalAmount ?? 0).toLocaleString()}
                      </td>
                      <td>{app.setAsidePercentage ?? '—'}%</td>
                      <td>
                        <span className={`badge badge--${app.status.toLowerCase()}`}>
                          {app.status}
                        </span>
                      </td>
                      <td style={{ maxWidth: '200px', overflow: 'hidden', textOverflow: 'ellipsis', whiteSpace: 'nowrap', fontSize: 'var(--font-size-xs)', color: 'var(--color-text-muted)' }}>
                        {app.projectName || parseReservationNotes(app.notes).projectName || app.notes || '—'}
                      </td>
                      <td>
                        <div style={{ display: 'flex', gap: 'var(--space-xs)' }}>
                          <Button
                            size="sm"
                            variant="secondary"
                            onClick={() => onViewReservation?.(app.id)}
                          >
                            View
                          </Button>
                          {app.status === 'DRAFT' && (
                            <>
                              <Button
                                size="sm"
                                variant="primary"
                                onClick={() => handleSubmit(app.id)}
                                disabled={actionId === app.id}
                              >
                                {actionId === app.id ? '…' : 'Submit'}
                              </Button>
                              <Button
                                size="sm"
                                variant="danger"
                                onClick={() => handleDelete(app.id)}
                                disabled={actionId === app.id}
                              >
                                Delete
                              </Button>
                            </>
                          )}
                          {app.status !== 'DRAFT' && (
                            <span style={{ fontSize: 'var(--font-size-xs)', color: 'var(--color-text-dim)' }}>
                              —
                            </span>
                          )}
                        </div>
                      </td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          )}
        </div>
      </div>

      {/* ── Modal ── */}
      {showModal && (
        <NewApplicationModal
          onClose={() => setModal(false)}
          onSubmit={handleCreate}
        />
      )}
    </div>
  );
}
