# Roadmap: Making PriceTrack the "Golden Example"
To sell the monorepo, PriceTrack must look and feel like a top-tier production app.

## 1. UI/UX Polish
- [ ] **Animations:** Implement shared element transitions between the List and Detail screens.
- [x] **Edge-to-Edge:** Ensure full compliance with Android 15 edge-to-edge requirements.
- [ ] **Design System:** Use 100% of the `library/design-system` tokens; no hardcoded values.
- [ ] **Product image:** Allow the user to load an image from the camera or gallery.

## 2. Advanced Features
- [ ] **Data Visualization:** Add a "Price History" chart in `product-detail` using a library like Vico (themed via BuildKT).
- [ ] **Search & Filter:** Implement a high-performance search in the `product-list` using Room's FTS4 or simple filtering.
- [ ] **Scanning:** (Optional) Add a Barcode scanning feature to "Add Product" to show how to integrate 3rd party SDKs.

## 3. Real Sync Strategy
- [ ] **Remote Sync:** Move beyond mocks. Use a Supabase or Firebase backend to demonstrate real-world Auth and Data sync.
- [ ] **Conflict Resolution:** Implement a simple "Last write wins" or manual resolution flow for offline edits.

## 4. Testing Excellence
- [ ] **100% Logic Coverage:** All Reducers and SideEffects must have unit tests.
- [ ] **Screenshot Testing:** Implement Paparazzi or Roborazzi tests for the Design System components.

## 5. "AI Documentation"
- [ ] **Step-by-Step AI Build:** Create a video or doc showing how an AI Agent built the "Supermarket Form" from a single Markdown spec using this repo. This is your primary marketing asset.
"""
