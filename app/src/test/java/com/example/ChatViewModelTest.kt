package com.example

import androidx.compose.ui.graphics.Color
import com.example.model.AppScreen
import com.example.model.AttachmentOption
import com.example.model.MessageSender
import com.example.model.MessageType
import com.example.viewmodel.ChatViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatViewModelTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `search filters threads by Indonesian contact name`() {
        val vm = ChatViewModel(repository = null, currentUserId = "test_uid")
        assertEquals(5, vm.uiState.value.filteredThreads.size)

        vm.updateSearchQuery("Sinta")
        val filtered = vm.uiState.value.filteredThreads
        assertEquals(1, filtered.size)
        assertEquals("Sinta Maharani", filtered.first().contact.name)
    }

    @Test
    fun `opening conversation clears unread count and navigating back returns to list`() {
        val vm = ChatViewModel(repository = null, currentUserId = "test_uid")
        assertTrue(vm.uiState.value.findThread("demo_raka")!!.unreadCount > 0)

        vm.openConversation("demo_raka")
        assertEquals(AppScreen.Conversation("demo_raka"), vm.uiState.value.currentScreen)
        assertEquals(0, vm.uiState.value.findThread("demo_raka")!!.unreadCount)

        vm.navigateBack()
        assertEquals(AppScreen.ChatList, vm.uiState.value.currentScreen)
    }

    @Test
    fun `sending message triggers 1 second contextual auto reply`() = runTest(testDispatcher) {
        val vm = ChatViewModel(repository = null, currentUserId = "test_uid")
        vm.openConversation("demo_raka")
        val initialCount = vm.uiState.value.findThread("demo_raka")!!.messages.size

        vm.updateMessageInput("Halo Raka, yuk ngopi!")
        vm.sendTextMessage("demo_raka")

        val afterSend = vm.uiState.value.findThread("demo_raka")!!
        assertEquals(initialCount + 1, afterSend.messages.size)
        assertEquals(MessageSender.ME, afterSend.messages.last().sender)
        assertEquals("", vm.uiState.value.messageInput)

        advanceTimeBy(1100L)
        runCurrent()

        val afterReply = vm.uiState.value.findThread("demo_raka")!!
        assertEquals(initialCount + 2, afterReply.messages.size)
        assertEquals(MessageSender.THEM, afterReply.messages.last().sender)
        assertFalse(afterReply.isTyping)
    }

    @Test
    fun `attachment menu sends sample document bubble`() = runTest(testDispatcher) {
        val vm = ChatViewModel(repository = null, currentUserId = "test_uid")
        vm.openConversation("demo_sinta")
        vm.sendAttachment("demo_sinta", AttachmentOption.DOKUMEN)

        val last = vm.uiState.value.findThread("demo_sinta")!!.messages.last()
        assertEquals(MessageType.DOCUMENT, last.type)
        assertEquals(MessageSender.ME, last.sender)
    }

    @Test
    fun `voice playback toggles and advances timer`() = runTest(testDispatcher) {
        val vm = ChatViewModel(repository = null, currentUserId = "test_uid")
        vm.toggleVoicePlayback("r5", 42)
        assertTrue(vm.uiState.value.voicePlayback.isPlaying)
        assertEquals(0, vm.uiState.value.voicePlayback.elapsedSec)

        advanceTimeBy(3100L)
        runCurrent()
        assertEquals(3, vm.uiState.value.voicePlayback.elapsedSec)

        vm.toggleVoicePlayback("r5", 42)
        assertFalse(vm.uiState.value.voicePlayback.isPlaying)
    }

    @Test
    fun `createGroup creates a group thread and opens conversation`() {
        val vm = ChatViewModel(repository = null, currentUserId = "test_uid")
        vm.createGroup("Tim Liburan Bromo", listOf("raka", "sinta"))

        val current = vm.uiState.value.currentScreen
        assertTrue(current is AppScreen.Conversation)
        val groupThread = vm.uiState.value.findThread((current as AppScreen.Conversation).chatId)!!
        assertTrue(groupThread.isGroup)
        assertEquals("Tim Liburan Bromo", groupThread.contact.name)
    }

    @Test
    fun `reply reaction soft delete archive block and stories work end to end`() {
        val vm = ChatViewModel(repository = null, currentUserId = "test_uid")
        val msg = vm.uiState.value.findThread("demo_raka")!!.messages.first()

        vm.toggleReaction("demo_raka", msg, "🔥")
        assertEquals("🔥", vm.uiState.value.findThread("demo_raka")!!.messages.first().reactions["test_uid"])

        vm.startReply(msg)
        vm.updateMessageInput("Balasan terlampir")
        vm.sendTextMessage("demo_raka")
        val sentReply = vm.uiState.value.findThread("demo_raka")!!.messages.last()
        assertTrue(sentReply.replyPreview?.contains(msg.senderName) == true)

        vm.deleteMessage("demo_raka", sentReply)
        assertTrue(vm.uiState.value.findThread("demo_raka")!!.messages.last().isDeleted)

        vm.toggleArchiveChat("demo_budi")
        assertEquals(1, vm.uiState.value.archivedCount)

        vm.toggleBlockUser("andi")
        assertTrue(vm.uiState.value.blockedUids.contains("andi"))

        val initialStories = vm.uiState.value.stories.size
        vm.postTextStory("Selamat pagi Indonesia!", Color(0xFF005C4B))
        assertEquals(initialStories + 1, vm.uiState.value.stories.size)
    }
}
