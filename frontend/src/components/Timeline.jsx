import './Timeline.css';

const TYPE_ICONS = {
  FENCE_ALERT: '⚡',
  VEHICLE_DETECTION: '🚗',
  BADGE_SUCCESS: '✓',
  BADGE_FAILURE: '✗',
  DRONE_OBSERVATION: '◉',
  MOTION_SENSOR: '◎',
  SHIFT_CHANGE: '⟳',
  SUPERVISOR_NOTE: '✎',
};

export default function Timeline({ timeline }) {
  return (
    <div className="timeline">
      <div className="timeline-header">
        <h3>Overnight Event Timeline</h3>
        <span className="timeline-period">
          {new Date(timeline.periodStart).toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' })}
          {' — '}
          {new Date(timeline.periodEnd).toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' })}
          <span className="event-count"> ({timeline.totalEvents} events)</span>
        </span>
      </div>

      <div className="timeline-entries">
        {timeline.entries.map((entry, idx) => (
          <div key={entry.id} className={`timeline-entry severity-${entry.severity.toLowerCase()} ${entry.partOfIncident ? 'incident-linked' : ''}`}>
            <div className="timeline-connector">
              <div className={`timeline-dot ${entry.severity.toLowerCase()}`}>
                {TYPE_ICONS[entry.type] || '•'}
              </div>
              {idx < timeline.entries.length - 1 && <div className="timeline-line" />}
            </div>

            <div className="timeline-content">
              <div className="timeline-entry-header">
                <span className="entry-time">
                  {new Date(entry.timestamp).toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' })}
                </span>
                <span className={`entry-type ${entry.type.toLowerCase().replace('_', '-')}`}>
                  {entry.type.replace(/_/g, ' ')}
                </span>
                <span className={`entry-severity ${entry.severity.toLowerCase()}`}>
                  {entry.severity}
                </span>
                {entry.partOfIncident && (
                  <span className="incident-link">Incident #{entry.incidentId}</span>
                )}
              </div>
              <div className="entry-location">{entry.location}</div>
              <p className="entry-description">{entry.description}</p>
              <div className="entry-meta">
                <span className="entry-source">{entry.source}</span>
                {entry.zone && <span className="entry-zone">{entry.zone}</span>}
              </div>
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
