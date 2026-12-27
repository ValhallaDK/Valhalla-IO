# ValhallaTV Mobile

Independent Android fork and shared Valhalla branding. Upstream licensing and credits remain intact.

The first build uses the approved artwork, independent Android app identifiers and a fork-specific release updater. The original Nuvio account and setup sync implementation is deliberately unchanged. No account password belongs in this repository.

## Login and testing

The upstream build obtains its Nuvio URL and publishable client key at build time. GitHub forks do not inherit repository secrets; login cannot be verified until the upstream service authorizes this client and the appropriate public-client configuration is supplied. Configure `NUVIO_BACKEND_URL`, `NUVIO_BACKEND_KEY` and, where authorized, `LIVETV_APP_KEY` as Actions secrets. Never use a service-role key. Device-link and browser callbacks also need real-device testing because the original URI schemes remain unchanged for compatibility.

Run the Valhalla Mobile Android CI workflow to obtain an independent debug APK. This workflow does not publish to upstream, and is separate from the inherited upstream release pipelines. Without authorized config it is a visual/build test only.

Install alongside the original app, test login and sync with a separate backup or noncritical test profile first, then check saved playlists, favorites and settings. Do not rely on cloud sync across the TV fork (which uses a different codebase).
