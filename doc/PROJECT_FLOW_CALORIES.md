# WellFitness Flow (Logic Only)

This file explains only how the project works, how activities are tracked live, and how calories are calculated.

## 1) How The Project Works

1. User signs in.
2. User opens the fitness screen and chooses running.
3. Running screen has 3 parts:
   - Live tracking screen
   - Activity logs screen
   - Progress/goal screen
4. In live tracking, user starts tracking and the app begins:
   - recording movement path on map
   - calculating distance, speed, calories in real time
5. User can stop tracking and save the activity with a route name.
6. Saved activities appear in logs.
7. Progress screen compares current month totals against user goals.

---

## 2) Live Activity Tracking Flow

### Start
- User taps the start button.
- Timer starts.
- Location updates start.
- Map tracking is enabled.

### While Moving (Live GPS Loop)
For each new location point:
1. New point is added to the route path.
2. Distance is updated from previous point to current point.
3. Duration is updated from start time.
4. Speed is recalculated.
5. Calories are recalculated.
6. UI is refreshed (distance, speed, calories, time, and map path).

### Stop / Save
- User stops tracking.
- Final stats are shown.
- User enters route name and saves.
- Saved result becomes part of activity history and monthly totals.

---

## 3) Calorie Calculation (Exact Logic)

Calories use time-based MET formula:

`calories_kcal = round(MET * weight_kg * duration_hours)`

In this project:
- `MET = 9.8` (fixed value used in tracker setup)
- `weight_kg` = user weight from profile
- `duration_hours` = time from start tracking to current time
- Output is rounded to integer kcal

Meaning:
- Longer duration -> more calories
- Higher body weight -> more calories
- MET value stays constant in current logic

---

## 4) Live Tracking Gaps / Current Limitations

- Cycling flow is incomplete compared to running flow.
- If user saves before first live stats update, there is crash risk.
- Calorie model uses fixed MET (no pace zones, no heart-rate input).
- Goal progress UI mapping should be rechecked for correct label/progress pairing.

---

## 5) AI Input Context (Logic Focused)

Use this prompt for another AI:

```
Analyze a fitness app flow with this behavior:

- User logs in, opens running, starts live tracking.
- Live loop receives GPS points and updates map route + stats in real time.
- Stats include distance, speed, duration, calories.
- Calories are calculated as:
  calories_kcal = round(MET * weight_kg * duration_hours)
  with MET fixed at 9.8.
- User can stop and save activity.
- Logs show saved activities.
- Progress compares monthly totals to monthly goals.

Focus only on:
1) activity tracking logic quality,
2) live tracking edge cases,
3) calorie formula improvements,
4) reliability of start/stop/save flow.
```

