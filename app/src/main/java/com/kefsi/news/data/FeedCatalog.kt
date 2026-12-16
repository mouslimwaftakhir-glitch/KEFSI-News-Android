package com.kefsi.news.data

data class NewsFeed(val id: String, val name: String, val url: String, val site: String, val language: String, val country: String, val editions: Set<String>, val forceCategory: String? = null, val weight: Double = 1.0)

object FeedCatalog {
    val feeds = listOf(
        NewsFeed("echorouk", "الشروق أونلاين", "https://www.echoroukonline.com/feed", "https://www.echoroukonline.com", "ar", "dz", setOf("dz"), "dz", 1.2),
        NewsFeed("ennahar", "النهار أونلاين", "https://www.ennaharonline.com/feed/", "https://www.ennaharonline.com", "ar", "dz", setOf("dz"), "dz", 1.1),
        NewsFeed("elkhabar", "الخبر", "https://www.elkhabar.com/feed", "https://www.elkhabar.com", "ar", "dz", setOf("dz"), "dz", 1.1),
        NewsFeed("aps-ar", "وكالة الأنباء الجزائرية", "https://www.aps.dz/ar/?format=feed&type=rss", "https://www.aps.dz", "ar", "dz", setOf("dz"), "dz", 1.2),
        NewsFeed("tsa-fr", "TSA Algérie", "https://www.tsa-algerie.com/feed/", "https://www.tsa-algerie.com", "fr", "dz", setOf("dz"), "dz", 1.1),
        NewsFeed("elwatan", "El Watan", "https://elwatan-dz.com/feed", "https://elwatan-dz.com", "fr", "dz", setOf("dz"), "dz", 1.0),
        NewsFeed("aps-fr", "APS (Français)", "https://www.aps.dz/fr/?format=feed&type=rss", "https://www.aps.dz", "fr", "dz", setOf("dz"), "dz", 1.0),
        NewsFeed("bbc-ar", "BBC عربي", "https://feeds.bbci.co.uk/arabic/rss.xml", "https://www.bbc.com/arabic", "ar", "int", setOf("dz", "arab", "intl"), null, 1.2),
        NewsFeed("france24-ar", "فرانس 24", "https://www.france24.com/ar/rss", "https://www.france24.com/ar", "ar", "int", setOf("dz", "arab", "intl"), null, 1.1),
        NewsFeed("dw-ar", "DW عربية", "https://rss.dw.com/xml/rss-ar-all", "https://www.dw.com/ar", "ar", "int", setOf("dz", "arab", "intl"), null, 1.0),
        NewsFeed("aljazeera-ar", "الجزيرة نت", "https://www.aljazeera.net/aljazeerarss/a7c186be-1baa-4bd4-9d80-a84db769f779/73d0e1b4-532f-45ef-b135-bfdff8b8cab9", "https://www.aljazeera.net", "ar", "int", setOf("dz", "arab", "intl"), null, 1.2),
        NewsFeed("skynews-ar", "سكاي نيوز عربية", "https://www.skynewsarabia.com/web/rss", "https://www.skynewsarabia.com", "ar", "int", setOf("dz", "arab"), null, 1.0),
        NewsFeed("alarabiya", "العربية", "https://www.alarabiya.net/feed/rss2/ar.xml", "https://www.alarabiya.net", "ar", "int", setOf("dz", "arab"), null, 1.0),
        NewsFeed("aitnews", "الذكاء الاصطناعي نيوز", "https://aitnews.com/feed/", "https://aitnews.com", "ar", "int", setOf("dz", "arab", "intl"), "tech", 0.9),
        NewsFeed("arabhardware", "عرب هاردوير", "https://arabhardware.net/feed", "https://arabhardware.net", "ar", "int", setOf("dz", "arab", "intl"), "tech", 0.8),
        NewsFeed("bbc-world", "BBC News", "https://feeds.bbci.co.uk/news/world/rss.xml", "https://www.bbc.com/news", "en", "int", setOf("dz", "arab", "intl"), "world", 1.2),
        NewsFeed("bbc-business", "BBC Business", "https://feeds.bbci.co.uk/news/business/rss.xml", "https://www.bbc.com/news/business", "en", "int", setOf("dz", "arab", "intl"), "business", 1.0),
        NewsFeed("bbc-tech", "BBC Technology", "https://feeds.bbci.co.uk/news/technology/rss.xml", "https://www.bbc.com/news/technology", "en", "int", setOf("dz", "arab", "intl"), "tech", 1.0),
        NewsFeed("bbc-science", "BBC Science", "https://feeds.bbci.co.uk/news/science_and_environment/rss.xml", "https://www.bbc.com/news/science_and_environment", "en", "int", setOf("dz", "arab", "intl"), "science", 1.0),
        NewsFeed("bbc-health", "BBC Health", "https://feeds.bbci.co.uk/news/health/rss.xml", "https://www.bbc.com/news/health", "en", "int", setOf("dz", "arab", "intl"), "health", 1.0),
        NewsFeed("bbc-culture", "BBC Entertainment", "https://feeds.bbci.co.uk/news/entertainment_and_arts/rss.xml", "https://www.bbc.com/news/entertainment_and_arts", "en", "int", setOf("dz", "arab", "intl"), "culture", 0.9),
        NewsFeed("bbc-sport", "BBC Sport", "https://feeds.bbci.co.uk/sport/rss.xml", "https://www.bbc.com/sport", "en", "int", setOf("dz", "arab", "intl"), "sport", 1.0),
        NewsFeed("dw-en", "DW News", "https://rss.dw.com/rdf/rss-en-all", "https://www.dw.com/en", "en", "int", setOf("dz", "arab", "intl"), "world", 0.9),
        NewsFeed("techcrunch", "TechCrunch", "https://techcrunch.com/feed/", "https://techcrunch.com", "en", "int", setOf("dz", "arab", "intl"), "tech", 0.9),
        NewsFeed("verge", "The Verge", "https://www.theverge.com/rss/index.xml", "https://www.theverge.com", "en", "int", setOf("dz", "arab", "intl"), "tech", 0.9),
        NewsFeed("france24-fr", "France 24", "https://www.france24.com/fr/rss", "https://www.france24.com/fr", "fr", "int", setOf("dz", "arab", "intl"), "world", 1.1),
        NewsFeed("rfi-fr", "RFI", "https://www.rfi.fr/fr/rss", "https://www.rfi.fr", "fr", "int", setOf("dz", "arab", "intl"), "world", 1.0),
        NewsFeed("lemonde", "Le Monde", "https://www.lemonde.fr/rss/une.xml", "https://www.lemonde.fr", "fr", "int", setOf("intl", "dz"), null, 1.0),
    )
}
