import React from 'react';
import './ReservationReviewPage.css';

export default function ReservationReviewPage({ step1Data, step2Data, onBack, onInitiate, loading }) {
  return (
    <div className="rrp-wrapper">
      {/* Header */}
      <div className="rrp-header">
        <div className="rrp-progress">
          <div className="rrp-step done"><span>1</span><p>Member &amp; Project</p></div>
          <div className="rrp-line done" />
          <div className="rrp-step done"><span>2</span><p>Financial &amp; Contact</p></div>
          <div className="rrp-line active" />
          <div className="rrp-step active"><span>3</span><p>Review &amp; Initiate</p></div>
        </div>
        <h1 className="rrp-title">Review Your Reservation</h1>
        <p className="rrp-subtitle">Please review all information before initiating your reservation.</p>
      </div>

      <div className="rrp-body">
        {/* Section 1 — Member & Project */}
        <div className="rrp-card">
          <div className="rrp-card-header">
            <span className="rrp-card-icon">🏦</span>
            <h2>Member &amp; Project Information</h2>
            <span className="rrp-badge">Screen 1</span>
          </div>
          <div className="rrp-grid">
            <div className="rrp-field">
              <label>Member Number</label>
              <span>{step1Data?.memberNumber || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Institution Name</label>
              <span>{step1Data?.institutionName || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Member Type</label>
              <span>{step1Data?.memberType || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Member Address</label>
              <span>{step1Data?.memberStreet ? `${step1Data.memberStreet}, ${step1Data.memberCity}, ${step1Data.memberState} ${step1Data.memberZip}` : '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Project Name</label>
              <span>{step1Data?.projectName || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Project Location</label>
              <span>{step1Data?.projectCity ? `${step1Data.projectCity}, ${step1Data.projectState} ${step1Data.projectZip}` : '—'}</span>
            </div>
            <div className="rrp-field rrp-field--full">
              <label>Project Description</label>
              <span>{step1Data?.projectDescription || '—'}</span>
            </div>
          </div>
        </div>

        {/* Section 2 — Financial & Contact */}
        <div className="rrp-card">
          <div className="rrp-card-header">
            <span className="rrp-card-icon">💰</span>
            <h2>Financial, Sponsor &amp; Contact</h2>
            <span className="rrp-badge">Screen 2</span>
          </div>
          <div className="rrp-grid">
            <div className="rrp-field">
              <label>AHP Subsidy Requested</label>
              <span>{step2Data?.ahpSubsidyRequested ? `$${Number(step2Data.ahpSubsidyRequested).toLocaleString()}` : '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Total Development Cost</label>
              <span>{step2Data?.totalDevelopmentCost ? `$${Number(step2Data.totalDevelopmentCost).toLocaleString()}` : '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Subsidy Type</label>
              <span>{step2Data?.subsidyType || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Total Units</label>
              <span>{step2Data?.totalUnits || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Affordable Units</label>
              <span>{step2Data?.affordableUnits || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>AMI Target</label>
              <span>{step2Data?.amiTarget ? `${step2Data.amiTarget}%` : '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Sponsor / Organization</label>
              <span>{step2Data?.sponsorName || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Sponsor Type</label>
              <span>{step2Data?.sponsorType || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>EIN / Tax ID</label>
              <span>{step2Data?.ein || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Primary Contact</label>
              <span>{step2Data?.contactFirstName ? `${step2Data.contactFirstName} ${step2Data.contactLastName}` : '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Contact Email</label>
              <span>{step2Data?.primaryContactEmail || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Contact Phone</label>
              <span>{step2Data?.contactPhone || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Construction Type</label>
              <span>{step2Data?.constructionType || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>Start Date</label>
              <span>{step2Data?.startDate || '—'}</span>
            </div>
            <div className="rrp-field">
              <label>End Date</label>
              <span>{step2Data?.endDate || '—'}</span>
            </div>
            {step2Data?.notes && (
              <div className="rrp-field rrp-field--full">
                <label>Notes</label>
                <span>{step2Data.notes}</span>
              </div>
            )}
          </div>
        </div>
      </div>

      {/* Actions */}
      <div className="rrp-actions">
        <button className="rrp-btn rrp-btn--ghost" onClick={onBack} disabled={loading}>
          ← Back
        </button>
        <button className="rrp-btn rrp-btn--primary" onClick={onInitiate} disabled={loading}>
          {loading ? (
            <><span className="rrp-spinner" /> Initiating...</>
          ) : (
            <>🚀 Initiate Reservation</>
          )}
        </button>
      </div>
    </div>
  );
}
