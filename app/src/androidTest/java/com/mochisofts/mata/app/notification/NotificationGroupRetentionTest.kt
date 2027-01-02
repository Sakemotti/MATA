package com.mochisofts.mata.app.notification

import android.Manifest
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Build
import android.os.ParcelFileDescriptor
import android.os.SystemClock
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.mochisofts.mata.R
import com.mochisofts.mata.data.local.ScheduledNotificationEntity
import com.mochisofts.mata.data.notification.NotificationChannels
import com.mochisofts.mata.domain.model.RecurrenceRule
import com.mochisofts.mata.domain.model.Todo
import java.time.LocalDate
import java.time.ZoneId
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Exercise real Android group cancellation, not a mock NotificationManager. */
@RunWith(AndroidJUnit4::class)
class NotificationGroupRetentionTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val manager = context.getSystemService(NotificationManager::class.java)
    private val presenter = NotificationPresenter(context)
    private val posted = mutableListOf<Pair<String, Int>>()

    @Before
    fun setUp() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val command = "pm grant ${context.packageName} ${Manifest.permission.POST_NOTIFICATIONS}"
            val output = InstrumentationRegistry.getInstrumentation().uiAutomation
                .executeShellCommand(command)
            ParcelFileDescriptor.AutoCloseInputStream(output).use { it.readBytes() }
            assertTrue(
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
                    PackageManager.PERMISSION_GRANTED,
            )
        }
        NotificationChannels.create(context)
        assertTrue("Test app notifications must be enabled", NotificationManagerCompat.from(context).areNotificationsEnabled())
        assertTrue("Run on a clean test app, without existing MATA reminders", individuals().isEmpty())
    }

    @After
    fun tearDown() {
        posted.forEach { (tag, id) -> manager.cancel(tag, id) }
        if (posted.isNotEmpty()) {
            awaitState("test reminders removed") { individuals().isEmpty() }
            manager.cancel(SUMMARY_TAG, SUMMARY_ID)
            awaitState("test summary removed") { summary() == null }
        }
    }

    @Test
    fun cancelingOneOfTwoKeepsTheOtherReminder() {
        show("first", 1)
        show("second", 2)
        assertState(setOf(1, 2), 2)

        presenter.cancel(todoId("first"), DATE, requestCode(1))
        awaitState("completed reminder removed") { individuals().none { it.id == requestCode(1) } }
        refreshSummary()

        assertState(setOf(2), 1)
        assertStableIndividuals(setOf(2))
    }

    @Test
    fun reconciliationKeepsOtherTodosAndOtherDatesWhileRemovingAllSameDayTimings() {
        show("first", 1)
        show("first", 2)
        show("first", 3, DATE.plusDays(1))
        show("second", 4)
        assertState(setOf(1, 2, 3, 4), 4)

        // Repository reconciliation is shared by in-app and widget completion/skip.
        presenter.dismissReminders(todoId("first"), setOf(DATE))
        awaitState("same-day timings removed") { individuals().none { it.id in setOf(requestCode(1), requestCode(2)) } }
        refreshSummary()
        assertState(setOf(3, 4), 2)

        presenter.dismissReminders(todoId("first"), setOf(DATE.plusDays(1)))
        awaitState("other date removed independently") { individuals().none { it.id == requestCode(3) } }
        refreshSummary()
        assertState(setOf(4), 1)
        assertStableIndividuals(setOf(4))
    }

    @Test
    fun dismissingOneTodoKeepsTheOtherTodoReminder() {
        show("first", 1)
        show("second", 2)
        assertState(setOf(1, 2), 2)

        presenter.dismissTodo(todoId("first"))
        awaitState("dismissed TODO removed") { individuals().none { it.id == requestCode(1) } }
        refreshSummary()

        assertState(setOf(2), 1)
        assertStableIndividuals(setOf(2))
    }

    @Test
    fun threeToTwoToOneToZeroUpdatesSummaryWithoutClearingUnrelatedReminders() {
        show("first", 1)
        show("second", 2)
        show("third", 3)
        assertState(setOf(1, 2, 3), 3)

        presenter.cancel(todoId("first"), DATE, requestCode(1))
        awaitState("first removed") { individuals().none { it.id == requestCode(1) } }
        refreshSummary()
        assertState(setOf(2, 3), 2)

        presenter.cancel(todoId("second"), DATE, requestCode(2))
        awaitState("second removed") { individuals().none { it.id == requestCode(2) } }
        repeat(3) { refreshSummary() }
        assertState(setOf(3), 1)
        assertStableIndividuals(setOf(3))

        presenter.cancel(todoId("third"), DATE, requestCode(3))
        awaitState("last removed") { individuals().isEmpty() }
        refreshSummary()
        assertState(emptySet(), null)
    }

    @Test
    fun firstSingleReminderDoesNotCreateAGroupSummary() {
        show("first", 1)
        refreshSummary()
        assertState(setOf(1), null)
        assertStableIndividuals(setOf(1))
    }

    @Test
    fun removingAllTimingsOfLastTodoAlsoRemovesSummary() {
        show("first", 1)
        show("first", 2)
        assertState(setOf(1, 2), 2)

        presenter.dismissReminders(todoId("first"), setOf(DATE))
        awaitState("all timings removed") { individuals().isEmpty() }
        refreshSummary()
        assertState(emptySet(), null)
    }

    @Test
    fun completingOneDateKeepsTheSameTodosOtherDate() {
        show("first", 1)
        show("first", 2, DATE.plusDays(1))
        assertState(setOf(1, 2), 2)

        presenter.dismissReminders(todoId("first"), setOf(DATE))
        awaitState("completed date removed") { individuals().none { it.id == requestCode(1) } }
        refreshSummary()

        assertState(setOf(2), 1)
        assertStableIndividuals(setOf(2))
    }

    @Test
    fun unreadableNotificationSnapshotDoesNotCancelSummaryOrOtherReminders() {
        show("first", 1)
        show("second", 2)
        assertState(setOf(1, 2), 2)
        val failingContext = FailingSnapshotContext(context)
        val failingPresenter = NotificationPresenter(failingContext)
        failingContext.failSnapshot = true

        failingPresenter.refreshGroupSummary()
        failingPresenter.dismissReminders(todoId("first"), setOf(DATE))
        failingPresenter.dismissTodo(todoId("first"))

        assertState(setOf(1, 2), 2)
        assertStableIndividuals(setOf(1, 2))
    }

    private fun show(name: String, number: Int, date: LocalDate = DATE) {
        val todo = Todo(
            id = todoId(name), title = "Group regression $name", description = "", categoryId = null,
            startDate = date, endDate = null, recurrenceRule = RecurrenceRule.daily(),
            dueMinutes = 13 * 60, definitionRevision = 1, archivedAt = null, createdAt = 0,
        )
        val now = date.atTime(12, 0).atZone(ZoneId.of("Asia/Tokyo"))
        val scheduled = ScheduledNotificationEntity(
            candidateKey = "issue367-$number", todoId = todo.id, notificationSettingId = "setting-$number",
            logicalDate = date.toString(), definitionRevision = 1, triggerAt = 0,
            requestCode = requestCode(number), schedulingMode = "exact", state = "delivered",
            failureCode = null, createdAt = 0, updatedAt = 0,
        )
        posted += reminderNotificationTag(todo.id, date) to scheduled.requestCode
        presenter.showTodo(scheduled, todo, null, null, date, now.plusHours(1), now, false, null)
        awaitState("reminder $number posted") { individuals().any { it.id == requestCode(number) } }
        refreshSummary()
    }

    private fun refreshSummary() {
        // Android 11 rate-limits rapid notification updates. Respect it instead of
        // letting synthetic test bursts drop the summary update under assertion.
        SystemClock.sleep(1_100)
        presenter.refreshGroupSummary()
    }

    private fun assertState(numbers: Set<Int>, summaryCount: Int?) {
        val expectedIds = numbers.mapTo(mutableSetOf(), ::requestCode)
        val expectedText = summaryCount?.let {
            context.resources.getQuantityString(R.plurals.notification_group_count, it, it)
        }
        awaitState("ids=$expectedIds, summaryCount=$summaryCount") {
            individuals().mapTo(mutableSetOf()) { it.id } == expectedIds &&
                if (summaryCount == null) summary() == null else
                    summary()?.notification?.let {
                        it.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString() == expectedText &&
                            it.flags and Notification.FLAG_ONLY_ALERT_ONCE != 0
                    } == true
        }
    }

    private fun assertStableIndividuals(numbers: Set<Int>) {
        val expectedIds = numbers.mapTo(mutableSetOf(), ::requestCode)
        val until = SystemClock.elapsedRealtime() + 750
        while (SystemClock.elapsedRealtime() < until) {
            assertTrue("Unrelated reminder disappeared: ${snapshot()}", individuals().mapTo(mutableSetOf()) { it.id } == expectedIds)
            SystemClock.sleep(50)
        }
    }

    private fun awaitState(description: String, condition: () -> Boolean) {
        val until = SystemClock.elapsedRealtime() + 6_000
        while (SystemClock.elapsedRealtime() < until) {
            if (condition()) return
            SystemClock.sleep(50)
        }
        assertTrue("Timed out: $description; ${snapshot()}", condition())
    }

    private fun individuals() = manager.activeNotifications.filter { isMataIndividualNotificationTag(it.tag) }
    private fun summary(): StatusBarNotification? = manager.activeNotifications
        .firstOrNull { it.tag == SUMMARY_TAG && it.id == SUMMARY_ID }
    private fun snapshot() = manager.activeNotifications.map {
        "${it.tag}:${it.id}:text=${it.notification.extras.getCharSequence(Notification.EXTRA_TEXT)}:flags=${it.notification.flags}"
    }
    private fun todoId(name: String) = "issue367-$name"
    private fun requestCode(number: Int) = 36_700 + number

    private class FailingSnapshotContext(base: Context) : ContextWrapper(base) {
        var failSnapshot = false

        override fun getSystemService(name: String): Any? {
            if (failSnapshot && name == Context.NOTIFICATION_SERVICE) {
                throw IllegalStateException("Injected notification snapshot lookup failure")
            }
            return super.getSystemService(name)
        }
    }

    private companion object {
        val DATE: LocalDate = LocalDate.of(2027, 1, 1)
        const val SUMMARY_TAG = "mata_summary"
        const val SUMMARY_ID = 9_001
    }
}
