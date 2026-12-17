//package com.grsa.geminichat
//
//import com.grsa.geminichat.retrofit.GeminiChat
//import kotlinx.coroutines.runBlocking
//import okio.IOException
//import retrofit2.HttpException
//import kotlin.system.exitProcess
//
//
//fun main() = runBlocking {
//    val apiKey =
//    if (apiKey.isNullOrBlank()) {
//        System.err.println("Set the GEMINI_API_KEY environment variable first.")
//        exitProcess(1)
//    }
//    val model = System.getenv("GEMINI_MODEL") ?: "gemini-2.5-flash"
//    val chat = GeminiChat(apiKey, model)
//
//    println("Gemini Console Chatbot ($model)")
//    println("Commands: /reset to clear history, /exit to quit\n")
//
//    while (true) {
//        print("You: ")
//        val input = readlnOrNull()?.trim() ?: break // Ctrl+D / EOF
//        when {
//            input.isEmpty() -> continue
//            input.equals("/exit", true) || input.equals("exit", true) -> break
//            input.equals("/reset", true) -> {
//                chat.reset()
//                println("(history cleared)\n")
//            }
//            else -> {
//                try {
//                    val reply = chat.send(input)
//                    println("\nGemini: $reply\n")
//                } catch (e: HttpException) {
//                    val body = e.response()?.errorBody()?.string()
//                    println("\n[HTTP ${e.code()}] ${body ?: e.message()}\n")
//                } catch (e: IOException) {
//                    println("\n[Network error] ${e.message}\n")
//                }
//            }
//        }
//    }
//
//    chat.close()
//    println("Bye!")
//}