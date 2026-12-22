# Ringdroid

Cut audio files into ringtones, alarms and notification sounds, right on your phone.

<a href="https://f-droid.org/packages/org.thayyil.ringdroid/">
  <img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" width="200" />
</a>
<a href="https://play.google.com/store/apps/details?id=org.thayyil.ringdroid">
  <img src="https://play.google.com/intl/en_us/badges/images/generic/en_badge_web_generic.png" alt="Get it on Google Play" width="200" />
</a>

<p><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="200" /><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="200" /><img src="fastlane/metadata/android/en-US/images/phoneScreenshots/6.png" width="200" /></p>

## Features

* Edit MP3, OGG, WAV, M4A, AAC, FLAC, Opus and AMR files
* Record new audio with the microphone
* Select the part you want on a zoomable waveform and preview it
* Adjust the volume before saving
* Save as a ringtone, alarm, notification or music
* Set it as the default ringtone or notification, or assign it to a contact
* Search and sort your audio, including system sounds
* Open audio shared from other apps
* Light and dark theme, available in 17 languages

Ringdroid works offline, with no ads and no tracking. See the [privacy policy](policy.md).

Requires Android 7.0 or newer.

## Building

You need JDK 17 or newer and the Android SDK.

```sh
./gradlew assembleDebug    # app/build/outputs/apk/debug, installs as org.thayyil.ringdroid.dev
./gradlew assembleRelease  # app/build/outputs/apk/release, unsigned
```

Before sending changes, run the same checks as CI:

```sh
./gradlew spotlessApply
./gradlew spotlessCheck detektMain detektTest assemble assembleAndroidTest test lint
```

## Credits

Ringdroid was created at Google by Dominic Mazzoni and Nicolas Faralli, with graphics by Joseph Wain, support by Eugene Koh and enhancements by Dan Klufas. This fork is maintained by [althafvly](https://github.com/althafvly).

Report bugs and request features in [Issues](https://github.com/althafvly/ringdroid/issues).

## License

Apache License 2.0. See [LICENSE](LICENSE) and [NOTICE](NOTICE).
