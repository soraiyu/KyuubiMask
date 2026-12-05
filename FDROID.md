# F-Droid Distribution

KyuubiMask is published on F-Droid. This document describes the compliance
status of the app and how the F-Droid listing is maintained.

- **F-Droid page**: https://f-droid.org/packages/com.rtneg.kyuubimask/
- **Package**: `com.rtneg.kyuubimask`

## Compliance Status ✅

### License
- **License**: MIT
- **Status**: ✅ F-Droid compatible
- **File**: [LICENSE](LICENSE)

### Dependencies
- **Status**: ✅ All dependencies are FOSS
- **Details**: Uses only AndroidX and Material Components libraries
- **No proprietary SDKs**: No Google Play Services, Firebase, or other proprietary dependencies

### Privacy
- **Status**: ✅ Fully compliant
- **No internet permission**: App works completely offline
- **No tracking**: No analytics, ads, or data collection
- **Documentation**: [PRIVACY.md](PRIVACY.md)

### Build Configuration
- **Status**: ✅ Reproducible builds supported
- **Build tool**: Gradle with Kotlin DSL
- **Signing**: Release signing is applied only when environment variables are set; F-Droid will build and sign without them
- **Configuration**: [app/build.gradle.kts](app/build.gradle.kts)

### Source Code
- **Status**: ✅ Publicly available
- **Repository**: https://github.com/soraiyu/KyuubiMask
- **Issue Tracker**: https://github.com/soraiyu/KyuubiMask/issues

## How the F-Droid Listing Is Maintained

### Build metadata lives in fdroiddata, not in this repository

The source of truth for the F-Droid build metadata is the **fdroiddata**
repository, not this repository:

- https://gitlab.com/fdroid/fdroiddata — `metadata/com.rtneg.kyuubimask.yml`

The in-repo copy (`metadata/com.rtneg.kyuubimask.yml`) and the tag-triggered
workflow that used to maintain it (`.github/workflows/update-fdroid.yml`) have
been removed as obsolete.

### Version updates are automatic

F-Droid detects new releases from this repository's git tags
(`UpdateCheckMode: Tags`) and generates the build entries automatically
(`AutoUpdateMode: Version`). Its checkupdates/build cycle then builds, signs,
and publishes new versions without any per-release action from this project —
releasing through the normal GitHub release flow (tag `vX.Y.Z`) is all that
is needed.

### Metadata content changes go through fdroiddata merge requests

Changes to the fdroiddata metadata itself — for example the license field or
donation links — are made by submitting a merge request to the fdroiddata
repository. Example:

- [MR !60601](https://gitlab.com/fdroid/fdroiddata/-/merge_requests/60601)
  (submitted 2026-12-05): License changed to MIT, `Donate` (GitHub Sponsors)
  and `Liberapay` fields added, and the 1.7.15 (versionCode 27) build entry
  included.

### Descriptions and screenshots come from fastlane in this repository

The texts and images shown on the F-Droid app page (descriptions, changelogs,
feature graphic, screenshots) are read from the fastlane metadata in this
repository:

- [fastlane/metadata/android/](fastlane/metadata/android/)

## Potential Anti-Features

- **NonFreeNet**: Previously, KyuubiMask was hardcoded to work only with Slack, Discord, WhatsApp, and LINE. Since v1.5.0, users can select **any installed app** as a masking target via the "Add custom apps…" button. KyuubiMask is now a general-purpose notification masker and the `NonFreeNet` anti-feature no longer applies. The built-in presets for Slack, Discord, WhatsApp, and LINE are offered purely as convenience defaults; they impose no dependency on those services.

## Publication Checklist

### ✅ Complete

- [x] MIT license
- [x] No proprietary dependencies
- [x] No tracking or analytics
- [x] No internet permission
- [x] Source code publicly available on GitHub
- [x] Published on F-Droid (`com.rtneg.kyuubimask`); new version tags are picked up automatically
- [x] Fastlane metadata structure in place (`fastlane/metadata/android/`), with per-release changelogs
- [x] Feature graphic — `fastlane/metadata/android/en-US/images/featureGraphic.png` (valid PNG, 1024×500 px)
- [x] English default strings in `values/strings.xml`

### 🔲 Optional enhancements

- [ ] **Phone screenshots for F-Droid** — place PNG/JPEG screenshots in `fastlane/metadata/android/en-US/images/phoneScreenshots/` (recommended: 1080×1920 px). Japanese screenshots go in `fastlane/metadata/android/ja-JP/images/phoneScreenshots/`. These appear on the F-Droid app page.
- [ ] **Screenshots for README.md** — place images in `docs/screenshots/` (or any directory) and reference them with relative Markdown paths. Shown on the GitHub repository page only.

## Additional Resources

- [F-Droid Inclusion Guide](https://f-droid.org/docs/Inclusion_Policy/)
- [F-Droid Build Metadata Reference](https://f-droid.org/docs/Build_Metadata_Reference/)
- [F-Droid Anti-Features](https://f-droid.org/docs/Anti-Features/)
- [fdroiddata repository](https://gitlab.com/fdroid/fdroiddata)
