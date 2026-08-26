# Global 1-Year Roadmap: BuildKT Launch

## Phase 1: Foundation & "Golden" Polish (Months 1-3)
- [x] **Code Cleanup:** Standardize all modules to match the `AGENTS.md` guidelines.
     - [x] Create CLEANUP_GUIDE.md
     - [x] Execute guide using agents (Phase 5 of 5 done)
- [x] **Material 3 Expressive:** Migrate design system and PriceTrack to the modern expressive styling.
- [x] **MVI Library Extraction:** Prepare `library/mvi` for standalone publishing.
     - [x] Add test to all the layers
     - [x] Improve documentation
     - [x] Remove UI Events class
     - [x] Remove ParallelSideEffect class
- [x] **Documentation:** Rewrite `FEATURE_GENERATION.md` to be a "Product Guide."
- [ ] **Golden Sample:** Finalize PriceTrack as the flagship reference app.

## Phase 2: Open Source Launch & Presence (Months 4-6)
- [ ] **Publish MVI:** Release `com.buildkt.mvi` to MavenCentral.
     - [ ] Create an example app
     - [ ] Copy mvi to the public repository
     - [ ] Publish to MavenCentral
     - [ ] Write document in medium
- [ ] **Landing Page:** Build a high-conversion website (Next.js/Tailwind) showcasing the "AX" speed.
- [ ] **Technical Content:** Publish 3-5 blog posts (Medium/Dev.to) on "Architecting Android Apps for AI Agents."
- [ ] **Community:** Open a Discord/Slack for early adopters.

## Phase 3: Productization & The "Boilerplate" (Months 7-9)
- [ ] **Paid Template:** Bundle the monorepo, Auth, and Design System into a downloadable product.
- [ ] **AI Prompt Library:** Create a repository of prompts for Cursor/Windsurf users to use with the template.
- [ ] **Beta Launch:** Invite 10-20 devs to use the paid template for a discounted price in exchange for testimonials.

## Phase 4: Scaling & Enterprise (Months 10-12)
- [ ] **Enterprise Tier:** Launch the support subscription model.
- [ ] **Marketplace:** Allow other devs to contribute "Feature Modules" (e.g., a Chat module) to your ecosystem.
- [ ] **V2 MVI:** Add Kotlin Multiplatform (KMP) support to the core library.
