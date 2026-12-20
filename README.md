<p align="center"><img src="docs/banner.svg" width="100%" alt="Pomodoro Digital Focus • A tomato reading a book"></p>

<h1 align="center">Pomodoro timer &amp; app blocker for Android</h1>

<p align="center">Pick a task, keep the apps you need and let the rest wait.<br>Free to download · Works offline · No ads, analytics or account</p>

<p align="center"><a href="https://github.com/imranxwe2/pomodoro-digital-focus/releases/latest/download/Pomodoro-Digital-Focus.apk"><img width="415" src="docs/download.svg" alt="Download here — Android APK"></a></p>

<p align="center"><strong>Android 8.0+ · 41 KB</strong><br><a href="https://github.com/imranxwe2/pomodoro-digital-focus/releases/latest">Release notes &amp; checksum</a> &nbsp; · &nbsp; <a href="https://imranxwe2.github.io/pomodoro-digital-focus/">Project website</a> &nbsp; · &nbsp; <a href="https://github.com/imranxwe2/pomodoro-digital-focus/issues">Report a bug</a></p>

<p align="center"><a href="https://imranxwe2.github.io/pomodoro-digital-focus/Pomodoro-Digital-Focus-1.1.apk">Direct APK mirror</a> · <a href="#android-setup-and-play-protect">Android setup help</a></p>

> [!IMPORTANT]
> **Android setup · Play Protect and restricted settings**
>
> **Installing the APK?** Google Play Protect may ask to scan it. Keep protection on and allow the scan. If installation is blocked, stop and review the warning.
>
> **“App was denied access”?** For optional app blocking, you may need to adjust Android’s **restricted settings**. Only if you trust Pomodoro, open **App info → ⋮ → Allow restricted settings**, then return to Accessibility. The timer works without this permission.
>
> [See the Android setup guide](#android-setup-and-play-protect)

## Why a little tomato?

Sometimes the phone you want to put away is also your textbook, calculator and music player. Digital Focus lets you decide which of those tools belong in the next 25 minutes. The tomato keeps you company while you work.

| Try a session | Set the ring | Keep within reach |
| --- | --- | --- |
| 📖 One chapter | 25 min | Reader and dictionary |
| ✏️ Problem set | 50 min | Calculator and notes |
| 🌿 Quiet reset | 10 min | Just the essentials |

Save each combination under **Sessions**. The timer adjusts from 1 to 120 minutes. A draggable floating countdown follows you between apps, so you can check the time without leaving the page.

## Install the Android APK

[Download the latest signed APK](https://github.com/imranxwe2/pomodoro-digital-focus/releases/latest/download/Pomodoro-Digital-Focus.apk) on your phone and open the file. Follow Android’s installation prompt. Version 1.1 uses the same signing key as 1.0. Install over the existing release to keep saved sessions.

> If you installed the development APK, uninstall that build first. It has a different signing key. Uninstalling clears local sessions.

## Android setup and Play Protect

### Do I need to turn off Play Protect to install the APK?

**Keep Google Play Protect on.** The “App was denied access” message in Accessibility is Android’s restricted settings prompt. You can use the timer without Accessibility. If Play Protect separately flags the APK, stop and review the warning before installing. [Google Play Protect help](https://support.google.com/googleplay/answer/2812853?hl=en)

For optional app blocking, go to **Settings → App blocking** in Pomodoro.

1. Read the disclosure and tap **Agree and open Accessibility**. Choose **Digital Focus** under Downloaded apps or Installed apps.
2. If Android denies access, return to the guide and tap **Open Pomodoro app info**. Only if you trust the app, tap **⋮ → Allow restricted settings** if offered and confirm your identity.
3. Return to Accessibility, enable Digital Focus, then return to Pomodoro. If your phone does not offer the option, leave blocking off. [Android’s restricted settings guide](https://support.google.com/android/answer/12623953?hl=en)

## First round

1. In Settings, tap **Uninstall protection** and approve Android's Device Admin prompt. Return and confirm that the control shows On. No password, wipe or device lock policies are requested. Protection stays enabled between sessions. To remove it, tap the same control and select Deactivate, or use Android's device admin settings.
2. **Floating timer** defaults to on. Allow display over other apps when prompted, or switch it off in Settings. Android may show a list where you select Pomodoro. Enable notifications and precise alarms for completion alerts. Battery optimization is optional and requires manual selection.
3. On Timer, drag around the ring to choose 1–120 minutes. Turn on Digital Focus, choose Allowed apps, search by app name and tap Apply. Selections stay checked between searches. Only launchable apps in the current profile appear. Save a named setup on Sessions. Tap it to load, or hold to delete.
4. Tap Start focus. If prompted, review the disclosure and enable Digital Focus in Android Accessibility. Return and start the round. Tap the bubble to return or drag it to reposition.
5. The timer ends automatically. Tap the completion card to start a five-minute unrestricted break. End early requires confirmation. While idle, Settings can close the task and disable the accessibility service. Android manages process lifetime.

## Test on a phone

- Activate protection and open Android's uninstall flow. Check for a deactivation requirement, then cancel. Verify deactivation from inside the app and reactivation.
- Save a one-minute session with one allowed app. Check that it opens, an unselected launcher app returns Home, and essential system controls remain available. Verify the bubble, notification, end alert and automatic release.
- Start another session, lock the display, then unlock after expiry. Test a reboot during a longer session and check recovery after first unlock. Explicit force-stop can prevent Android from delivering alarms or boot events.
- Check that settings and a saved session survive relaunch. Verify idle exit leaves no ongoing timer or connected accessibility service.

## Limits and design sources

The [Android Device Admin flow](https://developer.android.com/work/device-admin) adds a deactivation step. An owner can always deactivate it. Enterprise [uninstall blocking](https://developer.android.com/reference/android/app/admin/DevicePolicyManager#setUninstallBlocked(android.content.ComponentName,%20java.lang.String,%20boolean)) requires additional management privileges.

The [AppBlock feature set](https://appblock.app/android/) informed the allowlist and timed breaks. This app responds to window changes by sending the user Home. It cannot suspend packages or guarantee blocking in split screen, notification actions, work profiles, system surfaces or on devices that restrict accessibility. A blocked app may appear briefly. Home, calls, Settings, input and essential system packages are exempt. Accessibility may be disabled at any time. No screen contents are requested. The session uses elapsed time until a reboot, then a wall-clock deadline. Power management can delay delivery.

## Build

Open this folder in Android Studio with JDK 17 and SDK 35, or set JAVA_HOME and ANDROID_HOME and run the following in PowerShell.

```powershell
.\gradlew.bat assembleDebug lintDebug
javac -d build/checks app/src/main/java/dev/sprig/focus/Time.java checks/TimeChecks.java
java -cp build/checks dev.sprig.focus.TimeChecks
```

Gradle writes the APK under app/build/outputs/apk/debug.
