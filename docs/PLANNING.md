# RepForge — Product Planning & Specification (Pure Push-Up Edition)

## Vision
A **distraction-free, 100% offline Android push-up challenge app** designed with a stark **brutalist Black & White Swiss editorial UI** (`#FFFFFF` background, `#000000` ink & borders, `0.dp` sharp corners everywhere).

## Scope
- **ONLY Push-Ups**: No pull-ups, squats, planks, sit-ups, lunges, or other exercises anywhere.
- **100% Offline**: Zero `INTERNET` permission, zero accounts, zero fake social feeds/leaderboards, zero ads.

## Screens & Bottom Navigation
Bottom bar: `MY PLAN` | `CHALLENGES` | **`[+]`** (solid black quick-start square) | `PRACTICE` | `PROFILE`
1. **Splash**: Pure white canvas, black geometric push-up figure -> square logo + `REPFORGE`.
2. **Onboarding (3 steps)**: Safety Notice -> Max Push-Ups (0 or guided test), days/week, reminder -> Week 1 preview.
3. **MY PLAN**: Collapsible Form Library, `100 PUSH-UPS` goal box, dashed zig-zag `YOUR PATH`, `VIEW FULL PATH`, `TODAY` set cards + `DO IT`, offline `Path coach` (`Easier / Rebalance / Harder` + quick Q&A), `Reset path`.
4. **CHALLENGES**: Daily Push-Up Challenge, Weekly Volume Route, 30-Day Push-Up Grid, Ghost Mode, Max Test, Badges.
5. **PRACTICE**: Day/Week/Month/Year switcher, date strip, black Reps card + Streak card, Training Insights (`This week`, `Consistency`, `Avg / day`), 12-week square B&W heatmap, `UP / TRY / NOTE` insights, flat black progression bar chart, Fitness Journey milestones, kcal estimate, workout history.
6. **PROFILE**: Black circle avatar, editable display name, JSON Export/Import, `LVL` rank card + XP bar, 5-column stats strip, monochrome Settings rows.
7. **WORKOUT (full-screen)**: Giant sharp B&W tap zone (`1 tap = +1 rep`), undo, debounced proximity sensor, rest timer, pause, finish early, keep screen on, session restore, B&W summary.

## Key Decisions
- Pure B&W `lightColorScheme` with `SharpShapes` (`0.dp` everywhere) replacing the earlier dark/orange rounded theme per user feedback and reference screenshots (`~/Pictures/111/`).
- Strictly single-exercise catalog (`ExerciseCatalog.standardPushUp`) — beginners entering `0` max push-ups start gently with small push-up sets (`3–4` reps).
- Manual DI (`AppContainer`), `AlarmManager` local reminders, `RemoteViews` B&W streak widget, SAF JSON backup.
