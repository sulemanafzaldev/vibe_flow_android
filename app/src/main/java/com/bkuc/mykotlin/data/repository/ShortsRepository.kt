package com.bkuc.mykotlin.data.repository

import com.bkuc.mykotlin.data.model.ShortVideo
import com.bkuc.mykotlin.data.model.ShortsPage
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

class ShortsRepository {
    fun fetchShorts(page: Int): ShortsPage {
        val connection = (URL("$BASE_URL?type=shorts&page=$page").openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 15_000
            readTimeout = 20_000
            setRequestProperty("Accept", "application/json")
        }

        try {
            val status = connection.responseCode
            val responseStream = if (status in 200..299) connection.inputStream else connection.errorStream
            val body = responseStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }.orEmpty()
            if (status !in 200..299) throw IOException("Shorts request failed (HTTP $status)")

            val response = JSONObject(body)
            if (!response.optBoolean("success")) {
                throw IOException(response.optString("message").ifBlank { "The shorts request failed." })
            }

            val data = response.optJSONArray("data") ?: JSONArray()
            val videos = buildList {
                for (index in 0 until data.length()) {
                    val item = data.optJSONObject(index) ?: continue
                    val media = item.optJSONObject("media") ?: continue
                    val source = item.optJSONObject("source") ?: JSONObject()
                    add(
                        ShortVideo(
                            id = media.optLong("id"),
                            videoId = media.optString("videoId"),
                            title = media.optString("title").trim(),
                            description = media.optString("description").trim(),
                            thumbnail = media.optString("thumbnail"),
                            publishedAt = media.optString("publish_date"),
                            sourceUrl = media.optString("src"),
                            watchUrl = media.optString("url"),
                            sourceName = source.optString("source").trim().ifBlank { "VibeFlow" },
                            sourceImageUrl = source.optString("imageUrl"),
                            country = source.optString("country").trim(),
                            commentsCount = media.optLong("comments_count"),
                            likesCount = media.optLong("likes_count"),
                            isLiked = media.optBoolean("is_liked")
                        )
                    )
                }
            }

            val pagination = response.optJSONObject("pagination") ?: JSONObject()
            val currentPage = pagination.optInt("current_page", page)
            val hasNext = if (pagination.has("has_next")) {
                pagination.optBoolean("has_next")
            } else {
                response.optBoolean("has_next")
            }
            return ShortsPage(videos, currentPage, hasNext)
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val BASE_URL = "https://apis-dev.newshunt.io/api/mobile/media/live"
    }
}
