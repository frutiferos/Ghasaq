# Ghasaq · غسق

The most minimal and best integrated prayer widget app, made for Saudis.

![The widget: time left, time passed, and the clear version](docs/widget.png)

- Shows the next prayer and the time left
- After a prayer comes in, shows how long ago for 30 minutes
- Also counts down to sunrise, midnight and Sahar
- Black or clear background
- 24 Saudi cities, Umm al-Qura times
- 24-hour or AM/PM
- No internet, no ads, no tracking

<p>
  <img src="docs/echo-show.png" height="260" alt="The widget on an Echo Show 5 home screen">
  <img src="docs/app.png" height="260" alt="The app: today's times, city and time format">
</p>

## Install

1. Download the APK from [Releases](../../releases/latest) and open it. Needs Android 5 or newer.
2. Hold an empty spot on your home screen, tap **Widgets**, and pick **Prayer countdown**.

If the countdown freezes, turn off battery optimization for the app.

## Good to know

Ghasaq (غسق) is the dark of the night, from the verse on prayer times in Al-Isra (17:78).

Midnight is halfway between Maghrib and Fajr. Sahar is the start of the last third of the night.

Times are calculated on your device and can differ by a minute from the official calendar.

## Build

On Ubuntu:

```
sudo apt install aapt apksigner zipalign dalvik-exchange android-sdk-platform-23 default-jdk
KEY_PASS=your-password bash build.sh
```

## License

[GPL-3.0](LICENSE)
