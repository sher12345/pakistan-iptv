# Pakistan Live TV — Android TV IPTV App

A native Android TV app that fetches a live, publicly-maintained M3U playlist of
Pakistani channels and plays them with ExoPlayer (Media3) — the same engine class
VLC/most modern players use for HLS live streams.

## How it works

1. **`PlaylistRepository`** fetches this URL at every app launch:
   `https://raw.githubusercontent.com/iptv-org/iptv/master/streams/pk.m3u`
   This is the [iptv-org/iptv](https://github.com/iptv-org/iptv) project's Pakistan
   list — community-maintained and updated regularly, so channel URLs stay current
   without you shipping app updates.
2. **`M3uParser`** parses the `#EXTINF` / `#EXTVLCOPT` / URL lines into `Channel` objects
   (name, logo, group, stream URL, optional referrer/user-agent headers some streams require).
3. **`MainActivity`** shows the channels as a focusable TV grid (D-pad navigable) with search.
4. **`PlayerActivity`** hands the selected stream URL to ExoPlayer's `HlsMediaSource`,
   which handles live HLS `.m3u8` playback, adaptive bitrate, and custom headers.
5. If the live fetch fails (no internet, source down), the app falls back to a bundled
   snapshot in `assets/pk_fallback.m3u` so it still opens with a channel list.

## Project structure

```
app/src/main/java/com/pakiptv/tv/
  data/
    Channel.kt              // model
    M3uParser.kt             // text -> List<Channel>
    PlaylistRepository.kt    // live fetch + fallback
  ui/
    MainActivity.kt          // channel grid + search
    ChannelAdapter.kt
  player/
    PlayerActivity.kt        // ExoPlayer/Media3 HLS playback
app/src/main/res/            // layouts, drawables, TV theme
app/src/main/assets/pk_fallback.m3u
```

## Run it

1. Open this folder in **Android Studio** (Koala/2024.1+ recommended). It will
   auto-download the Gradle wrapper and sync dependencies — this sandbox has no
   Android SDK/internet access to Google's Maven, so the build couldn't be compiled here.
2. Let Gradle sync finish (pulls Media3/ExoPlayer, OkHttp, Glide, Leanback, AndroidX).
3. Run on:
   - An **Android TV emulator** (Tools → Device Manager → create a TV device, API 30+), or
   - A real Android TV box / Fire TV / Nvidia Shield / Chromecast with Google TV via
     `adb connect <device-ip>` (enable Developer Options + ADB debugging on the device first).
4. Launch — it fetches the live playlist, shows the grid, click/select a channel to play.

## Things you'll likely want to tune next

- **EPG (program guide):** iptv-org also publishes XMLTV guide data per channel if you want
  a "what's on now" row — happy to wire that in.
- **Channel logos:** many entries in the public list don't have a `tvg-logo`; you could
  merge in `iptv-org`'s separate `channels.json`/logo dataset for fuller artwork.
- **Retry/backoff & stream health checks:** some public URLs go down intermittently
  (marked `[Not 24/7]` in the source list) — could add a "try next mirror" fallback per channel.
- **Real TV launcher banner:** `tv_banner.xml` is currently a placeholder shape — swap in
  actual banner artwork (320×180dp) before publishing.
- **App icon:** same — `ic_launcher` currently reuses the placeholder TV glyph.

## Legal note

The player itself is protocol-neutral — it just plays whatever URL it's given, the same
way VLC does. The `iptv-org/iptv` project only indexes publicly-submitted stream URLs and
doesn't host video; it does **not** vouch for every stream's licensing status in every
region, and stability isn't guaranteed (links can go down or change). If you plan to
**distribute** this app publicly rather than use it privately, it's worth confirming
redistribution rights with the individual broadcasters, since IPTV rebroadcast without
authorization is a copyright issue in most jurisdictions including Pakistan.
