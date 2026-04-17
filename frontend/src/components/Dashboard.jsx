import { useState, useEffect } from 'react';
import { fetchBriefing, fetchTimeline } from '../api/client';
import BriefingView from './BriefingView';
import Timeline from './Timeline';
import Investigation from './Investigation';
import './Dashboard.css';

export default function Dashboard() {
  const [briefing, setBriefing] = useState(null);
  const [timeline, setTimeline] = useState(null);
  const [activeTab, setActiveTab] = useState('briefing');
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);

  useEffect(() => {
    Promise.all([fetchBriefing(), fetchTimeline()])
      .then(([b, t]) => { setBriefing(b); setTimeline(t); setLoading(false); })
      .catch(err => { setError(err.message); setLoading(false); });
  }, []);

  if (loading) {
    return (
      <div className="dashboard-loading">
        <div className="loading-spinner" />
        <p>Analyzing overnight events...</p>
      </div>
    );
  }

  if (error) {
    return (
      <div className="dashboard-error">
        <p>Failed to load data: {error}</p>
        <p className="error-hint">Make sure the backend is running on port 8080.</p>
      </div>
    );
  }

  return (
    <div className="dashboard">
      <div className="dashboard-stats">
        <StatCard label="Events" value={briefing.stats.totalEvents} />
        <StatCard label="Incidents" value={briefing.stats.totalIncidents} />
        <StatCard label="Escalations" value={briefing.stats.escalations} color="high" />
        <StatCard label="Harmless" value={briefing.stats.harmless} color="low" />
        <StatCard label="Follow-ups" value={briefing.stats.pendingFollowUp} color="medium" />
        <div className={`stat-card risk-level risk-${briefing.overallRiskLevel.toLowerCase()}`}>
          <span className="stat-label">Risk Level</span>
          <span className="stat-value">{briefing.overallRiskLevel}</span>
        </div>
      </div>

      <div className="dashboard-tabs">
        <button className={`tab ${activeTab === 'briefing' ? 'active' : ''}`} onClick={() => setActiveTab('briefing')}>
          Morning Briefing
        </button>
        <button className={`tab ${activeTab === 'timeline' ? 'active' : ''}`} onClick={() => setActiveTab('timeline')}>
          Event Timeline
        </button>
        <button className={`tab ${activeTab === 'investigate' ? 'active' : ''}`} onClick={() => setActiveTab('investigate')}>
          Investigate
        </button>
      </div>

      <div className="dashboard-content">
        {activeTab === 'briefing' && <BriefingView briefing={briefing} />}
        {activeTab === 'timeline' && <Timeline timeline={timeline} />}
        {activeTab === 'investigate' && <Investigation />}
      </div>
    </div>
  );
}

function StatCard({ label, value, color }) {
  return (
    <div className={`stat-card ${color ? `stat-${color}` : ''}`}>
      <span className="stat-label">{label}</span>
      <span className="stat-value">{value}</span>
    </div>
  );
}
