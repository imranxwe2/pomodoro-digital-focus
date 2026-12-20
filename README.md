<p align="center"><img src="docs/banner.svg" width="100%" alt="Pomodoro Digital Focus • A tomato reading a book"></p>

<h1 align="center">Pomodoro timer &amp; app blocker for Android</h1>

<p align="center">Pick a task, keep the apps you need and let the rest wait.<br>Free to download · Works offline · No ads or account · Optional on-device stats</p>

<p align="center"><a href="https://github.com/imranxwe2/pomodoro-digital-focus/raw/main/docs/Pomodoro-Digital-Focus-1.4.3.apk"><img width="415" src="docs/download.svg" alt="Download here — Android APK"></a></p>

<p align="center"><strong>Android 8.0+ · 53 KB · v1.4.3</strong><br><a href="https://github.com/imranxwe2/pomodoro-digital-focus#version-143">Release notes &amp; checksum</a> &nbsp; · &nbsp; <a href="https://imranxwe2.github.io/pomodoro-digital-focus/">Project website</a> &nbsp; · &nbsp; <a href="https://github.com/imranxwe2/pomodoro-digital-focus/issues">Report a bug</a></p>

<p align="center"><a href="https://imranxwe2.github.io/pomodoro-digital-focus/Pomodoro-Digital-Focus-1.4.3.apk">Direct APK mirror</a> · <a href="#android-setup-and-play-protect">Android setup help</a></p>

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

## Four ways to use Digital Focus

| What you want to do | Set the ring | Apps to allow |
| --- | --- | --- |
| 📖 Read a book without distractions | 25 min | E-book reader and dictionary |
| ✏️ Study for an exam | 50 min | Flashcards, calculator and notes |
| ♟️ Focus on a game of chess | 20 min | Chess app or chess clock |
| 🎬 Watch a movie without checking your feed | 100 min | Video player, or just essentials if you’re watching on TV |

During a Digital Focus round, scroll below **End early** to see every app you selected. The list stays fixed until the round ends.

Save each combination under **Sessions**. The timer adjusts from 1 to 120 minutes. A draggable floating countdown follows you between apps, so you can check the time without leaving the page.

## Version 1.4.3

New in this release — turn on **Silence calls and notifications** in Timer or Settings. You can switch it off mid-round. Alarms can still ring.

APK SHA-256

`3c94c92627247c2d56d953394355f0193fa46b38e623eb7b7a7b4b644d7d4098`

## Install the Android APK

[Download the latest signed APK](https://github.com/imranxwe2/pomodoro-digital-focus/raw/main/docs/Pomodoro-Digital-Focus-1.4.3.apk) on your phone and open the file. Follow Android’s installation prompt. Version 1.4.3 uses the same signing key as the earlier releases. Install over the existing release to keep saved sessions.

> If you installed the development APK, uninstall that build first. It has a different signing key. Uninstalling clears local sessions.

## Android setup and Play Protect

### Do I need to turn off Play Protect to install the APK?

**Keep Google Play Protect on.** The “App was denied access” message in Accessibility is Android’s restricted settings prompt. You can use the timer without Accessibility. If Play Protect separately flags the APK, stop and review the warning before installing. [Google Play Protect help](https://support.google.com/googleplay/answer/2812853?hl=en)

For optional app blocking, go to **Settings → App blocking** in Pomodoro.

1. Read the disclosure and tap **Agree and open Accessibility**. Choose **Digital Focus** under Downloaded apps or Installed apps.
2. If Android denies access, return to the guide and tap **Open Pomodoro app info**. Only if you trust the app, tap **⋮ → Allow restricted settings** if offered and confirm your identity.
3. Return to Accessibility, enable Digital Focus, then return to Pomodoro. If your phone does not offer the option, leave blocking off. [Android’s restricted settings guide](https://support.google.com/android/answer/12623953?hl=en)

## First round

1. In Settings, tap **Uninstall protection** and approve Android's Device Admin prompt. No password, wipe or device lock policies are requested. Protection stays enabled between sessions. In v1.3 the active control is read-only. To remove protection, search Android Settings for **Device admin apps**, select **Pomodoro uninstall protection** and deactivate it there.
2. **Floating timer** defaults to on. Allow display over other apps when prompted, or switch it off in Settings. Android may show a list where you select Pomodoro. Enable notifications and precise alarms for completion alerts. Battery optimization is optional and requires manual selection.
3. On Timer, drag around the ring to choose 1–120 minutes. Turn on Digital Focus, choose Allowed apps, search by app name and tap Apply. Selections stay checked between searches. Only launchable apps in the current profile appear. Save a named setup on Sessions. Tap it to load, or hold to delete.
4. Tap Start focus. If prompted, review the disclosure and enable Digital Focus in Android Accessibility. Return and start the round. Tap the bubble to return or drag it to reposition.
5. The timer ends automatically. Tap the completion card to start a five-minute unrestricted break. While idle, Settings can close the task and disable the accessibility service. Android manages process lifetime.

### Silence calls and notifications (1.4.3)

Turn on **Silence calls and notifications** in Timer or Settings, then grant Pomodoro Do Not Disturb access in Android. The switch starts off. It applies to focus rounds with or without app blocking, and you can change it mid-round. Calls and notifications still arrive. Android’s alarms-only mode silences ordinary alerts and lets alarms ring.

Pomodoro releases its silencing request when you switch it off or the round ends. Breaks never request silence. If Android delays the timer, you force-stop the app or revoke access during a round, check Do Not Disturb in Quick Settings.

### Sessions → Stats

Enable **Track time** when starting Digital Focus with allowed apps, or use **Sessions → Stats → Manage** before your next round. The timer and app blocking also work without Stats.

Open **Sessions** to see estimated foreground time by app, sorted from most to least used. Each bar shows that app’s share of total allowed-app time. Tap the period selector to switch between individual rounds and the combined totals for the last 30 tracked rounds. An allowed app with no recorded use shows **0s**. Breaks, timer-only sessions, background playback and time outside the allowed list are excluded.

Stats uses the existing Accessibility service. It stores the session start date, selected app identifiers and duration totals on the phone. It does not save screen contents or an activity timeline. **Manage** lets you stop tracking or clear history without deleting your saved sessions. Earlier rounds cannot be reconstructed. Split screen, missing window events, service interruptions and unexpected restarts can affect estimates.

### Optional support

**Settings → Buy me a coffee** opens an external support page outside active Digital Focus sessions. Every feature remains free. No session data is sent with the link.

### Ending a session early

Tap **End early** and choose **Continue** when asked **Are you sure?** Both focus sessions and breaks require two correct calculations. Progress advances from **0/2** to **1/2** and the timer stops at **2/2**. Each question combines three-digit multiplication with four-digit addition or subtraction. A wrong answer keeps the current question. Canceling the attempt leaves the timer running and resets progress. Natural completion requires no answers. To use a calculator on the same phone, add it to your allowed apps before starting.

### Auto-start after reboot

After the first unlock, Pomodoro checks for an unfinished session and resumes it if time remains. It does not open a screen or start a new timer. In v1.3, tap **Settings → Auto-start after reboot** to open App info and review background restrictions. Some manufacturers provide a separate Auto-start switch.

## Test on a phone

- Try a one-minute round with silencing on. Check an incoming call, a message and an alarm. Switch silencing off mid-round, then repeat through expiry and early exit. Check that a pre-existing Do Not Disturb mode is preserved and that a break does not request silence.

- Enable Stats and allow two apps. Spend about 20 seconds in one and 10 in the other. Lock the screen, then check the individual times and the combined total in Sessions. Check a second round, a break and a timer-only round. Confirm that clearing history leaves saved setups intact.

- Confirm the version at the bottom of Settings. Start a focus session, cancel the exit prompt and check that time keeps counting down. Try a wrong answer, a correct first answer and then the same answer again. Only the correct second answer should end the session. Repeat on a break.
- Leave the question open until the timer expires. The dialog should close automatically.
- Activate protection and check the active card is read-only. Verify deactivation through Android Settings and reactivation in the app.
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
javac -encoding UTF-8 -d build/checks app/src/main/java/dev/sprig/focus/Time.java app/src/main/java/dev/sprig/focus/ExitChallenge.java checks/TimeChecks.java checks/ExitChallengeChecks.java
java -cp build/checks dev.sprig.focus.TimeChecks
java -cp build/checks dev.sprig.focus.ExitChallengeChecks
javac -encoding UTF-8 -d build/checks app/src/main/java/dev/sprig/focus/AppUsage.java checks/AppUsageChecks.java
java -cp build/checks dev.sprig.focus.AppUsageChecks
```

Gradle writes the APK under app/build/outputs/apk/debug.

## License

Pomodoro Digital Focus, including its source code and original artwork, is licensed under the [GNU General Public License version 3 only](LICENSE) (`GPL-3.0-only`). Third-party build tools retain their own licenses.
