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
com.example.firstapplication
├── MainActivity.java                  — single-Activity host; wires BottomNavigationView → fragments
│
├── fragments/
│   ├── HomeFragment.java              — dashboard: level card, XP bar, streak, active quests
│   ├── QuestsFragment.java            — tabbed Active/Completed lists + FAB
│   ├── MeditateFragment.java          — focus session timer, slider, XP preview
│   ├── ShopFragment.java              — XP balance + 2-column reward grid
│   └── ProfileFragment.java           — avatar, stats, notification toggles
│
├── models/                            — (to be added) Quest, ShopItem, UserProfile POJOs
├── controllers/                       — (to be added) XpController, QuestController, MeditateController
└── adapters/                          — (to be added) QuestAdapter, ShopAdapter
```

### Resource Structure
```
res/
├── color/
│   └── bottom_nav_color.xml           — selector: purple_light (selected) / nav_inactive (default)
├── drawable/
│   ├── ic_nav_home.xml                — house vector icon
│   ├── ic_nav_quests.xml              — shield vector icon
│   ├── ic_nav_meditate.xml            — concentric rings icon
│   ├── ic_nav_shop.xml                — shopping bag icon
│   ├── ic_nav_profile.xml             — person silhouette icon
│   ├── circle_avatar_bg.xml           — oval shape for profile avatar placeholder
│   └── bg_difficulty_badge.xml        — rounded rect for difficulty labels
├── layout/
│   ├── activity_main.xml              — ConstraintLayout: FrameLayout + BottomNavigationView
│   ├── fragment_home.xml              — NestedScrollView: greeting, level/XP card, streak card, quest list
│   ├── fragment_quests.xml            — ConstraintLayout: TabLayout + two RecyclerViews + FAB
│   ├── fragment_meditate.xml          — ConstraintLayout: CircularProgressIndicator, slider, button
│   ├── fragment_shop.xml              — ConstraintLayout: XP balance card + grid RecyclerView
│   ├── fragment_profile.xml           — NestedScrollView: avatar, stats card, notification toggles
│   ├── item_quest_card.xml            — full-width card (Quests fragment vertical list)
│   ├── item_quest_card_compact.xml    — 180dp card (Home fragment horizontal scroll)
│   └── item_shop_card.xml             — grid card with icon, name, cost, Redeem button
├── menu/
│   └── bottom_nav_menu.xml            — 5 nav items: Home, Quests, Meditate, Shop, Profile
└── values/
    ├── colors.xml                     — brand colours, backgrounds, difficulty tints
    ├── strings.xml                    — all user-facing strings
    └── themes.xml                     — Material3 dark gaming theme (also values-night/)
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
- `CardView` showing current level and XP progress bar (`LinearProgressIndicator` with `trackCornerRadius`)
- `RecyclerView` for active quests (horizontal scroll, uses `item_quest_card_compact.xml`)
- Daily streak counter widget

**Quests Fragment**
- `TabLayout` with two tabs: *Active* and *Completed*
- `RecyclerView` with `CardView` items showing quest name, difficulty badge, XP reward, and time remaining
- FAB (Floating Action Button) to create a new quest
- Difficulty badge colours: Green = Easy (`#4CAF50`), Orange = Medium (`#FF9800`), Red = Hard (`#F44336`)

**Meditate Fragment**
- Large circular countdown timer (`CircularProgressIndicator`, 200dp, overlaid with `TextView`)
- Duration picker (`Slider`, 1–60 min, step = 1)
- Start/Cancel `MaterialButton`
- XP reward preview label ("Complete for +X XP", 10 XP per minute)

**Shop Fragment**
- `RecyclerView` grid layout (`GridLayoutManager`, 2 columns)
- XP balance shown prominently at top
- Each item card shows icon emoji, name, cost, and a "Redeem" `MaterialButton` (disabled if insufficient XP)

**Profile Fragment**
- User avatar placeholder (`ImageView` with `circle_avatar_bg` oval drawable)
- Level, title/badge display
- XP total and stats summary (3-column stat row: Level / Total XP / Quests Done)
- `SwitchCompat` toggles for notification preferences (Daily Reminder, Streak Alert, XP Updates)

---

## Colour Reference

| Token             | Hex       | Usage                          |
|-------------------|-----------|--------------------------------|
| `purple_primary`  | `#7B2FBE` | Primary buttons, indicators    |
| `purple_light`    | `#9C4FE0` | Active nav icons, level text   |
| `purple_dark`     | `#5A1A9A` | Pressed states                 |
| `gold_xp`         | `#FFB300` | XP values, streak, cost labels |
| `bg_dark`         | `#1A1A2E` | Window / screen background     |
| `bg_surface`      | `#16213E` | Cards, tab bar                 |
| `bg_card`         | `#0F3460` | Progress track, inner fills    |
| `nav_background`  | `#0D0D1A` | Bottom navigation bar          |
| `difficulty_easy` | `#4CAF50` | Easy badge                     |
| `difficulty_medium`| `#FF9800`| Medium badge                   |
| `difficulty_hard` | `#F44336` | Hard badge                     |

---

## Next Steps / Backlog

- [ ] `QuestAdapter.java` — RecyclerView adapter for quest cards
- [ ] `ShopAdapter.java` — RecyclerView adapter for shop item cards
- [ ] `Quest.java` model POJO
- [ ] `ShopItem.java` model POJO
- [ ] `UserProfile.java` model POJO
- [ ] `XpController.java` — XP accumulation, levelling thresholds
- [ ] `QuestController.java` — CRUD for quests, completion logic
- [ ] `MeditateController.java` — countdown timer, XP grant on completion
- [ ] Room database integration for persistent storage
- [ ] SharedPreferences for notification toggle persistence
- [ ] New Quest creation dialog / bottom sheet
