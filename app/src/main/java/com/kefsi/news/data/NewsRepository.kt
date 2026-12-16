package com.kefsi.news.data

import android.content.Context
import androidx.room.Room
import com.kefsi.news.domain.NewsCategories
import com.kefsi.news.domain.Story
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import org.jsoup.Jsoup
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.concurrent.TimeUnit

class NewsRepository(context: Context) {
    private val db = Room.databaseBuilder(context, NewsDatabase::class.java, "kefsi-news.db").build()
    private val dao = db.newsDao()
    private val client = OkHttpClient.Builder()
        .connectTimeout(12, TimeUnit.SECONDS).readTimeout(18, TimeUnit.SECONDS)
        .callTimeout(22, TimeUnit.SECONDS).retryOnConnectionFailure(true).build()

    val stories: Flow<List<Story>> = dao.observeAll().map { rows -> rows.map { it.toStory() } }
    val savedStories: Flow<List<Story>> = dao.observeSaved().map { rows -> rows.map { it.toStory() } }

    suspend fun refresh(language: String, edition: String = "dz"): RefreshResult = withContext(Dispatchers.IO) {
        val feeds = FeedCatalog.feeds.filter { edition in it.editions && it.language == language }
        if (feeds.isEmpty()) return@withContext RefreshResult(0, 0, "لا توجد مصادر لهذه اللغة")
        val results = coroutineScope {
            feeds.map { feed -> async { runCatching { fetchFeed(feed) }.getOrNull() } }.awaitAll()
        }
        val all = results.filterNotNull().flatten()
            .distinctBy { it.url }
            .sortedByDescending { it.publishedAt }
            .take(250)
        if (all.isNotEmpty()) {
            dao.upsertAll(all.map(StoryEntity::from))
            dao.prune(System.currentTimeMillis() - TimeUnit.DAYS.toMillis(8))
        }
        val success = results.count { it != null }
        RefreshResult(all.size, success, if (success == 0) "تعذر الاتصال بمصادر الأخبار" else null)
    }

    private fun fetchFeed(feed: NewsFeed): List<Story> {
        val endpoint = "https://api.rss2json.com/v1/api.json?rss_url=" + java.net.URLEncoder.encode(feed.url, "UTF-8")
        val request = Request.Builder().url(endpoint).header("User-Agent", "KEFSI-News-Android/1.0").build()
        return client.newCall(request).execute().use { response ->
            if (!response.isSuccessful) error("HTTP ${response.code}")
            val body = response.body?.string() ?: error("Empty response")
            val json = JSONObject(body)
            if (json.optString("status") != "ok") error(json.optString("message", "RSS error"))
            val items = json.optJSONArray("items") ?: return emptyList()
            buildList {
                for (i in 0 until items.length()) {
                    val item = items.optJSONObject(i) ?: continue
                    val title = clean(item.optString("title"))
                    val url = item.optString("link").trim()
                    if (title.isBlank() || !url.startsWith("https://")) continue
                    val description = clean(item.optString("description").ifBlank { item.optString("content") })
                    val enclosure = item.optJSONObject("enclosure")?.optString("link")
                    val thumb = item.optString("thumbnail").takeIf { it.startsWith("https://") }
                    val image = thumb ?: enclosure?.takeIf { it.startsWith("https://") }
                    val published = parseDate(item.optString("pubDate"))
                    val category = classify(title, description, feed)
                    add(Story(
                        id = sha256(url), title = title, summary = description.take(520), url = url,
                        imageUrl = image, sourceId = feed.id, sourceName = feed.name,
                        category = category, language = feed.language, publishedAt = published,
                        isBreaking = Regex("(^|\\s)(عاجل|breaking|urgent|flash)(:|\\s|$)", RegexOption.IGNORE_CASE).containsMatchIn(title)
                    ))
                }
            }
        }
    }

    suspend fun setSaved(story: Story, saved: Boolean) {
        dao.upsertAll(listOf(StoryEntity.from(story.copy(isSaved = saved))))
        dao.setSaved(story.id, saved)
    }

    private fun clean(raw: String): String = Jsoup.parse(raw).text().replace(Regex("\\s+"), " ").trim()
    private fun sha256(value: String): String = MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
    private fun parseDate(value: String): Long {
        val formats = listOf("yyyy-MM-dd HH:mm:ss", "EEE, dd MMM yyyy HH:mm:ss Z", "yyyy-MM-dd'T'HH:mm:ssXXX")
        for (pattern in formats) try { return SimpleDateFormat(pattern, Locale.ENGLISH).parse(value)?.time ?: continue } catch (_: Exception) { }
        return System.currentTimeMillis()
    }
    private fun classify(title: String, summary: String, feed: NewsFeed): String {
        val text = "$title $title $summary".lowercase(Locale.ROOT)
        val dzTerms = listOf("الجزائر", "جزائري", "algeria", "algerian", "algerie", "oran", "setif", "تبون", "sonatrach")
        if (feed.forceCategory != null && feed.forceCategory != "dz" && feed.forceCategory != "world") {
            if (dzTerms.count { text.contains(it) } >= 2) return "dz"
            return feed.forceCategory
        }
        val rules = linkedMapOf(
            "sport" to listOf("كرة", "مباراة", "الدوري", "football", "soccer", "match", "sport", "رياضة"),
            "business" to listOf("اقتصاد", "أسهم", "بنك", "نفط", "economy", "business", "market", "inflation"),
            "tech" to listOf("تقنية", "تكنولوجيا", "ذكاء اصطناعي", "هاتف", "android", "technology", "tech", "software", "ai "),
            "science" to listOf("علوم", "فضاء", "ناسا", "science", "space", "research"),
            "health" to listOf("صحة", "مرض", "طبيب", "health", "medical", "hospital"),
            "culture" to listOf("ثقافة", "فيلم", "سينما", "culture", "movie", "music"),
            "arab" to listOf("فلسطين", "غزة", "سوريا", "لبنان", "العراق", "اليمن", "palestine", "gaza", "arab")
        )
        val best = rules.maxByOrNull { (_, terms) -> terms.count { text.contains(it) } }
        if (best != null && best.value.count { text.contains(it) } > 0) return best.key
        if (feed.country == "dz" || feed.forceCategory == "dz") return "dz"
        if (feed.language == "ar") return "world"
        return "world"
    }
}

data class RefreshResult(val storyCount: Int, val successfulFeeds: Int, val error: String?)
