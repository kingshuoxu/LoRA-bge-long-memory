package com.lorabge.memory

import androidx.test.core.app.ActivityScenario
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.File
import kotlin.math.roundToInt

/** UI + on-disk assertions for the installed app; the slow response is an existing test fixture. */
class ChatSessionTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context = instrumentation.targetContext
    private val device = UiDevice.getInstance(instrumentation)
    private val store = MemoryStore(File(context.filesDir, "memory"))
    private val baseline = InstrumentationRegistry.getArguments().getString("chatSessionMode") == "baseline"

    @Before
    fun seed() {
        store.conversationsDir.deleteRecursively()
        store.ensure()
        File(context.filesDir, "setup").mkdirs()
        File(context.filesDir, "setup/e2e").writeText("1")
        File(context.filesDir, "setup/e2e-draft.txt").delete()
        saveChat("chat-a", "Session Alpha", "2026-01-02T00:00:00Z")
        saveChat("chat-b", "Session Beta", "2026-01-01T00:00:00Z")
    }

    @Test(timeout = 90_000)
    fun unsentDraftBelongsToItsOwnChat() {
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTitle("Session Alpha")
            fill("unsent alpha")
            find("newChat").click()
            waitDraft(if (baseline) "unsent alpha" else "")
            openChat("Session Beta")
            waitDraft(if (baseline) "unsent alpha" else "")
            fill("unsent beta")
            openChat("Session Alpha")
            waitDraft(if (baseline) "unsent beta" else "unsent alpha")
            openChat("Session Beta")
            waitDraft("unsent beta")
            assertEquals(listOf("earlier reply"), store.loadConversation("chat-a")?.messages?.map { it.content })
            assertEquals(emptyList<ChatMessage>(), store.loadConversation("chat-b")?.messages)
        }
    }

    @Test(timeout = 90_000)
    fun activityRecreationRetainsSelectionAndBothDrafts() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            waitTitle("Session Alpha")
            fill("unsent alpha")
            openChat("Session Beta")
            fill("unsent beta")
            scenario.recreate()
            // Beta is deliberately older than Alpha, so falling back to the newest is detected.
            waitTitle(if (baseline) "Session Alpha" else "Session Beta")
            waitDraft(if (baseline) "" else "unsent beta")
            if (!baseline) {
                openChat("Session Alpha")
                waitDraft("unsent alpha")
            }
        }
    }

    @Test(timeout = 90_000)
    fun backgroundGenerationStaysInTheOriginChatAndDisablesSend() {
        ActivityScenario.launch(MainActivity::class.java).use {
            waitTitle("Session Alpha")
            fill("__e2e_wait__")
            find("send").click()
            val typing = By.descStartsWith("typing-")
            check(device.wait(Until.hasObject(typing), 8_000)) { "slow-reply fixture never started" }
            openChat("Session Beta")
            fill("leave beta unsent")
            check(device.wait(Until.hasObject(By.desc("send").enabled(baseline)), 3_000)) {
                "Send did not expose the expected enabled state while Alpha was generating"
            }
            check(store.loadConversation("chat-a")?.messages?.map { it.role } == listOf("assistant", "user")) {
                "fixture completed before Beta was inspected"
            }
            assertEquals("the active typing bubble must stay in Alpha", baseline, device.hasObject(typing))
            // A disabled affordance is not enough; touching the surface must not post Beta's draft.
            find("send").click()
            assertEquals(emptyList<ChatMessage>(), store.loadConversation("chat-b")?.messages)
            assertFalse(device.hasObject(By.text("好")))
            if (!baseline) shot("beta-during-alpha.png")

            val end = android.os.SystemClock.elapsedRealtime() + 20_000L
            while (android.os.SystemClock.elapsedRealtime() < end &&
                store.loadConversation("chat-a")?.messages?.size != 3) {
                android.os.SystemClock.sleep(100)
            }
            assertEquals(listOf("earlier reply", "__e2e_wait__", "好"), store.loadConversation("chat-a")?.messages?.map { it.content })
            assertTrue("Beta should become sendable again", device.wait(Until.hasObject(By.desc("send").enabled(true)), 8_000))
            assertFalse(device.hasObject(By.text("好")))
            waitDraft("leave beta unsent")

            openChat("Session Alpha")
            check(device.wait(Until.hasObject(By.text("好")), 8_000)) { "Alpha did not show its reply" }
            waitDraft(if (baseline) "leave beta unsent" else "")
            if (!baseline) shot("alpha-completed.png")
        }
    }

    private fun saveChat(id: String, title: String, updated: String) {
        store.saveConversation(Conversation(id = id, title = title, created = updated, updated = updated, messages = if (id == "chat-a") listOf(ChatMessage("assistant", "earlier reply")) else emptyList()))
    }

    private fun fill(text: String) {
        find("composer").text = text
        waitDraft(text)
    }

    private fun waitDraft(text: String) {
        val deadline = android.os.SystemClock.elapsedRealtime() + 8_000
        while (android.os.SystemClock.elapsedRealtime() < deadline) {
            val value = runCatching { device.findObject(By.desc("composer"))?.text }.getOrNull()
            if (value != null && value == text) return
            if (text.isEmpty() && device.hasObject(By.desc("composer")) && (value.isNullOrEmpty() || value == "发消息…")) return
            android.os.SystemClock.sleep(100)
        }
        assertEquals("composer mismatch", text, find("composer").text.orEmpty())
    }

    private fun openChat(title: String) {
        val labeled = if (baseline) null else device.wait(Until.findObject(By.desc("对话")), 8_000)
        if (!baseline) {
            (labeled ?: error("missing labeled conversation menu")).click()
        } else {
            // 0.1.34 has no accessibility label on the menu. Use its actual TopBar layout.
            val header = device.findObject(By.textStartsWith("Session ")) ?: find("newChat")
            device.click((27 * context.resources.displayMetrics.density).roundToInt(), header.visibleBounds.centerY())
        }
        val row = By.text(title).clickable(true)
        device.wait(Until.findObject(row), 8_000)?.click() ?: error("missing row for $title")
        // A drawer row and the final header share the title. Wait for the row to leave.
        check(device.wait(Until.gone(row), 8_000)) { "chat drawer did not close" }
        waitTitle(title)
    }

    private fun waitTitle(title: String): UiObject2 =
        device.wait(Until.findObject(By.text(title)), 8_000) ?: error("missing chat $title")

    private fun find(description: String): UiObject2 =
        device.wait(Until.findObject(By.desc(description)), 8_000) ?: error("missing $description")

    private fun shot(name: String) {
        val dir = File(context.filesDir, "chat-session-evidence").apply { mkdirs() }
        assertTrue("could not capture screenshot $name", device.takeScreenshot(File(dir, name)))
    }
}
