# Now Playing Clock

A [Kiosk Satellite](https://github.com/jxlarrea/kiosk-satellite) plugin that shows the date, the time and the battery level at the top of the screen, centered, over full-screen Now Playing.

<p align="center">
  <img src="assets/icon.png" alt="Now Playing Clock icon" width="128">
</p>

## What it does

- Draws one line of text at the top of the screen: date, time and battery level, in a single font, size and color.
- Can be shown only while full-screen Now Playing is on screen, or all the time.
- Two looks: a rounded chip with a background, or floating text with a light shadow and no background.
- Touches go straight through the bar, so it never gets in the way.

## Requirements

Kiosk Satellite 2026.11.14 or newer.

## Settings

| Group | Setting | Default | What it does |
| --- | --- | --- | --- |
| Display | Show the bar | Only during Now Playing | Show the bar only during Now Playing, or always. |
| Time | Show time | On | Show the time. |
| Time | 24-hour format | On | Turn off for a 12-hour clock with AM/PM. |
| Date | Show date | Off | Show the date before the time. |
| Date | Date format | Short | Short (Sat 12 Dec), Long (Saturday 12 December), Long with year, Numeric (12/12/2026) or Numeric short (12/12). Day and month names follow the device language. |
| Battery | Show battery level | On | Show the battery level after the time, with "(charging)" while plugged in. |
| Style | Floating text | Off | Remove the background. The text floats over the screen with a light shadow. |
| Text size | Lyrics enabled in Kiosk Satellite | Off | Picks which of the two sizes below is used. |
| Text size | Text size without lyrics | 48 sp | Text size when lyrics are off. |
| Text size | Text size with lyrics | 16 sp | Text size when lyrics are on. |

### About the lyrics setting

Kiosk Satellite does not tell plugins whether **Enable lyrics** is turned on. Keep **Lyrics enabled in Kiosk Satellite** in line with it by hand (Settings > Media Player > Lyrics in Kiosk Satellite). The small size is meant for when lyrics take up most of the screen.

## Permissions and privacy

- `overlay`: draws the bar over the dashboard and Now Playing.
- `host.read`: reads whether Now Playing is on screen.

The plugin makes no network requests and sends no data anywhere. It reads the battery level from Android and the time from the device clock. It does not store anything.

## Installation

### Community Plugins (Recommended)

Now Playing Clock is listed in [Community Plugins](https://kiosksatellite.com/plugins/). Use the button below to open it in your Kiosk Satellite and install it.

[![Install in Kiosk Satellite](https://kiosksatellite.com/img/badges/plugin-add.svg)](https://kiosksatellite.com/redirect/plugin/?repository=mrgrlscz/ks-now-playing-clock)

Or search for `Now Playing Clock` in **Settings > Plugin Manager > Browse plugins** in Kiosk Satellite.

### Manual

1. Open **Settings > Plugin Manager** in Kiosk Satellite and turn on **Enable Plugins**.
2. Choose **Add plugin**, paste `https://github.com/mrgrlscz/ks-now-playing-clock` and choose **Preview**.
3. Review the plugin and choose **Trust and install**.

## License

Apache License 2.0. See [LICENSE](LICENSE).
