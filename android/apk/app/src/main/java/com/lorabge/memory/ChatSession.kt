package com.lorabge.memory

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.lifecycle.AndroidViewModel

/** ViewModel lifetime matches an in-memory editing session, including Activity recreation. */
internal class ChatSession(application: Application) : AndroidViewModel(application) {
    val client by lazy { LlmClient(application) }

    private var initialized = false
    private val drafts = mutableStateMapOf<String?, String>()

    var selectedId by mutableStateOf<String?>(null)
        private set
    var activeGeneration by mutableStateOf<ChatGeneration?>(null)
        private set
    var completedGenerations by mutableIntStateOf(0)
        private set

    fun initialize(store: MemoryStore) {
        if (!initialized) {
            selectedId = store.listConversations().firstOrNull()?.id
            initialized = true
        }
    }

    // Clearing downloaded models exits chat for setup; do not resurrect old unsent text after setup.
    fun resetComposer() {
        drafts.clear()
        selectedId = null
        initialized = false
    }

    fun select(id: String) {
        selectedId = id
    }

    fun draft(id: String?): String = drafts[id].orEmpty()

    // Ignore a late edit from an input connection that belongs to another chat.
    fun editDraft(id: String?, text: String) {
        if (id != selectedId) return
        if (text.isEmpty()) drafts.remove(id) else drafts[id] = text
    }

    fun beginGeneration(id: String): ChatGeneration {
        check(activeGeneration == null)
        return ChatGeneration(id).also { activeGeneration = it }
    }

    // The reply is on disk before this runs. Clear the live bubble and invalidate the chat list together.
    fun finishGeneration(generation: ChatGeneration) {
        Snapshot.withMutableSnapshot {
            if (activeGeneration === generation) {
                activeGeneration = null
                completedGenerations++
            }
        }
    }
}

internal class ChatGeneration(val conversationId: String) {
    var streaming by mutableStateOf("")
        private set

    fun update(text: String) {
        streaming = text
    }
}
