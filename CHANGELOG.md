# Changelog

What changed in each WakeCtrl release. Every release on the [Releases page](https://github.com/VoidedKN0X/WakeCtrl/releases) also lists the exact changes in that build.

To publish a new version: bump `versionCode` and `versionName` in `app/build.gradle.kts`, add a section here, and push to `main`. Pushes without a version bump only build; they don't make a release.

## v0.16.6 (2027-01-01)

Checked before this release was published, without anything set up in the app, with builds that can't use the network and are shrunk like the released one, and without a crash. **On a Samsung Galaxy S9:** updated from 0.16.5 with the app lock on, where a wrong PIN was refused and the right one opened the app. Also there: the list "Brightness while on", in six text sizes on its side and in three upright: opened, an entry tapped, scrolled to its last line and closed with Back. Not tried: a real fingerprint.

### Fixed
- **A panel that fills almost the whole screen reacts to taps.** In two of the Ctrl apps, such a panel took no tap and didn't close with Back, with the phone on its side or with large text. WakeCtrl has the same kind of panel; a narrow strip above it stays free now.

## v0.16.5 (2026-12-31)

Checked before this release was published, with builds shrunk like the released one that had no network permission, and without a crash. **On a Samsung Galaxy S9:** updated from 0.16.4 with the app lock on, where a wrong PIN was refused, the right one opened the app and the settings were kept; "Forgot PIN?" read to its end in German with the largest text, upright and on its side, and left with "Cancel"; and the app lock turned off and on again, with a restart after each. **On an Android emulator:** "Forgot PIN?" in German, English, Dutch and French with the largest text, upright and on its side, to its last word; a question with a field and the keyboard open: the typed text stayed in sight with normal and with the largest text, upright and on its side, also when the phone was turned, and "Save" saved it; the time of a time window typed on its side, in English and in German with the largest text; all settings and the switches for the automations changed and still there after a new start; the timer, the lengths of the tile and a time window too, which was made and changed again; the settings file saved and read into a new installation; the panel for the log in German with the largest text on its side, to its last button, and the log saved from it to a file, which was read; the search under "Choose apps" typed with the keyboard open. **Not tried:** waking a phone for hours, and a real finger.

### Fixed
- **With large text or the phone on its side, a question uses more of the screen and scrolls as a whole,** so that a long one can be read to its end. Buttons that don't fit beside each other stand under each other.
- With the phone on its side and with large text, the panel for saving or sharing the log can be scrolled to its last line.
- With the phone on its side, a time is typed instead of set on a clock, which didn't fit the screen.
- With large text, titles get more lines instead of ending in dots.
- **While you type in a question, the field stays in sight and the buttons come right after it.** Before, they were behind the keyboard, with large text and with the phone on its side.
- While a list is open at the bottom of the screen, the letters of the status bar follow a change between light and dark.

## v0.16.4 (2026-12-27)

Checked before this release was published. On a Samsung Galaxy S9 with a build like the released one: updated from 0.16.3 with the app lock on, where the PIN and the settings were kept and a wrong PIN was refused; Back pressed twice while a new PIN was being saved; the lock turned off, and on again after a restart; the PIN page on its side in German at the largest text, also turned in the middle of a PIN; the main pages opened; the settings saved to a file and taken back. On an Android emulator with a test build: settings saved after Android had ended WakeCtrl behind its file page; settings that can't be read, where no file was written and an earlier one stayed as it was; damaged settings with "Try again" and "Start over"; a damaged lock file, where the PIN still worked, and its copy damaged as well, where WakeCtrl stayed locked; a setting that couldn't be saved; a pretended fingerprint in Android's own prompt, where the switch asked for the PIN first; and "Forgot PIN?" with a real screen lock, which changed nothing until the screen lock was given. **Not tried:** a real finger, "Forgot PIN?" on a phone with a screen lock, a phone with full storage.

### Changed
- **Turning on fingerprint unlock asks for your PIN first.** That way nobody can add their own finger while the app happens to be open. If it is on already, nothing changes.

### Fixed
- A setting that can't be saved, for example because the phone's storage is full, says so. Before, the switch only jumped back.
- Turning the lock off is refused when the app locks at that same moment.
- Back and Cancel no longer leave a PIN page while your PIN is being checked or saved. The page says "Saving…" meanwhile.
- The PIN keys no longer move when a longer message comes or goes.
- After a wrong PIN, some of the keys you had pressed lost their background.
- With the phone on its side, the PIN keys were below the edge of the screen. They now stand beside the dots.
- When your settings or the log can't be read, saving them to a file leaves no empty file behind.

## v0.16.3 (2026-12-26)

Checked before this release was published, on a Samsung Galaxy S9, with test copies shrunk like the released ones, without internet. No crash was seen on the screen. By tapping: typing the PIN after updating from 0.16.2, turning the app lock off and on again, and saving and sharing the activity log three times: whole, saved also when Android had ended WakeCtrl behind the file page; with a key that doesn't answer, where WakeCtrl said so, the file stayed empty and nothing was shared; and with an earlier log kept aside, where the message said that it is missing. After "Forgot PIN?" the log and its key were gone, and a new line stayed after a restart. Sharing went as far as Android's list of apps. The key that doesn't answer and the lost key were made with test commands. Not seen: automations at their time, a full phone, a phone that really lost its key, a real fingerprint, and the reset with a real screen lock.

### Fixed
- **Saving or sharing the activity log no longer passes off a part as the whole.** While the log can't be opened, WakeCtrl now says so and saves or shares nothing; the empty file that Android already made stays where you put it. When an earlier log was kept aside because it can't be opened, the message says that it is missing.
- When Android ended WakeCtrl while you were choosing the place for that file, the file could end up without lines. WakeCtrl now reads the log first.
- "Forgot PIN?" also deletes the key the activity log was encrypted with. It stayed on the phone, although it opened nothing any more.

## v0.16.2 (2026-12-25)

Checked before this release was published, on a Samsung Galaxy S9 with test builds shrunk like the released ones and stand-ins for a busy and a lost key, for the fingerprint and for the phone's screen lock, without internet and without a crash: updating from 0.16.1 with the app lock on, where the activity log stayed; turning the lock off and on again; a busy key, where nothing on the phone changed; a lost key, where a new log went on, and the old lines came back in it when the key worked again; the way back in with a fingerprint and with the screen lock when the PIN's key was lost; damaged settings, which 0.16.1 silently replaced by the standard ones and this version says and keeps, with "Try again" and "Start over"; a damaged lock file, where the PIN still worked; "Forgot PIN?" to the end; and the notification about a schedule, when Android had dropped its alarm and told WakeCtrl that the phone had started. The phone itself wasn't restarted. **Only in automatic tests:** a full storage, a lock that can't be turned off or reset because nothing can be saved, and both lock files damaged. **Not tried:** a phone that really lost its keys, a real fingerprint, and automations coming on by themselves.

### Fixed
- **Your PIN works again after a phone update that broke its key.** Some phones lose the key behind the PIN when the system is updated, and then refuse the right PIN. WakeCtrl now says so, and lets you in with your fingerprint or by resetting the lock with your phone's screen lock. What the app keeps stays.
- **The activity log after a phone update.** Some phones lose the key that encrypts it when the system is updated. The key is now kept in a way that doesn't depend on the phone's separate security chip; a key that still works moves over by itself.
- **A log that can't be opened is kept, and a new one goes on by itself.** The old lines come back if the key ever works again; if it is really lost they can't be recovered. Clear deletes both.
- **When the phone's secure storage is only busy for a moment,** new lines wait in memory and are added later.
- **The log is never saved unencrypted any more.** Earlier versions did that when there was no key.
- **A save that can't be put in its place no longer removes the copy that was there.**
- **A damaged settings file no longer silently turns your settings back to the standard ones.** WakeCtrl now says that it can't read them, with "Try again" and "Start over", and changes nothing meanwhile. Until then the automations rest, a hot or nearly empty battery stops "keep awake", and what hides something is on. After a restart of the phone WakeCtrl tells you in a notification that a schedule or other automations wait until you open it.
- "Forgot PIN?" only turns the app lock off once everything it deletes is gone from the phone. When something can't be deleted, the lock stays on and WakeCtrl says so.
- Turning the app lock off only counts once that is saved. When it can't be, the lock stays on, your PIN keeps working and WakeCtrl says so.

## v0.16.1 (2026-12-23)

Checked before this release was published, with test builds on a Samsung Galaxy S9: updating from 0.16.0 with "Keep screen on" set to no limit and with a timer running, and with the app lock on. Not tried: restarting the phone. After a restart WakeCtrl only goes on by itself if "Resume after a restart" is on (it's off by default), as before.

### Fixed
- **"Keep screen on" goes on after an update of WakeCtrl.** Installing a new version turned it off without a word. Now it picks up where it was: without a limit it stays on, a timer goes on with the time that was left, and what was off stays off. This works from this version on, so also when you update to it from 0.16.0. The app lock still asks for your PIN when you open WakeCtrl.

## v0.16.0 (2026-12-22)

Seen on a phone with a test build just before this version: saving and sharing the log, keeping the screen on while charging, tapping a tab again, landscape, the four languages, light, large text, and updating from 0.15.2 with the settings kept. The last change, longer setting names with the largest text sizes, was not seen on a phone before the release.

### Added
- **Export the activity log.** The log page has an Export button: save the log as a text file where you choose, or hand the text to another app through Android's share sheet. Handy when you want to show someone why the screen did or didn't stay on. The file starts with WakeCtrl's and Android's version and lists the lines oldest first. The log still never leaves the phone by itself.
- **Tap the tab you're on to go back to the top** of Wake or Automations (the side rail in landscape does the same).

### Fixed
- **Largest text sizes:** the names of settings are no longer cut after two lines.
- **The timer's countdown kept ticking with the app in the background.** While a timer ran, the Wake page woke up every second even when WakeCtrl wasn't on screen. It now counts only while you're looking at it, once a second, on the second.
- **Turning the phone** no longer starts the page you were on again (pickers and Settings keep their place).
- **The selected tab's name** in the bottom bar could stay hidden after it hadn't fit once; it now shows whenever there is room.
- **Side rail (landscape, tablets):** tab names keep a margin and end in an ellipsis instead of touching the edge.
- Text fields ask the keyboard not to learn from what you type.

### Behind the scenes
- Releases are now signed with APK Signature Scheme v3 as well as v2 (same key: installs as an update). Every release build is checked for unexpected permissions, libraries with known vulnerabilities and logging, and the unit tests run before a release is built.

## v0.15.2 (2026-12-15)

Checked on a phone with a debug build before this release was published: Back, the bottom bar, landscape, large text and Dutch. The fix for opening the app from a notification after Android closed it is covered by unit tests only, and the settings switch change is checked in code only.

### Fixed
- **Back tapped twice quickly** on a screen could also close the screen under it and leave an empty screen. Back is now ignored while a screen is still closing, and never closes the first screen.
- **Opening the app from a notification, link, share or shortcut after Android had closed it in the background** could do nothing; the app now takes it. Rotating the screen no longer takes the same one twice.
- **Large text and larger display size:** every tab of the bottom bar stays whole and tappable. The selected tab's name shows only when it fits; the tab keeps its name for TalkBack either way.
- **Landscape:** screens keep clear of the navigation buttons and the camera cutout at the side of the screen; the background still runs edge to edge.
- **Empty and error messages** stay clear of the bottom bar and scroll when large text doesn't fit them on screen, so their button is always reachable.
- **Settings switches** show their whole explanation instead of cutting it after three lines.

## v0.15.1 (2026-12-15)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **The floating tab bar sits lower.** It is now 12 dp above the navigation bar instead of 28 dp, so it sits closer to the bottom edge and covers less of the screen. Everything that floats above it (buttons and pop-up messages) and the room left at the end of lists move down with it, so the gaps stay the same.

### Documentation
- README: the Ctrl series table now lists DiagCtrl, the new offline phone test and report app. Docs only; the app itself is unchanged.
- README: the Ctrl series table now lists AuthCtrl, the new offline two-factor authenticator (TOTP, HOTP, Steam, Yandex and mOTP codes in an encrypted vault, with Aegis-compatible backups). Docs only; the app itself is unchanged.

## v0.15.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **A hidden easter egg.** Switch keep-awake on and off five times within five seconds and the phone protests that it's awake.

### Changed
- **System fonts only.** The app no longer bundles its own fonts: numbers, IDs and other fixed-width text now use your phone's built-in monospace font, and everything else uses the system font as before. The app is a little smaller too.

## v0.14.0 (2026-12-04)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed
- **New look: Ctrl Tonal.** The background glows are gone. Every screen is built from deep, dark tones in one colour family (soft light ones in light mode), with cards as solid rounded blocks one tone above the background instead of glass.
- **Colours follow your wallpaper.** With "Colour from wallpaper" on (the default), the background, cards, text tones and accent all come from your wallpaper. Turn it off in Settings and the same tones are worked out from the app's own colour instead.
- **Buttons and the selected tab** use the accent: main buttons are filled with it, and the selected tab sits on a soft pill of a deeper accent tone instead of a white (or black) pill.
- **Stronger blur** on the floating tab bar: what scrolls under it is blurred more, and the bar is more see-through. "Reduce transparency" in Settings still makes it solid.
- **Switches** are one solid accent colour when on (no more two-colour gradient).

## v0.13.0 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New
- **New look: Ctrl Island.** Cards and settings lists now sit in frosted-glass islands with rounded corners and a thin edge, over a true-black (or light) background with soft glows in two colours. Text inside cards keeps clear of the edges.
- **New app icon.** A drawn power button on a tile that follows your phone's theme: light in light mode, dark graphite in dark mode. With themed icons turned on, it takes your system colours like the other icons.
- **Reduce transparency** (Settings): turns the glass into solid panels and switches off the blur, if you find it easier to read or want to save a little battery.

### Changed
- **Colours from your wallpaper are now on by default.** The accent and the second glow colour come from your wallpaper (Material You). To keep the app's own orange, turn off "Colour from wallpaper" in Settings; if you had turned it off before, it stays off.
- **Switches** run from the accent into the second colour when on, the knob is white and springs across, and the phone gives a light tick when you flip one.
- **Tab bar**: the floating tab bar is frosted glass that blurs whatever scrolls under it, and the selected tab is a soft tint of the accent instead of a solid white (or black) pill.

## v0.12.2 (2026-12-03)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **Text and icons are readable again.** The previous version made screen backgrounds see-through to show the glow, and on those screens text and icons without their own colour, such as screen titles, list names and top-bar icons, fell back to black on the dark background. They use the theme's text colour again.
- **No more bright blocks in lists.** Every row drew its glow past its own edges, so the rows stacked their glow on top of each other and the top of a list showed a bright, hard-edged block of colour. Each row now draws only its own part of the glow, so the glow looks the same as on the rest of the screen.
- **Labels above the big number are no longer cut off.** The first and last letters of the small labels at the top of the main card (for example the label on the left and the sort order on the right) were clipped by the card's rounded corners, left over from when the card had a box.

## v0.12.1 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Fixed

- **The status bar is no longer black.** The app asked Android to paint the status bar (and the navigation bar) a solid colour, which your phone draws over the app. Both are now see-through, so the accent glow carries on behind the clock and icons, and the gesture bar sits over the app instead of a black strip.
- **The glow on every screen.** Screens, top bars, tab rows and the lock screen used to paint a plain background over the accent glow, so it only showed on some screens, or only behind the status bar. They now draw the same glow, lined up with the rest of the app, so it looks the same everywhere and nothing shows through when a list scrolls under a top bar.
- **A softer status bar over pictures.** The layer behind the clock is now slightly see-through (92%), so over a backdrop or artwork it reads as a soft shade rather than a solid band, while text that scrolls under it stays hidden.

## v0.12.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **The Pulse ring on the main screen.** On or off (or the time left on a timer) now sits inside a glowing ring, lit while the screen is held. Tap it to switch, as before.
- **The status bar follows the theme.** The strip behind the clock and icons now shows the app's soft accent glow over its background instead of plain black (or white), and lists scroll softly under it instead of stopping at a hard edge.

## v0.11.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **Your phone's own font.** All text now uses your phone's system font (Roboto, or the font your phone maker uses) instead of the bundled Instrument Sans, so the app matches the rest of your phone. Numbers and code keep JetBrains Mono. The app is a little smaller because it no longer carries its own font.
- **A floating tab bar.** The tab bar at the bottom is now a rounded pill only as wide as its tabs, centred, slightly see-through with a soft shadow and no outline. The selected tab is a round white pill (black in light mode) with its name; the others show just their icon.
- **A smaller tab title.** Each tab's title is now 24-point semibold instead of the big bold heading, and sits right under "WakeCtrl", so lists start higher on the screen.
- **Icons in small tiles.** Icons in lists and settings sit in small rounded grey tiles, and grey icons are drawn in the text colour so they're easier to see.

## v0.10.1 (2026-12-02)

Built and checked by CI only: not yet run on a phone when it was published.

### Fixed

- **"Colour from wallpaper" now reaches every control.** With the switch on, standard controls such as loading spinners, text cursors and selections, sliders and date or time pickers also take your wallpaper's colour instead of staying in WakeCtrl's own colour.

## v0.10.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Colour from wallpaper.** A new switch in Settings, "Colour from wallpaper", lets WakeCtrl use your wallpaper's colour (Material You) as its accent instead of its own, for the glow, switches, highlights and anything else in the accent colour. It's off by default; black, white and the rest of the look stay the same.

### Changed

- **No more boxes.** Lists, settings groups, cards and stat tiles no longer sit in grey boxes: everything is straight on the background, separated by spacing and thin lines, like AdCtrl.
- **The big card at the top is no longer a coloured box.** Its big number and text now sit straight on the background in white (black in light mode), with the accent kept for highlights.
- **A simpler header.** The top of each tab shows "WakeCtrl" small and grey instead of the capitalised wordmark.
- **Main buttons are white pills** (black in light mode), like in the other Ctrl apps.

## v0.9.0 (2026-12-02)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Changed

- **A new look: Pulse.** WakeCtrl gets the calmer, more modern design that AdCtrl got first, replacing the violet "Signal" look. Dark mode is now pure black with deeper, borderless cards; light mode is a soft cool white. Dark or light still follows your phone.
- **A colour of its own.** WakeCtrl's accent is now orange instead of violet, so each Ctrl app is easy to tell apart while they all share the same look.
- **A soft glow.** A faint orange glow sits behind the top of the screen.
- **The selected tab is a white pill** (black in light mode) in the tab bar, instead of a violet one.
- **Main buttons are white pills** (black in light mode) instead of violet rounded rectangles.
- **Rounder controls.** Switches, chips, small buttons and the profile picture are now fully round.
- **A new font.** Text uses Instrument Sans instead of Space Grotesk, and small labels use it too instead of a monospaced font, so the app reads more calmly.
- **Cards no longer have outlines**; they stand out from the background by their colour alone.

## v0.8.2 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

Built and checked by CI only: nothing here has been run on a phone yet.

### Fixed

- **Keeping the screen on yourself survives Android stopping WakeCtrl.** Phones that close apps in the background (ColorOS and the like) could stop WakeCtrl while "Turn on" was active. Android starts it again by itself, but WakeCtrl had kept your keep-awake only in memory, so it quietly stopped holding the screen, with nothing in the activity log. WakeCtrl now saves when your keep-awake ends and how long it was set for, and after such a restart it carries on with the time that is left (or with no limit, if you set none). The activity log shows a "Turned on … (carried on after Android restarted WakeCtrl)" line. If the time ran out while WakeCtrl was stopped, it stays off, the log says "Timer finished", and a later restart of the phone no longer brings it back either.
- **Starts that Android refuses are no longer silent.** When WakeCtrl isn't running and its battery use isn't Unrestricted, Android can refuse to start it from the background: for a request from another app (Tasker, Home Assistant…), for the Schedule (its alarm isn't exact without "Alarms and reminders"), or for resuming after the phone restarts. That request used to vanish: the screen wasn't kept on and nothing was written anywhere. Now the activity log gets a line saying Android didn't let WakeCtrl start in the background, and a notification (on the alerts channel, if notifications are allowed) tells you to set WakeCtrl's battery use to Unrestricted. Tapping it opens WakeCtrl.
- **"Hide in screenshots" and "Hide in recent apps" hold from the first moment.** Right after opening WakeCtrl, for the instant before your settings were read, both protections were briefly lifted. They now stay on until the settings are known, then follow your choice as before.
- **The Schedule alarm isn't cancelled by mistake.** If WakeCtrl's background service closed before it had read your settings, it took Schedule as off and cancelled the alarm for the next window. It now only does that once your settings are known.

### Changed

- **Smoother while AppWake watches apps.** Every 2 seconds (screen on, AppWake on with apps chosen) WakeCtrl asks Android which app is on screen. That question now runs in the background instead of on the thread that draws WakeCtrl's screens. Nothing changes in what AppWake does; when something else (a Bluetooth device, charging) makes WakeCtrl look again, it uses the app found at most 2 seconds earlier.
- **The Wake tab does less work while a timer counts down.** Whether battery use is Unrestricted is now asked once each time you return to the tab, not again on every status update.

### Security

- **"Forgot PIN?" now asks for your phone's screen lock.** Before, anyone holding your unlocked phone could tap "Forgot PIN?" on WakeCtrl's lock screen and turn the app lock off without knowing the PIN. Now the reset first asks for your phone's own PIN, pattern, password or fingerprint. If you cancel or it fails, nothing is reset. If your phone has no screen lock at all, the reset works as before, after the same confirmation. The "Forgot your PIN?" dialog says so, in all four languages.

## v0.8.1 (2026-11-22)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **DevWake.** The "DevWake" group on the Automations tab is gone, with its "While a debug build is on screen" switch, and WakeCtrl no longer checks whether the app on screen is a debug build. The "debug build on screen" reason no longer appears in the notification or on the main screen. If you had DevWake on, it simply stops: the saved setting is dropped the next time a setting changes, and a settings file exported by an earlier version that still contains it imports without an error and the entry is ignored. With DevWake gone, Usage access is only asked for and used by AppWake. Nothing else changes: AppWake, ChargeWake, BTWake, ScheduleWake, MediaWake, DockWake, HeadsetWake, the Quick Settings tile and the activity log work as before.
- **Leftover log lines stripped from release builds.** The release build now also removes warning, error and other system-log calls from the code it ships (WakeCtrl itself had none), so nothing ends up in the phone's system log.

## v0.8.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **WakeCtrl in French and German, following the phone's language.** Every screen, message and setting now also comes in French (polite "vous" form) and German (informal "du"), next to English and Dutch. Android's per-app language setting (Settings > Apps > WakeCtrl > Language) now offers all four. Translated by Claude and checked by script for missing strings and placeholders; not yet read through by a native speaker or run on a phone.

## v0.7.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### New

- **Your own timer length.** Under **Timer** on the Wake tab you can now pick **Custom** and type any number of minutes from 1 to 1440 (24 hours). It's used whenever you turn WakeCtrl on yourself, like the other timer lengths.
- **Tap to cycle timers on the Quick Settings tile.** A new **Quick Settings tile** group on the Wake tab. With **Tap to cycle timers** on, the first tap on the tile starts the shortest length you picked, each next tap moves to the next one (counting again from that moment) and a tap after the last one turns it off. You choose the lengths yourself (default 15 min → 30 min → 1 hour → no limit). While your own keep-awake runs with a timer, the tile shows its length instead of "On". With the switch off, the tile works exactly as before. This is still the one and only tile in WakeCtrl.
- **A number of minutes on the automation broadcast.** Other apps (Tasker, Home Assistant, MacroDroid…) can add a whole-number extra `minutes` (0 to 1440; 0 means no limit) to the ON or TOGGLE broadcast, to keep the screen on for that long instead of the timer setting. A value that isn't a whole number in that range is ignored, noted in the activity log, and the normal timer is used. As before, broadcasts are only accepted while **Allow other apps** is on; no other extra is read.
- **Three more automations:** **MediaWake** (while music, a podcast or a video is playing in any app), **DockWake** (while the phone is in a desk or car dock that tells Android it's docked; an ordinary charger or a magnetic mount doesn't) and **HeadsetWake** (while wired, USB-C or Bluetooth headphones or a headset are connected). They're on the Automations tab, off until you switch them on, and need no new permission. MediaWake only asks Android whether something is playing, not what.
- **A time limit per app (AppWake).** In **Choose apps**, each chosen app now has a **Time limit** row: no limit (as before), 5, 15 or 30 minutes, 1 or 2 hours, or your own length. With a limit, the app keeps the screen on for that long each time it comes on screen (or the screen comes back on with it); after that the screen turns off as usual and the activity log notes it.
- **Pocket guard** (Settings → Screen). While it's on and WakeCtrl is keeping the screen on, WakeCtrl watches the proximity sensor: when it stays covered for 5 seconds (in a pocket or face down), WakeCtrl lets go so the screen can turn off by itself, and carries on as soon as it's uncovered. The Wake tab and the notification say when it's paused. The sensor is only used while WakeCtrl is holding the screen and the screen is on. Phones without a proximity sensor say so on the switch.
- **Stop when the battery is hot** (Settings → Battery): never (default), or at 40, 42 or 45 °C. WakeCtrl then lets go, turns your own keep-awake off, sends an alert and leaves automations alone until the battery is 3 °C below the limit again. Turning it on yourself during that time overrides the stop until it has cooled down, like the low-battery stop.
- **Export and import of settings and automations** (Settings → Export and import). Export saves a JSON file where you choose with your timer, screen and battery settings and all automations (chosen apps, Bluetooth devices, time windows, per-app options). Import reads such a file, shows how many apps, devices and time windows you'll have afterwards and asks before replacing anything. The app lock, Hide in screenshots, Hide in recent apps and **Allow other apps** are not in the file and an import never changes them. Invalid values in a file are skipped.

- **WakeCtrl in Dutch.** When your phone is set to Dutch (Nederlands), WakeCtrl now shows every screen, notification, the tile and the activity log in Dutch (Belgian Dutch, informal "je"); in any other language it stays in English. It follows the phone's language setting (also Android's per-app language setting), with no language choice inside the app. Feature names such as AppWake and ChargeWake, units and the app name stay as they are. Lines already in the activity log keep the language they were written in.

### Changed

- The alert notification channel's description now also mentions the hot-battery stop.

## v0.6.0 (2026-11-21)

Built and checked by CI only: nothing in this release had been run on a phone when it was published. It is the first release built with the new build tools (Android Gradle Plugin 9, stricter code shrinking), so update over your installed version and check that your data and settings are still there.

### Battery

- **Fewer checks while the screen is kept on by hand, by charging, by Bluetooth or by the schedule.** While WakeCtrl was holding the screen it looked at all its automations every 2 seconds, for as long as the screen stayed on, even when nothing it watches can change that fast. The 2-second check is now used only when AppWake (with apps chosen) or DevWake is on and the screen is on, because only those have to notice which app is in front. Otherwise WakeCtrl looks every 15 seconds; charging, Bluetooth devices, the schedule alarm, the screen switching on or off and anything you change in the app still take effect at once, as before.
- What this means in practice: the low-battery stop and the 3-hour reminder can come up to 15 seconds later than before (they used to be noticed within 2 seconds while the screen was held).

### Fixed

- **The timer and a ScheduleWake window end on time.** WakeCtrl now wakes up exactly when the timer or the current schedule window ends, instead of noticing at the next check (up to 2 seconds late with the screen on, up to 15 seconds with it off, and later still for a schedule window when "Alarms and reminders" is not allowed and Android delivers the alarm late).

### Security

- **The signing key is no longer available to the build.** Until now the release key and its passwords were present in the same GitHub Actions job that runs Gradle, so any build plugin or library could in principle have read them. The build job now has no secrets at all and produces an unsigned APK. A separate job, which checks out no code and runs no Gradle, signs it with `apksigner`, and then refuses to hand it on unless it is signed by exactly the certificate published in SECURITY.md and README.md and its contents are identical to what the build job made. Builds are signed with the same key and the same signature scheme (v2) as before, so updates install as usual. Nothing in the app changed for this. The release job itself has not run with the new workflow yet; the next version is its first use.
- **The build checks that the published fingerprint and the enforced one are the same.** If `build.yml`, SECURITY.md and README.md ever disagree about the signing certificate, the build fails.

### Project

- **Builds no longer use a saved Gradle cache, and the Gradle plugin portal is no longer a plugin source.** Other Ctrl apps had builds fail with "Dependency verification failed ... from repository Gradle Central Plugin Repository", and keep failing until the caches were deleted by hand. The cause (reproduced on DateCtrl): with a restored cache Gradle still fetches the plugin files from Maven Central on every build; when Maven Central can't be reached for a moment, Gradle takes the Kotlin plugin "marker" file from the Gradle plugin portal instead, the portal serves a different file under the same name, verification rightly refuses it, and the failed run then saved that state as the cache for every later run. Now every build and the weekly code scan start from a clean Gradle home, and `settings.gradle.kts` lists only Maven Central and Google's Maven for plugins; everything WakeCtrl's build needs is there. A build takes a minute or two longer. Dependency verification itself is unchanged and as strict as before.

### Changed

- **Newer build tools and libraries; nothing changes in how WakeCtrl looks or works.** WakeCtrl is now built with the current stable toolchain: Android Gradle Plugin 8.11.1 → 9.5.1, Gradle 8.14.3 → 9.9.2, Kotlin 2.2.0 → 2.4.21 (with its Compose and serialization compiler plugins) and Compose BOM 2025.07.00 → 2026.09.00 (Compose 1.12.1, Material 3 1.4.0). The libraries move to the versions the newest Ctrl apps use: AndroidX Activity 1.10.1 → 1.13.0, Core 1.16.0 → 1.18.0, Lifecycle 2.9.1 → 2.10.0, Navigation 2.9.1 → 2.9.8, DataStore 1.1.7 → 1.3.0, kotlinx.serialization 1.9.0 → 1.13.0 and kotlinx.coroutines 1.10.2 → 1.11.0. No library was added, and the app is still Google-free and offline (CI checks both).
- **Compiled against the Android 17 SDK.** Compose 1.12 needs `compileSdk` 37, so that goes from 36 to 37. The Android versions WakeCtrl runs on and targets are unchanged (`minSdk` 35, `targetSdk` 36), so Android treats the app exactly as before.
- **The app is shrunk by a newer R8.** Android Gradle Plugin 9 compiles Kotlin itself (the separate Kotlin Android plugin is gone from the build files) and brings the R8 version that understands Kotlin 2.4. WakeCtrl's own keep rules are unchanged. The newer R8 removes and renames more than the old one, so the Quick Settings tile, the launcher shortcut, the schedule, the saved settings and the app lock should be tried on a phone before the next release.
- The checksums Gradle verifies every download against (`gradle/verification-metadata.xml`) were regenerated on CI for the new versions. Built and checked by CI only; not yet run on a phone.

## v0.5.0 (2026-11-20)

**This release encrypts some of what the app stores on the phone. An older version cannot read it afterwards, so export or back up anything you need before you update (details below).** Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Privacy

- **The activity log is now encrypted on the phone.** The log (what WakeCtrl did and why, including the line that names the app that kept the screen on) is stored in `activity.log` in WakeCtrl's private storage. That file is now sealed with AES-256-GCM under a random 256-bit data key. The data key is stored next to it in `data.key`, itself encrypted by a key in the phone's secure hardware (Android Keystore, StrongBox when the phone has it) that can't be exported and needs no fingerprint or PIN, so the service keeps writing the log in the background. This protects the log in a copy of WakeCtrl's files taken off the phone; it does not protect against someone who can run code as WakeCtrl on the unlocked phone, and it is independent of the app lock.
- **Your existing log is kept.** The first time this version starts, the old log is read as before and then replaced, in one step, by an encrypted copy that was first written in full, read back from storage, decrypted and compared byte for byte. If anything in that fails, the old file stays in use and WakeCtrl tries again at the next start. If the phone has no usable secure hardware key, the log stays an ordinary file as before.
- **If the encrypted log can't be opened** (for example the secure hardware key is gone), WakeCtrl does not delete or overwrite it. The activity log screen says so and offers **Try again** and **Start a new log**; starting a new log renames the old file to `activity.log.unreadable-…` instead of deleting it. Until then, new lines are shown but not saved. Keeping the screen on, the tile, the schedule and the automations don't depend on the log and work as before.
- **Not encrypted, on purpose:** your settings, chosen apps, Bluetooth devices, schedule and the saved brightness (DataStore and preferences). The service, the Quick Settings tile, the restart receiver, the schedule alarm and the automation receiver all read them, some right after the phone restarts, and keeping the screen on must never depend on a key being available. The app lock's own storage was already protected and is unchanged.
- **No going back to an older version with the log intact:** WakeCtrl 0.4.0 and older can't read the encrypted log. Installing an older version over this one shows an unreadable log and overwrites it with the next line. WakeCtrl has no export for the log.
- "Forgot PIN?" still deletes the log, now also when it can't be opened, together with any log set aside earlier.

### Changed

- The log is read on a background thread when WakeCtrl starts, instead of on the main thread. The activity log screen stays blank for the moment that takes instead of showing "Nothing yet".
- The log file is now replaced in one step when a line is added (written to a temporary file first), so a crash or power cut can't leave half a file.

## v0.4.0 (2026-11-20)

Built and checked by CI only: nothing in this release had been run on a phone when it was published.

### Removed

- **The home-screen widget is gone.** The Ctrl apps no longer have home-screen widgets. A WakeCtrl widget that is still on your home screen stops working after the update; remove it by hand. The **Quick Settings tile stays** and works as before, and so do the launcher shortcut, the on/off button in the notification and the broadcasts for automation apps. With the widget, its once-a-minute alarm for the countdown is gone too.

### Battery

- **Fewer checks while the screen is off.** While WakeCtrl was keeping the screen on (or AppWake or DevWake was switched on) it looked at its automations every 2 seconds, also with the screen off, when there is nothing to hold and no app on screen. With the screen off it now looks every 15 seconds, which still ends the timer, applies the low-battery stop and follows the schedule; charging, Bluetooth and schedule changes arrive on their own as before. When the screen comes on, WakeCtrl looks straight away and returns to the 2-second checks, so keeping the screen on works the same as before.
- **The Quick Settings tile is asked to refresh only when on/off changed,** instead of on every check.

### Fixed

- **Brightness is put back after Android closes WakeCtrl.** If Android closed WakeCtrl while it had changed the brightness, the phone stayed at that brightness until the next time WakeCtrl held the screen and let go. WakeCtrl now puts your saved brightness back as soon as it starts again and nothing is keeping the screen on.

### Privacy

- **Two crash reports from a build computer were removed from the repository** (`hs_err_pid18424.log`, `replay_pid18424.log`), and files like them are now ignored. They were never part of the app. They are still in the repository's older history.

## v0.3.1 (2026-11-13)

### New

- **Turn off when the screen goes off** (Settings, off by default). When you switch the screen off with the power button, or it times out, keeping it awake by hand (the tile, the app or the widget) ends too. Next time you want it, turn it on again. Automations (AppWake, ChargeWake, BTWake, ScheduleWake, DevWake) aren't affected and keep working as before. The activity log notes "screen off" as the reason.

## v0.3.0 (2026-11-13)

AppWake can wait for the charger, and the widget tells you why the screen is on and for how long.

### New

- **AppWake: "Only while charging", per app.** In Automations › AppWake › Choose apps, every app you switch on gets its own "Only while charging" switch. With it on, that app keeps the screen on only while the phone is also charging, for example a navigation app on the car charger, while your other AppWake apps keep working as before. Plugging in or unplugging takes effect straight away. The Choose apps row shows how many of your apps are set to it.
- **The home-screen widget shows why and for how long.** While the screen is kept on, the widget names the reason (by you, schedule, app, charging, Bluetooth or debug build, with "+1" when more than one applies) and, for the timer or a ScheduleWake window, the minutes left ("12 min left", "1 h 05 left"). A one-cell widget uses a compact layout; make it taller for a bigger icon and room for two lines. After a low-battery stop it says so.
- **Light on the battery.** The widget is only redrawn when what it shows changes. While a countdown is shown, one alarm at the next minute keeps it current; it never wakes the phone, and nothing runs at all while WakeCtrl is off. With **Alarms and reminders** allowed (ScheduleWake asks for it) the minutes change right on the minute; without it, Android may update them a little later.

## v0.2.0 (2026-11-13)

A new automation: keep the screen on during set hours.

### New

- **ScheduleWake** on the Automations tab keeps the screen on during the hours you set, for example weekdays 08:00–17:30. Add as many time windows as you like (up to 20), each with its own days. A window can run past midnight (22:00–06:00 starts on the days you pick and ends the next morning); the same start and end time means the whole day.
- **Starts and ends on time.** WakeCtrl sets an alarm for the next start or end, so it switches even when the phone has been lying idle. For starts and ends on the minute, allow **Alarms and reminders** for WakeCtrl (a row on the Automations tab takes you there; WakeCtrl asks only when ScheduleWake is on). Without it the schedule still works, but Android may run it a few minutes late.
- **Follows your clock.** Daylight-saving changes, a new time zone, changing the time by hand and restarting the phone are all handled: 08:00 stays 08:00 on the clock.
- **Works like the other automations:** "schedule (until 17:30)" shows as the reason in the app and the notification, the activity log notes when a window starts and ends, the screen is held the same way (a renewed short screen wake lock, no overlay, only while the screen is on and the phone unlocked), and the low-battery stop applies to it too.

### Permissions

- **Alarms and reminders** (`SCHEDULE_EXACT_ALARM`), off until you allow it, only so ScheduleWake starts and ends on the minute.

## v0.1.3 (2026-11-13)

A security update for automation apps, and a little less work for your phone.

### Security

- **Automation apps can't reach WakeCtrl at all while "Allow other apps" is off.** Before, WakeCtrl received their requests and ignored them; now the part that listens for them is switched off in Android itself until you allow it, and switched off again when you turn the setting off. With the setting on, Tasker, Home Assistant, MacroDroid and others work exactly as before. Because blocked requests no longer reach WakeCtrl, they're no longer listed in the activity log.
- **Release builds drop debug logging** from WakeCtrl and its libraries.
- **The build tool download is checked** against its published SHA-256 checksum.

### Performance

- The activity log is saved in the background instead of on the main thread.

### Fixed

- **The Quick Settings tile updates as soon as you tap it.** Before, it kept showing the old state until you closed and reopened the Quick Settings panel. While the panel is open, the tile now also follows changes from the app, the notification, the widget or an automation.

## v0.1.2 (2026-11-12)

### Fixed

- **The screen stays on again while WakeCtrl is in the background**, also on phones like OPPO/OnePlus (ColorOS) that drop a long-held screen wake lock. WakeCtrl now takes a fresh, short screen wake lock every 10 seconds instead of holding one forever. It only renews while the screen is on and the phone is unlocked, so pressing the power button still turns the screen off.
- **The Quick Settings tile** works with this too: turning WakeCtrl on from the tile now keeps the screen on.

## v0.1.1 (2026-11-12)

### Changed

- **No more "Display over other apps".** WakeCtrl keeps the screen on with a screen wake lock only, like Wakey, so it no longer asks for that permission, no longer shows a card about it, and has no overlay window at all. If you allowed it before, you can turn it off again in Android's settings.

## v0.1.0 (2026-11-12)

The first release of WakeCtrl: keep your screen on, by hand or automatically, privately and offline.

### New

- **Keep the screen on** with one tap, with no limit or for 5, 15 or 30 minutes, 1 or 2 hours, and a live countdown.
- **AppWake:** the screen stays on while apps you choose are open.
- **ChargeWake:** the screen stays on while the phone charges.
- **BTWake:** the screen stays on while a paired Bluetooth device you choose is connected.
- **DevWake:** the screen stays on while a debug build of any app is on screen.
- **Brightness while on** (restored afterwards) and **Allow dimming when idle**.
- **Stop at low battery** at a level you pick; turning it on again after a stop overrides it until you charge.
- **Long-session reminder** after 3 hours on battery.
- **Resume after a restart.**
- **Quick Settings tile, home-screen widget, launcher shortcut** and an on/off button in the notification.
- **Other apps** (Tasker, Home Assistant, MacroDroid…) can turn it on, off or toggle it with a broadcast, only when you allow it.
- **Activity log** of what WakeCtrl did and why, kept on the phone.
- **Reliability settings** for phones that stop apps in the background.
- **Privacy:** no internet permission, app lock with its own PIN and fingerprint, Hide in screenshots and Hide in recent apps.
