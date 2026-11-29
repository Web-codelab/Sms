package com.webcodelab.smsvault

import android.content.Context
import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class YoutubeVideoItem(
    val videoId: String,
    val title: String,
    val channelTitle: String,
    val thumbnailUrl: String
)

object YoutubeMusicClient {

    private val gson = Gson()
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .build()

    fun searchVideos(apiKey: String, query: String): List<YoutubeVideoItem> {
        val trimmedKey = apiKey.trim()
        val trimmedQuery = query.trim()
        if (trimmedKey.isEmpty() || trimmedQuery.isEmpty()) return emptyList()

        val encoded = URLEncoder.encode(trimmedQuery, "UTF-8")
        val url = "https://www.googleapis.com/youtube/v3/search?part=snippet&type=video&maxResults=20&q=$encoded&key=$trimmedKey"

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        return try {
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return emptyList()
                val body = response.body?.string().orEmpty()
                if (body.isEmpty()) return emptyList()

                val root = gson.fromJson(body, Map::class.java)
                val items = root?.get("items") as? List<*> ?: return emptyList()
                val result = mutableListOf<YoutubeVideoItem>()

                for (item in items) {
                    val map = item as? Map<*, *> ?: continue
                    val idMap = map["id"] as? Map<*, *>
                    val videoId = idMap?.get("videoId") as? String ?: continue
                    val snippet = map["snippet"] as? Map<*, *> ?: continue
                    val title = snippet["title"] as? String ?: "Untitled"
                    val channelTitle = snippet["channelTitle"] as? String ?: "Unknown Channel"
                    val thumbnails = snippet["thumbnails"] as? Map<*, *>
                    val high = thumbnails?.get("high") as? Map<*, *> ?: thumbnails?.get("default") as? Map<*, *>
                    val thumbUrl = high?.get("url") as? String ?: ""

                    result.add(
                        YoutubeVideoItem(
                            videoId = videoId,
                            title = title,
                            channelTitle = channelTitle,
                            thumbnailUrl = thumbUrl
                        )
                    )
                }
                result
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
