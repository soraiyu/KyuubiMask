# KyuubiMask 🦊

**일상 알림을 지키는 프라이버시 가디언**

[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)
[![Android CI](https://github.com/soraiyu/KyuubiMask/actions/workflows/android-ci.yml/badge.svg)](https://github.com/soraiyu/KyuubiMask/actions/workflows/android-ci.yml)
[![F-Droid](https://img.shields.io/f-droid/v/com.rtneg.kyuubimask.svg)](https://f-droid.org/packages/com.rtneg.kyuubimask/)
[![Obtainium](https://img.shields.io/badge/Get%20it%20on-Obtainium-cyan)](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.rtneg.kyuubimask%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fsoraiyu%2FKyuubiMask%22%2C%22author%22%3A%22soraiyu%22%2C%22name%22%3A%22KyuubiMask%22%2C%22preferredApkIndex%22%3A0%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22fallbackToOlderReleases%5C%22%3Atrue%2C%5C%22filterReleaseTitlesByRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22filterReleaseNotesByRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22verifyLatestTag%5C%22%3Afalse%2C%5C%22dontSortReleasesList%5C%22%3Afalse%2C%5C%22useLatestAssetDateAsReleaseDate%5C%22%3Afalse%2C%5C%22trackOnly%5C%22%3Afalse%2C%5C%22versionDetection%5C%22%3Atrue%2C%5C%22releaseTitleAsVersion%5C%22%3Afalse%2C%5C%22castNonInstallableLinksAsDownloadLinks%5C%22%3Afalse%2C%5C%22autoApkFilterByArch%5C%22%3Atrue%2C%5C%22appName%5C%22%3A%5C%22%5C%22%2C%5C%22shizukuPretendToBeGooglePlay%5C%22%3Afalse%2C%5C%22allowInsecure%5C%22%3Afalse%2C%5C%22exemptFromBackgroundUpdates%5C%22%3Afalse%2C%5C%22skipUpdateNotifications%5C%22%3Afalse%2C%5C%22about%5C%22%3A%5C%22%5C%22%7D%22%2C%22apkFilterRegEx%22%3A%22app-release%5C%5C.apk%22%2C%22overrideSource%22%3Anull%7D)

[English](README.md) | [日本語](README.ja.md) | [简体中文](README.zh-CN.md) | [한국어](README.ko.md)

---

**KyuubiMask는 알림 내용을 다른 사람의 시선으로부터 지켜 줍니다. 알림 텍스트를 최대한 빠르게 바꿔, 화면을 보고 있는 사람도 받은 내용을 읽기 어렵게 만듭니다.** 이 앱은 알림 내용을 표시하거나 저장하지 않습니다.

KyuubiMask는 전철 안, 직장, 가족이나 친구 곁, 카페 등 일상적인 상황에서 개인정보를 지켜 줍니다. 누군가 어깨 너머로 화면을 보거나, 잠금 화면에 알림이 뜨거나, 스크린샷에 찍힐 때 민감한 알림 내용이 드러나는 것을 막아 줍니다. 가려진 알림을 탭하면 내용을 보여주지 않고 원래 앱이 바로 열립니다. 출퇴근 중이든, 사무실에서 일하든, 집에서 쉬든, 개인 메시지는 개인적인 것으로 남습니다. 화면 공유나 발표처럼 화면이 다른 사람에게 보이는 상황에서도 도움이 됩니다.

> **참고**: 이 프로젝트는 코드 품질과 보안 기준을 유지하면서 개발 속도를 높이기 위해 AI가 생성한 코드를 포함합니다. 한국어 문서는 AI가 작성한 초안이며, 원어민의 검토와 지적을 환영합니다.

### 기능

- 🔒 **프라이버시 최우선** - 완전 오프라인, 데이터 수집 없음
- 👀 **어깨너머 엿보기 방지** - 다른 사람이 어깨 너머로 알림 내용을 보는 것을 막습니다
- 📱 **잠금 화면 프라이버시** - 휴대전화가 잠겨 있어도 민감한 정보를 숨깁니다
- 📸 **스크린샷 유출 방지** - 가려진 알림은 스크린샷에서도 민감한 데이터를 드러내지 않습니다
- 🦊 **스마트한 알림 가리기** - 민감한 내용을 자동으로 "새 알림"으로 바꿉니다
- 🚀 **상시 실행 최적화** - 메모리 사용량을 줄이고 Android OS에 종료되기 어렵게 설계했습니다
- 🎯 **대부분의 앱 지원** - 설치된 대부분의 앱에서 동작합니다. Slack, Discord, WhatsApp, LINE, Telegram, Messenger, KakaoTalk, Signal, WeChat은 프리셋으로 제공됩니다
- 🌍 **F-Droid 대응** - 오픈 소스, 추적 없음
- ⚡ **가벼움** - 메모리 사용량과 배터리 영향이 최소 수준입니다
- 🔋 **배터리 효율** - 지속적인 백그라운드 동작에 최적화했습니다
- 🔲 **빠른 설정 타일** - 알림창에서 한 번의 탭으로 가리기를 켜고 끌 수 있습니다
- 🎛️ **앱 내 토글** - 설정 화면의 상태 카드에 있는 스위치로 빠르게 제어할 수 있습니다
- 📳 **진동 패턴 선택** - 가려진 알림의 진동 패턴을 짧게, 두 번, 심장 박동처럼, 길게 중에서 선택할 수 있습니다

### 지원 앱

KyuubiMask는 **설치된 대부분의 앱**에서 동작합니다. 설정의 "사용자 지정 앱 추가…" 버튼으로 가릴 대상을 추가로 선택하세요.

**기본 제공 프리셋**
- Slack
- Discord
- WhatsApp
- LINE
- Telegram
- Messenger
- KakaoTalk
- Signal
- WeChat

### 개인정보 보호 방침

일상의 모든 상황에서 여러분의 프라이버시가 최우선입니다. 자세한 내용은 [개인정보 처리방침](PRIVACY.md)을 참고하세요.

KyuubiMask는 붐비는 전철, 사무실, 가족 곁, 카페 등 휴대전화가 다른 사람에게 보일 수 있는 모든 곳에서 알림을 지켜 줍니다. 개인 메시지, 이메일, 앱 알림을 엿보는 시선으로부터 막아 줍니다.

- ❌ **인터넷 권한 없음** - 완전히 오프라인으로 동작합니다
- ❌ **데이터 수집 없음** - 어떤 데이터도 수집, 저장, 전송하지 않습니다
- ❌ **기록 없음** - 알림 내용은 절대 저장되지 않습니다
- ❌ **추적, 분석, 광고 없음** - 타사 서비스가 전혀 없습니다
- ✅ **완전한 오픈 소스** - MIT 라이선스, 모든 코드를 검토할 수 있습니다
- ✅ **완전한 오프라인 동작** - 데이터 전송이 기술적으로 불가능합니다

### 설치

#### F-Droid (권장)
[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png" alt="Get it on F-Droid" height="80">](https://f-droid.org/packages/com.rtneg.kyuubimask/)

#### Obtainium
[Obtainium](https://github.com/ImranR98/Obtainium)을 사용하면 GitHub Releases에서 직접 설치하고 자동 업데이트 알림을 받을 수 있습니다.

[<img src="https://raw.githubusercontent.com/ImranR98/Obtainium/main/assets/graphics/badge_obtainium.png" alt="Get it on Obtainium" height="54">](https://apps.obtainium.imranr.dev/redirect?r=obtainium://app/%7B%22id%22%3A%22com.rtneg.kyuubimask%22%2C%22url%22%3A%22https%3A%2F%2Fgithub.com%2Fsoraiyu%2FKyuubiMask%22%2C%22author%22%3A%22soraiyu%22%2C%22name%22%3A%22KyuubiMask%22%2C%22preferredApkIndex%22%3A0%2C%22additionalSettings%22%3A%22%7B%5C%22includePrereleases%5C%22%3Afalse%2C%5C%22fallbackToOlderReleases%5C%22%3Atrue%2C%5C%22filterReleaseTitlesByRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22filterReleaseNotesByRegEx%5C%22%3A%5C%22%5C%22%2C%5C%22verifyLatestTag%5C%22%3Afalse%2C%5C%22dontSortReleasesList%5C%22%3Afalse%2C%5C%22useLatestAssetDateAsReleaseDate%5C%22%3Afalse%2C%5C%22trackOnly%5C%22%3Afalse%2C%5C%22versionDetection%5C%22%3Atrue%2C%5C%22releaseTitleAsVersion%5C%22%3Afalse%2C%5C%22castNonInstallableLinksAsDownloadLinks%5C%22%3Afalse%2C%5C%22autoApkFilterByArch%5C%22%3Atrue%2C%5C%22appName%5C%22%3A%5C%22%5C%22%2C%5C%22shizukuPretendToBeGooglePlay%5C%22%3Afalse%2C%5C%22allowInsecure%5C%22%3Afalse%2C%5C%22exemptFromBackgroundUpdates%5C%22%3Afalse%2C%5C%22skipUpdateNotifications%5C%22%3Afalse%2C%5C%22about%5C%22%3A%5C%22%5C%22%7D%22%2C%22apkFilterRegEx%22%3A%22app-release%5C%5C.apk%22%2C%22overrideSource%22%3Anull%7D)

또는 [`obtainium_config.json`](obtainium_config.json)을 Obtainium의 **앱 추가 → 가져오기**에서 직접 가져와 올바른 설정으로 KyuubiMask를 추가할 수 있습니다.

#### GitHub Releases
릴리스 페이지에서 최신 APK를 다운로드하세요.

**📥 APK 다운로드 가이드**: 이미지가 포함된 전체 가이드는 [DOWNLOAD_APK.md](DOWNLOAD_APK.md)를 참고하세요!

#### 서명 인증서

GitHub Releases(및 Obtainium)의 APK는 개발자의 서명 키로 서명되어 있습니다. 서명 인증서의 SHA-256 지문은 다음과 같습니다:

```
94:BA:60:3E:6C:1D:D5:C4:78:5A:91:DC:CB:FD:14:00:DF:5B:B5:6D:F0:91:E2:22:EB:D7:A2:0A:19:99:DD:59
```

다운로드한 APK는 다음 명령으로 확인할 수 있습니다:

```bash
apksigner verify --print-certs app-release.apk
```

참고: F-Droid 빌드는 F-Droid가 서명하므로 지문이 위와 다르며, 두 빌드를 서로 덮어 설치할 수 없습니다.

### 사용 방법

1. APK를 설치합니다
2. 앱을 엽니다
3. "알림 접근 권한 허용"을 탭합니다
4. 설정 화면에서 KyuubiMask를 켭니다
5. 대상 앱(예: Slack)에서 알림을 보냅니다
6. 알림 내용이 "새 알림"으로 바뀌었는지 확인합니다

> **💡 알림을 나중에 확인하고 싶다면?**
> 이 앱은 알림 내용을 절대 저장하지 않습니다. 지원 기기(Android 11 이상)에서는 Android 기본 **알림 기록**을 사용할 수 있는 경우, 받은 내용을 확인할 수 있습니다(설정 → 알림 → 알림 기록).

### 소스에서 빌드하기

자세한 빌드 및 테스트 방법은 [BUILD_AND_TEST.md](BUILD_AND_TEST.md)를 참고하세요.

#### 로컬 빌드

```bash
cd KyuubiMask

# Debug APK
./gradlew assembleDebug

# Release APK (requires signing)
export ANDROID_KEYSTORE_PATH="$PWD/kyuubimask-release.jks"
export ANDROID_KEYSTORE_PASSWORD='your_store_password'
export ANDROID_KEY_ALIAS='kyuubimask'
export ANDROID_KEY_PASSWORD='your_key_password'
./gradlew assembleRelease
```

APK는 `app/build/outputs/apk/debug/app-debug.apk`에 생성됩니다.

릴리스 서명 비밀번호는 `assembleRelease` 실행 시 사용됩니다(Gradle이 위 환경 변수를 읽습니다).

#### CI/CD 자동 빌드

이 저장소는 GitHub Actions로 다음 경우에 자동 빌드합니다:

- **Push**: main, master, develop, copilot/** 브랜치
- **Pull Requests**: main, master, develop 브랜치로의 PR
- **Tags**: `v*` 태그의 릴리스 빌드

빌드된 APK는 GitHub Actions Artifacts에서 받을 수 있습니다.

### 메모리 최적화

최근 Android 버전은 메모리 압박으로 백그라운드 앱을 종료할 수 있습니다. KyuubiMask는 지속적인 동작을 유지하기 위해 여러 최적화를 구현했습니다:

- 🚀 **포그라운드 서비스** - Android OS에 종료되기 어렵습니다
- 💾 **최소 메모리 사용** - 디버그 로그나 그룹화 상태 같은 불필요한 기능을 제거했습니다
- ⚡ **단순한 구현** - 핵심 알림 가리기 기능에 집중합니다
- 🔋 **배터리 효율** - 처리량을 줄여 배터리 소모를 최소화합니다

이러한 최적화로 시스템 자원을 최소한으로 사용하면서 알림 가리기 기능을 유지합니다.

### 개발 및 테스트

```bash
# Run tests
./gradlew test

# Run instrumented tests (requires emulator/device)
./gradlew connectedAndroidTest
```

#### Tailscale 도우미 (dev container)

systemd가 없는 dev container에서 이 저장소를 사용하는 경우, 다음 도우미 스크립트를 사용하세요:

```bash
# Start/reconnect Tailscale
./scripts/tailscale-up.sh

# Disconnect from Tailscale
./scripts/tailscale-down.sh

# Stop local tailscaled daemon
./scripts/tailscaled-stop.sh
```

### 질문, 지원 및 기여

질문, 제안, 아이디어가 있으면 편하게 연락해 주세요!

- 💬 [GitHub Issues에서 질문하기](https://github.com/soraiyu/KyuubiMask/issues)
- 🤝 [기여 가이드라인 보기](CONTRIBUTING.md)
- 💡 아이디어와 토론은 언제나 환영합니다
- 🌐 번역 지적도 환영합니다 — 앱이나 문서의 표현 중 여러분의 언어에서 어색하게 느껴지는 부분이 있으면 issue로 알려 주세요.

모든 질문을 환영합니다. 커뮤니티가 여러분을 지원합니다.

### 라이선스

이 프로젝트는 [MIT 라이선스](LICENSE)로 배포됩니다.
