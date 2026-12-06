# CI/CD 自動ビルドガイド 🔄

KyuubiMask には GitHub Actions による自動ビルドシステムが組み込まれています。

## 概要

コードをpushすると、自動的にAPKがビルドされます。手動でビルドする必要はありません！

## ワークフロー

### 1. Android CI (android-ci.yml)

**トリガー条件**:
- `main`, `master`, `develop`, `copilot/**` ブランチへのpush
- `main`, `master`, `develop` ブランチへのPull Request

**実行内容**:
1. ✅ コードのチェックアウト
2. ☕ JDK 17 のセットアップ
3. 🧪 テストの実行 (`./gradlew test`)
4. 🔨 Debug APK のビルド (`./gradlew assembleDebug`)
5. 📦 APK を Artifacts にアップロード (30日間保存)

**成果物**:
- `app-debug.apk` (GitHub Actions の Artifacts から取得可能)

### 2. Security Check (security-check.yml)

**トリガー条件**:
- `main`, `master`, `develop` ブランチへのpush（`app/` または `security-check.yml` の変更時）
- `main`, `master`, `develop` ブランチへのPull Request

**実行内容**:
1. ✅ コードのチェックアウト
2. 🔒 INTERNET 権限がないことを確認
3. 🔒 `allowBackup="false"` の確認
4. 🔒 リリースビルドで ProGuard/R8 の難読化が有効なことを確認
5. 🔒 危険な権限（位置情報、カメラ、連絡先など）がないことを確認
6. 🔒 `Log.*` の呼び出しがすべて `BuildConfig.DEBUG` ガードで保護されていることを確認
7. 🔒 ソースコードにハードコードされた秘密情報やAPIキーがないことを確認

**目的**:
プライバシーとセキュリティの要件が継続的に満たされていることを自動的に検証します。

### 3. Auto Label PR (auto-label.yml)

**トリガー条件**:
- `main` または `master` ブランチへのPull Requestが開かれた時、または更新された時（`pull_request` イベント）

**実行内容**:
- PRで変更されたファイルを確認し、アプリに影響するファイル（`app/`、`build.gradle.kts`、`gradlew` など）が含まれていない場合、自動的に `skip-release` ラベルを付与する
- アプリに影響するファイルが含まれている場合、`skip-release` ラベルを削除する

アプリに影響しないファイルの例:
- `.github/workflows/` — GitHub Actions ワークフロー
- `*.md` — ドキュメント (README, CHANGELOG など)
- `fastlane/metadata/android/*/images/` — ストア掲載用の画像（スクリーンショット等）。fastlane のその他のファイル（説明文・チェンジログ）はアプリに影響するものとして扱う
- `LICENSE`, `SECURITY.md` など

なお、フォークからの PR ではこのワークフロー自体を実行しない。フォーク側の GITHUB_TOKEN は読み取り専用でラベル操作ができないため、失敗して赤チェックが付くことを防ぐ目的である。

### 3. Auto Tag on PR Merge (auto-tag.yml)

**トリガー条件**:
- `main` または `master` ブランチへのPull Requestがマージされた時
- ただし、以下のラベルが付いたPRはスキップされる:
  - `skip-release`
  - `fdroid`
  - `release`（リリースPR自身のマージはPhase 2で処理される）

**バージョン更新のスキップ**:

アプリのバージョンに関係ない変更（GitHub Actionsの更新、ドキュメントの修正など）は、PRに `skip-release` ラベルを付けることでバージョンバンプをスキップできます。このラベルは `auto-label.yml` ワークフローによって自動的に付与されます。手動で付与・削除することも可能です。

**実行内容（2フェーズ）**:

**Phase 1 — リリースPR作成** (通常のPRマージ時):
1. ✅ コードのチェックアウト
2. 📝 `app/build.gradle.kts` から `versionName` と `versionCode` を抽出
3. 🔢 次のバージョンを決定（PRの `bump:` ラベルで指定、無ければパッチ+1）。同じタグまたは同名のリリースブランチが既に存在する場合はさらに自動インクリメント（`app/build.gradle.kts` も更新）
4. 📝 CHANGELOG.md の `[Unreleased]` を補完し（未記入ならコミット履歴から自動生成。詳細は後述）、バージョン付きセクションに変換
5. 📝 fastlane チェンジログを生成
6. 🌿 `release/vX.Y.Z` ブランチを作成してpush
7. 🔖 `release` ラベル付きのリリースPRを自動作成

**Phase 2 — タグ作成** (リリースPRマージ時):
1. ✅ `main` をチェックアウト
2. 🏷️ バージョンタグ（例: `v1.8.0`）を作成してpush
3. 🚀 Release Build ワークフローを明示的に起動（`workflow_dispatch`）

> ⚠️ GITHUB_TOKEN でpushされたタグは、GitHub の仕様により他のワークフローを起動しません（タグpushトリガーが効かない）。そのため Phase 2 の最後で Release Build を dispatch しています（`workflow_dispatch` はこの制限の対象外）。

**メリット**:
- すべての処理は `main` へ直接pushしないため、**ブランチ保護ルールのバイパスは不要**
- `versionName` を手動で更新する必要がない（自動インクリメント）
- 手動でタグを作成する必要がない

**バージョンバンプの指定（`bump:` ラベル）**:

次のバージョンは、マージされるPRに付いたラベルで決まります。

- `bump: major` ラベル: メジャーバージョン+1（例: `1.7.15` → `2.0.0`）
- `bump: minor` ラベル: マイナーバージョン+1（例: `1.7.15` → `1.8.0`）
- どちらのラベルも無い場合: パッチバージョン+1（例: `1.7.15` → `1.7.16`）

両方のラベルが付いている場合は `bump: major` が優先されます。`versionCode` は常に+1です。

> **初回のみ手動セットアップ**: `bump: major` / `bump: minor` ラベルはリポジトリに存在しない場合、初回だけ手動で作成してください（GitHub の Issues → Labels から、または `gh label create "bump: minor"` / `gh label create "bump: major"`）。ラベルが無い間は常にパッチ+1として動作するので、作成前でもフローは壊れません。

**CHANGELOG の自動生成**:

CHANGELOG へのエントリはリリースブランチ上でのみ生成されます（`main` へ直接コミットすることはありません）。Phase 1 で `[Unreleased]` が空の場合、前回リリース以降のコミット履歴からエントリを自動生成します（リリースブランチが既に進行中の場合は、その分岐点以降のコミットのみ）。

分類はコミット件名の接頭辞で決まります。

- `feat` / `add` など: `Added`
- `fix` / `bug` など: `Fixed`
- それ以外: `Changed`

なお、`[Unreleased]` に既に（手書きなどの）エントリがある場合、その内容が優先され、コミット履歴からの自動生成は行われません。

**一回限りのセットアップ**:

GitHub Actions がPRを作成できるよう設定が必要です（ブランチ保護のバイパスは不要）。

> Settings → Actions → General → "Allow GitHub Actions to create and approve pull requests" にチェックを入れる

### 3. Release Build (release.yml)

**トリガー条件**:
- `v*` 形式のタグを手動でpushした時 (例: `v1.0.1`, `v2.0.0`)
- Auto Tag ワークフローからの明示的な起動（Phase 2 がタグ作成直後に dispatch）
- 手動実行 (GitHub Actions の UI から)

**実行内容**:
1. ✅ コードのチェックアウト
2. ☕ JDK 17 のセットアップ
3. 🧪 テストの実行 (`./gradlew test`)
4. 🔐 署名用 Secret の検証と keystore 復元
5. 🔨 Release APK のビルド (`./gradlew assembleRelease`)
6. ✔️ APK が正しくビルドされたか確認
7. 📦 APK を Artifacts にアップロード (90日間保存)
8. 🎉 GitHub Release の作成（タグの場合のみ）

**成果物**:
- `app-release.apk` (署名付き)
- GitHub Release ページからダウンロード可能

**必要な GitHub Secrets**:
- `ANDROID_KEYSTORE_BASE64`
- `ANDROID_KEYSTORE_PASSWORD`
- `ANDROID_KEY_ALIAS`
- `ANDROID_KEY_PASSWORD`

### 4. CI Debug Delivery (ci-debug-delivery.yml)

**トリガー条件**:
- Android CI の実行が成功して完了した時（`workflow_run` イベント）

**実行内容**:
1. 成功した Android CI 実行の成果物 `app-debug` をダウンロード
2. `ci-latest` プレリリースに `kyuubimask-debug.apk` としてアップロード（上書き）
3. リリースノートにビルド元のコミット SHA とブランチを記録

**ダウンロード URL（ログイン不要）**:
https://github.com/soraiyu/KyuubiMask/releases/download/ci-latest/kyuubimask-debug.apk

**設計上の注意（pwn request 対策）**:
- 公開はビルドと分離している。公開ワークフローは `workflow_run` トリガーで、PR のコードをチェックアウトも実行もしない（成果物を移すだけ）
- 公開対象は同一リポジトリ内のブランチからの PR と main への push のみ。フォークからの PR は対象外
- `ci-latest` はプレリリースのため、GitHub の「Latest」にはならず、Obtainium / F-Droid にも影響しない
- Release のアセットは公開リポジトリではログインなしでダウンロードできる（Actions の成果物とは異なり、こちらは認証の内側にある）

## 使い方

### ビルドされたAPKを取得する

**📥 詳細なダウンロード手順は [DOWNLOAD_APK.md](DOWNLOAD_APK.md) をご覧ください！**

画像付きの完全ガイドで、初めての方でも迷わずダウンロードできます。

#### 方法1: GitHub Actions の Artifacts から

1. [GitHub Actions ページ](https://github.com/soraiyu/KyuubiMask/actions) にアクセス
2. 最新の成功したワークフローをクリック
3. 下部の「Artifacts」セクションから `app-debug` をダウンロード
4. ZIPファイルを解凍して `app-debug.apk` を取得

**困ったら**: [DOWNLOAD_APK.md の詳細ガイド](DOWNLOAD_APK.md#方法1-github-actions-artifacts-からダウンロード)

#### 方法2: Release ページから（タグビルドの場合）

1. [Releases ページ](https://github.com/soraiyu/KyuubiMask/releases) にアクセス
2. 最新のリリースをクリック
3. Assets から `app-release.apk` をダウンロード

**困ったら**: [DOWNLOAD_APK.md の詳細ガイド](DOWNLOAD_APK.md#方法2-github-releases-からダウンロード)

#### 方法3: ci-latest プレリリースから（ログイン不要・最新デバッグ版）

Android CI が成功するたびに、最新のデバッグ APK が `ci-latest` プレリリースに上書きで置かれる。決まった URL から直接ダウンロードできる：

https://github.com/soraiyu/KyuubiMask/releases/download/ci-latest/kyuubimask-debug.apk

実機確認用。フォークからの PR のビルドはここには置かれない。

### ビルドステータスの確認

README.md のビルドバッジをクリックすると、最新のビルド状況を確認できます：

[![Android CI](https://github.com/soraiyu/KyuubiMask/actions/workflows/android-ci.yml/badge.svg)](https://github.com/soraiyu/KyuubiMask/actions/workflows/android-ci.yml)
[![Security Check](https://github.com/soraiyu/KyuubiMask/actions/workflows/security-check.yml/badge.svg)](https://github.com/soraiyu/KyuubiMask/actions/workflows/security-check.yml)

- ✅ 緑: ビルド成功
- ❌ 赤: ビルド失敗
- 🟡 黄: ビルド実行中

### リリースビルドの作成

PRを `main` ブランチにマージするだけで、自動的にリリースが準備されます：

#### 自動リリース（推奨）

1. 機能追加・バグ修正などの変更をコミットしてPRを作成
2. PRを `main` ブランチにマージ
3. 自動的に `release/vX.Y.Z` ブランチとリリースPRが作成される
4. リリースPRをマージ

これだけで自動的に：
- ✅ `versionName` と `versionCode` が自動でバンプされる（PRの `bump: minor` / `bump: major` ラベルでマイナー／メジャーを指定可能、無ければパッチ。例: `1.7.0` → `1.7.1`）
- ✅ CHANGELOG.md の `[Unreleased]` がリリースブランチ上で自動生成される（未記入の場合、前回リリース以降のコミット履歴から）
- ✅ CHANGELOG.md の `[Unreleased]` がバージョン付きセクションに変換される
- ✅ バージョンタグ（例: `v1.7.1`）が作成される
- ✅ Release APK が自動ビルドされる
- ✅ GitHub Release が作成される
- ✅ APK がリリースページに添付される

> **補足**: PRの中で `app/build.gradle.kts` の `versionName` を手動で変更した場合（例: マイナーバージョンアップ `1.7.0` → `1.8.0`）、その値がそのまま使われます。タグが既に存在する場合のみ自動インクリメントが行われます。

#### 手動タグ作成（上級者向け）

従来の方法でも引き続きリリース可能です：

```bash
# 1. バージョンタグを作成
git tag v1.0.1

# 2. タグをpush
git push origin v1.0.1
```

これにより、自動的に：
- Release APK がビルドされる
- GitHub Release が作成される
- APK がリリースページに添付される

## Debug APK の署名キー設定（CI と ローカルを一致させる）

GitHub Actions でビルドされた APK をローカルにインストール済みのアプリに上書きインストール（`adb install -r`）しようとすると、署名が違うために `INSTALL_FAILED_UPDATE_INCOMPATIBLE` が発生することがあります。
これを防ぐために、ローカルの `debug.keystore` を CI に共有します。

### 手順

**1. ローカルの debug.keystore を Base64 エンコード**

```bash
# macOS: base64 ~/.android/debug.keystore\nbase64 -w 0 ~/.android/debug.keystore > /tmp/debug_keystore_base64.txt
```

**2. GitHub リポジトリのシークレットに追加**

1. GitHub リポジトリの **Settings > Secrets and variables > Actions** を開く
2. **New repository secret** をクリック
3. 名前: `ANDROID_DEBUG_KEYSTORE_BASE64`
4. 値: /tmp/debug_keystore_base64.txt の内容を貼り付け（改行が含まれないよう注意）
5. **Add secret** をクリック

> **セキュリティ**: キーストアファイル自体はリポジトリにコミットしないでください。シークレット経由でのみ渡してください。

**3. 動作確認**

次の Actions 実行後、ワークフローログで以下を確認できます:
- `Verify debug keystore (SHA-256)` ステップ: キーストアの SHA-256 フィンガープリント
- `Verify APK signing certificate` ステップ: APK に使われた証明書の SHA-256

両ステップの `SHA-256` が一致していれば、CI の APK はローカルと同じ署名になっています。

---

## トラブルシューティング

### ビルドが失敗する場合

1. **ログを確認**:
   - Actions ページでワークフローをクリック
   - 失敗したステップのログを確認

2. **一般的な問題**:
   - Gradle バージョンの不一致
   - 依存関係の問題
   - テストの失敗

3. **解決方法**:
   ```bash
   # ローカルで同じコマンドを実行して確認
   ./gradlew test
   ./gradlew assembleDebug
   ```

### Artifacts が見つからない

- ビルドが成功していることを確認
- ワークフローが完全に終了するまで待つ（通常5-10分）
- ブランチが正しいことを確認

### Release が作成されない

- タグが `v` で始まっているか確認（例: `v1.0.0`）
- タグを正しくpushしたか確認
- GitHub Token の権限を確認（通常は自動）

### 自動タグが作成されない

- PRが `main` または `master` ブランチにマージされたか確認
- `app/build.gradle.kts` の `versionName` がセマバー形式（`x.y.z`）か確認
- GitHub Actions のログを確認して、エラーメッセージを確認
- **リリースPRが作成されない場合**: Settings → Actions → General → "Allow GitHub Actions to create and approve pull requests" が有効か確認

## ワークフローのカスタマイズ

### ビルド対象ブランチの変更

`.github/workflows/android-ci.yml` を編集：

```yaml
on:
  push:
    branches: [ main, your-branch-name ]  # ここを変更
```

### APK保存期間の変更

```yaml
- name: Upload Debug APK
  uses: actions/upload-artifact@v4
  with:
    retention-days: 30  # ここを変更（1-90日）
```

### テスト失敗時の挙動

デフォルトでは、テストが失敗してもビルドは続行されます：

```yaml
- name: Run tests
  run: ./gradlew test --stacktrace
  continue-on-error: true  # これを false にすると、テスト失敗時にビルドも失敗
```

## CI/CD のメリット

✅ **自動化**: 手動ビルド不要  
✅ **品質保証**: 常にクリーンな環境でビルド  
✅ **履歴管理**: すべてのビルドが記録される  
✅ **配布簡単**: Artifacts から直接ダウンロード  
✅ **テスト実行**: 自動的にテストが実行される  

## 次のステップ

1. 機能追加・バグ修正のPRを作成して `main` にマージ
2. 自動的にバージョンが更新・タグが作成され、Release APK がビルドされるのを待つ
3. Releases ページから署名済み APK をダウンロードして実機でテスト

---

**Happy Building! 🦊**
