# Product Specification: HabitTracker

**Status:** Draft
**Target:** `apps/habit-tracker`
**Author / Date:** AI Agent, 2026-09-03

---

## 🎯 Executive Summary
HabitTracker is an offline-first Android application designed to help users track daily activities and quantifiable habits
(e.g., water intake in liters, stretching sessions, steps). The app provides visual feedback through linear graphs and
reference averages, helping users stay consistent with their goals.

## 🏗️ Architecture & Scope
- **App/Feature Type:** Full App
- **Module Structure:**
  - `:domain`: Models and repository interfaces.
  - `:data`: Supabase integration + Room persistence + Sync logic.
  - `:feature:auth`: Login/Signup.
  - `:feature:dashboard`: Main list of habits and daily tracking.
  - `:feature:habit-detail`: Linear graphs and statistics.
  - `:feature:habit-editor`: Create/Edit habit definitions.
- **Offline Strategy:** Offline-first. Room as the primary source of truth, syncing to Supabase in the background.
- **Authentication:** Required (Supabase Auth).
- **Backend Service:** Supabase (PostgreSQL + RLS + GoTrue).

---

## 🧭 Navigation Structure
The app uses a **Bottom Navigation Bar** with the following primary destinations:
1. **Habits (Home):** Access to the daily dashboard and habit list.
2. **Profile:** User settings, account management, and logout.

---

## 👤 User Experience
### Actors
- **Primary:** Authenticated User (syncs data across devices).

### User Flows & Stories
1. **Onboarding:** User signs up → App automatically populates "Preset" habits (Water, Stretching, Steps) so the dashboard isn't empty.
2. **Daily Tracking:** User opens the dashboard → Sees a list of tracking items (e.g., Water, Stretching) → Taps "+" on "Water" → Enters amount (e.g., 0.5L) → Entry is saved and graph updates.
3. **Habit Management:** User goes to "Add Habit" → Defines a custom habit "Protein" with unit "grams" → Chooses a color → Habit appears on the dashboard.
4. **Progress Visualization:** User taps on a habit → Views a linear graph showing **daily totals** over the last 30 days → Sees a dashed horizontal line representing their daily average.
5. **Account Management:** User goes to Profile → Can see their email, toggle app settings, or log out.

### Screens (MVI Panes)
| Screen Name | Route | Purpose | Key UI Components | Primary Intents |
|-------------|-------|---------|-------------------|-----------------|
| `AuthPane` | `auth` | Login/Signup | Supabase Auth Form | `Login`, `SignUp` |
| `HabitListPane` | `habits` | Daily list & quick entry | Habit Cards, Progress Bars | `AddEntry`, `SelectHabit` |
| `HabitDetailPane` | `habit/{id}` | Statistics & Graphs | Linear Graph (Daily Totals) | `ChangeTimeRange` |
| `HabitEditorPane` | `habit/edit/{id?}` | Create/Modify habits | Form (Name, Unit, Color) | `SaveHabit`, `DeleteHabit` |
| `ProfilePane` | `profile` | User Settings | Profile Header, Logout Button | `Logout`, `UpdateSettings` |

> [!TIP]
> **Graph UI:** Use the Design System's expressive tokens. The graph line should be bold, and the average line should be a subtle dashed overlay.

---

## 📊 Data & Domain Logic
### Domain Models
```kotlin
data class Habit(
    val id: String,
    val name: String,
    val unit: String, // e.g., "liters", "times", "grams"
    val colorHex: String,
    val isPreset: Boolean = false
)

data class HabitTrackingEntry(
    val id: String,
    val habitId: String,
    val value: Float,
    val timestamp: Instant
)
```
*Note: `userId` is handled at the Data layer via Supabase Auth headers and PostgreSQL RLS. The domain layer remains clean of infrastructure concerns.*

### Repository Operations
- **`HabitRepository`**:
    - `observeHabits(): Flow<List<Habit>>`
    - `saveHabit(habit: Habit): Result<Unit>`
    - `deleteHabit(id: String): Result<Unit>`
- **`HabitTrackingRepository`**:
    - `observeDailyTotals(habitId: String, days: Int): Flow<List<Pair<LocalDate, Float>>>`
    - `addEntry(habitId: String, value: Float): Result<Unit>`
    - `getDailyAverage(habitId: String): Flow<Float>`

---

## ☁️ Supabase Setup Plan
### 1. Database Schema (PostgreSQL)
```sql
-- Habits Table
CREATE TABLE habits (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES auth.users NOT NULL,
    name TEXT NOT NULL,
    unit TEXT NOT NULL,
    color_hex TEXT NOT NULL,
    is_preset BOOLEAN DEFAULT false,
    created_at TIMESTAMPTZ DEFAULT now()
);

-- Entries Table
CREATE TABLE entries (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID REFERENCES auth.users NOT NULL,
    habit_id UUID REFERENCES habits(id) ON DELETE CASCADE NOT NULL,
    value FLOAT NOT NULL,
    timestamp TIMESTAMPTZ DEFAULT now()
);

-- RLS (Row Level Security)
ALTER TABLE habits ENABLE ROW LEVEL SECURITY;
ALTER TABLE entries ENABLE ROW LEVEL SECURITY;

CREATE POLICY "Users can manage their own habits" ON habits
    FOR ALL USING (auth.uid() = user_id);

CREATE POLICY "Users can manage their own entries" ON entries
    FOR ALL USING (auth.uid() = user_id);
```

### 2. Auth Configuration
- Enable Email/Password provider in Supabase Console.
- Configure Redirect URLs for the Android app (e.g., `com.buildkt.habit-tracker://auth-callback`).

---

## ✅ Acceptance Criteria
- [ ] Supabase Auth integration for user registration and login.
- [ ] Offline-first tracking (data survives airplane mode).
- [ ] Dynamic unit support (liters, times, etc.).
- [ ] Linear graph implementation using Compose (or a library compatible with BuildKT).
- [ ] Dash line for "Average" reference on the detail screen.
- [ ] All UI uses **Material 3 Expressive** (20dp corners, Display typography).

---

## 🚫 Non-Goals & Out of Scope
- Social sharing of habits.
- Reminders/Notifications (reserved for V2).
- Exporting data to CSV.

---

