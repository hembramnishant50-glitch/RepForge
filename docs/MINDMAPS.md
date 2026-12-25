# RepForge — Mindmaps & System Diagrams (Pure Push-Up B&W Edition)

## 1. App Mindmap
```mermaid
flowchart LR
    ROOT["RepForge\n(100 Push-Ups • B&W • Offline)"]
    ROOT --> ONB["Onboarding (3 steps)"]
    ROOT --> NAV["Bottom Nav"]
    ROOT --> ENG["Domain Engines"]
    ROOT --> EXTRA["Extras"]

    ONB --> O1["Animated Push-Up Splash"]
    ONB --> O2["Safety Notice"]
    ONB --> O3["Max Push-Ups + Guided Test"]

    NAV --> N1["MY PLAN\n(Zig-Zag Path, TODAY, Coach)"]
    NAV --> N2["CHALLENGES\n(Daily, Weekly Route, 30-Day, Ghost)"]
    NAV --> N3["[+] Black Square\n(Instant Push-Up Workout)"]
    NAV --> N4["PRACTICE\n(Stats, Heatmap, Bars, Insights)"]
    NAV --> N5["PROFILE\n(LVL, 5-Stat Strip, Settings)"]

    ENG --> E1["RepCounter + Proximity FSM"]
    ENG --> E2["PlanProgressionEngine (42d)"]
    ENG --> E3["StreakEngine (Rest + Freeze)"]
    ENG --> E4["XpEngine + AnalyticsEngine"]

    EXTRA --> X1["AlarmManager Reminders"]
    EXTRA --> X2["B&W Streak Widget"]
    EXTRA --> X3["JSON Backup Export/Import"]
```

## 2. Navigation Graph
```mermaid
flowchart TD
    Launch["Cold Launch"] --> Splash["SplashScreen (B&W)"]
    Splash --> Onb{"Onboarded?"}
    Onb -- No --> S1["Safety"] --> S2["Max Push-Ups"] --> S3["Plan Preview"] --> MyPlan
    Onb -- Yes --> MyPlan["MY PLAN"]
    MyPlan <--> Challenges["CHALLENGES"]
    MyPlan <--> Practice["PRACTICE"]
    MyPlan <--> Profile["PROFILE"]
    MyPlan -- "DO IT / Path Node" --> Workout["WorkoutScreen\n(1 Tap = +1 Rep)"]
    Challenges -- "Start" --> Workout
    MyPlan -. "[+] Square" .-> Workout
    Workout --> Summary["B&W Summary"] --> MyPlan
```

## 3. Adaptive 42-Day Path State Machine
```mermaid
stateDiagram-v2
    [*] --> TrainingDay
    TrainingDay --> Passed : >= 90% target
    TrainingDay --> Crushed : >= 115% target
    TrainingDay --> Miss1 : < 90% (1st miss)
    TrainingDay --> Miss2 : < 90% (2nd consecutive)
    TrainingDay --> MaxTest : Day 14, 28, 42
    Passed --> NextStep : +2% upcoming
    Crushed --> NextStep : +6% upcoming
    Miss1 --> RetryDay : Hold targets
    Miss2 --> RetryDay : Ease -15%
    MaxTest --> NextStep : Recalibrate remaining path
    Coach["Offline Path Coach"] --> Easier["-15%"]
    Coach --> Rebalance["Reset to max"]
    Coach --> Harder["+12%"]
```
