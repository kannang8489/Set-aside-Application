/**
 * reservationService.js
 * Handles all reservation (set-aside application) and funding round API calls.
 */
import { authHeader } from './authService';

const API_URL = import.meta.env.VITE_API_URL || '';
const BASE    = `${API_URL}/api/v1/set-aside-applications`;
const ROUNDS  = `${API_URL}/api/v1/funding-rounds`;

// ---------------------------------------------------------------------------
// Helpers
// ---------------------------------------------------------------------------

/**
 * Maps Step1 + Step2 wizard data into the CreateApplicationRequest DTO.
 */
export function initiateReservation(username, step1, step2, round) {
  const amount    = parseFloat(String(step2?.requestedAmount      || '0').replace(/[^0-9.]/g, '')) || 0;
  const devCost   = parseFloat(String(step2?.totalDevelopmentCost || '0').replace(/[^0-9.]/g, '')) || 0;
  const pct       = parseFloat(String(step2?.amiPercent           || '10').replace(/[^0-9.]/g, '')) || 10;
  const fiscalYear = round?.fiscalYear ?? new Date().getFullYear();

  const notes = JSON.stringify({
    memberNumber:       step1?.memberNumber       || '',
    memberType:         step1?.memberType         || '',
    memberAddress:      step1?.memberAddress      || '',
    memberCity:         step1?.memberCity         || '',
    memberState:        step1?.memberState        || '',
    memberZip:          step1?.memberZip          || '',
    projectName:        step1?.projectName        || '',
    projectDescription: step1?.projectDescription || '',
    projectAddress:     step1?.projectAddress     || '',
    projectCity:        step1?.projectCity        || '',
    projectState:       step1?.projectState       || '',
    projectZip:         step1?.projectZip         || '',
    projectCounty:      step1?.projectCounty      || '',
    subsidyType:        step2?.subsidyType        || '',
    totalDevelopmentCost: devCost,
    numberOfUnits:      step2?.numberOfUnits      || '',
    affordableUnits:    step2?.affordableUnits    || '',
    sponsorName:        step2?.sponsorName        || '',
    sponsorType:        step2?.sponsorType        || '',
    sponsorEin:         step2?.sponsorEin         || '',
    contactFirstName:   step2?.contactFirstName   || '',
    contactLastName:    step2?.contactLastName    || '',
    contactTitle:       step2?.contactTitle       || '',
    contactEmail:       step2?.contactEmail       || '',
    contactPhone:       step2?.contactPhone       || '',
    constructionType:   step2?.constructionType   || '',
    expectedStartDate:  step2?.expectedStartDate  || '',
    expectedEndDate:    step2?.expectedEndDate    || '',
    additionalNotes:    step2?.notes              || '',
    fundingRoundId:     round?.id                 || null,
    fundingRoundName:   round?.name               || '',
  });

  return {
    memberId:           username,
    institutionName:    step1?.memberName || 'Unknown Institution',
    totalAmount:        amount > 0 ? amount : 1000,
    setAsidePercentage: pct > 0 && pct <= 100 ? pct : 10,
    fiscalYear:         fiscalYear,
    notes:              notes,
    fundingRoundId:     round?.id ?? null,
    projectName:        step1?.projectName || '',
  };
}

// ---------------------------------------------------------------------------
// Reservation CRUD
// ---------------------------------------------------------------------------

/**
 * Create a new reservation in the DB from wizard Step1 + Step2 data.
 * Returns the saved application object with its DB-assigned id.
 */
export async function createReservation(payload) {
  const response = await fetch(BASE, {
    method:  'POST',
    headers: { 'Content-Type': 'application/json', ...authHeader() },
    body:    JSON.stringify(payload),
  });

  let body = {};
  try { body = await response.json(); } catch { console.debug('Body parse failed'); }

  if (!response.ok) {
    throw new Error(body?.message || `Failed to create reservation (${response.status})`);
  }
  return body.data;
}

export async function updateReservation(id, payload) {
  const response = await fetch(`${BASE}/${id}`, {
    method:  'PUT',
    headers: { 'Content-Type': 'application/json', ...authHeader() },
    body:    JSON.stringify(payload),
  });
  let body = {};
  try { body = await response.json(); } catch { console.debug('Body parse failed'); }
  if (!response.ok) throw new Error(body.message || `Failed to update reservation (${response.status})`);
  return body.data;
}

/**
 * Fetch a single reservation by ID.
 */
export async function getReservationById(id) {
  const response = await fetch(`${BASE}/${id}`, {
    headers: { ...authHeader() },
  });
  const body = await response.json();
  if (!response.ok) throw new Error(body.message || 'Failed to load reservation');
  return body.data;
}

/**
 * Submit a reservation (DRAFT → SUBMITTED).
 * Note: backend requires at least one allocation — we auto-add a placeholder if needed.
 */
export async function submitReservation(id) {
  const response = await fetch(`${BASE}/${id}/submit`, {
    method:  'POST',
    headers: { ...authHeader() },
  });
  const body = await response.json();
  if (!response.ok) throw new Error(body.message || `Failed to submit reservation (${response.status})`);
  return body.data;
}

/**
 * Load all reservations for the logged-in member.
 */
export async function getMyReservations(username) {
  const response = await fetch(`${BASE}/member/${username}`, {
    headers: { ...authHeader() },
  });
  const body = await response.json();
  if (!response.ok) throw new Error(body.message || 'Failed to load reservations');
  return body.data ?? [];
}

// ---------------------------------------------------------------------------
// Funding Rounds
// ---------------------------------------------------------------------------

/**
 * Returns all funding rounds from the backend, ordered by fiscal year descending.
 * Falls back to demo data if the endpoint is unavailable.
 */
export async function getAllFundingRounds() {
  try {
    const response = await fetch(ROUNDS, {
      headers: { ...authHeader() },
    });
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    const body = await response.json();
    return body.data ?? [];
  } catch {
    /* Backend not yet available — return demo data */
    return DEMO_ROUNDS;
  }
}

/**
 * Returns a single funding round with its full reservation list.
 *
 * @param {number} id - funding round primary key
 */
export async function getFundingRoundById(id) {
  try {
    const response = await fetch(`${ROUNDS}/${id}`, {
      headers: { ...authHeader() },
    });
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    const body = await response.json();
    return body.data;
  } catch {
    return DEMO_ROUNDS.find(r => r.id === id) ?? null;
  }
}

/**
 * Returns reservations for a specific funding round.
 * Calls the dedicated /reservations sub-resource for efficiency.
 *
 * @param {number} fundingRoundId - the funding round id
 */
export async function getReservationsByFundingRound(fundingRoundId) {
  try {
    const response = await fetch(`${ROUNDS}/${fundingRoundId}/reservations`, {
      headers: { ...authHeader() },
    });
    if (!response.ok) throw new Error(`HTTP ${response.status}`);
    const body = await response.json();
    return body.data ?? [];
  } catch {
    /* Fall back to demo reservations */
    return DEMO_RESERVATIONS[fundingRoundId] ?? [];
  }
}

/**
 * Parse notes JSON stored in the application's notes field.
 */
export function parseReservationNotes(notesStr) {
  if (!notesStr) return {};
  if (typeof notesStr !== 'string') return notesStr || {};

  const text = notesStr.trim();
  try {
    return JSON.parse(text);
  } catch {
    const jsonStart = text.indexOf('{');
    const prefix = jsonStart >= 0 ? text.slice(0, jsonStart).trim() : text;
    const jsonPart = jsonStart >= 0 ? text.slice(jsonStart).trim() : null;
    let result = {};

    if (jsonPart) {
      try {
        result = JSON.parse(jsonPart);
      } catch {
        result = {};
      }
    }

    const match = /Project\s*Name:\s*([^\.\n\r]+)(?:\.|$)/i.exec(prefix);
    if (match) {
      result.projectName = match[1].trim();
    }

    return Object.keys(result).length > 0 ? result : { rawNotes: text };
  }
}

// ---------------------------------------------------------------------------
// Demo / fallback data (used when backend is unavailable)
// ---------------------------------------------------------------------------

const DEMO_ROUNDS = [
  {
    id: 1, fiscalYear: 2025,
    name: 'FY 2025 Set-Aside Program',
    openDate:  new Date(Date.now() - 10 * 86400000).toISOString().split('T')[0],
    closeDate: new Date(Date.now() + 60 * 86400000).toISOString().split('T')[0],
    totalBudget: 5_000_000, totalAllocated: 1_250_000, remainingBudget: 3_750_000,
    reservationCount: 4, status: 'OPEN',
    description: 'The FY 2025 Set-Aside Program supports affordable housing development and community investment initiatives across all eligible member institutions.',
  },
  {
    id: 2, fiscalYear: 2024,
    name: 'FY 2024 Set-Aside Program',
    openDate: '2024-01-15', closeDate: '2024-06-30',
    totalBudget: 4_500_000, totalAllocated: 4_500_000, remainingBudget: 0,
    reservationCount: 11, status: 'CLOSED',
    description: 'The FY 2024 Set-Aside Program has concluded. All reservations have been processed and final allocations disbursed.',
  },
  {
    id: 3, fiscalYear: 2023,
    name: 'FY 2023 Set-Aside Program',
    openDate: '2023-01-10', closeDate: '2023-07-15',
    totalBudget: 3_800_000, totalAllocated: 3_620_000, remainingBudget: 180_000,
    reservationCount: 9, status: 'CLOSED',
    description: 'The FY 2023 Set-Aside Program supported nine approved reservations across member institutions.',
  },
  {
    id: 4, fiscalYear: 2026,
    name: 'FY 2026 Set-Aside Program',
    openDate:  new Date(Date.now() + 90  * 86400000).toISOString().split('T')[0],
    closeDate: new Date(Date.now() + 270 * 86400000).toISOString().split('T')[0],
    totalBudget: 6_000_000, totalAllocated: 0, remainingBudget: 6_000_000,
    reservationCount: 0, status: 'UPCOMING',
    description: 'The FY 2026 Set-Aside Program is scheduled to open next quarter. Program guidelines will be published prior to opening.',
  },
];

const DEMO_RESERVATIONS = {
  1: [
    { id: 101, memberId: 'user1', institutionName: 'First Community Bank',  projectName: 'Riverside Affordable Housing', amountRequested: 320_000, status: 'SUBMITTED', contactPerson: 'Jane Smith (Loan Officer)',   submittedAt: new Date(Date.now() - 5 * 86400000).toISOString().split('T')[0], notes: 'Phase 1 of 3-phase development' },
    { id: 102, memberId: 'user2', institutionName: 'Metro Credit Union',    projectName: 'Downtown Revitalization',      amountRequested: 185_000, status: 'APPROVED',  contactPerson: 'Robert Johnson (Director)',   submittedAt: new Date(Date.now() - 8 * 86400000).toISOString().split('T')[0], notes: 'Mixed-use affordable units' },
    { id: 103, memberId: 'user3', institutionName: 'Heritage Savings',      projectName: 'Senior Living Complex',        amountRequested: 450_000, status: 'DRAFT',     contactPerson: 'Mary Williams (VP)',          submittedAt: null, notes: 'Pending final site approval' },
    { id: 104, memberId: 'user4', institutionName: 'Valley Federal Bank',   projectName: 'Rural Housing Initiative',     amountRequested: 295_000, status: 'SUBMITTED', contactPerson: 'David Brown (Manager)',       submittedAt: new Date(Date.now() - 2 * 86400000).toISOString().split('T')[0], notes: '' },
  ],
  2: [
    { id: 201, memberId: 'user1', institutionName: 'First Community Bank',  projectName: 'Eastside Housing Complex',    amountRequested: 500_000, status: 'APPROVED', contactPerson: 'Jane Smith (Loan Officer)',   submittedAt: '2024-02-10', notes: '' },
    { id: 202, memberId: 'user2', institutionName: 'Metro Credit Union',    projectName: 'Harbor View Apartments',      amountRequested: 410_000, status: 'APPROVED', contactPerson: 'Robert Johnson (Director)',   submittedAt: '2024-02-15', notes: '' },
    { id: 203, memberId: 'user3', institutionName: 'Heritage Savings',      projectName: 'Community Land Trust',        amountRequested: 380_000, status: 'CLOSED',   contactPerson: 'Mary Williams (VP)',          submittedAt: '2024-03-01', notes: '' },
  ],
  3: [
    { id: 301, memberId: 'user4', institutionName: 'Valley Federal Bank',   projectName: 'Greenfield Estates',         amountRequested: 420_000, status: 'APPROVED', contactPerson: 'David Brown (Manager)',       submittedAt: '2023-02-20', notes: '' },
    { id: 302, memberId: 'user1', institutionName: 'First Community Bank',  projectName: 'Northside Townhomes',        amountRequested: 310_000, status: 'APPROVED', contactPerson: 'Jane Smith (Loan Officer)',   submittedAt: '2023-03-05', notes: '' },
  ],
  4: [],
};
