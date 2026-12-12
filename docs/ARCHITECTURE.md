# J.A.R.V.I.S. architecture and roadmap

Versions checked on 12 December 2026.

## 1. System overview

```mermaid
flowchart LR
  subgraph Phone
    UI[Compose UI] --> VM[ViewModels]
    VM --> ORC[Assistant orchestrator<br/>state machine + tool router]
    ORC --> VOICE[Voice: wake word, mic, playback]
    ORC --> MEM[(Room memory)]
    ORC --> TOOLS[Device tools<br/>intents, alarms, camera]
    ORC --> NET[Network client]
  end
  NET -- HTTPS: text, images, tool calls --> API[FastAPI backend]
  API --> GEM[Gemini API]
  API --> WEB[Search, weather, news]
  NET -- request short-lived token --> API
  VOICE -- WebSocket with that token --> LIVE[Gemini Live API]
```

**Key decisions**

| Decision | Choice | Why |
|---|---|---|
| Gemini key | Backend only | A key inside an APK can be extracted |
| Live voice | Phone connects directly, using a single-use constrained token from the backend | Lower latency without exposing the key. Tokens must lock model and config |
| Tools | Model proposes, app validates and executes | Every action passes a risk policy on the phone |
| Memory | Stored on the phone; only retrieved snippets are sent | Inspectable and deletable |
| DI | Manual `AppContainer` | No annotation processor to keep compatible; revisit if it grows |
| Models | `gemini-4-hydrogen` (text), `gemini-4-live` (voice), set on the server | Change without shipping a new APK |

## 2. Modules

Modules are created in the phase that first needs them; no empty shells.

| Module | Contents | Phase |
|---|---|---|
| `:app` | Activity, navigation, wiring, screens not yet split out | 1 |
| `:core:domain` | Pure Kotlin: assistant states, action risk policy, URL rules | 1 |
| `:core:designsystem` | Theme, AI core animation, glass panels, waveform | 2 |
| `:core:network` | Backend client, streaming | 3 |
| `:feature:chat` | Text conversation | 3 |
| `:core:voice` | Audio capture/playback, Live session, TTS fallback | 4 |
| `:core:wakeword` | On-device detector, foreground service | 5 |
| `:core:data`, `:feature:memory` | Room, search, summaries, memory controls | 6 |
| `:feature:intelligence` | Sourced web answers, briefings | 7 |
| `:feature:vision` | CameraX, OCR, image questions | 8 |
| `:feature:automation`, `:feature:productivity` | Device tools, notes, tasks, reminders | 9 |
| `backend/` | FastAPI: auth, Gemini proxy, token minting, data providers | 1 onward |

## 3. Assistant states

STANDBY → LISTENING (wake word or button) → THINKING (speech ended) → SPEAKING → STANDBY.
Speaking over the assistant goes back to LISTENING (barge-in). Cancel or error returns to STANDBY.

## 4. Android and service limits

| Wanted | Limit | What we will do |
|---|---|---|
| "Hey Jarvis" at all times | A microphone foreground service cannot be started from the background or at boot (Android 14+). Some phone makers also kill services | User starts "standby listening" from the app; permanent notification with Stop; push-to-talk always works |
| Free wake-word model | openWakeWord's ready-made `hey_jarvis` model is CC BY-NC-SA 4.0 (non-commercial). Picovoice ended its free tier in June 2026 | openWakeWord for personal use; train our own model before any commercial release |
| Operating other apps | Google Play bans using Accessibility to plan and carry out actions autonomously | Use intents and official APIs. Any accessibility feature is limited to user-started, fixed steps |
| Toggle Wi-Fi etc. silently | Not allowed for normal apps | Open the system settings panel |
| Notifications | Needs user-granted notification access | Opt-in only, filtered per app |
| Screenshots | MediaProjection asks for consent each session | Ask every time, show an indicator |
| Privacy on Gemini free tier | Google may use unpaid-tier content, including human review | Use a billing-enabled key before sending personal data |
| Publishing | "J.A.R.V.I.S." is associated with Marvel | Fine for personal use; rename before a public store release. Visuals stay original |

## 5. Low-end devices

Target: Android 8.0+, 2 GB RAM, including Android Go and 32-bit phones. These are goals to measure on a real phone, not results.

| Area | Rule |
|---|---|
| Visuals (2) | A Lite mode, chosen automatically for low-RAM devices or battery saver and switchable in Settings: no blur, fewer glow layers, lower animation rate. No animation while the screen is hidden |
| Models | All language reasoning runs on the server. No on-device LLM |
| Network (3, 4) | Stream replies. On a weak connection, drop live audio and use text with the phone's own speech engine |
| Wake word (5) | Off by default on low-RAM phones; push-to-talk always works. Measure battery and CPU before enabling |
| Memory (6) | Keyword search on the phone; load history in pages |
| Camera (8) | Downscale and compress images before upload |
| App size | Shrunk builds; add libraries only when a phase needs them; ship per-CPU packages once native code arrives |

## 6. Roadmap

| Phase | Deliverable | Done when |
|---|---|---|
| 1 Foundation | Project, navigation, backend base, secure settings, CI | App builds; it reaches the backend and rejects a wrong token |
| 2 UI | Design system, animated core, all screen layouts, onboarding | Four states animate smoothly on a 2 GB phone, using Lite mode |
| 3 Gemini | Streaming text chat, function calling, history in memory | Multi-turn chat streams; errors are shown plainly |
| 4 Voice | Push-to-talk, Live API, barge-in, voice settings | Hindi, English and Hinglish round trips work |
| 5 Wake word | On-device detection, foreground service, pause control | No audio leaves the phone before detection |
| 6 Memory | Room, keyword + semantic search, summaries, edit/delete | Answers about the past cite stored records |
| 7 Web | Search grounding, weather, news, sources and timestamps | Every current fact shows source and time |
| 8 Vision | CameraX, image questions, OCR, screenshot analysis | Capture is always visible and user-started |
| 9 Device and productivity | App launch, alarms, reminders, notes, tasks, calendar | Sensitive actions require confirmation |
| 10 Hardening | Security review, device tests, battery profiling, release signing | Signed release installs and passes the test list |

Firebase sync stays optional and is added only after Phase 6, off by default.
