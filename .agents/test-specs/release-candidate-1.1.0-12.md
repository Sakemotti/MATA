# MATA 1.1.0 (12) 更新候補生成結果

- 状態: Upload Key署名・自動検証・保管完了。Google Playへのアップロード・公開は未実施
- 実施日: 2027-01-02（日本時間）
- 実施者: AUTO
- 判定: 成果物の技術的検査と生成元のGitHubゲートは合格。配布後の確認・公開承認とは区別する

## 1. 候補の識別

| 項目 | 実績値 |
| --- | --- |
| Application ID | `com.mochisofts.mata` |
| versionName / versionCode | `1.1.0` / `12` |
| ソースcommit | `39c1473d068ff4a10feb945e1def3f6de9b57490` |
| ソースブランチ / 作業ツリー | 生成・事前検査時は`main` / クリーン、GitHubのmainと一致 |
| ビルド日時（UTC） | `2027-01-02T01:57:54.760829300Z` |
| 署名方法 / 署名者数 | Upload Key / 1件 |
| Upload Key SHA-256 | `EC:63:FF:99:D4:80:DA:DD:2F:2E:21:42:0A:FD:E6:18:52:C3:57:38:4C:93:BA:AE:6E:03:DA:74:35:F2:93:4D` |
| `publishable` | `true`。署名条件の技術的判定であり、Google Playでの受理・公開を意味しない |

[PR #369](https://github.com/Sakemotti/MATA/pull/369)でバージョンと日本語リリースノートを更新し、全CI成功後に通常マージした。後方互換の機能追加を含むためMINORを上げ、既知の使用済み最大値11より大きい12とした。Consoleでの12の受理は未確認である。本書を追加する後続commitは生成元ではなく、記録追加を理由に候補を再生成・置換しない。

## 2. アップロード用AABと保管物

アップロードするファイルは`app/release/1.1.0-12/mata-1.1.0-12.aab`だけとする。ZIPをAAB欄へ登録しない。

| ファイル | bytes | SHA-256 |
| --- | ---: | --- |
| `mata-1.1.0-12.aab` | 13,649,992 | `BD72AF3795093EE9970022C5896C4DB1E435B8D682284FA3300DDD26D722DA6E` |
| `mapping.txt` | 97,199,817 | `42318F499E8C23A1A0C3C927A9CE4C51BFAA25630B2CC848FFB67BA686BB3B86` |
| `aboutlibraries.json` | 109,903 | `E4971C470A6092E6106FDA3BF7E484547F171ACCEE13BEDC19F49175E0A97A10` |
| `AndroidManifest.xml` | 13,671 | `C0FA4045B101F2551536D06A61F1A57A02DC7301768596A227E89B82889A874D` |
| `release-sbom.cdx.json` | 623,919 | `F9EC196EF541C128CB7C468C7ACC16FB31A12B573272C791814F0C321A601114` |
| `release-metadata.json` | 1,858 | `844C63FCAF5208F4AF1C163DBC80A2C8DFF44E522645286B625ED04400DF88BA` |
| `release-readiness.json` | 1,158 | `04BD9903E2381D23549291F5B6094DD6831438B6334602BE1EF290142048E902` |
| `github-release-gates.json` | 3,413 | `A80526E14E69EAF5698036F8D404CD95F2AB3C912E340537FC46F9283C0FA7C0` |
| `release-notes-ja-JP.txt` | 472 | `0C4533987B7AED79107FB1DE636AD1B73C292E7A6685947A714463DF29643794` |

上記9ファイルと`verification/unit-tests/`の単体試験XML 49件、`verification/lint-results-release.xml`を同じフォルダへ保管した。JUnit XMLはバージョン更新PRのローカル検証結果であり、署名済みAABを実端末へインストールした結果ではない。

| ZIP項目 | 実績値 |
| --- | --- |
| ファイル | `app/release/MATA-1.1.0-12-release-candidate.zip` |
| 容量 | `20,284,626 bytes` |
| SHA-256 | `D3D178391664BD9A382DD9DD2A8F1FC7D6CF3B9A386AE67272B1ACAE671984B6` |
| 内容検査 | 全59ファイルの容量・SHA-256と保管元の一致、内部パスの`/`区切りを確認 |

最初のZIP生成はWindowsの圧縮ライブラリが内部パスに`\`を使用し、照合で検出したため採用していない。ZIPだけを標準の区切りで再作成した。AABの再ビルド・編集・再署名はしていない。生成物はGit除外対象であり、keystore・パスワード・ローカル署名設定を含めない。

公開済み`1.0.0 (11)`と旧候補の保管物は上書きしていない。11のAABは`13,084,547 bytes`、SHA-256は`3D2F763F6A33A87F3910835A0FB86764E1208A1970EBBA88BCFB89737D9F55EE`のまま確認した。

## 3. 自動検証

- PR #369の[Android CI](https://github.com/Sakemotti/MATA/actions/runs/53231193590)・[CodeQL](https://github.com/Sakemotti/MATA/actions/runs/53231191422)は全8チェック成功。API 30の実行試験ログも確認し、`connectedDebugAndroidTest`が成功、インストール失敗・試験失敗の記録はない。
- 生成元mainの[Android CI](https://github.com/Sakemotti/MATA/actions/runs/53232630574)・[CodeQL](https://github.com/Sakemotti/MATA/actions/runs/53232629928)も成功。push時は設計どおり実行試験を省略し、PR側のAPI 30結果と区別する。
- ローカルの`testDebugUnitTest`は49スイート・259件合格、失敗・エラー・スキップ0。`testReleaseUnitTest`はこの構成に存在しないため実施済みとせず、有効なDebug単体試験とRelease Lint・ビルドで検証した。
- `lintRelease`はエラー0、Warning 54件、Hint 3件。既存の非推奨API・Gradleの警告を「警告なし」へ読み替えない。
- 署名必須、strict依存関係検証、Configuration Cache無効のまま`:app:lintRelease :app:generateReleaseArtifactMetadata :app:verifyReleaseManifestSecurity :app:verifyUploadSigningGuards :app:verifyLegalUrlGuards`が成功。署名ガード5件・不正法的URLガード5件も成功。
- `verify-readiness.mjs --release`は7検査すべて合格。生成元commit、クリーンなmain、法的文書、掲載物、署名と5成果物のハッシュ、233 runtime componentを確認。
- `verify-github-release-gates.mjs`は合格。未解決Issue・PR、Dependabot・code scanning・secret scanningのopen alertは各0。main保護・セキュリティ機能・生成元CIも合格。CodeQLのJava/Kotlin対象外は既存のwarningとして保持する。
- 翻訳690リソースと既存仕様の静的検証8種、Release検査ロジック11サブテスト、掲載物の公開用検査、日本語リリースノート161/500文字の同期が合格。既存424件の結果は変更しない。
- Release BuildConfigのApplication ID・版・本番広告App ID／バナーID・法的URLが正式設定と一致。AAB内の日本語・英語の祝日説明リソースも確認。

JBRの`jarsigner -verify`は終了コード0、`jar verified.`。自己署名・信頼チェーン・タイムスタンプなし・POSIX属性・JarFile/JarInputStreamの読み取り差異に関する診断は旧候補にもあるため記録する。GradleのJarFileによる検証、単一署名者と登録済み証明書SHA-256の一致を確認した。診断を消すための並べ替え・再署名・検証の無効化は行わず、Play Consoleでの受理を先取りしない。

## 4. 公開版11との差分

- [完了日基準の繰り返し](completion-recurrence-355.md)、[英語表示と英語時の祝日無効化](english-localization-356.md)、[カテゴリ並べ替え](production-monitoring-1.0.0-11.md)、[通知グループ保持](notification-group-retention-367.md)の修正・追加を含む。
- Roomスキーマは9のまま。バックアップは形式6から7へ更新し、現行Readerは形式1〜6も受理する。形式7を旧公開版11へ読み込ませない。[形式7仕様](../functional-specs/backup-specs/format-v7.md)に従う。
- 最終Manifestの権限は公開版と同じ10件。言語登録・言語変更イベントを追加し、アプリ識別子、署名系統、targetSdk 36、minSdk 26、自動バックアップ無効は維持する。
- 公開版226→新版233 runtime component。`group:name`単位の比較では追加8・更新81・削除1であり、「依存関係変更なし」と扱わない。GMA Next-Gen 1.6.0、UMP 4.0.0を含み、現行の外部データ契約検査は合格。現在のConsole・SDK Index・AdMobの状態は別途確認する。
- AABに`baseline.prof`（12,706 bytes）・`baseline.profm`（1,617 bytes）を含む。ネイティブライブラリ8件、Native Debug Symbolsは0件。アップロード後の警告は未確認である。
- アプリは日本語・英語を同梱し、英語表示時だけ日本の祝日を無効化する。配信国、英語の掲載ページ・画像、公開法務ページ、Google Playの設定を今回自動変更していない。

## 5. 配布後の確認（すべて未実施）

原則として最初にInternal testingへ上記AABを登録し、同じAABを後続トラックへ昇格する。Consoleの正確な状態、日時、新しい警告の有無を記録する。公開済み11や修正時DebugのOWNER確認を、12配布後の合格として流用しない。

| ID | 確認内容 | 状態 |
| --- | --- | --- |
| RC12-001 | Consoleで1.1.0 (12)が受理され、署名・SDK・ポリシー・AdMobに新しいブロッカーがない | 未実施 |
| RC12-002 | アンインストールせず11→12へ更新し、TODO・カテゴリ順・履歴・アーカイブ・通知設定・背景等を保持。版表示と起動を確認 | 未実施 |
| RC12-003 | カテゴリハンドル長押し→上下ドラッグ→再起動で順序を保持し、一覧・ウィジェットと整合 | 未実施 |
| RC12-004 | 前回完了日からN日後を登録し、完了・スキップ後の次回、一覧・通知・ウィジェット、既存の繰り返しの動作を確認 | 未実施 |
| RC12-005 | 日本語→英語→日本語を切り替え、文言・日付・祝日の適用、通知・ウィジェット更新、ユーザー入力の保持とオフライン切替を確認 | 未実施 |
| RC12-006 | 複数の実通知から1件を完了しても他TODOの通知が残り、最後の対象だけが消える。通知から完了後の一覧・ウィジェットも確認 | 未実施 |
| RC12-007 | バックアップ形式7の保存・復元と旧形式6の読み込み、TODO登録・編集・完了・履歴・アーカイブの主要回帰を確認 | 未実施 |
| RC12-008 | 実広告・同意・法的リンクと、ライト／ダーク・文字拡大で主要操作を確認。配信先や必要な掲載説明の差分を確認 | 未実施 |

更新前に安全な場所へバックアップし、復元試験はデータ置換を了承した試験環境で行う。現在使用中のアプリのアンインストール、端末時刻変更、公開データの削除を必須にしない。申告されていない実施日時・端末・結果や、Google Playへのアップロード・審査送信・公開完了を補完しない。本番公開タグ`v1.1.0`は未作成で、実際の本番公開後に生成元へ付与する。
