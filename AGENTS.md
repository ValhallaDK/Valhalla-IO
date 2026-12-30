# Valhalla IO Android engineering standard

Valhalla IO is the independent blue Nuvio-based app. Do not edit the separate ValhallaTV repository.

## Platform priority (product requirement)
- Android TV and Google TV are the primary product target, independent of manufacturer. Follow platform-native D-pad, OK, Back, focus, launcher and lifecycle conventions. No Skyworth-specific workarounds.
- Android phone and tablet touch use remains a mandatory supported path. Keep one package and shared business/data logic; adapt layout and interaction by platform capabilities. A phone pass cannot compensate for a TV failure, and a TV pass cannot excuse a mobile regression.
- A release milestone requires complete remote-only navigation of authentication/QR, playlist setup and category selection/priority, home and tabs, guide, Sports Hub, settings, dialogs, playback and back navigation. Verify accessibility and focus restoration. Validate touch separately.

## Implementation
- Prefer the existing Kotlin / Jetpack Compose and multiplatform architecture, coroutines/Flow, and the project's design system. Respect platform lifecycle and user profiles.
- Make measured changes, with bounded work and caches. Optimize EPG scope only after proving guide and Sports Hub correctness; the recovery baseline intentionally restores the earlier EPG implementation. Never fetch a provider stream for a visual preview, and avoid competing with active playback.
- Preserve Android phone/tablet/foldable and TV/Chromecast D-pad navigation, TalkBack semantics, font scaling, category priority, guide return position, QR login, sync and existing user settings.
- Keep secrets out of source, preserve existing package/signing compatibility, and do not weaken upstream membership checks.
- Add regression tests for changed logic, including empty/sparse EPG and large playlists.

## Milestones, verification and delivery
- Bundle changes into meaningful product milestones. Small fixes and refactors do not trigger APK publication.
- CI runs relevant host tests before APK creation. Only a reviewed commit beginning with `milestone:` or an explicit manual workflow dispatch is eligible to create APK artifacts. Do not send an APK solely because an internal build exists.
- Include test evidence, ABI/size verification, a concise changelog, and known limitations with each milestone.
- Before calling a build stable, exercise phone and Android TV/Chromecast: sign-in/QR, selected categories, playback & return-to-guide, catch-up, remote navigation across sparse listings, background/resume, rotation and installation/update. Test TalkBack and font scaling.
- Do not claim real-device FPS, RAM, battery, data savings or stability without measurements. Clearly distinguish deterministic tests, CI compilation, and real-device validation.

## Project boundary and recovery
- This repository is exclusively https://github.com/ValhallaDK/ValhallaTV-Mobile (Valhalla IO, fork of NuvioPlusIPTV-Mobile). Never modify, merge, or copy app UI/navigation from https://github.com/ValhallaDK/Valhalla (the distinct ValhallaTV app). Check repository and branch for every write.
- During recovery, work only on recovery/valhalla-io-pre-tv until the user validates the TV user flows. Preserve the existing main history. Do not equate simulation or host test success with a real Android TV/Google TV pass.
- Start from the original Nuvio-based layout, not a new TV root navigation rewrite. Test one small behavior change at a time; do not generate or distribute new APKs for cosmetic changes or small fixes.
- Restore independent blue branding and verified dual-ARM packaging in later isolated commits, not during the initial exact application-source comparison.
