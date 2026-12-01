# AI Tourism Recommendation Frontend Prompts

Two prompts, numbered 1 and 2 below — paste each into your coding agent as
one instruction, in order (run 2 only after 1 is done and working).

---

## 1. Complete Frontend Build (Zustand for state management)

> Paste everything below into your coding agent as one instruction.

You are building the complete frontend application inside `Frontend/` (or `AI_Tourism_Recommendation/Frontend/`) for **WanderAI**, an AI-powered Tourism Recommendation & Smart Itinerary Planner. The backend is a Spring Boot 3.x application with Spring AI (Google Gemini + PGVector) that provides personalized multi-day itineraries, grounded destination Q&A, attraction browsing, and a Responsible AI feedback loop.

You are acting as a **Senior UI/UX Designer and Lead Frontend Engineer**. Establish a modern, inspiring, and clean visual language (warm terracotta + oceanic navy + sand slate, Tailwind CSS utility classes, `lucide-react` icons, `clsx`/`tailwind-merge`, and `react-hot-toast` for toast notifications).

Use **Zustand** with `persist` middleware for all global client state rather than ad-hoc React Context, ensuring a single consistent state management pattern across the app. Use `react-router-dom` for application routing, and create an Axios client (`services/api.ts`) for all REST interactions.

### Backend API Contract
Base path: `/api`. Configure Vite dev server proxy to forward `/api/**` to `http://localhost:8081` (or `http://localhost:8082`).
Every request to the backend passes through a lightweight prototype security gate that expects the header:
`X-API-KEY: demo-tourism-key` (configurable via client settings or `.env`).
Configure an Axios request interceptor to attach this header automatically.

Use these exact paths and fields — do not invent or rename properties:

- `POST /api/trip-preferences` — body `TripPreferenceRequest`:
  `{ destination, dayCount, interests, budgetBand, travellerType, mobilityNeeds, languagePreference }`
  (e.g., `destination: "Jaipur"`, `dayCount: 3`, `interests: ["heritage", "culture", "food"]`, `budgetBand: "moderate"`, `travellerType: "couple"`, `mobilityNeeds: ["walking-friendly"]`, `languagePreference: "en" | "hi" | "hinglish"`).
  → returns HTTP 201 `TripContextResponse` (`{ tripPreferenceId, destination, dayCount, interests, budgetBand, travellerType, mobilityNeeds, languagePreference }`).

- `GET /api/trip-preferences/{id}` → returns single `TripContextResponse` by ID.

- `POST /api/itinerary/generate` — body `ItineraryGenerateRequest`:
  `{ tripPreferenceId, constraintOverride? }`
  (e.g. `constraintOverride: "avoid midday sun, prefer outdoor mornings"`).
  → returns HTTP 201 `ItineraryResponse`:
  ```json
  {
    "itineraryPlanId": 101,
    "destination": "Jaipur",
    "days": [
      {
        "dayNumber": 1,
        "estimatedTotalMinutes": 360,
        "items": [
          {
            "attractionId": 12,
            "name": "Amber Palace",
            "category": "Historical Monument",
            "indicativeDurationMinutes": 150,
            "accessibilityNotes": "Steep slopes; battery golf carts available",
            "reasonForRecommendation": "Selected because of high alignment with 'heritage' and morning pacing.",
            "sourceIds": ["chunk_jaipur_amber_fort_01"],
            "isMock": false
          }
        ]
      }
    ],
    "containsMockData": false
  }
  ```

- `GET /api/attractions` — query parameters:
  `?destination={name}&category={cat?}&interest={tag?}&accessibleOnly={bool?}`
  → returns array of `RecommendationResponse[]` items (same item schema as itinerary items).

- `POST /api/chat/query` — body `ChatQueryRequest`:
  `{ question, destinationId?, category? }`
  → returns HTTP 200 `ChatAnswerResponse`:
  `{ answer, sourceIds: string[], isMock: boolean, lowConfidenceCaveat: boolean, audioUrl?: string }`.

- `POST /api/feedback` — body `FeedbackRequest`:
  `{ tripPreferenceId, rating, category, comments }`
  (rating is integer 1 to 5; category is e.g. `"ITINERARY_PACING"`, `"ACCESSIBILITY"`, `"FOOD"`).
  → returns HTTP 201 `FeedbackAckResponse` (`{ feedbackId, recorded: boolean, message: string }`).

- `GET /api/insights/summary` → returns HTTP 200 `InsightsSummaryResponse`:
  `{ totalFeedbackCount, averageRating, feedbackCountByCategory, topReportedIssues, retrievalHitRate, mockDataDisclosureRate }`.

---

### Build Steps & Deliverables

1. **`services/api.ts`**:
   Configured Axios instance with `/api` baseURL. Include:
   - Request interceptor attaching `X-API-KEY: demo-tourism-key` (read from `preferenceStore`).
   - Response interceptor transforming errors into clean messages and displaying notifications via `react-hot-toast`.

2. **`store/usePreferenceStore.ts`** (Zustand + `persist`):
   - State: `currentPreference: TripContextResponse | null`, `savedPreferences: TripContextResponse[]`, `apiKey: string`.
   - Actions: `setPreference(pref)`, `savePreference(pref)`, `setApiKey(key)`.

3. **`store/useItineraryStore.ts`** (Zustand + `persist`):
   - State: `activePlan: ItineraryResponse | null`, `history: ItineraryResponse[]`, `isGenerating: boolean`, `selectedDay: number`.
   - Actions: `generateItinerary(tripPreferenceId, constraintOverride?)`, `setPlan(plan)`, `selectDay(dayNumber)`, `clearPlan()`.

4. **`store/useChatStore.ts`** (Zustand + `persist`):
   - State: `messages: Array<{ id, sender: 'user'|'assistant', text, citations?: string[], lowConfidence?: boolean, isMock?: boolean, audioUrl?: string, timestamp }>`, `isLoading: boolean`.
   - Actions: `sendQuery(question, destinationId?, category?)`, `clearHistory()`.

5. **`pages/TripPlanner.tsx` (Trip Preferences Capture & Generator)**:
   - Guided multi-step wizard:
     - **Step 1**: Destination selection with popular suggestions (*Jaipur*, *Udaipur*, *Delhi*, *Goa*) and day counter stepper (1–7 days).
     - **Step 2**: Traveller archetype (Solo, Couple, Family, Friends) & Budget band (Budget, Moderate, Luxury).
     - **Step 3**: Interest tag selector (Heritage, Culture, Food, Nature, Architecture, Photography) and Accessibility toggles (Wheelchair/Elevator friendly, Minimal walking).
     - **Step 4**: Language preference (English, Hindi, Hinglish).
   - Submits to `POST /api/trip-preferences`, updates `usePreferenceStore`, and offers direct 1-click generation via `POST /api/itinerary/generate`.

6. **`pages/ItineraryView.tsx` (Day-by-Day Interactive Canvas)**:
   - Top Day Switcher bar (`Day 1`, `Day 2`, etc.) showing total estimated hours badge.
   - Chronological vertical timeline card sequence:
     - Attraction name, category tag, duration badge (`e.g. 2h 30m`).
     - AI rationale block (*"Why recommended for your trip"*).
     - Accessibility guidance pill.
     - Expandable citation source badges (`sourceIds`).
   - Top action bar: "Modify Itinerary with Constraints" prompt modal (e.g. *"Avoid peak afternoon heat"*, *"Add more vegetarian dining"*).
   - "Rate this Itinerary" trigger opening `FeedbackModal`.

7. **`pages/AttractionsCatalog.tsx` (Knowledge Base Explorer)**:
   - Search & filter toolbar: destination input, category pills, mobility/accessible-only toggle.
   - Clean responsive grid of attraction cards displaying duration, tags, accessibility status, and sample citations.

8. **`pages/ChatGuide.tsx` (Grounded Destination Q&A Assistant)**:
   - Conversational UI supporting natural language queries in English and Hinglish.
   - Renders verified source badges dropdown for grounded facts.
   - **Responsible AI indicators**: When `lowConfidenceCaveat` is true, display an amber advisory banner; when `isMock` is true, show a clear "Prototype / Mock Data" tag.
   - Built-in audio playback pill if `audioUrl` is present in the response.

9. **`pages/InsightsDashboard.tsx` (Evaluation & Metrics View)**:
   - Dashboard displaying stats from `GET /api/insights/summary`:
     - Total Feedback count and average star rating.
     - Category breakdown bar chart / progress indicators.
     - RAG retrieval hit rate and mock data disclosure rate percentage cards.
     - Top community reported issues list.

10. **`components/FeedbackModal.tsx`**:
    - Accessible dialog for traveller ratings (1 to 5 stars), category selection, and optional comments, connected to `POST /api/feedback`.

Deliverables include:
`services/api.ts`, `services/tourismApi.ts`, `store/usePreferenceStore.ts`, `store/useItineraryStore.ts`, `store/useChatStore.ts`, `pages/TripPlanner.tsx`, `pages/ItineraryView.tsx`, `pages/AttractionsCatalog.tsx`, `pages/ChatGuide.tsx`, `pages/InsightsDashboard.tsx`, `components/FeedbackModal.tsx`, `components/Navbar.tsx`, `App.tsx` routes, and type definitions in `types/tourism.ts`.

Before calling it done, verify:
- Running `npm run build` generates clean assets without errors.
- Preference capture -> Itinerary generation flow runs end-to-end and renders day plans.
- Switching days updates timeline items smoothly without resetting state.
- Chat Assistant correctly submits queries, shows citations, and warns on low-confidence caveats.
- Feedback modal submits data and updates the Insights dashboard.

---

## 2. UI Improvement Pass

> Paste this in a separate follow-up turn once prompt 1 is done and working
> end-to-end — it assumes that feature set already exists and refines it,
> it doesn't build it.

The functional build for WanderAI is complete and working. Now perform an elevated UI/UX design polish pass over `Frontend/`. Maintain the warm terracotta, oceanic navy, and sand-slate visual identity — focus on aesthetics, fluid micro-interactions, responsive ergonomics, and accessibility:

1. **Motion & Transitions (`framer-motion`)**:
   - Add staggered entrance transitions to the timeline cards when switching between itinerary days (`fade-in-up`, 40ms stagger).
   - Add a smooth expand/collapse transition for the "Why this was recommended" AI rationale card and citation sources accordion.
   - Add gentle hover/active spring physics to interest selection pills and day tabs.
   - Respect `prefers-reduced-motion` across all animations.

2. **Loading & Empty State Architecture**:
   - Replace standard spinners with shimmer **skeleton layouts**:
     - Timeline skeleton cards matching attraction card proportions.
     - Attraction grid skeleton placeholders with pulsating image and pill boxes.
   - Add illustrated empty states:
     - For empty itineraries: an inviting travel compass graphic with a primary button to "Plan a New Journey".
     - For chat: 3 quick starter prompt chips (e.g. *"Best morning photo spots in Jaipur"*, *"Wheelchair accessible heritage sites"*).

3. **Responsible AI & Trust Indicators**:
   - Style the `lowConfidenceCaveat` banner with a tasteful warm-amber border, warning icon, and tooltip: *"Generated using contextual synthesis — verify seasonal hours locally."*
   - Turn citation `sourceIds` into clickable badge chips that reveal document chunk metadata in an off-canvas drawer or modal.

4. **Mobile & Tablet Optimization**:
   - Implement an off-canvas mobile drawer or bottom tab navigation for screens `< 768px`.
   - Ensure the itinerary timeline and duration pill cards never trigger horizontal overflow on mobile screens (iPhone SE to iPad Pro).
   - Guarantee minimum touch target sizes of `44x44px` on mobile for all chips, buttons, and star rating elements.

5. **Accessibility & Contrast (WCAG 2.1 AA)**:
   - Audit color contrast for secondary typography, tag pills, and badges against both light sand and dark slate backgrounds (ensure at least 4.5:1 ratio).
   - Ensure all interactive elements have prominent `:focus-visible` outline rings for keyboard navigation.
   - Add missing `aria-label`s to all icon-only buttons (close, filter, audio play/pause, delete).

6. **Export & Sharing Conveniences**:
   - Add a "Copy Itinerary Summary" action that formats the day-wise itinerary into clean, shareable Markdown.
   - Add a clean "Print / Save as PDF" print-stylesheet (`@media print`) so travelers can print their daily schedule without navigation headers or buttons.

7. **Theme & Branding Polish**:
   - Replace standard Vite title and favicon with WanderAI branding.
   - Add a theme toggle (warm sand light mode / deep slate dark mode) that persists in `localStorage`.

Report back with a short list of what you modified, before/after UX considerations, and any items deliberately skipped.
