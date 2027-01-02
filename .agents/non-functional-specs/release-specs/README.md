# リリース・配布運用仕様

- 文書状態: 確定
- 最終更新日: 2027-01-02
- 関連仕様: [アプリ全体仕様](../../app-spec.md)、[開発ガイドライン](../../development-guidelines.md)、[総合動作確認項目書](../../test-specs/README.md)、[収益化仕様](../../functional-specs/monetization-specs/README.md)、[セキュリティ・プライバシー仕様](../security-privacy-specs/README.md)、[法的文書仕様](../legal-specs/README.md)、[ログ・診断・品質監視仕様](../observability-specs/README.md)

## 1. 目的

MATAのビルド識別、署名、テストトラック、Google Play掲載、法的文書、段階公開、監視、停止および保守を再現可能な手順として定義する。

## 2. 文書構成

| 文書 | 内容 |
| --- | --- |
| [バージョン・ビルド・署名仕様](versioning-build-and-signing.md) | versionName、versionCode、AAB、署名、成果物 |
| [Google Play掲載・公開仕様](play-listing-and-rollout.md) | 対象地域、掲載情報、トラック、段階公開、法的URL |
| [Google Play Console申請シート](play-console-submission.md) | App content、権限、対象ユーザー、入力値、公開ブロッカー |
| [Google Playストア掲載文・画像仕様](store-listing-copy-and-assets.md) | 確定掲載文、リリースノート、画像寸法、撮影構成 |
| [Google Play Data safety申告](data-safety-declaration.md) | 収集・共有データ、目的、削除、最終検証 |
| [リリースチェックリスト](release-checklist.md) | 準備、検証、公開、監視、停止、Hotfix |
| [Release事前検査仕様](release-preflight.md) | 設定、法的文書、ストア成果物、AABと証跡の統合検査 |
| [更新候補1.1.0 (12)の生成結果](../../test-specs/release-candidate-1.1.0-12.md) | 署名済みAAB・mapping・SBOM・検査結果の固定、公開版11との差分、未実施の更新・配布後確認 |
| [初回リリース進行記録](initial-release-status.md) | Closed testing公開版`1.0.0 (11)`と旧版の生成・保管、Console、OWNER確認、原報告者再確認と保留事項 |
| [versionCode 6 リリースブロッカー監査票](version-6-blocker-audit.md) | Issue・PR、CI、秘密情報、GitHubセキュリティ機能および外部Consoleの候補生成前監査 |
| [Production access申請回答・実施票](production-access-application-draft.md) | Closed testing、対象ユーザー、本番準備状況の提出用回答と申請・審査記録 |
| [本番候補1.0.0 (11)の確定・昇格確認](../../test-specs/production-candidate-1.0.0-11.md) | 既登録AABの固定、Release差分・ハッシュ再照合、未合格ゲートと残確認 |
| [本番候補11の外部最終確認票](../../test-specs/production-console-final-check-1.0.0-11.md) | Console・AdMobのUSER回答、公開Web検査、画像反映・成果物別保管の完了と一般公開後への引き継ぎ |
| [Dependabot通常更新5件の統合検証](../../test-specs/dependabot-maintenance-2026-11-01.md) | 次回開発向けmainへの依存更新・全CI成功・元5件のMERGED確認。本番候補11は変更しない |
| [Dependabot更新2件の統合検証（11月4日）](../../test-specs/dependabot-maintenance-2026-11-04.md) | AGP 9.5.0・DataStore 1.3.0、IDE互換性、チェックサム・ロック更新と公開版11との境界 |
| [Dependabot通常更新3件の確認（11月10日）](../../test-specs/dependabot-maintenance-2026-11-10.md) | AGP 9.5.1・UI Automator 2.4.1の統合検証、KSP 2.3.13の公式回帰による保留と公開版11との境界 |
| [初回Production公開実行票](initial-production-runbook.md) | 既登録versionCode 11のProduction登録、初回公開固有の制約、監視および重大問題対応 |
| [公開後監視・不具合確認記録](../../test-specs/production-monitoring-1.0.0-11.md) | 日ごとの監視回答、公開後のカテゴリ並べ替え不具合の再現・ローカル修正・USER動作確認と未配布の追跡 |

## 3. 基本方針

1. Google Playを唯一の一般配布経路とし、ReleaseはAndroid App Bundleで公開する。
2. `com.mochisofts.mata`、署名系統、バックアップ互換性を公開後に変更しない。
3. 同じソースコミットから、CIで検証した成果物をそのまま昇格させる。
4. テストを通していないローカルビルドを本番へアップロードしない。
5. データ移行、通知、広告同意、プライバシーに重大な未解決事項がある場合は公開しない。
6. 初回公開前は内部・クローズドテストで検証し、更新は段階公開する。
7. 公開後に問題があればロールアウトを停止し、versionCodeを上げた修正版を公開する。既存版へダウングレードしない。

### 3.1 候補の呼称

- `Closed testing候補`: Closed testingへ配布するため、署名とRelease事前検査に合格した成果物。本番公開の承認を意味しない。
- `本番公開候補`: Closed testing完了後にProduction向けとして改めて固定し、全公開ゲートの対象とする成果物。
- 初回公開ではversionCode `5`をClosed testing検証版、versionCode `6`を本番公開候補として扱い、versionCode `5`をProductionへ昇格しない。
- versionCode `6`はClosed testing要件達成後にクリーンなmainから生成し、実績を[本番公開候補生成計画](../../test-specs/production-release-candidate-1.0.0-6-plan.md)へ引き継ぐ。
- 上記のversionCode `5`・`6`は当初の計画である。versionCode `6`は未配布のまま、追加フィードバック対応によりversionCode `7`・`8`をClosed testingへ公開した。Production候補の確定は追加テストとProduction accessの承認状況を踏まえて別途行う。
- versionCode `9`は2026-10-14に生成・署名・検証・保管・公開したClosed testing版である。既存警告のみ、OWNERの8→9更新とデータ保持、原報告者本人のGalaxy S26／Android 16での改善再確認とOWNER回帰6件をUSER確認済み。[候補生成結果](../../test-specs/release-candidate-1.0.0-9.md)と[登録・更新確認手順](../../test-specs/closed-testing-release-1.0.0-9.md)に実績を記録し、追加テストの要件達成とProduction向けゲートの判定は別途行う。

- versionCode `10`は2026-10-19に未完了TODO一覧・詳細画面等のレイアウト改善を含む署名済み候補を生成・検証・保管した。同日にUSERからアップロード済み・既知の警告のみ（CT-024）、続いて公開済み（CT-025）・データ保持とOWNER回帰確認は問題なし（CT-026）と報告された。2026-10-25にはR3-T11（原報告者本人）が1.0.0-10で追加機能を再確認して問題なしとUSER報告（CT10-11・CT-027）。端末・Androidは不明、正確なConsole状態文言・公開日時・操作別所見は未記録である。[候補生成結果](../../test-specs/release-candidate-1.0.0-10.md)と[登録・更新確認手順](../../test-specs/closed-testing-release-1.0.0-10.md)で追跡し、本番向けGitHubゲートの生成時の未合格は書き換えず、Production向け判定は別途行う。

- versionCode `11`は2026-10-26に広告とシステムナビゲーションの重なり修正を含む署名済みClosed testing候補を生成・検証・保管した。2026-10-27にUSERから現在のClosed testingへアップロード・公開済み、警告は既存のもののみと報告された（CT-028）。実際の公開日時・正確なConsole状態文言と警告の文言・件数は未記録。[候補生成結果](../../test-specs/release-candidate-1.0.0-11.md)と[登録・更新確認手順](../../test-specs/closed-testing-release-1.0.0-11.md)で追跡する。2026-10-29に10→11のデータ保持・OWNER回帰はOKと報告（CT-029）、原報告者R3-T16の再確認は回答待ち。本番向けGitHubゲートの生成時の未合格は歴史証跡として維持する。

- 2026-10-31にUSERがProduction access承認を報告し、現在の最新を本番候補とすることを了承した。本番候補は既登録の`1.0.0 (11)`であり、同じAABを再ビルドせず昇格させる。最新mainからRelease入力の変更がないことと保管物・署名を再照合した。未解決Dependabot PR5件によるGitHubゲート未合格と外部最終確認は残り、本番リリース自体の審査・一般公開は未実施。[候補確定記録](../../test-specs/production-candidate-1.0.0-11.md)、[申請承認記録](production-access-application-draft.md#11-第3回申請2回目の再申請の承認記録)と[残りゲート](initial-release-status.md#7-本番公開前後の残りゲート)を正とする。

2026-11-01にDependabot通常更新5件を統合PR #332で検証・通常マージし、元PRがすべて`MERGED`になったことを確認した。上記の選定時の未合格状態は過去の記録として保持する。最新mainの依存構成と保管済み本番候補11を区別し、今回の更新を配布する場合は12以上の別候補・差分回帰を必要とする。依存更新の完了をProductionへの送信・公開完了と扱わない。

同日の外部最終確認で、R3-T16の再確認待ちはUSER判断で公開保留を解除した。Console主要項目と画像以外の掲載情報は問題なしとのUSER回答、公開Web・正本同期・保管AABの再照合は合格。最新画像14枚への差し替えは未完了、Pre-launch reportは表示なし。AdMobは新規警告・配信制限なし、UMP公開済みとの回答で、ストア連携・個別の準備状況等は一般公開後へ引き継ぐ。過去の「回答待ち」は当時の記録として保持し、現在の残確認は外部最終確認票と初回Production公開実行票を正とする。

その後同日に、USERから最新画像のConsole反映と候補ZIPの安全な別保管の完了報告を受領し、続いてversionCode 11の新規インストール環境での主要確認も問題なしと回答を受領した（CT-030）。審査送信・一般公開とは分けて記録し、レポート未確認の評価と人的承認は公開実行票で追跡する。

2026-11-02にUSERが初回Production公開を報告した。公開日時は2026-11-02 15:39（日本時間）、versionCode 11、新しい警告なし。保管物の識別・ハッシュを再照合し、公開版11の生成元`13af30baeec2c78de4661beda98535877585029c`へ注釈付き`v1.0.0`を作成・pushした。非テスター経路は当初環境未確保だったが、その後同日にベータ版を削除し別Googleアカウントでインストールまで確認できたとUSER報告を受領した。さらにカテゴリ作成、TODO作成、ウィジェット配置、完了操作、バックアップ、リストアを確認したと報告があり、操作実施から起動も確認済みとした。続いて、別項目のAdMob・実広告・監視を除く公開版確認の残項目もOKと回答を受領した。版表示、通知・ウィジェット操作等、法的リンク・連絡先と掲載画像の照合は問題なし。AdMob連携・実広告確認・公開後監視は未完了であり、現在の残作業は公開実行票と進行記録第7節を正とする。未報告の実施時刻・画面画像・詳細所見や、別項目のAdMob・実広告・監視結果を補完しない。

2026-11-04にUSERから、ストアURLがAdMobに反映され、審査送信まで行ったとの報告を受領した。ストア連携・審査送信は完了として記録し、11月2日時点の未完了状態は当時の記録として保持する。実際の連携・送信日時と個別の状態文言は未記録。この報告時点では審査結果・app-ads.txt・実広告等は未確認であり、送信完了から承認や広告配信完了を補完していない。後続の確認結果は下記と公開実行票第7.3節を正とする。公開済みAAB、署名、広告ID、法的文書と保管済み証跡は変更していない。

同日の後続監視では、クラッシュ・ANR各0件、新しいPlay警告・外部の不具合報告なしとUSER回答を受領した。一方、OWNER自身がPixel 9a／Android 16でカテゴリ並べ替え不能を報告し、実タッチ試験でも再現した。ローカル修正・自動検証は成功し、その後USERから修正の動作確認完了報告とPR・CI確認・マージへの進行了承を受領した。修正版配布は未実施で、公開版11は修正済みとは扱わない。公開時の確認結果は当時の記録として維持し、AdMob・監視の未確認事項を合格で補完しない。詳細は[公開後監視記録](../../test-specs/production-monitoring-1.0.0-11.md)を参照する。

同日の後続回答で、USERがAdMob審査通過と実広告表示を報告した。app-ads.txtは緑色で「ファイルが見つかり、確認されました」、クロール先`mochisofts.com/app-ads.txt`、前回のクロール「1時間前」と回答し、ポリシーセンターに新しい警告・広告配信制限なしも確認した。回答が揃ってから文書へまとめて反映し、これらの確認待ちは解消した。相対日時を正確な日時へ換算せず、未報告のスモーク条件、修正版配布や72時間／7日後の監視完了を補完しない。詳細は[監視記録第3節](../../test-specs/production-monitoring-1.0.0-11.md#3-2026-11-04のadmob後続確認)を参照する。

2026-11-05 17:48（日本時間）に72時間後の監視結果をUSERから受領した。クラッシュ・ANR各0件、新しいPlay警告・レビュー／問い合わせの不具合報告なし、AdMobの準備状況・app-ads.txt・警告は「完了」、普段の利用で気付いた問題は特になしで、報告範囲で問題なしとする。7日後の監視は2026-11-09 15:39以降にOWNERが実施予定。カテゴリ並べ替え修正版の配布や未報告の条件の合格とは分け、詳細は[監視記録第4節](../../test-specs/production-monitoring-1.0.0-11.md#4-2026-11-05の72時間後監視)を参照する。

2026-11-10に7日後の監視結果をUSERから受領した（確認時刻未記録）。クラッシュ・ANR各0件、新しいPlay警告・レビュー／問い合わせの不具合報告なし、AdMobの準備状況・app-ads.txt・警告は「完了」、普段の利用で気付いた問題は特になしで、報告範囲で問題なしとする。予定日の11月9日の実施や未報告条件の合格へ読み替えない。以後の通常監視、カテゴリ並べ替え修正版の配布・更新確認と依存関係保守は別に扱い、詳細は[監視記録第5節](../../test-specs/production-monitoring-1.0.0-11.md#5-2026-11-10の7日後監視)を参照する。

## 4. 固定する公開値

| 項目 | 値 |
| --- | --- |
| アプリ名 | MATA |
| Application ID | `com.mochisofts.mata` |
| 主言語 | 日本語（`ja-JP`） |
| 初期配布地域 | 日本 |
| Google Playカテゴリ | 仕事効率化 |
| 価格 | 無料 |
| アプリ内商品 | なし |
| プライバシーポリシー | `https://mochisofts.com/mata/privacy` |
| 利用規約 | `https://mochisofts.com/mata/terms` |
| 外部送信に関する公表 | `https://mochisofts.com/mata/external-transmission` |
| デベロッパーWebサイト | `https://mochisofts.com/` |
| app-ads.txt | `https://mochisofts.com/app-ads.txt` |
| アプリ提供者 | Mochisofts（個人運営） |
| Play掲載・法的文書用連絡先 | `com.mochisofts@gmail.com` |
| Web公開方式 | GitHub Pagesによる認証不要の静的サイト |

連絡先とWebサイトはGoogle Play掲載および法的文書に使用する。設定画面には既存仕様どおり「開発者Webサイト」「お問い合わせ」の行を追加しない。

GitHub Pages用の公開リポジトリ、DNS、カスタムドメインおよびHTTPSは設定済みである。本リポジトリの`legal-site`を正本とし、変更を`main`へマージした後にユーザーが公開リポジトリへコピーする。設定画面から公開中のプライバシーポリシーと利用規約を開けることを確認済みとする。

## 5. 公式資料

- [Prepare and roll out a release](https://support.google.com/googleplay/android-developer/answer/9859348)
- [Release app updates with staged rollouts](https://support.google.com/googleplay/android-developer/answer/6346149)
- [Use a pre-launch report](https://support.google.com/googleplay/android-developer/answer/9842757)
- [Google Play Data safety](https://support.google.com/googleplay/android-developer/answer/10787469)
- [Play App Signing](https://support.google.com/googleplay/android-developer/answer/9842756)
