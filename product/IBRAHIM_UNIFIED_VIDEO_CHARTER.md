# Ibrahim Unified Video — Product Charter

## Product outcome

Build an Android video discovery and playback app with the familiar speed, stability, and usability of a mature video platform, while presenting videos from multiple independent, lawful third-party sources in one consistent experience.

The app is an aggregator and player, not a video host. Source websites continue to host and deliver their own media. The app creates one unified catalogue and playback experience across supported sources.

## User-facing requirements

- One unified home feed across enabled providers; users should not need to know which provider supplied an item.
- Support both landscape videos and portrait/short-form videos with natural playback and swipe navigation.
- Search across enabled providers and normalize results into one consistent card format.
- Provider-aware metadata, thumbnails, duration, source attribution, and graceful handling of missing fields.
- One stable in-app player with queue/next-video behavior, history, favourites, watch progress, and downloads only where the source and rights permit.
- Compact in-player controls for buffer configuration and useful stream diagnostics; defaults must remain safe and reliable.
- Arabic-first interface with a polished dark theme and responsive layouts.
- A clear adults-only entry gate and provider/source controls.

## Architecture principles

- Reuse the existing CloudStream provider/plugin and extractor infrastructure where it is technically suitable; do not replace working source-resolution logic unnecessarily.
- Build a unified catalogue/feed layer above providers. Provider adapters translate each site's search, browse, metadata, and stream results into a common internal model.
- Keep playback separate from provider-specific extraction. A single player consumes normalized stream options regardless of source.
- Treat the sources as independent origins, not as one physically merged server. Do not proxy or re-host their media by default.
- Add sources incrementally through maintainable adapters. Do not claim universal support for every website.
- Keep provider failures isolated: a blocked or broken provider must not crash the app or stop other providers from working.
- Do not bypass DRM, paywalls, authentication controls, age checks, or technical access restrictions. Only expose downloads where technically and legally permitted.
- Reject illegal content and sources that cannot establish lawful, consensual adult content; do not index sexual content involving minors or non-consensual material.

## Delivery priorities

1. Preserve and verify the existing Android build.
2. Establish the shared content model and provider aggregation layer.
3. Deliver a clean unified home/search experience.
4. Integrate the shared in-app player and compact buffer controls.
5. Add provider health handling, local history/favourites, and downloads where allowed.
6. Build and test installable APKs through GitHub Actions.

## Non-goals

- Hosting copies of third-party videos.
- Promising support for every website on the internet.
- Circumventing DRM, paywalls, account restrictions, or source protections.
- Replacing the entire application before proving the unified feed and player work reliably.
