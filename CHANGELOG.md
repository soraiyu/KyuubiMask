# Changelog

All notable changes to KyuubiMask will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [Unreleased]

## [1.9.5] - 2026-12-15

### Added
- feat(i18n): 韓国語（ko）UIローカライズ追加 (#175)
### Changed
- docs(fastlane): per-language screenshots and zh-CN/zh-TW listing
- docs: split README per language and expand Chinese README
- docs: add Simplified Chinese README and signing certificate fingerprint

## [1.9.4] - 2026-12-13

### Changed
- chore: 土台世代交代（Gradle 9.9.3 / AGP 9.5.3 / compileSdk 37.1） (#170)

## [1.9.3] - 2026-12-13

### Added
- Settings help card: "How to use" reopens onboarding for review, notification-history tip moved there from onboarding (now 4 pages), and Quick Settings tile guidance with an Android 13+ add-tile request
- App icons in the app-selection list, plus loading and empty states
### Changed
- Build toolchain migrated: Gradle 9.9.3, AGP 9.5.3 (built-in Kotlin), compileSdk 37.1 (targetSdk unchanged)
- App-selection hint now names the built-in preset apps that are managed from Settings
### Fixed
- App-selection row order no longer jumps while toggling checkboxes
- "Permission required" status uses a warning color; masking OFF is neutral instead of red
### Removed
- Unused Compose MainToggleScreen (and Compose dependencies) and unused strings in all four locales

## [1.9.2] - 2026-12-12

### Added
- feat: add About screen (license, source code, donation, sister app FoxAppMemo, privacy policy), shared structure with FoxAppMemo; links open in the external browser, still no INTERNET permission
### Changed
- feat: unify fox orange palette around the launcher icon color #F6882D, shared with FoxAppMemo (deep derivative #B5560A for light-theme primary / white text)

## [1.9.1] - 2026-12-11

### Added
- feat: add search filter to the app selection screen
### Changed
- chore: update build toolchain (Gradle 8.14.4, AGP 8.13.2, Kotlin 2.3.21) and test dependencies to address Dependabot security alerts in build-time transitive dependencies

## [1.9.0] - 2026-12-11

### Added
- feat: expand masking presets and hide uninstalled preset rows (#151)
### Fixed
- fix: polish onboarding disclosure, fox visuals, and wording (#150)
- fix: do not swallow notifications when POST_NOTIFICATIONS is missing; add prominent notification-access disclosure (#146)
### Changed
- CI: bump kind on manual runs + protect bump-labelled PRs from skip-release (#158)
- docs: document four-locale string parity rule (#157)
- CI: coalesce release PRs into a single always-current release PR (#156)
- docs: lead with everyday shoulder-surfing prevention (#152)
- chore: unify masking on/off state labels across settings, QS tile and toggle strings (#147)

## [1.8.1] - 2026-12-08

### Added
- New app icon: cute fox mask (#144)
### Changed
- Skip auto-label on fork PRs (#143)

## [1.8.0] - 2026-12-06

### Added
- Add light mode with in-app theme selector (follows system by default) (#138)
### Fixed
- Fix release flow (A): remove direct push to main, auto-label on pull_request (#134)
### Changed
- ci: dispatch Release Build from Auto Tag Phase 2
- docs: Release Build is dispatched by Auto Tag, not tag push
- Docs: update PRIVACY.md, rewrite FDROID.md, drop stale F-Droid metadata (#135)
- Label-based version bumps and automatic changelog entries (#133)

## [1.7.15] - 2026-12-04

### Added
- "Send a Test Notification" button on the Settings screen: posts a sample that looks exactly like a masked notification, so you can see in the shade what other people would see right after setup
- The Settings screen now shows a dedicated button to grant the POST_NOTIFICATIONS permission (Android 13+) whenever it is missing, and the first-run flow now prompts for it after onboarding instead of only on the next app start
- While notification access is not granted, the Settings screen now shows a hint explaining how to allow restricted settings — on Android 13+, apps installed from an APK may be blocked from enabling notification access until this is done

### Changed
- The "Grant Notification Access" button is now hidden once notification access has been granted
- The final onboarding page now explains the steps to take on the system settings screen (find KyuubiMask in the list and turn it on, then tap "Allow" on the confirmation dialog), and its button now reads "Open Settings"
- Store descriptions (F-Droid, en-US / ja-JP) now lead with everyday shoulder-surfing protection — trains, desks, people nearby — with screen sharing and presentations as secondary uses, matching the README

## [1.7.14] - 2026-12-04

### Fixed
- Masked notifications no longer appear twice for a single message from apps that post group summary notifications (e.g. WhatsApp). Group summaries are no longer masked separately (#126)

## [1.7.13] - 2026-12-04

### Changed
- License changed from Apache-2.0 to MIT

## [1.7.12] - 2026-04-07

### Fixed
- Notification masking service now recovers automatically when it gets stuck, without requiring a device reboot

## [1.7.11] - 2026-04-05

### Added
- "Support development ♥" donation link at the bottom of the Settings screen, opening the GitHub Sponsors page (aggregates Liberapay, Ko-fi, and Buy Me a Coffee)

## [1.7.10] - 2026-03-28

### Fixed
- `NotificationListenerService` now automatically reconnects after being stopped by the system, eliminating the need for a device restart to restore masking functionality

### Added
- App store icon (512×512 PNG) added for F-Droid and other distribution channels

## [1.7.9] - 2026-03-19

### Added
- Comprehensive unit tests for `GenericMaskStrategy` covering edge cases
- Automated security verification CI workflow

## [1.7.8] - 2026-03-18

### Fixed
- F-Droid metadata PRs no longer trigger an additional release cycle

## [1.7.7] - 2026-03-18

### Changed
- Settings screen: app-mask preset toggles converted from a 2×2 tile grid to compact horizontal rows for better readability
- Main toggle screen: oversized center text reduced to follow Material Design sizing guidelines
- Migrated card views to `MaterialCardView` with full Material 3 theming and color scheme support

## [1.7.6] - 2026-03-17

### Changed
- No user-facing changes; release artifact cleanup.

## [1.7.5] - 2026-03-17

### Added
- "Work only" filter chip in the app-selection screen: users can now limit the list to work-profile (managed) apps only, in addition to the existing "All" and "Personal" views.

## [1.7.4] - 2026-03-17

### Fixed
- Release automation: F-Droid metadata is now updated after the git tag is pushed, ensuring the correct commit hash is recorded in the metadata

## [1.7.3] - 2026-03-17

### Added
- Per-profile notification masking: notifications from apps installed in Android work/managed profiles are now correctly masked and distinguished from personal-profile apps; work-profile apps appear with a badge in the app-selection screen

## [1.7.2] - 2026-03-16

### Fixed
- Masked notifications from Slack now correctly display "Slack" as the source app name instead of the generic "App"

## [1.7.1] - 2026-03-16

### Added
- Per-app language selection: Language card in Settings lets users switch the app language independently of the system locale (English / 日本語 / 中文（简体）/ 中文（繁體）/ System default). This feature is backward-compatible and syncs with Android 13+'s native per-app language preference.
- Simplified Chinese (zh-Hans) and Traditional Chinese (zh-Hant) localizations for all UI strings
- Monochrome adaptive icon layer for Android 13+ themed icons

## [1.7.0] - 2026-03-14

### Added
- Replaced the first-launch privacy dialog with a 5-page swipe onboarding experience that covers the app's functionality, privacy features, and setup
- Debug builds now append a `.debug.v{versionName}` suffix to `applicationId`, allowing debug and release variants to coexist on the same device

### Changed
- Settings screen redesigned: status and enable switch merged into one horizontal card featuring a fox 🦊 stamp; app preset toggles rearranged into a 2×2 tile grid; "Grant Notification Access" button moved above the settings cards

## [1.6.1] - 2026-03-10

### Fixed
- Switch toggles no longer remain visually active (colored) when unchecked; they now correctly gray out to reflect the disabled state

## [1.6.0] - 2026-03-07

### Added
- F-Droid distribution: app metadata, feature graphic, and changelogs added for F-Droid submission
- App page assets: feature graphic for en-US, short/full descriptions for en-US and ja-JP locales

## [1.5.0] - 2026-03-03

### Added
- User-selectable app masking: any installed app can now be chosen as a masking target via "Add custom apps…" in Settings
- `SelectAppsActivity` for browsing and selecting installed apps with a searchable list
- `GenericMaskStrategy` for masking notifications from user-selected apps
- User-selected packages persisted in `PreferencesRepository`

## [1.4.1] - 2026-03-02

### Fixed
- Default English strings (`values/strings.xml`) for Quick Settings tile and main toggle screen were displaying Japanese text on non-Japanese devices

## [1.4.0] - 2026-03-02

### Added
- Japanese localization (`values-ja/strings.xml`) with full translation of all UI strings
- First-launch privacy dialog shown on initial app startup

## [1.3.0] - 2026-03-01

### Added
- Masking ON/OFF toggle via Quick Settings Tile
- Compose UI for masking toggle on the main screen
- Vibration pattern selection for masked notifications (short, double, heart, long)
- Automated APK release signing via GitHub Actions

## [1.2.2] - 2026-02-27

### Fixed
- Release workflow permissions

## [1.2.1] - 2026-02-27

### Added
- Signed release workflow setup
- App version display in settings screen
- Improved release workflow with APK renaming
- CI: consistent debug keystore for reproducible builds

## [1.2.0] - 2026-02-23

### Added
- Notification masking support for **Discord** (`com.discord`)
- Notification masking support for **WhatsApp** (`com.whatsapp`)
- Notification masking support for **LINE** (`jp.naver.line.android`)
- Per-app toggle UI in Settings for Discord, WhatsApp, and LINE

## [1.1.0] - 2026-02-22

### Added
- Test infrastructure with JUnit and AndroidX Test
- PreferencesRepository for centralized settings management
- LICENSE file (Apache 2.0) for open source
- CONTRIBUTING.md with contribution guidelines
- Debug logging now gated with BuildConfig.DEBUG
- BUILD_AND_TEST.md with comprehensive build and testing guide
- QUICKSTART.md for quick device testing
- **GitHub Actions CI/CD workflows**
  - Automatic APK build on push to main branches
  - Automatic APK build on pull requests
  - **Automatic version tagging on PR merge to main**
  - Release build workflow with artifact upload and GitHub Release creation
  - Build status badge in README

### Changed
- Refactored SharedPreferences access to use PreferencesRepository
- Improved notification ID generation to prevent collisions
- Centralized magic numbers as constants

### Fixed
- Potential infinite loop in notification masking

## [1.0.0] - 2026-02-13

### Added
- Initial release
- Notification masking service for WhatsApp, Telegram, Gmail, and LINE
- Privacy-first design: no internet access, no data storage
- Simple settings UI with Material Design 3
- Real-time debug log viewer
- Complete offline operation

[Unreleased]: https://github.com/soraiyu/KyuubiMask/compare/v1.9.5...HEAD
[1.9.5]: https://github.com/soraiyu/KyuubiMask/compare/v1.9.4...v1.9.5
[1.9.4]: https://github.com/soraiyu/KyuubiMask/compare/v1.9.3...v1.9.4
[1.9.3]: https://github.com/soraiyu/KyuubiMask/compare/v1.9.2...v1.9.3
[1.9.2]: https://github.com/soraiyu/KyuubiMask/compare/v1.9.1...v1.9.2
[1.9.1]: https://github.com/soraiyu/KyuubiMask/compare/v1.9.0...v1.9.1
[1.9.0]: https://github.com/soraiyu/KyuubiMask/compare/v1.8.1...v1.9.0
[1.8.1]: https://github.com/soraiyu/KyuubiMask/compare/v1.8.0...v1.8.1
[1.8.0]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.15...v1.8.0
[1.7.15]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.14...v1.7.15
[1.7.14]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.13...v1.7.14
[1.7.13]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.12...v1.7.13
[1.7.12]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.11...v1.7.12
[1.7.11]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.10...v1.7.11
[1.7.10]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.9...v1.7.10
[1.7.9]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.8...v1.7.9
[1.7.8]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.7...v1.7.8
[1.7.7]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.6...v1.7.7
[1.7.6]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.5...v1.7.6
[1.7.5]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.4...v1.7.5
[1.7.4]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.3...v1.7.4
[1.7.3]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.2...v1.7.3
[1.7.2]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.1...v1.7.2
[1.7.1]: https://github.com/soraiyu/KyuubiMask/compare/v1.7.0...v1.7.1
[1.7.0]: https://github.com/soraiyu/KyuubiMask/compare/v1.6.1...v1.7.0
[1.6.1]: https://github.com/soraiyu/KyuubiMask/compare/v1.6.0...v1.6.1
[1.6.0]: https://github.com/soraiyu/KyuubiMask/compare/v1.5.0...v1.6.0
[1.5.0]: https://github.com/soraiyu/KyuubiMask/compare/v1.4.1...v1.5.0
[1.4.1]: https://github.com/soraiyu/KyuubiMask/compare/v1.4.0...v1.4.1
[1.4.0]: https://github.com/soraiyu/KyuubiMask/compare/v1.3.0...v1.4.0
[1.3.0]: https://github.com/soraiyu/KyuubiMask/compare/v1.2.2...v1.3.0
[1.2.2]: https://github.com/soraiyu/KyuubiMask/compare/v1.2.1...v1.2.2
[1.2.1]: https://github.com/soraiyu/KyuubiMask/compare/v1.2.0...v1.2.1
[1.2.0]: https://github.com/soraiyu/KyuubiMask/compare/v1.1.0...v1.2.0
[1.1.0]: https://github.com/soraiyu/KyuubiMask/compare/v1.0.0...v1.1.0
[1.0.0]: https://github.com/soraiyu/KyuubiMask/releases/tag/v1.0.0
