import React from 'react';
import './ReservationConfirmModal.css';

export default function ReservationConfirmModal({ projectName, onConfirm, onCancel, loading, error }) {
  return (
    <div className="rcm-overlay" onClick={onCancel}>
      <div className="rcm-modal" onClick={e => e.stopPropagation()}>
        <div className="rcm-icon">🚀</div>
        <h3 className="rcm-title">Initiate Reservation?</h3>
        <p className="rcm-body">
          You are about to initiate the reservation for{' '}
          <strong>{projectName || 'this project'}</strong>.
          This will save all entered data to the database.
        </p>
        {error && <div className="rcm-error">⚠️ {error}</div>}
        <div className="rcm-actions">
          <button className="rcm-btn-cancel" onClick={onCancel} disabled={loading}>Cancel</button>
          <button className="rcm-btn-confirm" onClick={onConfirm} disabled={loading}>
            {loading ? <span className="rcm-spinner" /> : null}
            {loading ? 'Saving…' : 'Yes, Initiate'}
          </button>
        </div>
      </div>
    </div>
  );
}
