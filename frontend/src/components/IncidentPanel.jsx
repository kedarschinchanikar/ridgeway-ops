import { useState } from 'react';
import './IncidentPanel.css';

const SEVERITY_ORDER = { CRITICAL: 0, HIGH: 1, MEDIUM: 2, LOW: 3, INFO: 4 };

export default function IncidentPanel({ incident, expanded, onToggle }) {
  return (
    <div className={`incident-panel severity-${incident.severity.toLowerCase()} ${expanded ? 'expanded' : ''}`}>
      <div className="incident-header" onClick={onToggle}>
        <div className="incident-header-left">
          <span className={`severity-dot ${incident.severity.toLowerCase()}`} />
          <span className="incident-title">{incident.title}</span>
          <span className={`status-badge ${incident.status.toLowerCase().replace('_', '-')}`}>
            {incident.status.replace('_', ' ')}
          </span>
          {incident.needsFollowUp && <span className="followup-flag">FOLLOW-UP</span>}
        </div>
        <div className="incident-header-right">
          <span className="incident-zone">{incident.zone}</span>
          <span className="incident-time">{incident.timeRange}</span>
          <span className="expand-icon">{expanded ? '▾' : '▸'}</span>
        </div>
      </div>

      {expanded && (
        <div className="incident-body">
          {/* Summary */}
          <div className="incident-section">
            <h4>Summary</h4>
            <p>{incident.summary}</p>
          </div>

          {/* AI Analysis */}
          {incident.aiAnalysis && (
            <div className="incident-section ai-analysis">
              <h4><span className="ai-badge">AI</span> Analysis</h4>
              <div className="ai-content">
                {incident.aiAnalysis.split('\n').map((line, i) => (
                  <p key={i}>{line}</p>
                ))}
              </div>
            </div>
          )}

          {/* Drone Findings */}
          {incident.droneFindings && (
            <div className="incident-section">
              <h4>Drone Findings</h4>
              <p>{incident.droneFindings}</p>
            </div>
          )}

          {/* Recommendation */}
          {incident.recommendation && (
            <div className="incident-section recommendation">
              <h4>Recommendation</h4>
              <p>{incident.recommendation}</p>
            </div>
          )}

          {/* Events */}
          <div className="incident-section">
            <h4>Related Events ({incident.events.length})</h4>
            <div className="event-list">
              {incident.events.map(event => (
                <div key={event.id} className={`event-row severity-${event.severity.toLowerCase()}`}>
                  <span className="event-time">
                    {new Date(event.timestamp).toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' })}
                  </span>
                  <span className={`event-type ${event.type.toLowerCase().replace('_', '-')}`}>
                    {event.type.replace('_', ' ')}
                  </span>
                  <span className="event-location">{event.location}</span>
                  <span className="event-desc">{event.description.substring(0, 120)}{event.description.length > 120 ? '...' : ''}</span>
                </div>
              ))}
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
