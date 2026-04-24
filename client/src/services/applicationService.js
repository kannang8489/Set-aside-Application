import { authHeader } from './authService';

const API_URL = import.meta.env.VITE_API_URL || '';

export async function getApplicationsByMember(memberId) {
  const response = await fetch(`${API_URL}/api/v1/set-aside-applications/member/${memberId}`, {
    headers: { ...authHeader() },
  });
  const body = await response.json();
  if (!response.ok) throw new Error(body.message || 'Failed to fetch applications');
  return body.data;
}

export async function createApplication(payload) {
  const response = await fetch(`${API_URL}/api/v1/set-aside-applications`, {
    method:  'POST',
    headers: { 'Content-Type': 'application/json', ...authHeader() },
    body:    JSON.stringify(payload),
  });
  const body = await response.json();
  if (!response.ok) throw new Error(body.message || 'Failed to create application');
  return body.data;
}

export async function submitApplication(id) {
  const response = await fetch(`${API_URL}/api/v1/set-aside-applications/${id}/submit`, {
    method:  'POST',
    headers: { ...authHeader() },
  });
  const body = await response.json();
  if (!response.ok) throw new Error(body.message || 'Failed to submit application');
  return body.data;
}

export async function updateApplication(id, payload) {
  const response = await fetch(`${API_URL}/api/v1/set-aside-applications/${id}`, {
    method:  'PUT',
    headers: { 'Content-Type': 'application/json', ...authHeader() },
    body:    JSON.stringify(payload),
  });
  const body = await response.json();
  if (!response.ok) throw new Error(body.message || 'Failed to update application');
  return body.data;
}

export async function deleteApplication(id) {
  const response = await fetch(`${API_URL}/api/v1/set-aside-applications/${id}`, {
    method:  'DELETE',
    headers: { ...authHeader() },
  });
  if (!response.ok) throw new Error('Failed to delete application');
  return true;
}

export async function addAllocation(id, payload) {
  const response = await fetch(`${API_URL}/api/v1/set-aside-applications/${id}/allocations`, {
    method:  'POST',
    headers: { 'Content-Type': 'application/json', ...authHeader() },
    body:    JSON.stringify(payload),
  });
  const body = await response.json();
  if (!response.ok) throw new Error(body.message || 'Failed to add allocation');
  return body.data;
}

export async function removeAllocation(id, allocationId) {
  const response = await fetch(`${API_URL}/api/v1/set-aside-applications/${id}/allocations/${allocationId}`, {
    method:  'DELETE',
    headers: { ...authHeader() },
  });
  const body = await response.json();
  if (!response.ok) throw new Error(body.message || 'Failed to remove allocation');
  return body.data;
}
