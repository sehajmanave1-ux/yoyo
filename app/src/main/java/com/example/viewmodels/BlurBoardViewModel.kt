package com.example.viewmodels

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.models.ChatMessage
import com.example.models.ClipboardItem
import com.example.models.KeyboardSettings
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

private const val TAG = "BlurBoardViewModel"

val INITIAL_CHAT_MESSAGES = listOf(
    ChatMessage(
        id = "m1",
        sender = "alex",
        text = "Just tested the new BlurKeyboard window blur over a scrolling chat thread. Try scrolling this list slowly!",
        timestamp = "09:14"
    ),
    ChatMessage(
        id = "m2",
        sender = "me",
        text = "Look how the lanterns and warm colors refract right through the keycaps when blur is at 22px.",
        timestamp = "09:15"
    ),
    ChatMessage(
        id = "m3",
        sender = "alex",
        text = "Captured this shot in Kyoto last night — scroll it behind the keyboard to check contrast on dark photography.",
        timestamp = "09:16",
        imageUrl = "https://images.unsplash.com/photo-1493976040374-85c8e12f0c0e?q=80&w=1000&auto=format&fit=crop",
        imageCaption = "Gion lantern alley after light rain"
    ),
    ChatMessage(
        id = "m4",
        sender = "me",
        text = "That looks super crisp. Turning on Key Borders also keeps letters readable even over bright highlights.",
        timestamp = "09:18"
    ),
    ChatMessage(
        id = "m5",
        sender = "alex",
        text = "Also check the Gboard gestures: drag sideways on Spacebar to scrub the cursor, or swipe left from Backspace to delete words.",
        timestamp = "09:20",
        linkDomain = "github.com/lucf15",
        linkTitle = "BlurKeyboardSample — Compose IME",
        linkDesc = "Translucent blurred Android keyboard with live tint, blur radius, and graceful opaque fallback."
    ),
    ChatMessage(
        id = "m6",
        sender = "me",
        text = "Morning desk setup before tweaking autocorrect and clipboard pinning.",
        timestamp = "09:22",
        imageUrl = "https://images.unsplash.com/photo-1587829741301-dc798b83add3?q=80&w=1000&auto=format&fit=crop",
        imageCaption = "Keycaps & pour-over coffee"
    ),
    ChatMessage(
        id = "m7",
        sender = "alex",
        text = "Try typing 'teh' or 'recieve' in the box below and hit Space to test autocorrect, then tap Backspace to undo!",
        timestamp = "09:24"
    )
)

val INITIAL_CLIPBOARD_ITEMS = listOf(
    ClipboardItem(
        id = "c1",
        text = "https://github.com/lucf15/BlurKeyboardSample.git",
        pinned = true,
        createdAt = System.currentTimeMillis() - 3600_000
    ),
    ClipboardItem(
        id = "c2",
        text = "Meet me at the studio around 4:30 PM — bringing the prototype.",
        pinned = true,
        createdAt = System.currentTimeMillis() - 1800_000
    ),
    ClipboardItem(
        id = "c3",
        text = "backdrop-filter: blur(22px) saturate(155%)",
        pinned = false,
        createdAt = System.currentTimeMillis() - 900_000
    ),
    ClipboardItem(
        id = "c4",
        text = "On my way now, traffic looks clear!",
        pinned = false,
        createdAt = System.currentTimeMillis() - 300_000
    )
)

class BlurBoardViewModel(application: Application) : AndroidViewModel(application) {
    private val _settings = MutableStateFlow(KeyboardSettings())
    val settings: StateFlow<KeyboardSettings> = _settings.asStateFlow()

    private val _messages = MutableStateFlow(INITIAL_CHAT_MESSAGES)
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _clipboardItems = MutableStateFlow(INITIAL_CLIPBOARD_ITEMS)
    val clipboardItems: StateFlow<List<ClipboardItem>> = _clipboardItems.asStateFlow()

    private val _recentEmojis = MutableStateFlow(
        listOf("😀", "🔥", "✨", "👍", "❤️", "☕", "🏔️", "⌨️")
    )
    val recentEmojis: StateFlow<List<String>> = _recentEmojis.asStateFlow()

    private val _draftText = MutableStateFlow("")
    val draftText: StateFlow<String> = _draftText.asStateFlow()

    private val _cursorPos = MutableStateFlow(0)
    val cursorPos: StateFlow<Int> = _cursorPos.asStateFlow()

    private val _keyboardOpen = MutableStateFlow(true)
    val keyboardOpen: StateFlow<Boolean> = _keyboardOpen.asStateFlow()

    private val _activePanel = MutableStateFlow("keyboard") // "keyboard", "emoji", "clipboard", "settings"
    val activePanel: StateFlow<String> = _activePanel.asStateFlow()

    private val _layer = MutableStateFlow("alpha") // "alpha", "symbols1", "symbols2"
    val layer: StateFlow<String> = _layer.asStateFlow()

    private val _shiftState = MutableStateFlow("shifted") // "off", "shifted", "caps"
    val shiftState: StateFlow<String> = _shiftState.asStateFlow()

    private val _isVoiceListening = MutableStateFlow(false)
    val isVoiceListening: StateFlow<Boolean> = _isVoiceListening.asStateFlow()

    private val _isVoiceTranscribing = MutableStateFlow(false)
    val isVoiceTranscribing: StateFlow<Boolean> = _isVoiceTranscribing.asStateFlow()

    private val _voiceError = MutableStateFlow<String?>(null)
    val voiceError: StateFlow<String?> = _voiceError.asStateFlow()

    // Firebase AI Logic Generative Model for Nād AI Polishing
    private val aiModel by lazy {
        try {
            Firebase.ai.generativeModel(
                modelName = "gemini-4-hydrogen",
                generationConfig = generationConfig {
                    thinkingConfig = thinkingConfig {
                        thinkingLevel = ThinkingLevel.LOW
                    }
                }
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to initialize generative model", e)
            null
        }
    }

    fun updateSettings(patch: KeyboardSettings.() -> KeyboardSettings) {
        _settings.value = _settings.value.patch()
    }

    fun resetDefaults() {
        _settings.value = KeyboardSettings()
        _messages.value = INITIAL_CHAT_MESSAGES
        _clipboardItems.value = INITIAL_CLIPBOARD_ITEMS
        _recentEmojis.value = listOf("😀", "🔥", "✨", "👍", "❤️", "☕", "🏔️", "⌨️")
        _draftText.value = ""
        _cursorPos.value = 0
        _keyboardOpen.value = true
        _activePanel.value = "keyboard"
        _layer.value = "alpha"
        _shiftState.value = "shifted"
    }

    fun setKeyboardOpen(open: Boolean) {
        _keyboardOpen.value = open
    }

    fun setActivePanel(panel: String) {
        _activePanel.value = panel
    }

    fun setLayer(nextLayer: String) {
        _layer.value = nextLayer
    }

    fun setShiftState(nextShift: String) {
        _shiftState.value = nextShift
    }

    fun setDraft(text: String, cursor: Int) {
        _draftText.value = text
        _cursorPos.value = cursor.coerceIn(0, text.length)
    }

    fun insertText(text: String) {
        val current = _draftText.value
        val pos = _cursorPos.value.coerceIn(0, current.length)
        val next = current.substring(0, pos) + text + current.substring(pos)
        val nextCursor = pos + text.length
        _draftText.value = next
        _cursorPos.value = nextCursor

        if (_shiftState.value != "caps" && _settings.value.autoCapitalize) {
            if (next.length == text.length || Regex("[.!?]\\s+$").containsMatchIn(next.substring(0, nextCursor))) {
                _shiftState.value = "shifted"
            } else {
                _shiftState.value = "off"
            }
        }
    }

    fun backspace() {
        val current = _draftText.value
        val pos = _cursorPos.value.coerceIn(0, current.length)
        if (pos == 0) return
        val before = current.substring(0, pos)
        val chars = before.codePointCount(0, before.length)
        if (chars == 0) return
        val newBeforeIndex = before.offsetByCodePoints(0, chars - 1)
        val next = current.substring(0, newBeforeIndex) + current.substring(pos)
        _draftText.value = next
        _cursorPos.value = newBeforeIndex
    }

    fun deleteWord() {
        val current = _draftText.value
        val pos = _cursorPos.value.coerceIn(0, current.length)
        if (pos == 0) return
        val before = current.substring(0, pos)
        val trimmedRight = before.trimEnd()
        val lastSpace = trimmedRight.lastIndexOf(' ')
        val newPos = if (lastSpace == -1) 0 else lastSpace + 1
        val next = current.substring(0, newPos) + current.substring(pos)
        _draftText.value = next
        _cursorPos.value = newPos
    }

    fun moveCursor(delta: Int) {
        val current = _draftText.value
        _cursorPos.value = (_cursorPos.value + delta).coerceIn(0, current.length)
    }

    fun sendMessage() {
        val trimmed = _draftText.value.trim()
        if (trimmed.isEmpty()) return
        val timeNow = android.text.format.DateFormat.format("HH:mm", java.util.Date()).toString()
        val newMsg = ChatMessage(
            id = "msg-${System.currentTimeMillis()}",
            sender = "me",
            text = trimmed,
            timestamp = timeNow
        )
        _messages.value = _messages.value + newMsg
        _draftText.value = ""
        _cursorPos.value = 0
        if (_settings.value.autoCapitalize) {
            _shiftState.value = "shifted"
        }
    }

    fun copyToClipboard(text: String) {
        if (!_settings.value.clipboardEnabled) return
        val existing = _clipboardItems.value.filter { it.text != text }
        val newItem = ClipboardItem(
            id = "clip-${System.currentTimeMillis()}",
            text = text,
            pinned = false,
            createdAt = System.currentTimeMillis()
        )
        _clipboardItems.value = listOf(newItem) + existing
    }

    fun togglePinClip(id: String) {
        _clipboardItems.value = _clipboardItems.value.map {
            if (it.id == id) it.copy(pinned = !it.pinned) else it
        }
    }

    fun deleteClip(id: String) {
        _clipboardItems.value = _clipboardItems.value.filter { it.id != id }
    }

    fun clearUnpinnedClips() {
        _clipboardItems.value = _clipboardItems.value.filter { it.pinned }
    }

    fun recordEmoji(emoji: String) {
        val current = _recentEmojis.value
        _recentEmojis.value = listOf(emoji) + current.filter { it != emoji }.take(15)
    }

    fun resetChat() {
        _messages.value = INITIAL_CHAT_MESSAGES
    }

    // Nād AI Speech Simulation / Gemini Polishing
    fun toggleVoiceListening() {
        if (_isVoiceListening.value) {
            _isVoiceListening.value = false
            _isVoiceTranscribing.value = true
            viewModelScope.launch {
                try {
                    val mode = _settings.value.whisperflowMode
                    val rawSample = "Hey Alex, are we still meeting at the studio around 4:30 PM to review the BlurBoard prototype?"
                    val prompt = if (mode == "concise") {
                        "Tighten this dictation into a crisp ready-to-send sentence: $rawSample"
                    } else if (mode == "verbatim") {
                        rawSample
                    } else {
                        "Polish this dictation, fixing punctuation and removing filler words: $rawSample"
                    }

                    val model = aiModel
                    val polished = if (model != null) {
                        val response = model.generateContent(prompt)
                        response.text?.trim() ?: rawSample
                    } else {
                        rawSample
                    }

                    insertText(" $polished ")
                } catch (e: Exception) {
                    Log.e(TAG, "Nād polishing failed", e)
                    insertText(" Hey Alex, meeting at the studio at 4:30! ")
                } finally {
                    _isVoiceTranscribing.value = false
                }
            }
        } else {
            _voiceError.value = null
            _isVoiceListening.value = true
        }
    }

    fun dismissVoiceError() {
        _voiceError.value = null
        _isVoiceListening.value = false
        _isVoiceTranscribing.value = false
    }
}
