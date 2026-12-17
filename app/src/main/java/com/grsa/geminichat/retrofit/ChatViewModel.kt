package com.grsa.geminichat.retrofit

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import com.grsa.geminichat.BuildConfig

data class ChatMessage(
    val text: String,
    val fromUser: Boolean,
    val isError: Boolean = false
)

class ChatViewModel : ViewModel() {

    val messages = mutableStateListOf<ChatMessage>()
    var isLoading by mutableStateOf(false)
        private set

    // Sent with every request so Gemini remembers the conversation
    private val history = mutableListOf<Content>()

    @RequiresApi(Build.VERSION_CODES.VANILLA_ICE_CREAM)
    fun send(prompt: String) {
        val text = prompt.trim()
        if (text.isEmpty() || isLoading) return

        if (BuildConfig.GEMINI_API_KEY.isBlank()) {
            messages += ChatMessage(text, fromUser = true)
            messages += ChatMessage(
                "No API key found. Add GEMINI_API_KEY=... to local.properties and rebuild.",
                fromUser = false, isError = true
            )
            return
        }

        messages += ChatMessage(text, fromUser = true)
        history += Content("user", listOf(Part(text)))
        isLoading = true

        viewModelScope.launch {
            try {
                val response = GeminiClient.api.generateContent(
                    BuildConfig.GEMINI_MODEL,
                    GenerateRequest(history.toList())
                )
                val reply = response.candidates?.firstOrNull()
                    ?.content?.parts?.joinToString("") { it.text }

                if (reply.isNullOrBlank()) {
                    val reason = response.promptFeedback?.blockReason
                        ?: response.candidates?.firstOrNull()?.finishReason ?: "unknown"
                    history.removeLast()
                    messages += ChatMessage("No response (reason: $reason)", false, isError = true)
                } else {
                    history += Content("model", listOf(Part(reply)))
                    messages += ChatMessage(reply, fromUser = false)
                }
            } catch (e: HttpException) {
                history.removeLast()
                val body = e.response()?.errorBody()?.string()?.take(300)
                messages += ChatMessage("HTTP ${e.code()}: ${body ?: e.message()}", false, isError = true)
            } catch (e: IOException) {
                history.removeLast()
                messages += ChatMessage("Network error: ${e.message}", false, isError = true)
            } finally {
                isLoading = false
            }
        }
    }

    fun clear() {
        messages.clear()
        history.clear()
    }
}