# Ridgeway Ops — Overnight Briefing System

An AI-first operations intelligence platform for industrial site security. Built to help operations leads make sense of messy overnight shifts — fast.

## The Problem

Large industrial sites generate hundreds of overnight signals: fence alerts, vehicle detections, badge swipes, drone patrols, motion sensors. Most of it is noise. Some of it isn't. By morning, someone has to figure out which is which — before leadership asks.

## The Solution

Ridgeway Ops correlates raw overnight events into incidents, runs AI analysis on each, and generates a structured morning briefing with:

- **Executive Summary** — what happened, what matters, what needs attention
- **Incident Cards** — correlated events with AI analysis, drone findings, and recommendations
- **Event Timeline** — chronological view of all overnight signals
- **AI Investigation** — ask natural language questions about the night's events
- **Follow-up Actions** — prioritized list of what needs to be done

## Tech Stack

| Layer | Technology |
|---|---|
| Backend | Java 17, Spring Boot 3.2 |
| Database | H2 (dev), PostgreSQL (prod) |
| AI | OpenAI GPT-4o (with demo mode fallback) |
| Frontend | React 18, Vite |
| Deployment | Docker, Railway |

## Running Locally

### Prerequisites
- Java 17+
- Maven 3.9+
- Node.js 18+

### Backend
```bash
cd backend
mvn spring-boot:run
```
Starts on http://localhost:8080

### Frontend
```bash
cd frontend
npm install
npm run dev
```
Starts on http://localhost:5173 (proxies API to backend)

### Docker (full stack)
```bash
docker build -t ridgeway-ops .
docker run -p 8080:8080 ridgeway-ops
```
Open http://localhost:8080

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/briefing` | Full morning briefing with AI analysis |
| GET | `/api/events/timeline` | Chronological event timeline |
| GET | `/api/events` | All raw security events |
| GET | `/api/incidents` | All correlated incidents |
| GET | `/api/incidents/{id}` | Single incident detail |
| PATCH | `/api/incidents/{id}/status` | Update incident status |
| PATCH | `/api/incidents/{id}/escalate` | Escalate an incident |
| POST | `/api/investigate` | Ask AI questions about overnight events |

## AI Integration

Set environment variables to enable live OpenAI analysis:

```
OPENAI_API_KEY=sk-...
DEMO_MODE=false
```

Without an API key, the system runs in **demo mode** with pre-computed, contextually accurate analysis for all incidents and investigation questions.

## Project Structure

```
ridgeway-ops/
├── backend/
│   └── src/main/java/com/ridgeway/ops/
│       ├── config/         # Data seeder, CORS, SPA routing
│       ├── controller/     # REST endpoints
│       ├── dto/            # Response records
│       ├── model/          # JPA entities & enums
│       ├── repository/     # Spring Data repositories
│       └── service/        # AI analysis, briefing, investigation
├── frontend/
│   └── src/
│       ├── api/            # API client
│       └── components/     # React components
├── Dockerfile              # Multi-stage build
└── railway.json            # Railway deployment config
```

## Overnight Scenario

The demo data simulates a real overnight shift at Ridgeway Site (April 16-17, 2026):

- **15 security events** across fence sensors, cameras, access control, drones, and manual logs
- **3 correlated incidents**: one unauthorized access attempt (HIGH), one wind-induced fence alert (LOW), one wildlife motion trigger (LOW)
- **4 drone patrols**: 3 scheduled, 1 reactive dispatch
- **1 supervisor handover note**: "Please check Block C before leadership asks."
