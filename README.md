<div align="center">

<img src="docs/logo.png" alt="Muka Hub logo" width="110">

# Muka Hub — Influencer Marketing App for Android and iOS

**From a heavy spreadsheet to one mobile app:<br>creators, negotiations in USD and BRL, bilingual briefings and approvals between Brazil 🇧🇷 and China 🇨🇳.**

[![Build](https://img.shields.io/github/actions/workflow/status/Jhonathan-Henrique/muka-hub-android-ios/build.yml?branch=main&style=flat-square&logo=githubactions&logoColor=white&label=Android%20%2B%20iOS)](https://github.com/Jhonathan-Henrique/muka-hub-android-ios/actions/workflows/build.yml)
![Kotlin](https://img.shields.io/badge/Kotlin-2.5-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin_Multiplatform-shared_code-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Compose Multiplatform](https://img.shields.io/badge/Compose_Multiplatform-1.12-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Material 3](https://img.shields.io/badge/Material_3-Design-757575?style=flat-square&logo=materialdesign&logoColor=white)
![Android](https://img.shields.io/badge/Android-minSdk_26-3DDC84?style=flat-square&logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-16%2B-000000?style=flat-square&logo=apple&logoColor=white)

**English** • [Português](README.pt-BR.md)

[The problem](#the-business-problem) • [Screens](#screens) • [Features](#key-features) • [Technical decisions](#technical-decisions) • [Architecture](#architecture) • [How to run](#how-to-run) • [Author](#author)

<img src="docs/cover.png" alt="Muka Hub: creator details, dashboard and team chat" width="100%">

</div>

## Overview

**Muka Hub** is a real business case. I work in influencer marketing operations, connecting Brazil with a company in China. All of our creator management lived in one very wide Google Sheets file. I designed and built this app to turn that manual routine into a fast mobile product, with a single Kotlin codebase for Android and iOS.

> **Project status:** working MVP. It runs on Android and opens on the iPhone simulator. GitHub Actions builds both apps, runs the tests and opens the iOS app on a simulator. It has not been tested on a physical iPhone yet. Data lives in memory, so it resets when the app closes.

> **Demo data:** every creator, price, message and team member shown in the app, in the code and in the screenshots is **fictional**. This repository contains no company data.

## The business problem

The "Influencer Management Tracker" spreadsheet had a column for everything: date, @handle, link, platform, niche, followers, view range, contact, status and negotiation history. It worked on a large monitor, but not on a phone, where most of the work happens.

| Before, with the spreadsheet | Now, with Muka Hub |
| --- | --- |
| Scrolling sideways through many columns on a phone | One card per creator, with search and filters |
| Converting USD and BRL by hand for every offer | Both currencies side by side, always up to date |
| Copying links and numbers to open a profile or WhatsApp | One tap on the creator's page |
| Finding, pasting and adapting briefings in two languages | Templates in Portuguese and English, filled with the creator's data |
| Working out what time it is on the other side | Brazil and China times on the team list and on every message |
| No quick view of the budget | Dashboard with the total in USD and BRL |

## Screens

<table>
  <tr>
    <td align="center"><img src="docs/screenshots/dashboard.png" width="165" alt="Dashboard with team, metrics and currency converter"><br><sub><b>Dashboard</b></sub></td>
    <td align="center"><img src="docs/screenshots/creators.png" width="165" alt="Creator cards with prices in USD and BRL"><br><sub><b>Creators</b></sub></td>
    <td align="center"><img src="docs/screenshots/filters.png" width="165" alt="Creators filtered by TikTok"><br><sub><b>Search and filters</b></sub></td>
    <td align="center"><img src="docs/screenshots/detail.png" width="165" alt="Creator details with status, note and one-tap actions"><br><sub><b>Details and actions</b></sub></td>
  </tr>
  <tr>
    <td align="center"><img src="docs/screenshots/add.png" width="165" alt="New creator form converting BRL to USD while typing"><br><sub><b>Add creator</b></sub></td>
    <td align="center"><img src="docs/screenshots/briefings.png" width="165" alt="Message templates in Portuguese and English"><br><sub><b>Briefings</b></sub></td>
    <td align="center"><img src="docs/screenshots/chat.png" width="165" alt="Team chat with Brazil and China times"><br><sub><b>Team chat</b></sub></td>
    <td align="center"><img src="docs/screenshots/iphone.png" width="165" alt="The same dashboard running on an iPhone simulator"><br><sub><b>On the iPhone</b></sub></td>
  </tr>
</table>

<div align="center"><sub>Captured on an Android emulator and an iPhone simulator, with fictional creators, prices and people.</sub></div>

## Key features

<table>
<tr>
<th width="50%">Creators and negotiation</th>
<th width="50%">Team and communication</th>
</tr>
<tr>
<td valign="top">

- Dashboard with total creators, accepted and budget in USD and BRL
- USD ↔ BRL converter with an editable rate, used for every price in the app
- Search by @handle or niche
- Filters by platform and status: Accepted, Negotiating, Not Interested and Email Bounced
- Asking price and counter-offer in both currencies
- Quick status and note editing
- Form with live conversion that accepts an @handle or a profile link and blocks duplicates

</td>
<td valign="top">

- Open the Instagram or TikTok profile in one tap
- Open WhatsApp with the message ready
- Copy the briefing in PT-BR or English, with the creator's name and price
- Copy a bilingual message to start the campaign group
- Four templates: invite, counter-offer, briefing rules with Ad Code and payment follow-up
- Team list with flag, status and local time
- Team chat with highlighted @mentions and both time zones

</td>
</tr>
</table>

## Technical decisions

**Why Kotlin Multiplatform and Compose Multiplatform?** Part of the team uses Android, and much of the leadership uses iPhone. Two native apps would double the work for an MVP. With KMP, the business rules **and** the interface are written once and run as a native app on each platform.

- **Shared code with no Android dependencies:** `commonMain` has no `android.*` or `java.*` imports. Links and clipboard use Compose's own `LocalUriHandler` and `LocalClipboardManager`.
- **Money as integer cents:** each price keeps the currency it was negotiated in, and the other one is calculated. This avoids accumulated rounding errors.
- **Currency, date and URL in pure Kotlin:** formatting and parsing accept both `1.234,56` and `1,234.56`, without `java.text`, so they behave the same on iOS.
- **Time zones without a library:** Brasília and China do not use daylight saving time, so fixed offsets are enough.
- **Few dependencies:** Compose, Material 3, Material icons and Coroutines. No navigation or dependency injection library.
- **Ready for a backend:** screens only know the store, and the store only knows the interfaces in [`Repositories.kt`](composeApp/src/commonMain/kotlin/com/muka/hub/data/Repositories.kt). Moving to Firebase or Ktor means replacing the implementations in `AppGraph`.

## Architecture

State flows one way: screens observe `StateFlow` and call actions on the store, which talks to the repositories.

```mermaid
flowchart LR
    A["androidApp<br/>MainActivity"] --> UI
    I["iosApp<br/>SwiftUI + Xcode"] --> UI
    subgraph S["composeApp / commonMain"]
        UI["Screens<br/>Compose Multiplatform"] -->|actions| ST["HubStore<br/>StateFlow"]
        ST -->|state| UI
        ST <--> R["Repositories<br/>(interfaces)"]
        R <--> M["In-memory data<br/>(fictional)"]
    end
    R -.->|next step| F[("Firebase or Ktor")]
```

| Area | What was used |
| --- | --- |
| **Language** | Kotlin 2.5, Coroutines and Flow |
| **Interface** | Compose Multiplatform 1.12 and Material 3 |
| **Platforms** | Android (minSdk 26) and iOS 16+ |
| **State** | Single store with `StateFlow` and repositories behind interfaces |
| **Tests** | `kotlin.test` in `commonTest`: currency, exchange rate, dates, time zones, links, metrics and filters |
| **Build** | Gradle Kotlin DSL, version catalog, configuration cache and Android Gradle Plugin 9 |

## Folder structure

```text
composeApp/src/
├── commonMain/kotlin/com/muka/hub/   # shared by Android and iOS
│   ├── App.kt                        # tabs, navigation and messages
│   ├── model/                        # Creator, Money, TeamMember, ChatMessage
│   ├── data/                         # repositories, fictional data and briefings
│   ├── state/                        # HubStore, metrics and filters
│   ├── util/                         # currency, dates, time zones and links
│   └── ui/                           # theme, components and screens
├── commonTest/                       # logic tests
└── iosMain/                          # bridge to Swift

androidApp/                           # Android entry point, manifest and icon
iosApp/                               # Xcode project (Swift)
docs/                                 # logo, cover and screenshots
```

`androidApp` is a separate module because Android Gradle Plugin 9 requires the app to be split from the multiplatform code.

## How to run

```bash
git clone https://github.com/Jhonathan-Henrique/muka-hub-android-ios.git
```

### Android

**You need:** a recent Android Studio, with Android SDK 37.

Open the folder in Android Studio, choose **androidApp** and click **Run ▶**. Or use the terminal, with JDK 17 or newer:

```bash
./gradlew :androidApp:assembleDebug
```

> If the project is inside a OneDrive folder, the build output goes to `.mukahub-build` in your user folder, because syncing locks the files and breaks the build.

### iOS

**You need:** a Mac with Xcode 16 or newer, JDK 17+ and the Android SDK, which Gradle uses to configure the project.

1. Open the folder once in Android Studio to set up the SDK.
2. Open `iosApp/iosApp.xcodeproj` in Xcode.
3. For a physical iPhone, fill in `TEAM_ID` in `iosApp/Configuration/Config.xcconfig`.
4. Choose a simulator or iPhone and click **Run**. Xcode calls Gradle to build the shared framework.

### Tests

```bash
./gradlew :composeApp:testAndroidHostTest
```

## Next steps

- [x] Build the iOS app with Xcode and open it on a simulator
- [ ] Test every screen on a physical iPhone
- [ ] Real persistence and sync with Firebase or a Ktor backend
- [ ] Login, so each person writes in the chat with their own account
- [ ] Import the current spreadsheet
- [ ] Push notifications for approvals
- [ ] Live exchange rate from an API

## Author

**Jhonathan Henrique** — Software Engineer | Android Developer

[![GitHub](https://img.shields.io/badge/GitHub-Jhonathan--Henrique-181717?style=flat-square&logo=github&logoColor=white)](https://github.com/Jhonathan-Henrique)
[![Portfolio](https://img.shields.io/badge/Portfolio-website-1D4ED8?style=flat-square&logo=googlechrome&logoColor=white)](https://jhonathan-henrique.github.io/jhonathan-portfolio/)
