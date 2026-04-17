import { useState } from 'react';
import { investigate } from '../api/client';
import './Investigation.css';

const SUGGESTED_QUESTIONS = [
  "What happened at Block C last night?",
  "What did the drones check?",
  "Who owns vehicle RDG-4471?",
  "Was the fence alert related to the vehicle?",
  "What should go in the morning briefing for Nisha?",
  "What are the outstanding follow-up actions?",
  "Tell me about badge holder Arjun Mehta",
  "What did Raghav's note mean?",
];

export default function Investigation() {
  const [messages, setMessages] = useState([
    {
      role: 'assistant',
      text: "I've analyzed the overnight data. Ask me anything about last night's events — what happened, what matters, what needs escalation. I have context on all 15 events and 3 incidents.",
      suggestions: SUGGESTED_QUESTIONS.slice(0, 4),
    },
  ]);
  const [input, setInput] = useState('');
  const [loading, setLoading] = useState(false);

  async function handleSubmit(question) {
    const q = question || input.trim();
    if (!q || loading) return;

    setInput('');
    setMessages(prev => [...prev, { role: 'user', text: q }]);
    setLoading(true);

    try {
      const response = await investigate(q);
      setMessages(prev => [
        ...prev,
        {
          role: 'assistant',
          text: response.answer,
          confidence: response.confidence,
          referencedEventIds: response.referencedEventIds,
          suggestions: response.suggestedFollowUps,
        },
      ]);
    } catch (err) {
      setMessages(prev => [
        ...prev,
        { role: 'assistant', text: 'Failed to get a response. Is the backend running?', error: true },
      ]);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="investigation">
      <div className="investigation-header">
        <h3>
          <span className="ai-badge-lg">AI</span> Investigate Last Night
        </h3>
        <p className="investigation-desc">
          Ask questions about overnight events. The AI has full context of all sensor data, drone patrols, badge swipes, and incidents.
        </p>
      </div>

      <div className="chat-messages">
        {messages.map((msg, i) => (
          <div key={i} className={`chat-message ${msg.role} ${msg.error ? 'error' : ''}`}>
            {msg.role === 'assistant' && <span className="msg-avatar">AI</span>}
            <div className="msg-content">
              <div className="msg-text">
                {msg.text.split('\n').map((line, j) => (
                  <p key={j}>{line}</p>
                ))}
              </div>
              {msg.suggestions && msg.suggestions.length > 0 && (
                <div className="msg-suggestions">
                  {msg.suggestions.map((s, j) => (
                    <button key={j} className="suggestion-btn" onClick={() => handleSubmit(s)} disabled={loading}>
                      {s}
                    </button>
                  ))}
                </div>
              )}
            </div>
          </div>
        ))}
        {loading && (
          <div className="chat-message assistant">
            <span className="msg-avatar">AI</span>
            <div className="msg-content">
              <div className="typing-indicator">
                <span /><span /><span />
              </div>
            </div>
          </div>
        )}
      </div>

      <form className="chat-input-form" onSubmit={(e) => { e.preventDefault(); handleSubmit(); }}>
        <input
          type="text"
          value={input}
          onChange={(e) => setInput(e.target.value)}
          placeholder="Ask about last night's events..."
          className="chat-input"
          disabled={loading}
        />
        <button type="submit" className="chat-submit" disabled={loading || !input.trim()}>
          Ask
        </button>
      </form>
    </div>
  );
}
