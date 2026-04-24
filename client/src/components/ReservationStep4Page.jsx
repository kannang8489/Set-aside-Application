import { useState } from 'react';
import './ReservationStep4Page.css';

const REQUIRED_DOCS = [
  { key: 'incomeVerification',  label: 'Income Verification', description: 'Recent pay stubs (last 3 months), W-2, or benefit award letters', required: true  },
  { key: 'taxReturns',          label: 'Tax Returns',         description: 'Federal tax returns for the past 2 years',                       required: true  },
  { key: 'bankStatements',      label: 'Bank Statements',     description: 'Last 3 months of all checking/savings account statements',        required: true  },
  { key: 'photoId',             label: 'Government-Issued Photo ID', description: 'Driver\'s license, passport, or state ID',                 required: true  },
  { key: 'socialSecurity',      label: 'Social Security Card / ITIN', description: 'For all adult household members',                         required: true  },
  { key: 'proofOfAddress',      label: 'Proof of Current Address', description: 'Utility bill or lease agreement (within last 60 days)',       required: false },
  { key: 'birthCertificates',   label: 'Birth Certificates',  description: 'For all minor household members',                                 required: false },
  { key: 'divorceDecree',       label: 'Divorce Decree / Legal Separation', description: 'If applicable',                                      required: false },
  { key: 'creditAuthorization', label: 'Credit Authorization Form', description: 'Signed consent for credit check',                           required: true  },
  { key: 'selfCertification',   label: 'Income Self-Certification', description: 'Signed self-certification of income and household size',     required: true  },
];

const EMPTY_STATUS = REQUIRED_DOCS.reduce((acc, d) => ({ ...acc, [d.key]: 'pending' }), {});

const DOC_STATUSES = [
  { value: 'pending',   label: '⏳ Pending',    cls: 'ds-pending'   },
  { value: 'uploaded',  label: '✅ Uploaded',   cls: 'ds-uploaded'  },
  { value: 'waived',    label: '⊘ Waived',     cls: 'ds-waived'    },
  { value: 'na',        label: 'N/A',           cls: 'ds-na'        },
];

export default function ReservationStep4Page({ onSave, onBack, savedData }) {
  const [docStatus, setDocStatus] = useState(savedData?.docStatus ?? EMPTY_STATUS);
  const [uploadNotes, setUploadNotes] = useState(savedData?.uploadNotes ?? '');
  const [submissionMethod, setSubmissionMethod] = useState(savedData?.submissionMethod ?? 'electronic');
  const [saving, setSaving] = useState(false);
  const [error,  setError]  = useState(null);

  const requiredMissing = REQUIRED_DOCS
    .filter(d => d.required && docStatus[d.key] === 'pending')
    .map(d => d.label);

  function handleStatusChange(key, value) {
    setDocStatus(prev => ({ ...prev, [key]: value }));
    setError(null);
  }

  async function handleSubmit(e) {
    e.preventDefault();
    if (requiredMissing.length > 0) {
      setError(`Please mark all required documents. Missing: ${requiredMissing.slice(0, 3).join(', ')}${requiredMissing.length > 3 ? '…' : ''}`);
      return;
    }
    setSaving(true);
    try { await onSave({ docStatus, uploadNotes, submissionMethod }); }
    finally { setSaving(false); }
  }

  const uploaded  = Object.values(docStatus).filter(v => v === 'uploaded').length;
  const total     = REQUIRED_DOCS.length;
  const pct       = Math.round((uploaded / total) * 100);

  return (
    <div className="s4-page">
      <form className="s4-form" onSubmit={handleSubmit} noValidate>

        {/* ── Progress summary ── */}
        <div className="s4-card s4-card--summary">
          <div className="s4-summary-row">
            <div className="s4-summary-stat">
              <span className="s4-summary-num">{uploaded}</span>
              <span className="s4-summary-lbl">Uploaded</span>
            </div>
            <div className="s4-summary-stat">
              <span className="s4-summary-num">{total - uploaded}</span>
              <span className="s4-summary-lbl">Remaining</span>
            </div>
            <div className="s4-summary-stat">
              <span className="s4-summary-num">{pct}%</span>
              <span className="s4-summary-lbl">Complete</span>
            </div>
          </div>
          <div className="s4-progress-bar">
            <div className="s4-progress-fill" style={{ width: `${pct}%` }} />
          </div>
        </div>

        {/* ── Document checklist ── */}
        <div className="s4-card">
          <div className="s4-card__header">
            <div className="s4-card__icon">📁</div>
            <div>
              <h2 className="s4-card__title">Required Documents Checklist</h2>
              <p className="s4-card__subtitle">Mark the status for each document. Required items must be Uploaded or Waived.</p>
            </div>
          </div>

          <div className="s4-doc-list">
            {REQUIRED_DOCS.map(doc => {
              const status = docStatus[doc.key];
              const meta   = DOC_STATUSES.find(s => s.value === status) ?? DOC_STATUSES[0];
              return (
                <div key={doc.key} className={`s4-doc-row ${meta.cls}`}>
                  <div className="s4-doc-info">
                    <div className="s4-doc-label">
                      {doc.label}
                      {doc.required && <span className="s4-doc-required">Required</span>}
                    </div>
                    <div className="s4-doc-desc">{doc.description}</div>
                  </div>
                  <div className="s4-doc-controls">
                    <select
                      className={`s4-doc-select ${meta.cls}`}
                      value={status}
                      onChange={ev => handleStatusChange(doc.key, ev.target.value)}
                    >
                      {DOC_STATUSES.map(s => (
                        <option key={s.value} value={s.value}>{s.label}</option>
                      ))}
                    </select>
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        {/* ── Submission method ── */}
        <div className="s4-card">
          <div className="s4-card__header">
            <div className="s4-card__icon">📬</div>
            <div>
              <h2 className="s4-card__title">Document Submission Method</h2>
              <p className="s4-card__subtitle">How will you be submitting the physical documents?</p>
            </div>
          </div>

          <div className="s4-method-grid">
            {[
              { value: 'electronic', label: '💻 Electronic Upload',    desc: 'Secure online portal upload' },
              { value: 'email',      label: '📧 Email',                 desc: 'Sent to your loan officer via encrypted email' },
              { value: 'mail',       label: '✉️ Physical Mail',          desc: 'Mailed to the FHLB office' },
              { value: 'in_person',  label: '🏢 In Person',             desc: 'Delivered in person at FHLB branch' },
            ].map(m => (
              <label key={m.value} className={`s4-method-card ${submissionMethod === m.value ? 's4-method-card--active' : ''}`}>
                <input type="radio" name="submissionMethod" value={m.value}
                  checked={submissionMethod === m.value}
                  onChange={e => setSubmissionMethod(e.target.value)} />
                <div className="s4-method-label">{m.label}</div>
                <div className="s4-method-desc">{m.desc}</div>
              </label>
            ))}
          </div>

          <div className="s4-notes-field">
            <label className="s4-field__label">Additional Document Notes</label>
            <textarea className="s4-textarea" value={uploadNotes}
              onChange={e => setUploadNotes(e.target.value)}
              placeholder="Any notes about document submission, timing, or special circumstances…"
              rows={3} maxLength={600} />
            <span className="s4-char-count">{uploadNotes.length}/600</span>
          </div>
        </div>

        {error && <div className="s4-error-banner">⚠️ {error}</div>}

        {/* ── Actions ── */}
        <div className="s4-actions">
          <button type="button" className="s4-btn s4-btn--ghost" onClick={onBack}>
            ← Back
          </button>
          <button type="submit" className="s4-btn s4-btn--primary" disabled={saving}>
            {saving ? '⏳ Saving…' : 'Save & Continue →'}
          </button>
        </div>

      </form>
    </div>
  );
}
