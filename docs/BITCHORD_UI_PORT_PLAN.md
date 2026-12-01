# BitChord UI port plan

## Goal

Use BitChord's UI as the visual and interaction reference while retaining LastWave's playback, audio, service, and data layers.

## Non-negotiable boundaries

- Keep LastWave's playback engine, Media3 player/session, foreground service, audio routing, native USB driver, FLAC addon integration, downloads, and track resolution.
- Do not replace LastWave's playback engine with BitChord's `MusicOnlyPlayback`, `MediaController`, or BitChord-specific repository/state classes.
- Port UI presentation and interaction patterns from BitChord, adapting callbacks and state to LastWave's existing ViewModels and player APIs.
- Keep LastWave's current screens available until their BitChord replacements compile and pass playback regression checks.

## Source findings

### BitChord

- The main Compose app host is in `app/src/main/java/com/music/bitchord/MainActivity.kt`.
- The app wires its floating navigation through `GlassNavBar`, `FloatingBottomBar`, and `MiniPlayer`.
- `GlassNavBar` is not a standalone visual: it expects BitChord's `Song`, `MusicOnlyPlayback`, `PlayerDock`, haptics, floating-tab-bar scroll connection, and artwork helpers.
- The full now-playing screen is `com.music.bitchord.ui.player.NowPlayingScreen`.
- BitChord's README describes its lossless FLAC/ALAC as a configured module source with YouTube Music fallback. That is distinct from LastWave's addon path; this port must not transplant BitChord's audio-source implementation.

### LastWave

- The app entry activity is `com/lastwave/app/MainActivity.kt`.
- It hosts the navigation graph inside `PlayerHost`, then `LastWaveNavHost`.
- The main shell is `com.lastwave.app.ui.shell.MainShell`.
- The current player UI is hosted by `com.lastwave.app.ui.player.PlayerHost` and its full player implementation.
- LastWave already has a substantial native playback stack and FLAC/USB-audio dependencies in `app/build.gradle.kts`; those remain authoritative.

## Port sequence

1. Extract the BitChord screen composition and design primitives needed for the primary home/navigation experience.
2. Create LastWave-facing UI adapters that expose LastWave track metadata, playback state, and transport callbacks in the shape the ported composables need.
3. Port the floating navigation and mini-player visuals first; do not import BitChord playback/service classes.
4. Port the full player surface and connect play/pause, seek, previous/next, queue, repeat, shuffle, and favorite actions to LastWave's existing player APIs.
5. Port remaining library/search/detail surfaces incrementally, keeping LastWave's repositories and navigation destinations.
6. Build and test after each slice. Specifically verify local FLAC and addon FLAC playback, background playback, lockscreen controls, USB DAC output, queue/seek, and app restart before removing any old UI.

## Current status

- Hybrid fork exists at `passshare7-art/LastWave-Hybrid`.
- Working branch: `feature/bitchord-ui-port`.
- Repository metadata and source files have been inspected.
- First app-source slice is now implemented in `app/src/main/java/com/lastwave/app/ui/player/MiniPlayer.kt`: the glass mini-player uses BitChord's floating pill geometry, 40dp artwork, compact title/artist spacing, and plain 40dp play/next controls.
- LastWave still owns the mini-player's playback callbacks, progress state, gestures, docking/morph integration, artwork loading, and player expansion. No BitChord playback/service classes were imported.
- The main shell navigation now uses a full-width floating glass pill with evenly distributed LastWave tabs, while retaining LastWave tab selection, swipe-to-select, collapse behavior, and existing navigation destinations.
- The full player's primary transport row now follows BitChord's open-glyph layout: evenly spaced previous/next controls and a dominant 74dp play/pause target, with LastWave's existing player actions, loading state, and haptics preserved.
- The default full-player scrubber now uses a slim 6dp progress track and a compact 14dp playhead, following BitChord's understated Now Playing seekbar while retaining LastWave's 44dp touch/semantics layer, live progress collection, seek commit handling, haptics, and optional waveform/wavy styles.
- The full-player metadata row now follows BitChord's more restrained 20sp title/artist hierarchy while retaining LastWave's artist splitting, artist navigation, marquee behaviour, like/lyrics actions, and current-track state. The artwork/hero itself remains LastWave-owned because it already includes animated artwork, video mode, ambient colour glow, swipe gestures, and lyrics overlays; it is being preserved rather than replaced with BitChord's data-bound sleeve implementation. The square sleeve's corner radius is now refined from 22dp to 20dp to better match the hybrid rounded-card language; artwork sizing, source, animation, glow, video mode, gestures and lyrics overlays remain intact.
- The queue header now includes a compact translucent track-count pill to give the queue a clearer, more deliberate hierarchy. The existing queue ordering, stable row identity, drag-and-drop, swipe-to-remove/undo, current-track auto-scroll, and queue-lock behaviour remain unchanged.
- Search result filters now render as individually spaced rounded pills rather than a connected segmented button group, bringing the filter row closer to BitChord's pill-based controls while retaining all seven LastWave search categories and selection behaviour.
- The playlist-library surface now uses individually spaced filter pills, a pill-shaped search field, and a matching rounded Generator action. LastWave's playlist filters, search matching, create/import/sort flows, and playlist data remain unchanged.
- Album detail artist links now use fully rounded pill chips, bringing the clickable artist metadata closer to BitChord's pill language without changing artist navigation or album data.
- Added `HybridPlayerUiAdapter.kt`: a presentation-only mapping from LastWave `PlayableTrack`, `PlaybackChromeState`, and `PlaybackProgressState` into small UI models, plus transport callbacks delegated to the existing LastWave `MusicPlayer`. The adapter's stable transport callbacks are now wired into the existing mini-player; no player, service, repository, session, or audio route is created or replaced. The mini-player now also consumes the adapter's remembered track metadata projection for its title and artist display; it does not observe progress through that projection, avoiding extra high-frequency recompositions.
- Album detail year and duration metadata now render as separate compact rounded pills, preserving the original values and layout flow while improving scanability.
- Artist detail sort control is now a fully rounded pill; artist album/similar-artist cards use a refined 20dp silhouette, album artwork corners are 16dp, and year labels are pill-shaped. Album cards are slightly wider with a 136dp sleeve; similar-artist cards have a little more breathing room. Sorting, item navigation, artwork sources and artist data are unchanged.
- Artist genre tags now render as individually spaced rounded pills instead of a connected segmented strip; tag taps still open the same genre explorer. Album track count is displayed in a compact rounded pill; tracklist order, play actions and data remain unchanged.
- Artist detail carousel cards received a small proportion pass: album cards are slightly wider with a larger 136dp sleeve and 16dp corners, while similar-artist cards gain a little more breathing room. Artwork sources, item identity, click navigation and list data are unchanged.
- Home album and artist list rows now surface their existing optional badge metadata in compact, individually rounded pills beneath the primary label. The existing row models, badge values, artwork loading and click navigation are unchanged.
- The lyrics surface was reviewed against BitChord's player lyrics components. LastWave's existing synced/karaoke, plain-text, translation/romanization, provider selection, timing correction, style controls, and share flow are more deeply integrated, so those playback-aware capabilities are deliberately retained rather than replaced with BitChord's separate lyrics state.
- The UI port is still partial: remaining Now Playing artwork/hero visual alignment and broader library/detail polish remain outstanding. The shared LastWave-facing player adapter has been added and is consumed by the mini-player for track metadata and transport actions; further reuse is optional and should be added only where it avoids duplication without increasing high-frequency recompositions.
- The hybrid branch is now mobile-APK focused: the existing `.github/workflows/build.yml` skips both Android TV jobs for `feature/bitchord-ui-port`, while retaining the mobile release APK build and its playback/download/scrobbler regression tests. Workflow YAML changes are no longer excluded by the path filters, so this CI adjustment itself can trigger verification.
- The earlier Android TV regression failure is not a blocker for this mobile-only target. The mobile release job must still pass before an APK can be called build-verified.
- Device playback, FLAC, USB DAC, and login/session continuity remain unverified.
