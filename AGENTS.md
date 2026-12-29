# Valhalla IO Android engineering standard

Valhalla IO is the independent blue Nuvio-based app. Do not edit the separate ValhallaTV repository.

## Implementation
- Prefer the existing Kotlin / Jetpack Compose and multiplatform architecture, coroutines/Flow, and the project's design system. Respect platform lifecycle and user profiles.
- Make measured changes, with bounded work and caches. Keep EPG import scoped to selected categories, never fetch a provider stream for a visual preview, and avoid competing with active playback.
- Preserve Android phone/tablet/foldable and TV/Chromecast D-pad navigation, TalkBack semantics, font scaling, category priority, guide return position, QR login, sync and existing user settings.
- Keep secrets out of source, preserve existing package/signing compatibility, and do not weaken upstream membership checks.
- Add regression tests for changed logic, including empty/sparse EPG and large playlists.

## Milestones, verification and delivery
- Bundle changes into meaningful product milestones. Small fixes and refactors do not trigger APK publication.
- CI runs relevant host tests before APK creation. Only a reviewed commit beginning with `milestone:` or an explicit manual workflow dispatch is eligible to create APK artifacts. Do not send an APK solely because an internal build exists.
- Include test evidence, ABI/size verification, a concise changelog, and known limitations with each milestone.
- Before calling a build stable, exercise phone and Android TV/Chromecast: sign-in/QR, selected categories, playback & return-to-guide, catch-up, remote navigation across sparse listings, background/resume, rotation and installation/update. Test TalkBack and font scaling.
- Do not claim real-device FPS, RAM, battery, data savings or stability without measurements. Clearly distinguish deterministic tests, CI compilation, and real-device validation.
