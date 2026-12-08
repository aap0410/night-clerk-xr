package com.aaronpeterson.nightclerkxr.content

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class ClerkReply(val text: String, val clues: List<String>, val accused: String?, val found: Boolean, val live: Boolean)

/** Talks to the Night Clerk server (frontier model plays Walter Pike). Falls back to scripted lines offline. */
class ClerkClient(private val endpoint: String) {
    private val history = JSONArray()

    suspend fun ask(text: String, offlineIndex: Int?): ClerkReply = withContext(Dispatchers.IO) {
        try {
            val body = JSONObject().put("text", text).put("history", history)
            val conn = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"; doOutput = true; connectTimeout = 6000; readTimeout = 25000
                setRequestProperty("Content-Type", "application/json")
            }
            conn.outputStream.use { it.write(body.toString().toByteArray()) }
            val out = JSONObject(conn.inputStream.bufferedReader().readText())
            val reply = out.getString("reply")
            history.put(JSONObject().put("role", "user").put("content", text))
            history.put(JSONObject().put("role", "assistant").put("content", reply))
            val tags = out.optJSONArray("clues") ?: JSONArray()
            ClerkReply(reply, (0 until tags.length()).map { tags.getString(it) },
                out.optString("accused").ifBlank { null }, out.optBoolean("found"), true)
        } catch (e: Exception) {
            val (line, tag) = offlineIndex?.let { CaseData.offline[it] }
                ?: ("The line is crackling, detective. Ask me again?" to null)
            ClerkReply(line, listOfNotNull(tag), null, false, false)
        }
    }
}
