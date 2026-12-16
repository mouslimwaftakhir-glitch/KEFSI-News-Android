package com.kefsi.news.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.foundation.border
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.kefsi.news.data.FeedCatalog
import com.kefsi.news.domain.NewsCategories
import com.kefsi.news.domain.Story
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class Destination(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

@Composable
fun KefsiNewsRoot(viewModel: NewsViewModel) {
    val state by viewModel.uiState.collectAsState()
    val saved by viewModel.saved.collectAsState()
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val route = backStack?.destination?.route.orEmpty()
    val language = state.preferences.language
    val isArabic = language == "ar"
    CompositionLocalProvider(LocalLayoutDirection provides if (isArabic) LayoutDirection.Rtl else LayoutDirection.Ltr) {
        val context = LocalContext.current
        val destinations = listOf(
            Destination("home", if (isArabic) "الرئيسية" else if (language == "fr") "Accueil" else "Home", Icons.Default.Home),
            Destination("latest", if (isArabic) "الأحدث" else if (language == "fr") "Récent" else "Latest", Icons.Default.Feed),
            Destination("saved", if (isArabic) "المحفوظات" else if (language == "fr") "Enregistrés" else "Saved", Icons.Default.Bookmark),
            Destination("settings", if (isArabic) "الإعدادات" else if (language == "fr") "Paramètres" else "Settings", Icons.Default.Settings)
        )
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (!route.startsWith("story/") && route != "search" && route != "sources") {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 8.dp)
                            .shadow(16.dp, RoundedCornerShape(30.dp), clip = false)
                            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.42f), RoundedCornerShape(30.dp)),
                        shape = RoundedCornerShape(26.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                        tonalElevation = 5.dp
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 9.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                            destinations.forEach { dest ->
                                val selected = route == dest.route
                                Column(
                                    modifier = Modifier.weight(1f).clip(RoundedCornerShape(22.dp))
                                        .background(if (selected) MaterialTheme.colorScheme.primary.copy(alpha = 0.16f) else Color.Transparent)
                                        .clickable {
                                            nav.navigate(dest.route) {
                                                launchSingleTop = true
                                                popUpTo("home") { saveState = true }
                                                restoreState = true
                                            }
                                        }.padding(vertical = 9.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(dest.icon, null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(21.dp))
                                    Text(dest.label, style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, maxLines = 1)
                                }
                            }
                        }
                    }
                }
            }
        ) { padding ->
            NavHost(navController = nav, startDestination = "home", modifier = Modifier.padding(padding),
                enterTransition = { fadeIn(tween(110)) },
                exitTransition = { fadeOut(tween(90)) },
                popEnterTransition = { fadeIn(tween(100)) },
                popExitTransition = { fadeOut(tween(80)) }) {
                composable("home") { HomeScreen(state, viewModel, onStory = { nav.navigate("story/${it.id}") }, onSearch = { nav.navigate("search") }, onCategory = { nav.navigate("category/$it") }, onSources = { nav.navigate("sources") }) }
                composable("latest") { ArticleListScreen(title = if (isArabic) "آخر الأخبار" else "Latest news", stories = state.stories, onStory = { nav.navigate("story/${it.id}") }, onBack = null, viewModel = viewModel) }
                composable("saved") { ArticleListScreen(title = if (isArabic) "المحفوظات" else "Saved stories", stories = saved, onStory = { nav.navigate("story/${it.id}") }, onBack = null, viewModel = viewModel, emptyMessage = if (isArabic) "لم تحفظ أي خبر بعد" else "No saved stories yet") }
                composable("search") { SearchScreen(state.stories, viewModel, onStory = { nav.navigate("story/${it.id}") }, onBack = { nav.popBackStack() }) }
                composable("sources") { SourcesScreen(onBack = { nav.popBackStack() }) }
                composable("settings") { SettingsScreen(state.preferences, viewModel) }
                composable("category/{category}", arguments = listOf(navArgument("category") { type = NavType.StringType })) { entry ->
                    val cat = entry.arguments?.getString("category").orEmpty()
                    ArticleListScreen(title = NewsCategories.label(cat, language), stories = state.stories.filter { it.category == cat }, onStory = { nav.navigate("story/${it.id}") }, onBack = { nav.popBackStack() }, viewModel = viewModel)
                }
                composable("story/{storyId}", arguments = listOf(navArgument("storyId") { type = NavType.StringType })) { entry ->
                    val id = entry.arguments?.getString("storyId")
                    val story = (state.stories + saved).firstOrNull { it.id == id }
                    if (story != null) StoryScreen(story, onBack = { nav.popBackStack() }, onSave = { viewModel.toggleSaved(story) }, onOpenSource = {
                        runCatching { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(story.url))) }
                    }) else EmptyScreen(if (isArabic) "هذا الخبر غير متاح" else "Story unavailable")
                }
            }
        }
    }
}

@Composable
private fun HomeScreen(state: NewsUiState, vm: NewsViewModel, onStory: (Story) -> Unit, onSearch: () -> Unit, onCategory: (String) -> Unit, onSources: () -> Unit) {
    val lang = state.preferences.language
    val isAr = lang == "ar"
    val topStories = state.stories.take(8)
    LaunchedEffect(Unit) { if (state.stories.isEmpty()) vm.refresh() }
    LazyColumn(contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 18.dp, bottom = 30.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(Modifier.size(44.dp).clip(RoundedCornerShape(15.dp)).background(MaterialTheme.colorScheme.primary), contentAlignment = Alignment.Center) {
                        Icon(Icons.Default.Article, null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(25.dp))
                    }
                    Column {
                        Text("KEFSI", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black, letterSpacing = 1.3.sp)
                        Text("NEWS · ${if (isAr) "الأخبار" else "NEWS"}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(onClick = onSearch) { Icon(Icons.Default.Search, if (isAr) "بحث" else "Search") }
                    IconButton(onClick = { vm.refresh() }) { Icon(Icons.Default.Refresh, if (isAr) "تحديث" else "Refresh") }
                }
            }
        }
        item {
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f))
                    .padding(horizontal = 21.dp, vertical = 23.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)
            ) {
                Text(if (isAr) "موجزك الإخباري" else if (lang == "fr") "Votre brief info" else "Your daily briefing",
                    style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                Text(if (isAr) "ابقَ في قلب الحدث." else if (lang == "fr") "Au cœur de l’actualité." else "Stay ahead of the story.",
                    style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.ExtraBold)
                Text(if (isAr) "أهم الأخبار من الجزائر والعالم، في تجربة واحدة واضحة وسريعة." else if (lang == "fr") "Les nouvelles essentielles d’Algérie et du monde, réunies au même endroit." else "The essential stories from Algeria and around the world, in one clear place.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NewsCategories.ids.forEach { id ->
                    AssistChip(onClick = { onCategory(id) }, label = { Text(NewsCategories.label(id, lang)) }, leadingIcon = { Icon(categoryIcon(id), null, Modifier.size(16.dp)) })
                }
            }
        }
        if (state.message != null) item { Text(state.message, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary) }
        if (state.stories.isEmpty()) {
            item { LoadingOrEmpty(isLoading = state.refreshing, onRefresh = vm::refresh, language = lang) }
        } else {
            item {
                SectionHeading(if (isAr) "واجهة الأخبار" else if (lang == "fr") "À la une" else "Top stories", if (isAr) "مختارة من مصادر متعددة" else "Selected from trusted feeds")
                HeroStoryCard(topStories.first(), lang, onStory)
            }
            if (topStories.size > 1) {
                item { SectionHeading(if (isAr) "أحدث العناوين" else "Latest headlines", if (isAr) "تابع المستجدات أولاً بأول" else "The stories shaping the day") }
                items(topStories.drop(1), key = { it.id }, contentType = { "story" }) { story -> StoryRow(story, lang, onStory, onSave = { vm.toggleSaved(story) }) }
            }
            item {
                SectionHeading(if (isAr) "استكشف الأقسام" else "Explore sections", if (isAr) "اختر المجال الذي يهمك" else "Follow what matters to you")
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    NewsCategories.ids.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.fillMaxWidth()) {
                            row.forEach { id -> CategoryTile(id, lang, Modifier.weight(1f)) { onCategory(id) } }
                            repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            item {
                OutlinedButton(onClick = onSources, modifier = Modifier.fillMaxWidth()) { Icon(Icons.Default.RssFeed, null); Spacer(Modifier.width(8.dp)); Text(if (isAr) "عرض جميع المصادر" else "Browse all sources") }
            }
        }
    }
}

@Composable
private fun SectionHeading(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().padding(bottom = 9.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun HeroStoryCard(story: Story, lang: String, onClick: (Story) -> Unit) {
    Card(onClick = { onClick(story) }, modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Box(Modifier.fillMaxWidth().height(310.dp)) {
            if (story.imageUrl != null) {
                AsyncImage(story.imageUrl, contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
            } else {
                Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.Article, null, modifier = Modifier.size(62.dp), tint = MaterialTheme.colorScheme.primary)
                }
            }
            Box(Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xD9000000)), startY = 90f)))
            Surface(modifier = Modifier.align(Alignment.TopStart).padding(16.dp),
                color = Color.White.copy(alpha = 0.9f), contentColor = Color(0xFF176B4A),
                shape = RoundedCornerShape(50), shadowElevation = 5.dp) {
                Text(NewsCategories.label(story.category, lang), Modifier.padding(horizontal = 13.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
            Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(horizontal = 19.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Text("${story.sourceName}  ·  ${timeLabel(story.publishedAt, lang)}",
                    color = Color.White.copy(alpha = 0.88f), style = MaterialTheme.typography.labelMedium, maxLines = 1)
                Text(story.title, color = Color.White, style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                if (story.summary.isNotBlank()) Text(story.summary, color = Color.White.copy(alpha = 0.86f),
                    style = MaterialTheme.typography.bodySmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun StoryRow(story: Story, lang: String, onClick: (Story) -> Unit, onSave: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable { onClick(story) },
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(25.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.24f))
    ) {
        Row(
            Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(story.sourceName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("· ${timeLabel(story.publishedAt, lang)}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                }
                Text(story.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.09f), shape = RoundedCornerShape(50)) {
                        Text(NewsCategories.label(story.category, lang), Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, maxLines = 1)
                    }
                    IconButton(onClick = onSave, modifier = Modifier.size(30.dp)) {
                        Icon(Icons.Default.BookmarkBorder, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
                    }
                }
            }
            if (story.imageUrl != null) {
                AsyncImage(
                    model = story.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(112.dp, 104.dp).clip(RoundedCornerShape(19.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(Modifier.size(112.dp, 104.dp).clip(RoundedCornerShape(19.dp)).background(MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                    Icon(Icons.AutoMirrored.Filled.Article, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
@Composable
private fun CategoryTile(id: String, lang: String, modifier: Modifier, onClick: () -> Unit) {
    Surface(modifier = modifier.clip(RoundedCornerShape(19.dp)).clickable(onClick = onClick), color = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
        Column(Modifier.padding(vertical = 21.dp, horizontal = 8.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(categoryIcon(id), null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(23.dp))
            Text(NewsCategories.label(id, lang), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
        }
    }
}

@Composable
private fun ArticleListScreen(title: String, stories: List<Story>, onStory: (Story) -> Unit, onBack: (() -> Unit)?, viewModel: NewsViewModel, emptyMessage: String = "لا توجد أخبار هنا بعد") {
    val lang by viewModel.preferences.collectAsState()
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(Modifier.fillMaxWidth().padding(top = 12.dp, bottom = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
            Text(title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = { viewModel.refresh() }) { Icon(Icons.Default.Refresh, null) }
        }
        if (stories.isEmpty()) Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(emptyMessage, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        else LazyColumn(contentPadding = PaddingValues(bottom = 24.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            items(stories, key = { it.id }, contentType = { "story" }) { StoryRow(it, lang.language, onStory) { viewModel.toggleSaved(it) } }
        }
    }
}

@Composable
private fun SearchScreen(stories: List<Story>, vm: NewsViewModel, onStory: (Story) -> Unit, onBack: () -> Unit) {
    val prefs by vm.preferences.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    val filtered = remember(query, stories) { if (query.isBlank()) emptyList() else stories.filter { it.title.contains(query, true) || it.summary.contains(query, true) || it.sourceName.contains(query, true) } }
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 12.dp, bottom = 12.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
            Text(if (prefs.language == "ar") "البحث في الأخبار" else "Search news", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        OutlinedTextField(value = query, onValueChange = { query = it }, modifier = Modifier.fillMaxWidth(), singleLine = true, shape = RoundedCornerShape(17.dp), placeholder = { Text(if (prefs.language == "ar") "ابحث عن موضوع أو مصدر…" else "Search topics or sources…") }, leadingIcon = { Icon(Icons.Default.Search, null) }, trailingIcon = { if (query.isNotEmpty()) IconButton(onClick = { query = "" }) { Icon(Icons.Default.Close, null) } })
        Spacer(Modifier.height(12.dp))
        if (query.isBlank()) Text(if (prefs.language == "ar") "ابحث في العناوين والملخصات ومصادر الأخبار المحفوظة على جهازك." else "Search headlines, summaries and sources cached on this device.", color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
        else LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) { items(filtered, key = { it.id }, contentType = { "story" }) { StoryRow(it, prefs.language, onStory) { vm.toggleSaved(it) } } }
    }
}

@Composable
private fun StoryScreen(story: Story, onBack: () -> Unit, onSave: () -> Unit, onOpenSource: () -> Unit) {
    val context = LocalContext.current
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }
            Text("KEFSI NEWS", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Black, letterSpacing = 1.5.sp)
            Spacer(Modifier.weight(1f))
            IconButton(onClick = onSave) { Icon(if (story.isSaved) Icons.Filled.Bookmark else Icons.Default.Bookmark, null) }
            IconButton(onClick = { runCatching { context.startActivity(Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, "${story.title}\n${story.url}") }) } }) { Icon(Icons.Default.Share, null) }
        }
        LazyColumn(contentPadding = PaddingValues(bottom = 28.dp)) {
            if (story.imageUrl != null) item { AsyncImage(story.imageUrl, null, Modifier.fillMaxWidth().height(245.dp), contentScale = ContentScale.Crop) }
            item {
                Column(Modifier.padding(horizontal = 20.dp, vertical = 22.dp), verticalArrangement = Arrangement.spacedBy(15.dp)) {
                    Text(NewsCategories.label(story.category), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                    Text(story.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.ExtraBold)
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(story.sourceName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                        Text("· ${timeLabel(story.publishedAt, "ar")}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    HorizontalDivider()
                    Text(story.summary.ifBlank { "يمكنك متابعة التفاصيل الكاملة من المصدر الأصلي للخبر." }, style = MaterialTheme.typography.bodyLarge, lineHeight = MaterialTheme.typography.bodyLarge.lineHeight * 1.35f)
                    Surface(shape = RoundedCornerShape(18.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
                        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Icon(Icons.Default.Info, null, tint = MaterialTheme.colorScheme.primary)
                            Text("تعرض KEFSI News العنوان والملخص وبيانات المصدر. اقرأ النص الكامل لدى الناشر الأصلي.", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    Button(onClick = onOpenSource, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp)) { Text("قراءة الخبر كاملاً لدى المصدر"); Spacer(Modifier.width(8.dp)); Icon(Icons.Default.OpenInNew, null) }
                    OutlinedButton(onClick = onSave, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(15.dp)) { Icon(Icons.Default.Bookmark, null); Spacer(Modifier.width(8.dp)); Text(if (story.isSaved) "إزالة من المحفوظات" else "حفظ الخبر") }
                }
            }
        }
    }
}

@Composable
private fun SettingsScreen(prefs: com.kefsi.news.data.AppPreferences, vm: NewsViewModel) {
    val ar = prefs.language == "ar"
    LazyColumn(contentPadding = PaddingValues(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        item { Text(if (ar) "الإعدادات" else "Settings", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold) }
        item {
            Text(if (ar) "المظهر" else "Appearance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.DarkMode, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp)); Text(if (ar) "الوضع الداكن" else "Dark theme", Modifier.weight(1f))
                Switch(checked = prefs.darkTheme, onCheckedChange = vm::setDark)
            }
        }
        item {
            Text(if (ar) "لغة التطبيق" else "App language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Column {
                listOf("ar" to "العربية", "fr" to "Français", "en" to "English").forEach { (code, label) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { vm.setLanguage(code) }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f)); RadioButton(selected = prefs.language == code, onClick = { vm.setLanguage(code) })
                    }
                }
            }
        }
        item {
            Text(if (ar) "لغة الأخبار" else "News feed language", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Column {
                listOf("ar" to "الأخبار بالعربية", "fr" to "Actualités en français", "en" to "News in English").forEach { (code, label) ->
                    Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).clickable { vm.setNewsLanguage(code); vm.refresh() }.padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text(label, Modifier.weight(1f)); RadioButton(selected = prefs.newsLanguage == code, onClick = { vm.setNewsLanguage(code); vm.refresh() })
                    }
                }
            }
        }
        item {
            HorizontalDivider()
            Text("KEFSI News", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text("الإصدار 1.0.0 · تطبيق أخبار مستقل مبني بـ Kotlin وJetpack Compose", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
private fun SourcesScreen(onBack: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(horizontal = 18.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 12.dp)) { IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) }; Text("مصادر الأخبار (${FeedCatalog.feeds.size})", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold) }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            items(FeedCatalog.feeds, key = { it.id }) { feed ->
                ListItem(headlineContent = { Text(feed.name, fontWeight = FontWeight.SemiBold) }, supportingContent = { Text("${feed.language.uppercase()} · ${feed.country.uppercase()}") }, leadingContent = { Icon(Icons.Default.RssFeed, null, tint = MaterialTheme.colorScheme.primary) })
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = .5f))
            }
        }
    }
}

@Composable
private fun LoadingOrEmpty(isLoading: Boolean, onRefresh: () -> Unit, language: String) {
    Column(Modifier.fillMaxWidth().padding(vertical = 70.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
        if (isLoading) CircularProgressIndicator() else Icon(Icons.Default.Newspaper, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
        Text(if (isLoading) if (language == "ar") "جارٍ جلب الأخبار من المصادر…" else "Loading news from sources…" else if (language == "ar") "لا توجد أخبار متاحة حالياً" else "No stories available yet")
        if (!isLoading) OutlinedButton(onClick = onRefresh) { Icon(Icons.Default.Refresh, null); Spacer(Modifier.width(8.dp)); Text(if (language == "ar") "إعادة المحاولة" else "Try again") }
    }
}

@Composable
private fun EmptyScreen(message: String) { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(message) } }

private fun categoryIcon(id: String) = when (id) {
    "dz" -> Icons.Default.Flag
    "world" -> Icons.Default.Public
    "arab" -> Icons.Default.Language
    "business" -> Icons.Default.TrendingUp
    "sport" -> Icons.Default.SportsSoccer
    "tech" -> Icons.Default.Memory
    "science" -> Icons.Default.Science
    "health" -> Icons.Default.FavoriteBorder
    else -> Icons.Default.Palette
}

private fun timeLabel(timestamp: Long, language: String): String {
    val diff = (System.currentTimeMillis() - timestamp).coerceAtLeast(0)
    val mins = diff / 60_000
    return when {
        mins < 1 -> if (language == "ar") "الآن" else "Now"
        mins < 60 -> if (language == "ar") "قبل $mins د" else "$mins min ago"
        mins < 1440 -> if (language == "ar") "قبل ${mins / 60} س" else "${mins / 60} h ago"
        else -> SimpleDateFormat("dd MMM · HH:mm", Locale.forLanguageTag(language)).format(Date(timestamp))
    }
}
