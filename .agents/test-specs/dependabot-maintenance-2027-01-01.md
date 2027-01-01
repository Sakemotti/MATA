# Dependabot通常更新5件の統合検証

- 記録日: 2027-01-01
- 状態: [統合PR #366](https://github.com/Sakemotti/MATA/pull/366)で検証。最終CI・マージ結果はPRのチェックと完了コメントを参照
- ブランチ: `feature/dependabot-maintenance-2027-01-01`
- 統合元main: `d3bb1ea6b5fd5e7fe8a4876e4c3f859fd7ed1c45`

## 1. 対象と統合方法

| 元PR | 更新 | 主な確認範囲 |
| --- | --- | --- |
| [#364](https://github.com/Sakemotti/MATA/pull/364) | Gradle Wrapper 9.8.2 → 9.9.2 | 公式配布物、各ビルド、依存ロック |
| [#363](https://github.com/Sakemotti/MATA/pull/363) | KSP 2.3.12 → 2.3.14 | Room・Hiltのコード生成 |
| [#362](https://github.com/Sakemotti/MATA/pull/362) | CycloneDX 3.5.1 → 3.6.1 | SBOM・Release成果物の整合性 |
| [#357](https://github.com/Sakemotti/MATA/pull/357) | kotlinx.serialization 1.12.0 → 1.13.0 | JSON・バックアップ／復元・保存データ |
| [#361](https://github.com/Sakemotti/MATA/pull/361) | Compose BOM 2026.09.00 → 2026.11.01 | 画面操作、英語表示、カテゴリ・繰り返し選択 |

元PR5件のheadをmerge commitで包含する。共有するロックと検証情報を統合後の構成で整え、1本のPRで全CIを実行する。過去の失敗を成功へ書き換えたり、未検証で元PRをクローズしたりしない。最新mainへの追従、必須チェック、レビュー会話を確認してから通常マージし、元PRの状態も確認する。force push、自動マージ、保護回避、ブランチ削除は行わない。

## 2. 依存検証と互換性対応

初回の4件のCIは、新バージョンの依存ファイルに対する検証情報が未登録のため停止していた。標準Gradleタスクの`--write-locks --write-verification-metadata sha256`で生成し、その後は書き出しオプションなしの`strict`モードで再検証する。既存リポジトリと信頼ルールは維持する。全構成の生成完了時にKSP plugin classpathの`symbol-processing-api`が2.3.14へ、同classpathのKotlin stdlibが2.4.0へ更新されたロックも取り込む。アプリのruntime Kotlin・コンパイラの指定版を変更したものではない。

Gradle 9.9.2の配布ZIPの登録SHA-256とWrapper JARの実SHA-256は、Gradle公式配布サイトの値と一致した。生成済み検証情報では既存2,995 artifactのSHA-256集合と検証設定を変更していない。新規197 artifactは、ローカルファイルの登録SHA-256とGoogle Maven・Maven Central・Gradle Plugin Portalの公開チェックサムの双方に一致した。SHA-256の公開がないファイルは公開SHA-1で追加照合し、Gradleへ登録する値は引き続きSHA-256とする。AARのローカル名と公開名が異なる場合は検証済みmoduleメタデータの対応を使用した。全構成の生成完了後にも追加差分を再照合する。

Composeの更新でMaterial 3が1.5.0となり、`ExposedDropdownMenu`がscopeのメンバーから拡張関数へ変わったため、TODO編集画面の2か所がコンパイルエラーとなった。公式の移行案内に従ってimportを追加した。仕様変更、代替メニューへの置き換え、アサーションの削除は行わない。

既存のカテゴリ選択試験に加え、`dependencyUpgrade_numberDropdownsKeepRecurrenceSelectionsWorking`で週数、週の必要回数、毎月の指定日、月の必要回数を実際のメニュー操作で変更し、ViewModelへ反映されることを検証する。

## 3. ローカル検証実績（PR作成時点）

- 単体試験: 259件、失敗・エラー・スキップ0件。
- 静的検証8件（翻訳、法務サイト、掲載原稿、試験割当・結果・自動証跡、アーキテクチャ、外部データ契約）: 成功。
- リリースツール試験: 2ファイル・11サブテスト成功。
- Debug／ReleaseのLint: エラー0件。各54警告・3ヒントで、非推奨API等の警告は合格へ読み替えず保持する。
- API 34 Android試験: 数値選択の追加試験、カテゴリ選択・作成復帰3件、英語編集画面・言語切替2件の合計6件成功。ビルド済みAPKを読み取り専用AVDへインストールし、MataTestRunnerから実行した。
- 生成付きの全構成検証: 250タスク成功。Debugビルド・Android試験APK・Release AAB・性能測定用APK・Manifest・SBOM・成果物検査を含む。
- 生成後に検証メタデータを再照合し、既存2,995 artifactと設定の不変、新規197 artifactの公開チェックサム一致を再確認した。
- 書出しオプションなしのstrict再検証とPR CIは別工程として実行する。PR作成時点では実行中であり、最終結果をPRのチェックと完了コメントで記録する。

検証ビルドは署名資格情報を空値で上書きし、署名必須フラグを無効にした構成のみを使用する。公開用署名鍵の読出し、再署名、Google Playへのアップロードは行わない。保管済みversionCode 11のAABと過去の実機試験・配布記録は変更せず、今回の検証結果へ流用しない。配布する際は別途新しいversionCodeの候補を作成する。

生成したReleaseの5成果物は検査に合格し、`publishable=false`、署名方法`none`、証明書0件である。SBOMは233 runtime componentを含む。mainとのruntimeロック差分で新規のモジュールはMaterial 3のripple 2件で、その他はCompose・Emoji2・Graphics Path・Serializationの版更新だった。広告・同意SDKの版と呼出しは変更していない。保管済み11と生成Manifestの権限集合は同じ10件で、保管AABのSHA-256は`3D2F763F6A33A87F3910835A0FB86764E1208A1970EBBA88BCFB89737D9F55EE`のまま一致した。

## 4. 公式資料

- [Gradle 9.9.2](https://docs.gradle.org/9.9.2/release-notes.html)
- [KSP 2.3.14](https://github.com/google/ksp/releases/tag/2.3.14)
- [CycloneDX 3.6.1](https://github.com/CycloneDX/cyclonedx-gradle-plugin/releases/tag/cyclonedx-gradle-plugin-3.6.1)
- [kotlinx.serialization 1.13.0](https://github.com/Kotlin/kotlinx.serialization/releases/tag/v1.13.0)
- [Material 3のAPI変更](https://developer.android.com/jetpack/androidx/releases/compose-material3)
