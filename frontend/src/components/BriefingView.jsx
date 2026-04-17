import { useState } from 'react';
import IncidentPanel from './IncidentPanel';
import './BriefingView.css';

export default function BriefingView({ briefing }) {
  const [expandedIncident, setExpandedIncident] = useState(null);

  return (
    <div className="briefing">
      {/* Executive Summary */}
      <section className="briefing-section">
        <h2 className="section-title">
          <span className="section-icon">◈</span> Executive Summary
        </h2>
        <div className="executive-summary">
          {briefing.executiveSummary.split('\n\n').map((para, i) => (
            <p key={i}>{para}</p>
          ))}
        </div>
      </section>

      {/* Incidents */}
      <section className="briefing-section">
        <h2 className="section-title">
          <span className="section-icon">▲</span> Incidents ({briefing.incidents.length})
        </h2>
        <div className="incidents-list">
          {briefing.incidents.map(incident => (
            <IncidentPanel
              key={incident.id}
              incident={incident}
              expanded={expandedIncident === incident.id}
              onToggle={() => setExpandedIncident(expandedIncident === incident.id ? null : incident.id)}
            />
          ))}
        </div>
      </section>

      {/* Drone Report */}
      <section className="briefing-section">
        <h2 className="section-title">
          <span className="section-icon">◉</span> Drone Coverage ({briefing.droneReport.totalPatrols} patrols)
        </h2>
        <div className="drone-report">
          <div className="drone-stats">
            <span className="drone-stat">
              <strong>{briefing.droneReport.totalPatrols}</strong> total patrols
            </span>
            <span className="drone-stat reactive">
              <strong>{briefing.droneReport.reactivePatrols}</strong> reactive dispatch{briefing.droneReport.reactivePatrols !== 1 ? 'es' : ''}
            </span>
          </div>
          <div className="patrol-list">
            {briefing.droneReport.patrols.map(patrol => (
              <div key={patrol.patrolId} className={`patrol-card ${patrol.reactive ? 'reactive' : ''}`}>
                <div className="patrol-header">
                  <span className="patrol-time">
                    {new Date(patrol.startTime).toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' })}
                  </span>
                  {patrol.reactive && <span className="badge reactive-badge">REACTIVE</span>}
                  <span className="patrol-zones">{patrol.zones}</span>
                </div>
                <p className="patrol-findings">{patrol.findings}</p>
              </div>
            ))}
          </div>
        </div>
      </section>

      {/* Follow-ups */}
      <section className="briefing-section">
        <h2 className="section-title">
          <span className="section-icon">☐</span> Follow-up Actions ({briefing.followUps.length})
        </h2>
        <div className="followups-list">
          {briefing.followUps.map((fu, i) => (
            <div key={i} className={`followup-card priority-${fu.priority.toLowerCase()}`}>
              <div className="followup-header">
                <span className={`priority-badge ${fu.priority.toLowerCase()}`}>{fu.priority}</span>
                <span className="followup-assignee">{fu.assignee}</span>
              </div>
              <p className="followup-desc">{fu.description}</p>
              <span className="followup-incident">{fu.relatedIncident}</span>
            </div>
          ))}
        </div>
      </section>
    </div>
  );
}
