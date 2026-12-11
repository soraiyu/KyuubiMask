# コントリビューション ガイド

KyuubiMask プロジェクトへの関心をお寄せいただき、ありがとうございます！ 🦊

## 質問・相談について

### アプリについて相談したい場合

作りたいアプリや機能についてご相談されたい場合は、以下の方法でお気軽にお問い合わせください：

1. **GitHubのIssueを作成する**
   - [Issues ページ](https://github.com/soraiyu/KyuubiMask/issues)にアクセス
   - 「New Issue」をクリック
   - アプリのアイデアや相談内容を記載してください

2. **Discussionsを利用する**
   - GitHub Discussionsで質問や提案を投稿できます
   - アイデアの共有や意見交換に最適です

### どのような相談でも歓迎します

- 新機能のアイデア
- 既存機能の改善提案
- 使い方に関する質問
- プライバシーに関する懸念事項
- 技術的な質問

## コントリビューションの方法

### バグ報告

バグを見つけた場合：

1. [Issues](https://github.com/soraiyu/KyuubiMask/issues)で既存のバグ報告を確認
2. 新しいIssueを作成し、以下を含める：
   - バグの詳細な説明
   - 再現手順
   - 期待される動作
   - 実際の動作
   - 環境情報（Android バージョンなど）

### 機能リクエスト

新しい機能を提案する場合：

1. [Issues](https://github.com/soraiyu/KyuubiMask/issues)を作成
2. 機能の詳細な説明
3. ユースケース（なぜその機能が必要か）
4. 可能であれば、実装のアイデア

### プルリクエスト

コードの貢献を歓迎します：

1. リポジトリをフォーク
2. 機能ブランチを作成 (`git checkout -b feature/amazing-feature`)
3. 変更をコミット (`git commit -m 'Add amazing feature'`)
4. ブランチにプッシュ (`git push origin feature/amazing-feature`)
5. プルリクエストを作成

#### コーディング規約

- Kotlin のコーディングスタイルに従う
- 既存のコードスタイルを尊重する
- 変更には適切なコメントを含める

#### UI文字列と多言語対応

UI文字列は英語・日本語・簡体字中国語・繁体字中国語の4ロケールで管理しています。
文字列キーを追加・変更する場合は、可能な範囲で以下の4ファイルすべてにキーを追加していただけると助かります（キー集合がそろっていると、表示の崩れを防げます）。

- `app/src/main/res/values/strings.xml`（英語）
- `app/src/main/res/values-ja/strings.xml`（日本語）
- `app/src/main/res/values-b+zh+Hans/strings.xml`（簡体字中国語）
- `app/src/main/res/values-b+zh+Hant/strings.xml`（繁体字中国語）

翻訳が難しい言語は、英語のまま入れておいて大丈夫です。後でこちらで翻訳します。翻訳の負担が機能改善やバグ修正の妨げになる方がもったいないので、気軽にPRを出してください。

#### チェンジログ

PRを作成する際は、`CHANGELOG.md` の `[Unreleased]` セクションに変更内容を追記してください。  
追記しない場合でも、PRテンプレートの **Changelog** セクションに内容を記載すれば、リリース時に自動でCHANGELOGに反映されます。  
どちらも書かない場合は、PRのタイトルがCHANGELOGエントリとして自動使用されます。

```markdown
## [Unreleased]

### Added
- 新機能の説明

### Changed
- 変更内容の説明

### Fixed
- バグ修正の説明
```

## 開発環境のセットアップ

```bash
# リポジトリをクローン
git clone https://github.com/soraiyu/KyuubiMask.git
cd KyuubiMask

# ビルド
./gradlew assembleDebug
```

## プライバシーとセキュリティ

KyuubiMaskはプライバシーを重視しています：

- インターネット権限を追加しない
- ユーザーデータを保存・送信しない
- 完全オフライン動作を維持する

これらの原則に違反する変更は受け入れられません。

## 質問がある場合

どんな質問でもお気軽にどうぞ！Issueを作成するか、既存のIssueにコメントしてください。

私たちは、すべてのコントリビューターを歓迎し、サポートいたします。

---

## English (for non-Japanese speakers)

### Questions and Consultations

Feel free to ask questions or discuss app ideas:

1. **Create a GitHub Issue**
   - Visit the [Issues page](https://github.com/soraiyu/KyuubiMask/issues)
   - Click "New Issue"
   - Describe your idea or question

2. **Use GitHub Discussions**
   - Share ideas and exchange opinions

We welcome:
- Feature ideas
- Improvement suggestions
- Usage questions
- Privacy concerns
- Technical questions

### UI Strings and Localization

UI strings are maintained in four locales: English, Japanese, Simplified Chinese, and Traditional Chinese.
When adding or changing a string key, it helps if you can add the key to all four files (keeping the key sets identical prevents broken UI):

- `app/src/main/res/values/strings.xml` (English)
- `app/src/main/res/values-ja/strings.xml` (Japanese)
- `app/src/main/res/values-b+zh+Hans/strings.xml` (Simplified Chinese)
- `app/src/main/res/values-b+zh+Hant/strings.xml` (Traditional Chinese)

If a language is difficult to translate, leaving the English text in place is fine — we will translate it later. We would rather receive your improvement than have translation effort get in its way, so please feel free to open a PR.

For more details, see the Japanese section above (using translation tools if needed).
