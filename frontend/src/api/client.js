const API_BASE = '/api';

export async function fetchBriefing() {
  const res = await fetch(`${API_BASE}/briefing`);
  if (!res.ok) throw new Error('Failed to fetch briefing');
  return res.json();
}

export async function fetchTimeline() {
  const res = await fetch(`${API_BASE}/events/timeline`);
  if (!res.ok) throw new Error('Failed to fetch timeline');
  return res.json();
}

export async function fetchIncidents() {
  const res = await fetch(`${API_BASE}/incidents`);
  if (!res.ok) throw new Error('Failed to fetch incidents');
  return res.json();
}

export async function investigate(question) {
  const res = await fetch(`${API_BASE}/investigate`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ question }),
  });
  if (!res.ok) throw new Error('Failed to investigate');
  return res.json();
}

export async function updateIncidentStatus(id, status) {
  const res = await fetch(`${API_BASE}/incidents/${id}/status`, {
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ status }),
  });
  if (!res.ok) throw new Error('Failed to update status');
  return res.json();
}

export async function escalateIncident(id) {
  const res = await fetch(`${API_BASE}/incidents/${id}/escalate`, {
    method: 'PATCH',
  });
  if (!res.ok) throw new Error('Failed to escalate');
  return res.json();
}
