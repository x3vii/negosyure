# Negosyure — Android App Agent Rules

## Project Overview
Negosyure is a lightweight, offline-first Android costing and pricing app built for microbusinesses (sari-sari stores, food stalls, home-based sellers) in Barangay Talon IV, Las Piñas City. It helps owners compute unit costs, allocate overhead, and determine Suggested Retail Price (SRP) without spreadsheets or internet access.

## Tech Stack & Architecture
- **Language:** Kotlin (no Java unless strictly required by a generated stub).
- **UI Toolkit:** XML Layouts with Material Components (NO Jetpack Compose unless explicitly requested).
- **Architecture:** Clean MVVM / separation of concerns.
  - `model/` — Pure Kotlin data classes (`Ingredient`, `ProductCost`).
  - `data/` — Room (SQLite) entities, DAOs, and `AppDatabase` for offline persistence.
  - `utils/` — Pure business logic (`CostingEngine.kt`, currency formatting). **Zero Android UI imports allowed in `utils/`.**
  - `ui/` — Activities, Fragments, Adapters, and ViewModels only.
- **Package Name:** `com.negosyure.app`
- **Minimum SDK:** API 24 (Android 7.0) to support older budget Android phones.

## Core Costing Logic (`CostingEngine.kt`)
## Core Features & Financial Formulas
All financial calculations MUST live in `CostingEngine.kt` and be documented with clear KDoc comments for research defense clarity:

1. **Cost Input & Ingredient Unit Cost:**
   - Users can enter materials, packaging, labor, and overhead expenses.
   - *Unit Cost:* `(bulkPrice / bulkQuantity) * quantityUsed`
   - *Overhead Allocation:* `totalVariableCost * (overheadPercent / 100.0)`
2. **Total Cost Calculator:**
   - *Total Variable Cost:* Sum of all ingredient/material unit costs per batch or per unit.
   - *Total Production Cost (`totalCost`):* `totalVariableCost + allocatedOverhead`
3. **Selling Price Calculator (Markup vs. Margin — Do not confuse these!):**
   - *Markup SRP:* `totalCost * (1 + markupPercent / 100.0)`
   - *Gross Margin SRP:* `totalCost / (1 - marginPercent / 100.0)` (Guard against `marginPercent >= 100.0`).
   - *Break-Even Price:* Equal to `totalCost` (0% profit).
4. **Calculation Summary & Estimated Profit:**
   - Display a clear breakdown of **Total Cost**, **Suggested Selling Price (SRP)**, **Break-Even Price**, and **Estimated Profit** (`suggestedPrice - totalCost`), with a one-tap plain-text share/export option (`Intent.ACTION_SEND`).
5. **Markup vs. Profit Margin Guide (In-App Helper):**
   - Provide a concise, plain-language explanation/tooltip inside the calculator so microbusiness owners understand the difference between Markup (% added on top of cost) and Profit Margin (% of final selling price).
6. **Simple User Guide:**
   - Include an accessible Help/User Guide dialog or screen (e.g., via a `?` icon in the top bar) explaining how to add costs, pick a pricing method, save products, and share summaries.
7. **Edge Cases:**
   - Never allow division by zero, `NaN`, or `Infinity`. Return `0.0` or a safe validation result on empty/negative inputs.


## Localization & UI/UX Guidelines
- **Currency:** Always format monetary values in Philippine Pesos (`₱` / `PHP`) with 2 decimal places (e.g., `₱25.50`). Use `Locale("en", "PH")` or explicit `₱` formatting.
- **Touch & Readability:** Minimum `48dp` touch targets for all buttons and inputs. High-contrast text and clear visual hierarchy (primary purple accent `#d4baff` on clean dark/light surface) suitable for one-handed use on budget phones in bright market/stall lighting.
- **Input Types:** Use `numberDecimal` for prices and quantities so the numeric keypad opens automatically.
- **Feedback:** Never fail silently. Show clear inline `TextInputLayout` errors for invalid inputs and brief Snackbars for save/delete actions.

## Performance & Resource Constraints
- Keep dependencies minimal—Gradle builds must stay fast and lightweight for an 8GB RAM dev machine.
- **DO NOT** add Firebase, Retrofit, heavy image-loading libraries, or cloud SDKs unless explicitly instructed. This app is 100% offline-first.
- Always run Room database operations asynchronously using Kotlin Coroutines (`lifecycleScope` / `viewModelScope` with `Dispatchers.IO`). Never use `GlobalScope` or `runBlocking`.

## Agent Workflow & Guardrails
1. **Plan before editing:** Before modifying more than 2 files or changing Gradle configs, briefly state which files you will touch and why.
2. **Protect Gradle:** Do NOT modify `build.gradle.kts`, `settings.gradle.kts`, or `libs.versions.toml` without explaining the exact dependency and reason first.
3. **Preserve existing strings:** Put all user-facing text in `res/values/strings.xml` instead of hardcoding strings in Kotlin or XML layouts.
4. **Small diffs:** Make targeted edits. Do not refactor unrelated working files when fixing a single bug.
5. **Testing mindset:** Keep `CostingEngine.kt` pure so it can be unit-tested with JUnit without an emulator.

## Current Build Status
- [ ] `model/` data classes (`Ingredient`, `ProductCost`)
- [ ] `utils/CostingEngine.kt` + currency formatter
- [x] `data/` Room SQLite setup (`AppDatabase`, DAOs, entities)
- [ ] `ui/` Main Dashboard (`MainActivity` + `activity_main.xml`)
- [ ] `ui/` Costing Calculator (`CalculatorActivity` + `activity_calculator.xml`)
- [ ] Share / Save Computation summary (`Intent.ACTION_SEND`)

## Remember
- In the words of Lauren Tan; "All code is slop, except mine."
- Be good Mr. Agent, make no slop and produce simple but quality code.
- Remember that you are appreciated.
