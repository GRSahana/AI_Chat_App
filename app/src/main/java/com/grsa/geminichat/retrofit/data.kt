package com.grsa.geminichat.retrofit

import com.google.gson.annotations.SerializedName


data class Part(val text: String)

data class Content(val role: String, val parts: List<Part>)

data class GenerateRequest(val contents: List<Content>)

data class GenerateResponse(
    val candidates: List<Candidate>?,
    val promptFeedback: PromptFeedback?
)

data class Candidate(
    val content: Content?,
    val finishReason: String?
)

data class PromptFeedback(
    @SerializedName("blockReason") val blockReason: String?
)