# Performance milestone – Asgard guide

## Implemented
- Quantized horizontal composition window with one hour overscan on touch and two on TV, plus nearest neighbours and the focused cell for remote navigation. Full underlying timeline and archive gap calculation are retained.
- Reuse nonempty database rows common to neighbouring vertical windows; evict rows outside the current window. Empty rows retry upon the next window transition, and a new EPG generation invalidates the window.
- Long jumps to Now use a direct scroll, avoiding animation through hours of hidden cells. Short jumps retain animation.
- Page-level settings/clock instead of per-row settings collectors; the clock observes the navigation screen and app lifecycle.
- Project channel-list input before recomputing groups, ignoring unrelated quality/audio/VOD/reminder changes but retaining filters, locks and copies.
- Atomic repository initialization, startup housekeeping on the repository worker and optional DB compaction deferred while a player is open.
- Stable TV preview can enrich a single airing from local storage after navigation settles; no additional EPG feed or program image is requested.

## Deterministic test scope
The 48-hour fixture contains 192 fifteen-minute programs per channel. A three-hour mobile viewport composes 20 cells and the TV viewport 30 (including two adjacent candidates), versus 192 for full-axis composition. This tests the composition policy, not measured FPS or RAM.
The 24-row overlap fixture scrolls eight rows: 8 rows require a new read instead of 24. Empty schedules still retry, and off-window rows are evicted.

## Device validation required before stable delivery
Use Android phone and Chromecast 4K. Record cold and warm guide opening, 30 seconds of vertical/horizontal scrolling and D-pad navigation, return to a category from a playing channel and resume after backgrounding. Test sparse listings, catch-up, filters, large font and TalkBack. Record frame timing and memory via Android Studio/Perfetto or adb; compare the same playlist / device / guide interval against the previous build. Do not infer measured CPU, memory, or battery improvements from the deterministic policy tests.

## Sportshub regression gate
- Guide presentation is a read-only viewport, never an EPG import or publication boundary. Preserve the existing refresh interval and guide generation notifications, successful previous imports on refresh failure, complete selected-channel schedules, and Sports Hub-only playlists even when excluded from browsing.
- The real SQLite/HTTP integration test checks Sports Hub-only data before/after a narrow guide read, after hiding a browsing group, and after a refreshed program title. Include the existing sports matcher, guide words/exclusions, event listings, page/rows, navigation, header and root activity tests in CI.
- Real device checks: keep the guide's layout and current focus/scroll, check live and upcoming sports and channel matching before/after a scheduled guide refresh while playback is active and after returning from the player. Verify TV guide, sports overlays, multiview and return path; no APK delivery until the meaningful milestone and this test gate are satisfied.

## First verification (2026-12-30)
- CI run 52634090396 compiled successfully and executed 127 tests: 126 passed; the remaining test could not establish initial focus on the active TV navigation tab. All included Sportshub and EPG tests passed.
- The TV-only navigation bar now explicitly requests keyboard input mode and declares active tabs eligible for focus, with a bounded second-frame retry after attachment. Touch navigation and visual styling are unchanged. Keep the failing D-pad test intact; do not bypass it. Host reports are retained even on failure. Generate the Android ARM and universal test packages only if the full regression suite succeeds.

## Skyworth fresh-install TV usability regression
- Real-device report after the 2026-12-30 test APK: enlarged full-width TV top menu and difficult remote navigation, with a new installation (the empty playlist is expected, not evidence of lost data).
- Keep this independent Nuvio-based Valhalla IO layout; restore a compact, token-based Nuvio-style menu on TV, reserve selected state separately from focus, and make left/right destinations explicit. Preserve the existing mobile navigation and all EPG/Sportshub data paths.
- Keep persistent nav focus across TV root tab switches. Only the active TV page stays mounted. The fresh Live-TV page exposes the setup action directly with readable contrast and a deterministic Up destination; Danish empty-state translation added. Configured playlists retain header actions and the Manage/Update overflow is reachable via Up from the last header action.
- Exercise the real RootTabHost and playlist setup action with D-pad selection, Down, Up and OK, in addition to the prior isolated remote test. Include existing mobile navigation and root host tests. On Skyworth and Chromecast 4K verify first launch, tab changes, playlist setup and settings, country/category priority, TV-guide return/focus, sport and active playback. Do not mark the device issue fixed before real-device confirmation.
