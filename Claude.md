# CLAUDE.md — QuestLife (Habit Builder App)

## Project Overview

A gamified self-help Android application that helps users build positive habits and manage their lives through video game-inspired mechanics. The app targets users who struggle with self-motivation and regulation by turning daily tasks and healthy habits into structured quests with XP rewards, levelling, and a personalised shop.

The core philosophy is **behavioural change through gamification** — making habit formation engaging enough to compete with the instant-gratification culture of social media and mobile games.

---

## Development Environment

- **IDE:** Android Studio Ladybug (Panda) 2
- **Language:** Java
- **Min SDK:** API 26 (Android 8.0) — required for Activity Recognition API
- **Target SDK:** API 35 (Android 15)
- **Build System:** Gradle (Groovy DSL)

---

## Project Architecture

### Pattern
**MVC (Model-View-Controller)** — keep business logic out of Activities. Use separate Manager/Controller classes for XP, quests, and meditation state.

### Package Structure
```
update package or project layout structure as you add files and features
```

---

## Navigation Structure

The app uses a **Bottom Navigation Bar** (`BottomNavigationView`) as the primary navigation pattern. All main sections are accessible from every screen.

### Bottom Nav Tabs (in order)
1. **Home** — Dashboard with active quests summary, XP bar, and daily overview
2. **Quests** — List of short-term and long-term quests; create new quest button
3. **Meditate** — Meditation/focus timer session launcher
4. **Shop** — XP exchange store for rewards
5. **Profile** — User stats, level, badges/titles, notification settings

### Navigation Implementation
- Use a single `MainActivity` hosting a `Fragment` container
- Each tab swaps in the corresponding `Fragment` (do **not** launch new Activities for tab switches)
- Use `FragmentManager` with `replace()` and `addToBackStack` only where back navigation makes sense
- Tab re-selection should scroll to top if a list is present

---

## UI Layout Guidelines

### General
- Follow **Material Design 3** guidelines throughout
- Use `ConstraintLayout` as the root layout for all screens
- Dark theme preferred (gaming aesthetic) — define both light and dark theme colours in `themes.xml`
- Primary accent colour: purple/violet (`#7B2FBE` suggested) — evokes RPG/game feel
- Secondary accent: gold/amber (`#FFB300`) — used for XP, currency, rewards
- Background: dark navy or charcoal (`#1A1A2E` or `#121212`)

### Typography
- Use **Roboto** (default) with bold weights for stats and XP values
- Consider a display font for level/title headings (load via Google Fonts in `res/font/`)

### Key UI Components per Screen

**Home Fragment**
- `CardView` showing current level and XP progress bar (`ProgressBar` or custom)
- `RecyclerView` for active quests (horizontal scroll)
- Daily streak counter widget

**Quests Fragment**
- `TabLayout` with two tabs: *Active* and *Completed*
- `RecyclerView` with `CardView` items showing quest name, difficulty badge, XP reward, and time remaining
- FAB (Floating Action Button) to create a new quest
- Difficulty badge colours: Green = Easy, Orange = Medium, Red = Hard

**Meditate Fragment**
- Large circular countdown timer (custom `View` or `CircularProgressIndicator`)
- Duration picker (`NumberPicker` or slider)
- Start/Cancel button
- XP reward preview label ("Complete for +X XP")

**Shop Fragment**
- `RecyclerView` grid layout (`GridLayoutManager`, 2 columns)
- XP balance shown prominently at top
- Each item card shows name, cost, and a "Redeem" button (disabled if insufficient XP)

**Profile Fragment**
- User avatar placeholder (`ImageView` with circular crop)
- Level, title/badge display
- XP total and stats summary
- `SwitchCompat` toggles for notification preferences

