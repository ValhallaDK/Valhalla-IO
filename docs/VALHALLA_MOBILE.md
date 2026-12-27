# Valhalla IO

Independent Android fork and shared Valhalla branding. Upstream licensing and credits remain intact.

The first build uses the approved artwork, independent Android app identifiers and a fork-specific release updater. The original Nuvio account and setup sync implementation is deliberately unchanged. No account password belongs in this repository.

## Login and testing

The build defaults to the official Nuvio API URL and the public publishable client key documented for third-party integrations at https://nuvio.tv/docs/server-api. This configuration enables the original email/password authentication flow; it does not grant privileged access, and each user must sign in with their own account. To override the backend, supply both `NUVIO_BACKEND_URL` and `NUVIO_BACKEND_KEY` as Actions secrets, or use `NUVIO_SUPABASE_URL` and `NUVIO_SUPABASE_ANON_KEY` in local.properties. Never use a service-role key. The upstream IPTV-specific cloud setup and sports services may separately require the authorized `LIVETV_APP_KEY`; the public Nuvio key is not a substitute. Device-link and browser callbacks also need real-device testing because the original URI schemes remain unchanged for compatibility.

Run the Valhalla IO Android CI workflow to obtain an independent debug APK. This workflow does not publish to upstream, and is separate from the inherited upstream release pipelines. The APK includes the public Nuvio account configuration by default. An actual sign-in and sync test on a device is still required.

Install alongside the original app, test login and sync with a separate backup or noncritical test profile first, then check saved playlists, favorites and settings. Do not rely on cloud sync across the TV fork (which uses a different codebase).

## Danish localization

Danish is the initial app-language preference; explicit existing choices are preserved. Danish can also be chosen under Settings → Appearance → App language. The original English and other languages remain available.

Danish strings and plurals cover the main mobile app, Android media features, and VPN controls. Matching translations were adapted from the GPL-3.0 [NuvioPlusIPTV Danish resources](https://github.com/homelessbrian/NuvioPlusIPTV/tree/dev/app/src/main/res/values-da) with additional mobile-specific translations. Not all specialist strings and hard-coded text have yet been translated; missing entries fall back to the existing English resources. This UI localization does not change content/provider metadata or subtitles.
