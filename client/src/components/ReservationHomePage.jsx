import { useState, useEffect, useCallback } from 'react';
import PropTypes from 'prop-types';
import { getReservationById, submitReservation, parseReservationNotes } from '../services/reservationService';
import './ReservationHomePage.css';

const fmt = val => {
  const n = parseFloat(String(val ?? '').replace(/[^0-9.]/g, ''));
  return isNaN(n) ? '—' : new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(n);
};

export default function ReservationHomePage({
  reservationId,
  onSubmitSuccess,
  onNavigateToStep
}) {
  const [reservation, setReservation] = useState(null);
  const [loading,     setLoading]     = useState(true);
  const [error,       setError]       = useState(null);
  const [submitting,  setSubmitting]  = useState(false);
  // eslint-disable-next-line no-unused-vars
  const [submitError, setSubmitError] = useState(null);

  const notes = parseReservationNotes(reservation?.notes);

  const load = useCallback(async () => {
    if (!reservationId) { setLoading(false); return; }
    setLoading(true);
    setError(null);
    try {
      const data = await getReservationById(reservationId);
      setReservation(data);
    } catch {
      setError('Failed to load reservation details.');
    } finally {
      setLoading(false);
    }
  }, [reservationId]);

  useEffect(() => { load(); }, [load]);

  async function handleSubmit() {
    if (!reservationId) return;
    setSubmitting(true);
    setSubmitError(null);
    try {
      await submitReservation(reservationId);
      setReservation(prev => prev ? { ...prev, status: 'SUBMITTED' } : prev);
      onSubmitSuccess?.();
    } catch (err) {
      setSubmitError(err.message || 'Failed to submit reservation.');
    } finally {
      setSubmitting(false);
    }
  }

  if (loading) return <div className="rh-page"><div className="rh-center"><div className="rh-spinner" /></div></div>;
  if (error) return <div className="rh-page"><div className="rh-center rh-error"><p>{error}</p></div></div>;

  const isSubmitted = reservation?.status !== 'DRAFT';

  const checks = {
    init: !!reservation,
    contacts: !!notes.contactFirstName,
    site: !!notes.projectAddress,
    homeowner: !!notes.homeownerName,
    eligibility: !!notes.subsidyType,
    timeline: !!notes.expectedStartDate,
    income: !!notes.totalDevelopmentCost
  };

  return (
    <div className="rh-page">
      <div className="rh-container">
        <h2 className="rh-section-title">Reservation Summary</h2>
        <div className="rh-summary-tiles">
          <div className="rh-tile">
            <div className="rh-tile__label">Grant Requested:</div>
            <div className="rh-tile__value">{fmt(reservation?.totalAmount)}</div>
          </div>
          <div className="rh-tile">
            <div className="rh-tile__label">Status:</div>
            <div className="rh-tile__value">{reservation?.status === 'DRAFT' ? 'Reservation Request Pending' : reservation?.status}</div>
          </div>
          <div className="rh-tile">
            <div className="rh-tile__label">Withdrawal Requested (Y/N):</div>
            <div className="rh-tile__value">N</div>
          </div>
          <div className="rh-tile">
            <div className="rh-tile__label">Set-Aside Round:</div>
            <div className="rh-tile__value">{reservation?.fundingRoundName || '2025N_HomeStart'}</div>
          </div>
          <div className="rh-tile">
            <div className="rh-tile__label">Member Name:</div>
            <div className="rh-tile__value">{reservation?.institutionName}</div>
          </div>
          <div className="rh-tile">
            <div className="rh-tile__label">Project Name:</div>
            <div className="rh-tile__value">{reservation?.projectName || notes.projectName || '—'}</div>
          </div>
          <div className="rh-tile">
            <div className="rh-tile__label">Homeowner(s):</div>
            <div className="rh-tile__value">{notes.homeownerName || '—'}</div>
          </div>
        </div>

        <h2 className="rh-section-title rh-mt">Progress Checklist</h2>
        <table className="rh-checklist">
          <thead>
            <tr>
              <th>Description</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>Reservation Initiation Information</td>
              <td>{checks.init ? <span className="rh-check">✔</span> : <span className="rh-cross">✘</span>}</td>
              <td><button className="rh-link-btn" onClick={() => onNavigateToStep(1)}>Edit</button></td>
            </tr>
            <tr>
              <td>Additional Member Contacts</td>
              <td>{checks.contacts ? <span className="rh-check">✔</span> : <span className="rh-cross">✘</span>}</td>
              <td><button className="rh-link-btn" onClick={() => onNavigateToStep(2)}>Edit</button></td>
            </tr>
            <tr>
              <td>Site Selection</td>
              <td>{checks.site ? <span className="rh-check">✔</span> : <span className="rh-cross">✘</span>}</td>
              <td><button className="rh-link-btn" onClick={() => onNavigateToStep(1)}>Edit</button></td>
            </tr>
            <tr>
              <td>Homeowner Selection</td>
              <td>{checks.homeowner ? <span className="rh-check">✔</span> : <span className="rh-cross">✘</span>}</td>
              <td><button className="rh-link-btn" onClick={() => onNavigateToStep(2)}>Edit</button></td>
            </tr>
            <tr>
              <td>Eligibility</td>
              <td>{checks.eligibility ? <span className="rh-check">✔</span> : <span className="rh-cross">✘</span>}</td>
              <td><button className="rh-link-btn" onClick={() => onNavigateToStep(2)}>Edit</button></td>
            </tr>
            <tr>
              <td>Request Timeline</td>
              <td>{checks.timeline ? <span className="rh-check">✔</span> : <span className="rh-cross">✘</span>}</td>
              <td><button className="rh-link-btn" onClick={() => onNavigateToStep(2)}>Edit</button></td>
            </tr>
            <tr>
              <td>Household Income</td>
              <td>{checks.income ? <span className="rh-check">✔</span> : <span className="rh-cross">✘</span>}</td>
              <td><button className="rh-link-btn" onClick={() => onNavigateToStep(2)}>Edit</button></td>
            </tr>
          </tbody>
        </table>

        <div className="rh-reminder">
           <span className="rh-reminder__icon">✔</span>
           <p><strong>Reminder:</strong> All items must show green checkmarks before the <strong>Submit</strong> button becomes active. You can revisit any incomplete sections to update or correct information.</p>
        </div>

        <div className="rh-actions">
          <button className="rh-btn rh-btn--gray" onClick={() => onNavigateToStep('my-reservations')}>Back</button>
          <div className="rh-actions-right">
             <button className="rh-btn rh-btn--gray">Save Draft</button>
             <button 
              className="rh-btn rh-btn--blue" 
              disabled={isSubmitted || !Object.values(checks).every(Boolean)} 
              onClick={handleSubmit}
             >
               {submitting ? 'Submitting...' : 'Submit Reservation'}
             </button>
          </div>
        </div>
      </div>
    </div>
  );
}

ReservationHomePage.propTypes = {
  reservationId: PropTypes.number,
  onSubmitSuccess: PropTypes.func,
  onNavigateToStep: PropTypes.func,
};
