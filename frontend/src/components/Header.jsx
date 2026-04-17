import './Header.css';

export default function Header() {
  const now = new Date();
  const timeStr = now.toLocaleTimeString('en-US', { hour: '2-digit', minute: '2-digit' });
  const dateStr = now.toLocaleDateString('en-US', { weekday: 'long', year: 'numeric', month: 'long', day: 'numeric' });

  return (
    <header className="header">
      <div className="header-left">
        <div className="header-logo">
          <span className="logo-icon">◆</span>
          <span className="logo-text">RIDGEWAY OPS</span>
        </div>
        <span className="header-subtitle">Morning Briefing System</span>
      </div>
      <div className="header-right">
        <div className="header-user">
          <span className="user-role">Operations Lead</span>
          <span className="user-name">Maya</span>
        </div>
        <div className="header-time">
          <span className="time">{timeStr}</span>
          <span className="date">{dateStr}</span>
        </div>
      </div>
    </header>
  );
}
