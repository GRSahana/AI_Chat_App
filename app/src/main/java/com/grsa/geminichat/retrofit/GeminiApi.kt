package com.grsa.geminichat.retrofit

import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path


interface GeminiApi {
    @POST("v1beta/models/{model}:generateContent")
    suspend fun generateContent(
        @Path("model") model: String,
        @Body request: GenerateRequest
    ): GenerateResponse
}
