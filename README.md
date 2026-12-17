# Lunaison

**English** · [Français](README.fr.md)

<p align="center">
  <img src="docs/marketing/out/en/readme_banner.png" alt="Lunaison — Your cycle stays on your phone. No account, offline." width="100%">
</p>

[![CI](https://github.com/Pilmil-Studio/lunaison/actions/workflows/ci.yml/badge.svg)](https://github.com/Pilmil-Studio/lunaison/actions/workflows/ci.yml)
[![Release](https://img.shields.io/github/v/release/Pilmil-Studio/lunaison?label=Release)](https://github.com/Pilmil-Studio/lunaison/releases/latest)
[![License: MPL 2.0](https://img.shields.io/badge/License-MPL_2.0-brightgreen.svg)](LICENSE)
[![Network: 100% Offline](https://img.shields.io/badge/Network-100%25%20Offline-4A2C4F.svg)](app/src/main/AndroidManifest.xml)
[![Platforms: Android | iOS](https://img.shields.io/badge/Platforms-Android%20%7C%20iOS-blue.svg)](https://lunaison.pilmil.org/en/)
[![Languages: 6](https://img.shields.io/badge/Languages-FR%20%7C%20EN%20%7C%20DE%20%7C%20ES%20%7C%20PL%20%7C%20UK-6B4C72.svg)](README.fr.md#couverture-par-langue)

A free and open source menstrual cycle tracker, with no account. To log your periods, symptoms and mood, understand what is happening in each phase, know when your next period is coming, and let your partner know if you wish.

Lunaison is a free, open source (MPL-2.0) app for Android and iOS, with no ads, no trackers and **no Internet access**. Everything stays on the phone.

**[Lunaison website](https://lunaison.pilmil.org/en/)** · **Google Play** (soon) · **App Store** (soon) · **[Download APK](https://github.com/Pilmil-Studio/lunaison/releases/latest)** · [For health professionals](https://lunaison.pilmil.org/en/professionals.html) · [Medical evidence](https://lunaison.pilmil.org/en/evidence.html) · [Privacy](https://lunaison.pilmil.org/en/privacy.html) · [Contribute](CONTRIBUTING.md) · [Security](SECURITY.md)

**Before the Google Play release:** [join the internal test](https://play.google.com/apps/internaltest/4699280816823618019) (only for people already on the tester list: [how to become a tester](https://lunaison.pilmil.org/en/tester.html)).

[Preview](#preview) · [What the app does](#what-the-app-does) · [Design commitments](#design-commitments) · [Privacy](#privacy) · [Technical details](#technical-details)

## What the app does

- **Log your days in a few seconds**: flow, pain (described by its effect), symptoms (8 common symptoms shown by default, plus clinical symptoms for pelvic pain, endometriosis and perimenopause), moods, contraception, medications, discharge and mucus (including unusual discharge worth mentioning to a doctor), optional basal temperature and weight, and a personal note. **A log that adapts to each person**: Period and Pain are always shown, the other sections can be switched on or off through "Choose what I log" (at the bottom of the log and in Settings > My situation), per profile. Until you choose, defaults take your situation, age, ovulation-sign tracking and reminders into account; sections are ordered by what you log most over the last 60 days, and a section that already holds a value is never hidden. **Recent 7-day strip on home screen** to quickly view recent logs and fill in a forgotten day in one tap.
- **Forecast periods and adapt to every life stage**: an estimated date and a plausible range calculated from your recent cycles, a single-choice **situation**, asked at first launch and changeable in Settings > My situation (usual cycle, irregular cycles for perimenopause, PCOS or after stopping the pill, continuous contraception, pregnant, after a pregnancy, or "I prefer not to say"), which sets the predictions: wider ranges without late alerts, or predictions paused. An estimate of the fertile window is available to adults who turn it on in the settings. It is off by default, never offered to anyone under 18, often wrong, and does not replace contraception.
- **Context of the day, protection reminder, after a pregnancy**: optional day tags (ill or feverish, short night, alcohol the day before, travel, unusual stress, unusual waking time) with a count in the clinician report, in the CSV (last column `tags`) and in the `.pilmil` backup; the tags that disturb a temperature reading are flagged in the log screen, the temperature analysis itself is wired separately. An optional, off-by-default reminder to change protection (tampon 6 h, cup or disc 6 h, pad 6 h, adjustable from 2 to 12 h): a 'Protection changed' button on the home screen during a period, one neutral notification ('Lunaison', 'You have a reminder.'). When pregnancy mode ends, Lunaison asks for the end date (today by default, never in the future or before the start date), then offers to keep predictions paused until the next period (with a note on breastfeeding only after a birth), and offers to resume them with the irregular cycles mode on the first bleeding logged after that date.
- **Understand the current phase and all four phases**: what is happening in the body, what helps, and what tends to come back for you across each of the four phases based on your previous cycles.
- **Prepare a consultation report to display or export as a PDF**: accessible in 1 tap from the Calendar tab, under Report (`HealthReportPdf`). Median length and regularity of the last 6 cycles (FIGO/ACOG reference ranges), bleeding duration, moderate/severe pain days, spotting, **pain and endometriosis indicators over 30, 60 or 90 days (the 5 "Ds")** and recurring symptoms, ready to show or share during a medical appointment.
- **One referenced tip a day and 1-minute guided breathing**: the daily tip changes according to the phase and responds first to what you logged; a guided abdominal breathing exercise (4 s / 6 s) helps ease cramps or premenstrual tension.
- **Spot what deserves medical advice**: repeated severe pain, periods longer than 8 days, repeated heavy periods (NHS indicators), cycles outside the usual range, bleeding between periods, missing periods, extended delay. Never a diagnosis.
- **Read referenced guides and anatomical diagrams**: the cycle, pain, food, premenstrual syndrome, when to see a doctor, contraception, **endometriosis, PCOS, adenomyosis, perimenopause**, limits of forecasts, a guide for partners and family, plus anatomical diagrams (reproductive system and vulva).
- **Serverless data migration & import**: direct import of backups from the popular *Period Calendar* app (password-protected ZIP or JSON) and Lunaison CSV files, parsed and decrypted locally on device without sending a single byte to any server. Two more sources are available, always on request: **Health Connect** (Android, read-only access to periods written by other apps) and the **Clue export** (experimental: ZipCrypto-protected ZIP archive, `.json` file or old `.cluedata` backup; an AES-encrypted archive is refused with the advice to extract it first). **Every import** (Period Calendar, Lunaison CSV, Health Connect, Clue) shows a **preview** first (days, cycles, covered period) and asks for confirmation; none of them **ever overwrites** a day already logged in Lunaison, and the starting point from Period Calendar only fills fields that are still empty. Only the deliberate restore of an encrypted `.pilmil` backup, which asks for explicit confirmation, replaces the phone's data. See [documentation/pistes.md](documentation/pistes.md).
- **Discreet reminders**: before your period, to log your day, or daily for contraception or medication, always neutral on the lock screen ("Lunaison").
- **Share with a partner, by message or offline QR Code** (18 and over): ready-to-send messages, concrete support tips for your partner, and serverless estimate sharing via **QR Code** (displayed and scanned right inside the app) or Android's native share menu (SMS, Signal, WhatsApp…). The code shares your next period range by default; you can choose to include previous periods, and a paused forecast is passed on as "paused" with no reason. A pregnancy is only mentioned if you switch it on. Your partner always sees the date of the share, and a note when it is older than your usual cycle.

- **Several profiles on one phone** (up to 6, e.g. a parent and their teens): each person has their own local database, baselines and history, with a discreet switcher on the home screen. The app PIN, theme and reminders are shared. Each secondary profile can have its own additional PIN. While any profile PIN is active, only individual manual backups are available. Previously configured automatic backups still include every profile without their PINs. On Android, an encrypted individual copy can be restored to a new profile or replace the active profile using the dedicated profile buttons. It excludes partner contacts and shared calendars.
- **Pregnancy mode**: weeks of pregnancy and trimester, estimated due date (40 weeks; 41 weeks of amenorrhea in French, following the French convention), entered from the last period or from the date given by the ultrasound, and in French the next step of the French prenatal follow-up. Period predictions are paused during pregnancy; logged bleeding prompts to seek advice. The end of pregnancy is declared in three choices, with an end date and without recording the reason.
- **Customization, PIN lock and home screen widget**: 4 color palettes (light and dark), optional 4-digit PIN lock (hiding the recent-apps preview) and a discreet home screen widget. Two more optional codes: a **decoy PIN**, which opens the app on dummy data kept in memory, and a **quick-wipe PIN**, which erases all data of every profile. The three codes must be different and are never included in a backup.

Lunaison is **neither a medical device nor a method of contraception**.

## Preview

<table>
  <tr>
    <td align="center"><img src="docs/captures/en/accueil.png" width="220" alt="Home: cycle phase, estimated next period, daily tip and Log today button"><br>Home</td>
    <td align="center"><img src="docs/captures/en/journee.png" width="220" alt="My day: chips for flow, pain, symptoms and mood"><br>My day</td>
    <td align="center"><img src="docs/captures/en/calendrier.png" width="220" alt="Monthly calendar of periods and logged days"><br>Calendar</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/captures/en/comprendre.png" width="220" alt="Understand: cycle report, four phases and referenced medical guides"><br>Understand</td>
    <td align="center"><img src="docs/captures/en/fiche_douleurs.png" width="220" alt="Referenced guide on painful periods with evidence levels and citations"><br>Referenced guide</td>
    <td align="center"><img src="docs/captures/en/partage.png" width="220" alt="Partner sharing by message or offline QR Code"><br>Partner sharing</td>
  </tr>
  <tr>
    <td align="center"><img src="docs/captures/en/reglages.png" width="220" alt="Settings: situation, discreet reminders, data and backup, appearance"><br>Settings</td>
    <td align="center"><img src="docs/captures/en/accueil_sombre.png" width="220" alt="Home in warm dark theme"><br>Dark theme</td>
    <td align="center"><img src="docs/captures/en/bienvenue.png" width="220" alt="Welcome screen with no account creation"><br>Welcome</td>
  </tr>
</table>

Screenshots are generated automatically from the screen code on every change.

## Design commitments

- **No Internet permission**: the app requests no network access from Android (the only permissions that can be requested are the camera, to scan a partner's QR Code, and reading periods from Health Connect, only if you start that import). Your period dates, symptoms and notes stay on your phone.
- **Everything included upfront**: perimenopause mode, consultation summaries, ovulation signs and partner sharing are all available with no subscription.
- **A calm tone, with no red warnings**: an extended delay or unusual symptom is explained plainly with its medical references.
- **No daily streak counter**: skipping a few days is normal and does not stop the app from working.

## Why Lunaison is free

Lunaison grew out of my partner's need: to track her cycle more easily, and to let me support her day to day. Existing apps often keep their useful features behind a subscription, or fund themselves with their users' data, even though it is some of the most intimate data there is. Lunaison does the opposite: it is free, open source, works without the Internet and keeps everything on the phone.

The app sticks to what is necessary. What it does not say itself, where its reference ranges come from and why it is built this way, is explained in [What the studies say](https://lunaison.pilmil.org/en/evidence.html).

## Privacy

- No Internet permission, no third-party SDK, no account.
- No cloud backup by default (`pilmil-core`): health data never passes through any server. On Android the database is encrypted at rest (SQLCipher, key protected by the Keystore, see [documentation/chiffrement.md](documentation/chiffrement.md)) and is left out of every backup and transfer. Available: CSV export and import (same header and values in every language), and, on Android only, a **full encrypted `.pilmil` backup** (AES-256-GCM, a password you choose: log and settings, without the PIN code) with a restore that replaces the phone's data, an **automatic backup** of that same file to a folder you choose (a secret phrase of your choice, kept on the phone under the Keystore's protection, no Internet and no account), and **direct import of password-protected Period Calendar archives**, processed 100% locally. On Android 12+, you can also let Android copy that single encrypted file to your Google account (off by default); the database and the keys are never part of it.
- Optional 4-digit PIN lock with anti-bruteforce throttling (`PinThrottle`) and hidden preview in recent apps.
- The system contact picker gives access only to the chosen contact, with no permission on the address book.
- Complete erasure in one tap.

## Technical details

Kotlin Multiplatform, Compose Multiplatform, Material 3, Room KMP (`sqlite-bundled`), WorkManager (Android), iOS (`iosApp/`). Android `minSdk 26`, `targetSdk 36`.

The app is available in **6 languages** (`fr`, `en`, `pl`, `uk`, `es`, `de`), following the phone's language. UI strings go through `tr()` in `:core:model`, and the guides have one file per language in `:core:content`, checked by tests.

```
:app                 Android shell, navigation, WorkManager reminders, widget, pilmil-core integration
:ui                  Shared Compose Multiplatform UI (Android + iOS: Home, My day, Calendar, Understand, Share, Settings, PDF report)
:core:model          Logged day and supported languages (KMP commonMain)
:core:cycle          Engine: period detection, adaptive forecasting, symptom correlation, phases, alerts, reminders (KMP commonMain, tested)
:core:content        Guides (6 languages), phase advice, share messages, sources (KMP commonMain, tested)
:core:data           Local Room KMP database (Android + iOS), non-destructive migrations, PIN encryption + PinThrottle
:core:designsystem   Theme, 4 WCAG AA palettes, Atkinson Hyperlegible font, accessible components (KMP)
:screenshots         Screenshot tests
iosApp               iOS Xcode / SwiftUI shell
```

The engine's rules and their references are in [`CycleConfig.kt`](core/cycle/src/commonMain/kotlin/fr/lunaison/core/cycle/CycleConfig.kt). The sources for the content and the design choices are in [documentation/sources.md](documentation/sources.md), published on the website as [What the studies say](https://lunaison.pilmil.org/en/evidence.html).

Tests: `./gradlew test`. Build: `./gradlew :app:assembleDebug`.

## From the same studio (Pilmil Studio)

- **[Sommelle](https://github.com/Pilmil-Studio/sommelle)**: 6-to-8-week CBT-I insomnia support app, free, open source and offline.
- **[Respire](https://github.com/Pilmil-Studio/respire)**: a short breathing pause before the apps you open on autopilot, with a Reels & Shorts filter.
- **[Sauve](https://github.com/Pilmil-Studio/sauve)**: anti-panic first aid guide, free, open source and offline, with hands-free voice and haptic guidance.
- **[Sillon](https://github.com/Pilmil-Studio/sillon)**: living vegetable garden planner and agronomic calendar based on the last frost date, free, open source and offline.
- **[Fredonne](https://github.com/Pilmil-Studio/fredonne)**: single-voice melody entry, offline acoustic playback and transposition, free, open source and offline.

## Ideas being considered

Features that have been studied but not yet built are described in [documentation/pistes.md](documentation/pistes.md) (in French).

## Contact and license

Contact: [contact@pilmil.org](mailto:contact@pilmil.org). Distributed under the [Mozilla Public License 2.0](LICENSE) (MPL-2.0): you can use, study, modify and redistribute it; files you modify must stay under the same license, with their source code.

## A note on development

Lunaison's code was developed with the help of an AI assistant (Claude, by Anthropic): the app itself embeds no artificial intelligence, all health guides are written and verified from public clinical sources (HAS, NHS, CNGOF, INSERM), the cycle engine is purely deterministic and covered by automated tests, and I personally maintain the project and answer issues and messages myself.
