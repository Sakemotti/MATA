# Issue #367 通知グループ保持の確認項目

- 記録日: 2027-01-01
- 最終更新日: 2027-01-02
- 対応Issue: [#367](https://github.com/Sakemotti/MATA/issues/367)
- ブランチ: `feature/notification-group-retention-367`
- 状態: ローカル検証・OWNER実機確認済み。PRのCI完了後に通常マージする。配布は別作業
- 元の報告: 口頭のみで、端末・Android・アプリ版・通知件数・操作入口は未確認

## 1. 調査と再現

個別通知の消去後、`NotificationPresenter.updateGroupSummary`は個別通知が1件以下になると要約を取り消していた。Androidはグループ要約の取消に伴い子通知も消去するため、2件から1件になったときに別TODOの通知まで失われる。[Android 14の実装](https://android.googlesource.com/platform/frameworks/base/+/refs/heads/android14-release/services/core/java/com/android/server/notification/NotificationManagerService.java#9738)を照合した。

修正前のAPI 34 AVDで、実通知2件を作成し1件を消去、要約を更新する試験を実行した。残すべきID `36702`が消え、取得された通知一覧が`[]`となって試験が失敗した。これは報告者の環境・操作を特定したものではなく、報告と整合するコード上の再現条件である。修正前のXMLはGit除外の`build/issue367-before-api34.xml`に保存した。

## 2. 修正方針

- 個別通知が0件になったときだけ要約を取り消す。
- 最初から1件だけなら要約を作らず、複数件から1件へ減った場合は既存要約を1件表示へ更新する。
- 要約の件数更新は`onlyAlertOnce`で再通知を要求しない。
- 通知一覧の取得失敗と0件を区別し、取得失敗時は一覧に基づく取消・要約更新を見送る。
- 完了・スキップのDB処理、通知の予定計算、requestCode、PendingIntent、チャンネル、権限、バックアップ形式は変更しない。

通知からの完了はRepository処理の後に`presenter.cancel`を呼ぶ。一覧・ウィジェットは共通Repositoryの完了後にSchedulerが`dismissReminders`を呼ぶ。今回は共通の表示済み通知消去・要約更新を実通知で確認し、各画面・Receiverからの一連の操作はOWNER実機確認と分けて扱う。

## 3. 自動確認

`app/src/androidTest/java/com/mochisofts/mata/app/notification/NotificationGroupRetentionTest.kt`でAndroidの実NotificationManagerを使用する。モックの通知件数だけでなく、残存する通知ID、要約の件数、遅れて別通知が消えないことを確認する。

| ID | ケース | 期待結果 |
| --- | --- | --- |
| I367-AUTO-01 | `cancelingOneOfTwoKeepsTheOtherReminder` | 2件のうち1件を取消し、再更新後も別TODOの1件と件数1の要約が残る |
| I367-AUTO-02 | `reconciliationKeepsOtherTodosAndOtherDatesWhileRemovingAllSameDayTimings` | 同一TODO・同一日の複数タイミングだけが消え、別日・別TODOは残る |
| I367-AUTO-03 | `dismissingOneTodoKeepsTheOtherTodoReminder` | TODO単位の削除・アーカイブ相当でも別TODOの通知は残る |
| I367-AUTO-04 | `threeToTwoToOneToZeroUpdatesSummaryWithoutClearingUnrelatedReminders` | 3→2→1→0件で残存通知と要約件数が正しく変化し、最後に要約も消える |
| I367-AUTO-05 | `firstSingleReminderDoesNotCreateAGroupSummary` | 最初の1件だけでは要約を新規作成せず、通知自体は維持する |
| I367-AUTO-06 | `removingAllTimingsOfLastTodoAlsoRemovesSummary` | 最後のTODOの全タイミングを消去すると、子通知・要約とも残らない |
| I367-AUTO-07 | `completingOneDateKeepsTheSameTodosOtherDate` | 同じTODOでも別の対象日の通知は消えない |
| I367-AUTO-08 | `unreadableNotificationSnapshotDoesNotCancelSummaryOrOtherReminders` | 通知一覧の取得失敗を注入しても個別通知・要約は消えない |

修正後のAPI 34／API 30で上記8件を実行し、単体試験・Lint・Debugビルドと静的整合性も確認する。今回の結果を、既存424件や公開版11の過去実績へ流用しない。

## 4. OWNER実機確認

今日の期限時刻を数分後にしたTODO A・Bへ期限時刻通知を設定し、2件の通知が表示されるまで待つ。各入口を試す際はA・Bを作り直すか、後の時刻の通知を設定する。消去済みの経過通知が自動再表示されることは期待しない。

1. 通知の「完了」でAを完了し、Bの通知が残ること。Bも完了したら全通知・要約が消えること。
2. アプリのTODO一覧でAを完了し、Bの通知が残ること。
3. ウィジェットからAを完了し、Bの通知が残ること。
4. アプリからAをスキップしても、Bの通知が残ること。
5. 通知3件から1件を完了した場合は、残る2件が維持されること。
6. 通知本体のタップまたは個別通知のスワイプ消去でも、別TODOの通知は残り、TODO状態が勝手に変わらないこと。

確認端末・Android・アプリ版・操作入口と結果を記録する。OWNER確認前に原報告者の改善確認済みや配布済みとは扱わない。

## 5. ローカル検証結果

2027-01-01に、Upload Key資格情報を空値で上書きした検証構成・依存検証`strict`モードで実施した。試験AVDは読み取り専用・画面なし・音声なしで起動し、実機やユーザーの音量・通知設定は変更していない。

| 検証 | 結果 |
| --- | --- |
| 修正前/API 34 | I367-AUTO-01に相当する1件が失敗。残すべき通知まで消え、通知一覧が空になることを再現 |
| 修正後/API 34（Android 14） | 最終版の実通知8件成功。失敗・エラー・スキップ0件 |
| 修正後/API 30（Android 11） | 実通知8件・通知スケジュール17件・通知言語2件の計27件成功。失敗・エラー・スキップ0件 |
| `testDebugUnitTest` | 259件成功。失敗・エラー・スキップ0件 |
| `lintDebug` | エラー0件、既存の54警告・3ヒント |
| `assembleDebug` | 成功 |
| 翻訳・仕様と試験割当／結果／証跡・法務サイト・掲載原稿・アーキテクチャ・外部データ契約 | 静的検証8件成功 |

最初のAPI 30実行は27件中1件で要約の期待件数と一致しなかったが、別TODOの通知自体は保持されていた。OSの通知投稿頻度制限による`Shedding`ログと、試験の初期要約表示待ち不足を確認したため、試験側で初期状態を待ち、明示的な要約更新の間隔を1.1秒空けた。アプリ本体の修正や検証条件・アサーションは弱めていない。最終API 30実行は全27件成功し、実通知回帰8件の投稿頻度制限ログは0件だった。

最終API 34確認ではAVD起動完了前のインストール失敗を合格に数えず、`sys.boot_completed=1`確認後に再実行し、結果XMLで8件すべての実行・合格を確認した。

修正後のXMLはGit除外の`build/issue367-after-api30.xml`と`build/issue367-after-api34.xml`へ保存した。確認用APKは`app/build/outputs/apk/debug/app-debug.apk`、SHA-256は`CCA45BEA077EDC98EA9159F3CC99561CD490C2965B0C2226B896E2E8A2205854`。このAPKを実機で確認後にコミット・PR作成とCIへ進める。公開済みアプリへ反映したものではない。

## 6. OWNER実機確認とPR

2027-01-02にOWNERから「動作確認問題なしです」との回答を受領した。確認端末・Android・アプリ版・項目別の実施詳細は未申告のため、過去の端末情報やAVDの結果を実機結果へ流用しない。元の口頭報告者本人による改善確認かどうかも未確認である。

コミット前に確認用APKのSHA-256が上記値と一致し、アプリ本体・試験の変更がローカル検証時のままであることを再照合した。確認済みの6ファイルをコミットし、PRでAPI 30全Android試験・Release・性能測定用APK・CodeQL等を検証してから通常マージする。最終CI・マージ結果は対応PRのチェックと完了コメントで記録する。公開アプリへの反映・versionCode更新・配布用AAB生成は、この実機確認やマージに含めない。
