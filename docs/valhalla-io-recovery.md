# Valhalla IO recovery baseline

**Project:** Valhalla IO, the independent NuvioPlusIPTV-Mobile fork at `ValhallaDK/ValhallaTV-Mobile`. Not ValhallaTV (`ValhallaDK/Valhalla`); that separate project must not be changed.

## Incident and checkpoint

The user reported that the latest Skyworth Android TV build was difficult to navigate on a fresh install despite passing CI. The recovery checkpoint is commit `61c5ab57a9d61ab1621ebed9ea87b3bdc50bcdec`, before `bf41616f13da` introduced device-aware TV navigation and remote-focus changes. This is a suspected regression boundary, not a proven last-known-good physical-TV build. Earlier mobile/Chromebook success does not establish Skyworth compatibility.

The recovery branch restores the application source, resources, Gradle build files, and Android manifest from the checkpoint exactly. Compared with that checkpoint, only this document, AGENTS.md, and the Valhalla CI workflow change. It retains prior playlist category selection and priority, guide return behavior, QR-first login and Android TV launcher registration present at the checkpoint. Later Asgard styling, scoped EPG changes, dual-ARM packaging and blue assets are preserved on the original main history, not present in the recovery reference. Reintroduce those separately when safe. The branch does not rewrite main or ship a new APK by default.

## Validation gates

1. Run baseline host regression tests, including QR, category selection/priority, playback/guide return, EPG and Sports Hub, before enabling any new TV work. Confirm the results; skipped or missing tests do not count as a pass.
2. Establish original Nuvio-based UI behavior on Skyworth/Chromecast and phone: launcher and fresh setup, QR or standard authentication, playlist import and selection, D-pad directional movement/OK/back, tab switching and settings, TV guide scroll and selected category, live playback and return to the correct channel category, Sports Hub with normal/sparse EPG. Clearly distinguish physical device results from CI.
3. Diagnose actual missing focus/remote behavior through real root host and navigation instrumentation. Make localized changes without replacing the app's original navigation hierarchy. Keep TV focus visible, restore focus after returning from playback, ensure every actionable control is keyboard/remote accessible.
4. Only after a usable control baseline, separately validate blue assets, dual-ARM packaging and performance/EPG optimization; guard Sports Hub against missing or stale EPG and preserve mobile behavior.
5. Publish only a reviewed milestone after all appropriate CI gates. No claim of physical testing unless performed. Do not request uninstall or destructive data clearing merely to make a downgrade work.

Main is retained as a fallback and evidence source. Promotion of recovery to main requires explicit validation and a deliberate review.

## First isolated remote-navigation change

Preserve the original Nuvio Compose navigation row and existing tab host and layout. The TV-specific changes detect a television/Leanback host, add visible focus feedback to existing action targets rather than additional focus targets, preserve accessibility information on the original floating tabs, and avoid clearing navigation-row focus merely because the selected content tab changes. The phone path retains its existing navigation behavior. Add a host test using the real original floating bar, RootTabHost and primary button (not a synthetic replacement navigation bar). Test results and physical-device navigation still need verification. No APK is generated for this isolated change.
