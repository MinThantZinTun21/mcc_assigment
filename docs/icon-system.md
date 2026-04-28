# Welfiness Custom Icon System

## Icon strategy and mapping

### Inventory table

| icon_name | usage_context | screen | semantic_meaning |
|---|---|---|---|
| `wf-home` | Bottom navigation item | Main shell bottom nav | App home and quick start surface |
| `wf-logs` | Bottom navigation item | Activity logs screen | Historical trend and workout history |
| `wf-profile` | Bottom navigation item | Profile screen | Personal account and body profile |
| `wf-running` | Start action button, activity preview icon | Home, Tracking setup | Human locomotion/cardio workout |
| `wf-cycling` | Start action button, default activity icon | Home, Tracking setup | Wheel-based outdoor cardio route |
| `wf-weightlifting` | Start action button, activity preview icon | Home, Tracking setup | Strength set/rep resistance training |
| `wf-yoga` | Start action button, activity preview icon | Home, Tracking setup | Breath-centric mindful mobility practice |
| `wf-boxing` | Start action button, activity preview icon | Home, Tracking setup | Impact interval and striking workout |

## Design system definition

- Style: `Outline` (single visual language across all icons)
- Grid: `24x24`
- Stroke width: `1.8`
- Stroke caps/joins: `round`
- Corner geometry: rounded path corners, no sharp 90-degree terminals unless semantically necessary
- Padding rule: primary forms stay inside a visual safe area of roughly `2dp` inset from viewport edges
- Alignment rule: anchors and terminals align to half-pixel optical rhythm (e.g., `.5` coordinates) for sharper low-size rendering
- Optical balance:
  - Keep visual center near `12,12` even when metaphor is directional (running/cycling)
  - Avoid oversized heads/wheels in figurative icons
  - Use 2-5 strokes per icon to preserve legibility at `16dp`

## Naming convention

- File naming: `kebab-case`
- Prefix: `wf-`
- Android vector drawable resource names mirror SVG names with underscores:
  - SVG: `wf-running.svg`
  - Android: `ic_wf_running.xml`

## Recommended usage sizes

- Compact controls: `16dp`
- Buttons and list actions: `20dp`
- Primary navigation and activity CTAs: `24dp` (default)
- Feature emphasis / hero cards: `32dp` to `64dp`

## Variants

- Active/inactive state: use tint color tokens (already wired via bottom-nav selector and Material button tinting)
- Light/dark mode: use `currentColor` in SVG and tint/theme colors in Android
- Filled variant: not used in this iteration to keep strict consistency and reduce visual noise

## Export locations

- SVG exports: `app/src/main/assets/icons/`
- Android vectors used by UI: `app/src/main/res/drawable/`

## Per-icon output

### Icon Name: `wf-home`
- Usage: Bottom navigation `Home`
- Meaning: Entry point to activity start hub
- Design rationale: House frame + centered door to signal primary root destination
- SVG code: see `app/src/main/assets/icons/wf-home.svg`

### Icon Name: `wf-logs`
- Usage: Bottom navigation `Logs`
- Meaning: Progress history and workout timeline
- Design rationale: Framed chart line (container + rising trend) to avoid generic clock/history symbol
- SVG code: see `app/src/main/assets/icons/wf-logs.svg`

### Icon Name: `wf-profile`
- Usage: Bottom navigation `Profile`
- Meaning: Personal identity and account info
- Design rationale: Head + shoulder arc with balanced proportions for clarity at 16dp
- SVG code: see `app/src/main/assets/icons/wf-profile.svg`

### Icon Name: `wf-running`
- Usage: Start Running CTA, setup preview
- Meaning: Forward motion and cardio effort
- Design rationale: Dynamic torso-leg-arm diagonals emphasize movement instead of generic play triangle
- SVG code: see `app/src/main/assets/icons/wf-running.svg`

### Icon Name: `wf-cycling`
- Usage: Start Cycling CTA, setup default preview
- Meaning: Route-based wheel activity
- Design rationale: Twin wheels + frame bridge to encode bicycle context directly
- SVG code: see `app/src/main/assets/icons/wf-cycling.svg`

### Icon Name: `wf-weightlifting`
- Usage: Start Weightlifting CTA, setup preview
- Meaning: Repetition-based resistance session
- Design rationale: Symmetric barbell with compact plates communicates structured set training
- SVG code: see `app/src/main/assets/icons/wf-weightlifting.svg`

### Icon Name: `wf-yoga`
- Usage: Start Yoga CTA, setup preview
- Meaning: Centered posture and controlled breath
- Design rationale: Seated meditative skeleton with stable base curve, distinct from generic leaf/lotus icon
- SVG code: see `app/src/main/assets/icons/wf-yoga.svg`

### Icon Name: `wf-boxing`
- Usage: Start Boxing CTA, setup preview
- Meaning: Glove impact training
- Design rationale: Wrapped glove silhouette and cuff contour for quick sports recognition
- SVG code: see `app/src/main/assets/icons/wf-boxing.svg`

## Optional UX enhancements

- Micro-animations:
  - Running/cycling: 120-180ms subtle forward nudge on press
  - Logs: short line-draw reveal on first load
  - Profile: gentle scale-in (1.0 -> 1.06 -> 1.0) on selection
- Icon-to-text pairing improvements:
  - Keep explicit activity text (`Start Running`) because domain icons are intentionally semantic, not decorative
  - Avoid icon-only primary CTAs in setup flow
- Unclear/redundant usage flagged:
  - Previous reuse of compass icon for unrelated activities (cycling/yoga/boxing) reduced semantic clarity; replaced with dedicated symbols
  - Previous use of system nav icons mixed metaphors and stroke styles; replaced with one visual language
