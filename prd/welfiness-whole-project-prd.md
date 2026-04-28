# Welfiness Product Requirements Document

## Problem Statement

People trying to build healthier routines need a simple mobile app that helps them start workouts quickly, track live progress, review historical performance, and stay motivated by visible results. Existing fitness experiences are often fragmented (tracking in one app, notes in another, profile management elsewhere), making consistency difficult.  
Welfiness should provide one clear end-to-end flow: authenticate, start an activity, track/burn calories, save logs, and understand progress by activity and over time.

## Solution

Welfiness is a single Android fitness companion with five integrated pillars:

1. Account access and persistent session
2. Guided activity setup and live tracking
3. Activity log persistence and history browsing
4. Dashboard summaries (including weekly calories by activity)
5. Profile visibility and account controls

The app emphasizes low-friction tracking and understandable metrics: distance, speed, duration, calories, goals, and activity-type summaries. It supports multiple activity types (Running, Cycling, Weightlifting, Yoga, Boxing), including location-required and non-location workflows.

## User Stories

1. As a new user, I want to register an account, so that my fitness data is tied to my profile.
2. As a returning user, I want to log in quickly, so that I can resume tracking without re-entering profile data.
3. As a logged-in user, I want my session to persist across app restarts, so that I stay signed in.
4. As a user, I want input validation on login/register forms, so that mistakes are caught early.
5. As a user, I want to start Running from Home with one tap, so that workout initiation is fast.
6. As a user, I want to start Cycling from Home with one tap, so that I can track rides quickly.
7. As a user, I want to start Weightlifting from Home with one tap, so that gym sessions are easy to log.
8. As a user, I want to start Yoga from Home with one tap, so that low-impact sessions are represented.
9. As a user, I want to start Boxing from Home with one tap, so that all my training types are covered.
10. As a user, I want to set an activity title before tracking, so that logs are meaningful later.
11. As a user, I want to set a calorie goal before a session, so that I have a clear target.
12. As a user, I want location-based activities to request permission only when needed, so that permission prompts are relevant.
13. As a user, I want live route rendering on map for location-based activities, so that I can see my path in real time.
14. As a user, I want the route polyline to be visually clear, so that progress is readable during movement.
15. As a user, I want dark/light map route contrast to remain clear, so that visibility is consistent in all themes.
16. As a user, I want non-location activities to use a focused panel instead of map, so that the interface matches the workout type.
17. As a user, I want live distance, speed, duration, and calories while tracking, so that I can pace myself.
18. As a user, I want to stop and save a session, so that my effort is recorded in history.
19. As a user, I want saved sessions to appear in logs, so that I can review past workouts.
20. As a user, I want logs ordered by most recent first, so that latest activity is easiest to find.
21. As a user, I want Home to show my most recent sessions, so that I can quickly recall progress.
22. As a user, I want progress-to-goal percentages for recent sessions, so that target attainment is obvious.
23. As a user, I want weekly calories by activity shown on Home, so that I can balance training types.
24. As a user, I want weekly summary to include all activity types with 0 kcal where none logged, so that gaps are visible.
25. As a user, I want week boundaries to be Monday-Sunday, so that weekly analysis is consistent.
26. As a user, I want invalid/unknown timestamps excluded from weekly totals, so that summaries remain trustworthy.
27. As a user, I want Profile to show core body metrics and account info, so that I can confirm my setup.
28. As a user, I want to logout from Profile, so that I can secure my account on shared devices.
29. As a user, I want coherent visual style across screens and dark mode, so that the app feels polished.
30. As a user, I want reliable offline-visible logs after save, so that I can access history regardless of API fetch timing.
31. As a user, I want smooth navigation between tabs and tracking flow, so that using the app feels predictable.
32. As a user, I want meaningful error feedback when network operations fail, so that I understand what to retry.
33. As a user, I want the app to be responsive during tracking updates, so that stats feel live.
34. As a user, I want app behavior to remain stable across process restarts and lifecycle events, so that I do not lose confidence in data.
35. As a product owner, I want the architecture to remain modular and testable, so that features can ship faster with lower regression risk.

## Implementation Decisions

- **Architecture pattern:** Maintain layered architecture (`presentation`, `domain`, `data`) with dependency inversion through repository interfaces and use cases.
- **Dependency injection:** Keep Hilt modules as composition roots for networking, database, and repositories.
- **Remote contract handling:** Continue using an envelope-based API contract and DTO mapping to domain models to isolate transport changes.
- **Local persistence strategy:** Keep Room as the local source for activity logs and use reactive observation streams for UI state.
- **Session boundary:** Keep session management in a dedicated module with persistent storage + in-memory state flow for current user.
- **Tracking engine boundary (deep module):** Treat live tracking engine as the core deep module encapsulating location handling, timers, and calorie/distance/speed computation behind a stable snapshot interface.
- **Dashboard aggregation boundary (deep module candidate):** Evolve weekly and future analytics into a dedicated aggregation component that accepts logs and time window policy, returning deterministic summaries.
- **Activity taxonomy:** Canonicalize activity types to a fixed product list (Running, Cycling, Weightlifting, Yoga, Boxing) for dashboard and setup consistency.
- **Weekly analytics policy:** Monday-start weekly scope with strict date parsing and exclusion of unparseable entries.
- **UI composition strategy:** Keep Home as KPI-first (weekly summary above recents), then actionable starts and historical context.
- **Theme/token strategy:** Continue resource-token based dimensions/colors for maintainability and dark-mode overrides.
- **Navigation strategy:** Keep single-nav-graph flow from auth to core tabs and tracking setup/live sessions.
- **Error handling strategy:** Expose errors through UI state models; avoid leaking transport specifics into views.
- **Data integrity strategy:** Prefer trustworthy aggregates (exclude malformed dates) over permissive but potentially incorrect totals.
- **Performance strategy:** Use Flow-based state streams and lightweight on-device transforms for dashboard summaries.
- **Scalability path:** Design aggregation and tracking boundaries to support future features (custom ranges, charts, streaks, achievements) without rewriting presentation layers.

## Testing Decisions

- **Definition of a good test:** A good test validates externally observable behavior (inputs/outputs, displayed state, persisted results, navigation outcomes) rather than implementation details or private internals.
- **Priority modules to test:**
  - Authentication and session lifecycle behavior
  - Live tracking engine outputs across activity types
  - Save-and-observe log pipeline (remote save + local insert + flow updates)
  - Dashboard summary aggregation (weekly, per activity, zero-fill, date filtering)
  - Home presentation state rendering logic
  - Logs ordering and binding
  - Profile load/logout behavior
- **Deep-module-first tests:**
  - Tracking engine: deterministic snapshots from controlled location/time inputs
  - Analytics aggregation: deterministic totals from controlled log/date fixtures
- **Repository-level tests:** Ensure mapping and persistence behavior remains contract-correct when API responses vary.
- **ViewModel tests:** Validate state transitions for loading/success/error and expected computed summaries.
- **UI tests (critical-path):** Cover auth -> home -> tracking setup -> live tracking -> save -> logs visibility.
- **Regression tests:** Preserve route rendering visibility behavior and weekly summary placement/format.
- **Prior art in codebase:** Existing architecture relies on use cases, repositories, Room flows, and state-driven ViewModels; tests should follow the same boundary-driven style.

## Out of Scope

- Wearable integrations and hardware sensor pairing
- Social feeds, friends, and competitions
- Nutrition tracking and meal planning
- AI coaching plans and adaptive training prescriptions
- Rich charting dashboard (bar/line/pie) in initial baseline
- Cross-platform clients beyond Android
- Payment/subscription plans
- Advanced profile editing and account recovery workflows
- Full backend redesign or API versioning in this PRD
- Enterprise/admin analytics

## Further Notes

- This PRD covers the **whole project baseline** and immediate product direction, not a single isolated feature.
- The strongest long-term maintainability gains come from formalizing two deep modules:
  - **Live Tracking Engine**
  - **Dashboard Analytics Aggregator**
- If timestamp normalization is introduced later (typed date-time at storage boundaries), weekly and future period analytics become simpler and safer.
- Future iterations should prioritize: period filters, trend deltas, chart visualizations, and habit/streak indicators after baseline reliability is fully tested.
