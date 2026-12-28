package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DiscoverArticle
import com.example.data.model.NewsFeedState
import com.example.data.model.NewsTopic
import com.example.data.model.NewsWorldRegion
import com.example.data.model.RegionOption
import com.example.data.model.StartFeedTab
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.R
import com.example.ui.icons.OretmIcons
import com.example.ui.icons.OretmMenuIcons
import com.example.ui.icons.OretmRichIcons
import com.example.ui.icons.SearchTabIconKind
import com.example.ui.theme.LocalOretmColors
import kotlin.math.abs

private const val INITIAL_VISIBLE_NEWS_COUNT = 24
private const val NEWS_PAGE_STEP = 24

private fun baseLikesCount(article: DiscoverArticle): Int =
    18 + (abs(article.id.hashCode()) % 420)

private fun baseSharesCount(article: DiscoverArticle): Int =
    4 + (abs(article.url.hashCode()) % 68)

private fun baseViewsLabel(article: DiscoverArticle, rank: Int): String {
    val k = ((180 - rank * 24) + (abs(article.id.hashCode()) % 29)).coerceAtLeast(18)
    return "${k}K"
}

private fun mapRegionOptionToWorld(region: RegionOption): NewsWorldRegion {
    val name = region.continent.name
    return when {
        name.contains("EUROPE") -> NewsWorldRegion.EUROPE
        name.contains("NORTH_AMERICA") -> NewsWorldRegion.NORTH_AMERICA
        name.contains("SOUTH_AMERICA") -> NewsWorldRegion.SOUTH_AMERICA
        name.contains("MIDDLE_EAST") -> NewsWorldRegion.MIDDLE_EAST
        name.contains("AFRICA") -> NewsWorldRegion.AFRICA
        name.contains("OCEANIA") -> NewsWorldRegion.OCEANIA
        name.contains("ASIA") -> NewsWorldRegion.ASIA
        else -> NewsWorldRegion.ALL
    }
}

@Composable
fun FeedTabsHeaderBar(
    selectedTab: StartFeedTab,
    hasBackdrop: Boolean,
    onSelectTab: (StartFeedTab) -> Unit,
    onOpenChannelManager: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = LocalOretmColors.current
    val activeBlue = ext.accent
    val inactiveColor = if (hasBackdrop) ext.textSecondary else MaterialTheme.colorScheme.onSurfaceVariant

    val desktopMaxWidth = LocalDesktopMaxWidth.current
    Row(
        modifier = modifier
            .widthIn(max = desktopMaxWidth)
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState())
                .testTag("feed_tabs_scroll_row"),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StartFeedTab.entries.forEach { tab ->
                val isSelected = selectedTab == tab
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) activeBlue else inactiveColor,
                    label = "feed_tab_color_${tab.name}"
                )
                val tabIconKind = when (tab) {
                    StartFeedTab.FOR_YOU -> SearchTabIconKind.ALL
                    StartFeedTab.PERSONAL -> SearchTabIconKind.SHOPPING
                    StartFeedTab.NEWS -> SearchTabIconKind.NEWS
                    StartFeedTab.WIDGETS -> SearchTabIconKind.FINANCE
                    StartFeedTab.BILDLICH -> SearchTabIconKind.IMAGES
                }
                Column(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 2.dp)
                        .testTag("feed_tab_${tab.name}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        OretmRichIcons.SearchTabIcon(
                            kind = tabIconKind,
                            tint = textColor,
                            size = 18.dp
                        )
                        Text(
                            text = tab.title,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = 15.5.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = textColor,
                            maxLines = 1
                        )
                    }
                    Spacer(modifier = Modifier.height(5.dp))
                    Box(
                        modifier = Modifier
                            .width(if (isSelected) 38.dp else 0.dp)
                            .height(3.5.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (isSelected) activeBlue else Color.Transparent)
                    )
                }
            }
        }

        // Divider + |≡ channel manager sliders icon
        Box(
            modifier = Modifier
                .padding(horizontal = 6.dp)
                .width(1.dp)
                .height(22.dp)
                .background(if (hasBackdrop) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.outlineVariant)
        )
        IconButton(
            onClick = onOpenChannelManager,
            modifier = Modifier.testTag("discover_manage_channels_button")
        ) {
            OretmMenuIcons.SlidersFilterIcon(
                size = 22.dp,
                tint = if (hasBackdrop) Color.White.copy(alpha = 0.90f) else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
fun DiscoverFeedSection(
    selectedTab: StartFeedTab,
    userRegion: RegionOption,
    feedState: NewsFeedState,
    likedArticleIds: Set<String>,
    dismissedArticleIds: Set<String>,
    hasBackdrop: Boolean,
    cardColor: Color,
    cardBorder: BorderStroke,
    onSelectTopic: (NewsTopic) -> Unit,
    onSelectRegion: (NewsWorldRegion) -> Unit,
    onRefreshFeed: () -> Unit,
    onOpenArticle: (String) -> Unit,
    onShareArticle: (DiscoverArticle) -> Unit,
    onToggleLike: (String) -> Unit,
    onDismissArticle: (String) -> Unit,
    onOpenChannelManager: () -> Unit,
    onOpenRegionPicker: () -> Unit = {},
    onImageLongPress: (String, String?) -> Unit = { _, _ -> },
    onLinkRightClick: (String, String) -> Unit = { _, _ -> },
    onSaveBookmark: (String, String) -> Unit = { _, _ -> },
    onDiscussInAi: (DiscoverArticle, List<String>) -> Unit = { _, _ -> }
) {
    var searchQuery by remember { mutableStateOf("") }
    var readerArticle by remember { mutableStateOf<DiscoverArticle?>(null) }
    var visibleCount by remember(
        selectedTab,
        feedState.selectedTopic,
        feedState.selectedRegion,
        searchQuery
    ) {
        mutableIntStateOf(INITIAL_VISIBLE_NEWS_COUNT)
    }

    val baseFiltered = remember(
        feedState.articles,
        feedState.selectedTopic,
        feedState.selectedRegion,
        feedState.activeChannels,
        dismissedArticleIds,
        selectedTab,
        userRegion,
        searchQuery
    ) {
        val allowedChannels = feedState.activeChannels.toSet()
        val q = searchQuery.trim().lowercase()
        val personalWorldRegion = mapRegionOptionToWorld(userRegion)

        val nonDismissed = feedState.articles.filter { it.id !in dismissedArticleIds }
        val filtered = nonDismissed.filter { article ->
            val channelOk = if (feedState.selectedTopic == NewsTopic.ALL) {
                allowedChannels.isEmpty() || article.topic in allowedChannels
            } else {
                article.topic == feedState.selectedTopic
            }
            val regionOk = when {
                feedState.selectedRegion == NewsWorldRegion.DPRK -> false
                feedState.selectedRegion != NewsWorldRegion.ALL -> article.region == feedState.selectedRegion
                selectedTab == StartFeedTab.PERSONAL -> true
                else -> true
            }
            val queryOk = if (q.isEmpty()) true else {
                article.title.lowercase().contains(q) ||
                    article.summary.lowercase().contains(q) ||
                    article.sourceName.lowercase().contains(q) ||
                    article.topic.displayName.lowercase().contains(q)
            }
            channelOk && regionOk && queryOk
        }

        if (selectedTab == StartFeedTab.PERSONAL && feedState.selectedRegion == NewsWorldRegion.ALL) {
            filtered.sortedByDescending { it.region == personalWorldRegion }
        } else {
            filtered
        }
    }

    val topFiveArticles = remember(feedState.articles, dismissedArticleIds) {
        feedState.articles.filter { it.id !in dismissedArticleIds }.take(5)
    }

    val channelTabs = remember(feedState.activeChannels) {
        listOf(NewsTopic.ALL) + feedState.activeChannels
    }

    val displayedArticles = remember(baseFiltered, visibleCount) {
        baseFiltered.take(visibleCount)
    }

    val desktopMaxWidth = LocalDesktopMaxWidth.current
    val feedColumns = LocalDesktopFeedColumns.current

    Column(
        modifier = Modifier
            .widthIn(max = desktopMaxWidth)
            .fillMaxWidth()
            .testTag("discover_feed_section"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Branded Header Banner: "ORETM Лента: Новости, Посты и Фото" + 5 Primary Filters
        Surface(
            modifier = Modifier.fillMaxWidth().testTag("oretm_feed_banner"),
            shape = RoundedCornerShape(22.dp),
            color = cardColor,
            border = cardBorder
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_launcher_art),
                            contentDescription = "ORETM Лента",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(34.dp).clip(CircleShape)
                        )
                        Column {
                            Text(
                                text = "ORETM Лента: Новости, Посты и Фото",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${baseFiltered.size} публикаций • RSS, фото и встроенный ридер",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    if (feedState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.padding(end = 8.dp).size(16.dp),
                            strokeWidth = 2.dp,
                            color = LocalOretmColors.current.accent
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = LocalOretmColors.current.accent.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, LocalOretmColors.current.accent.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = !feedState.isLoading, onClick = onRefreshFeed)
                            .testTag("discover_refresh_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            OretmIcons.Refresh(size = 15.dp, tint = LocalOretmColors.current.accent)
                            Text(
                                text = "Обновить",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = LocalOretmColors.current.accent
                            )
                        }
                    }
                }

                // 5 Primary Interactive Filters requested for the start page feed
                val primaryFilters = remember {
                    listOf(
                        NewsTopic.ALL to "Всё подряд",
                        NewsTopic.TECH to "Технологии и ИИ",
                        NewsTopic.WORLD to "Мир и География",
                        NewsTopic.HUMOR_POSTS to "Юмор и Посты",
                        NewsTopic.PHOTO_COLLECTION to "Фотоподборки"
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    primaryFilters.forEach { (topic, label) ->
                        val isSelected = feedState.selectedTopic == topic
                        val chipAccent = Color(topic.accentHex)
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectTopic(topic) },
                            label = {
                                Text(
                                    text = label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = chipAccent.copy(alpha = 0.22f),
                                selectedLabelColor = chipAccent
                            ),
                            modifier = Modifier.testTag("feed_primary_filter_${topic.name}")
                        )
                    }
                }
            }
        }

        // Slim search bar + refresh control (accessible across Для вас / News)
        if (selectedTab == StartFeedTab.PERSONAL || selectedTab == StartFeedTab.NEWS) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(18.dp),
                    color = cardColor,
                    border = cardBorder
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .padding(start = 12.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OretmIcons.Search(size = 16.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = if (selectedTab == StartFeedTab.PERSONAL) {
                                        "Для вас • ${userRegion.countryName}"
                                    } else {
                                        "Поиск по новостям"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                singleLine = true,
                                textStyle = MaterialTheme.typography.bodySmall.copy(
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("discover_search_input")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("discover_search_clear")
                            ) {
                                OretmIcons.Close(size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = cardColor,
                    border = cardBorder,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onOpenRegionPicker)
                        .testTag("news_region_picker_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        OretmMenuIcons.RegionGlobe(
                            size = 18.dp,
                            tint = Color(0xFF0EA5E9)
                        )
                    }
                }

                if (selectedTab == StartFeedTab.PERSONAL) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = cardColor,
                        border = cardBorder,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = !feedState.isLoading, onClick = onRefreshFeed)
                            .testTag("discover_refresh_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            OretmIcons.Refresh(
                                size = 18.dp,
                                tint = LocalOretmColors.current.accent
                            )
                        }
                    }
                }
            }

            // World Region Filter Row (preserves DPRK easter egg)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                NewsWorldRegion.entries.forEach { region ->
                    val isSelected = feedState.selectedRegion == region
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectRegion(region) },
                        leadingIcon = if (region.isEasterEgg) {
                            { OretmMenuIcons.DprkFlagBadge(width = 18.dp, height = 12.dp) }
                        } else null,
                        label = { Text(region.displayName, maxLines = 1) },
                        colors = if (region.isEasterEgg) {
                            FilterChipDefaults.filterChipColors(
                                containerColor = Color(0xFF3F0D18).copy(alpha = 0.72f),
                                labelColor = Color(0xFFFFD6DF),
                                selectedContainerColor = Color(0xFFDC2626),
                                selectedLabelColor = Color.White
                            )
                        } else {
                            FilterChipDefaults.filterChipColors()
                        },
                        modifier = Modifier.testTag("discover_region_${region.name}")
                    )
                }
            }

            // Topics strip
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                channelTabs.forEach { topic ->
                    FilterChip(
                        selected = feedState.selectedTopic == topic,
                        onClick = { onSelectTopic(topic) },
                        label = { Text(topic.displayName, maxLines = 1) },
                        modifier = Modifier.testTag("discover_topic_${topic.name}")
                    )
                }
            }
        }

        if (baseFiltered.isEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = cardColor,
                border = cardBorder
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    OretmMenuIcons.RegionGlobe(size = 32.dp, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "В этом фильтре пока нет публикаций",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = false,
                            onClick = {
                                onSelectRegion(NewsWorldRegion.ALL)
                                onSelectTopic(NewsTopic.ALL)
                                searchQuery = ""
                            },
                            label = { Text("Сбросить фильтры") }
                        )
                        FilterChip(
                            selected = false,
                            onClick = onOpenChannelManager,
                            label = { Text("Каналы") }
                        )
                    }
                }
            }
        } else {
            when (selectedTab) {
                StartFeedTab.FOR_YOU -> {
                    val first = displayedArticles.first()
                    ForYouFeaturedCard(
                        article = first,
                        index = 0,
                        isLiked = first.id in likedArticleIds,
                        cardColor = cardColor,
                        cardBorder = cardBorder,
                        onOpen = { readerArticle = first },
                        onLike = { onToggleLike(first.id) },
                        onShare = { onShareArticle(first) },
                        onDismiss = { onDismissArticle(first.id) },
                        onImageLongPress = onImageLongPress,
                        onLinkRightClick = onLinkRightClick,
                        onSaveBookmark = onSaveBookmark,
                        onDiscussInAi = { onDiscussInAi(first, emptyList()) }
                    )

                    if (topFiveArticles.size >= 3) {
                        MostReadTopFiveCard(
                            articles = topFiveArticles,
                            onOpenArticle = { targetUrl ->
                                readerArticle = topFiveArticles.firstOrNull { it.url == targetUrl } ?: return@MostReadTopFiveCard onOpenArticle(targetUrl)
                            },
                            onImageLongPress = onImageLongPress
                        )
                    }

                    val rest = displayedArticles.drop(1)
                    if (feedColumns > 1) {
                        rest.chunked(feedColumns).forEachIndexed { rowIdx, rowArticles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowArticles.forEachIndexed { colIdx, article ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        ForYouFeaturedCard(
                                            article = article,
                                            index = 1 + rowIdx * feedColumns + colIdx,
                                            isLiked = article.id in likedArticleIds,
                                            cardColor = cardColor,
                                            cardBorder = cardBorder,
                                            onOpen = { readerArticle = article },
                                            onLike = { onToggleLike(article.id) },
                                            onShare = { onShareArticle(article) },
                                            onDismiss = { onDismissArticle(article.id) },
                                            onImageLongPress = onImageLongPress,
                                            onLinkRightClick = onLinkRightClick,
                                            onSaveBookmark = onSaveBookmark,
                                            onDiscussInAi = { onDiscussInAi(article, emptyList()) }
                                        )
                                    }
                                }
                                repeat((feedColumns - rowArticles.size).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        rest.forEachIndexed { idx, article ->
                            if (idx % 3 == 0) {
                                ForYouFeaturedCard(
                                    article = article,
                                    index = idx + 1,
                                    isLiked = article.id in likedArticleIds,
                                    cardColor = cardColor,
                                    cardBorder = cardBorder,
                                    onOpen = { readerArticle = article },
                                    onLike = { onToggleLike(article.id) },
                                    onShare = { onShareArticle(article) },
                                    onDismiss = { onDismissArticle(article.id) },
                                    onImageLongPress = onImageLongPress,
                                    onLinkRightClick = onLinkRightClick,
                                    onSaveBookmark = onSaveBookmark,
                                    onDiscussInAi = { onDiscussInAi(article, emptyList()) }
                                )
                            } else {
                                NewsCompactListCard(
                                    article = article,
                                    index = idx + 1,
                                    isLiked = article.id in likedArticleIds,
                                    cardColor = cardColor,
                                    cardBorder = cardBorder,
                                    onOpen = { readerArticle = article },
                                    onLike = { onToggleLike(article.id) },
                                    onShare = { onShareArticle(article) },
                                    onDismiss = { onDismissArticle(article.id) },
                                    onImageLongPress = onImageLongPress,
                                    onLinkRightClick = onLinkRightClick,
                                    onSaveBookmark = onSaveBookmark,
                                    onDiscussInAi = { onDiscussInAi(article, emptyList()) }
                                )
                            }
                        }
                    }
                }

                StartFeedTab.PERSONAL -> {
                    if (feedColumns > 1) {
                        displayedArticles.chunked(feedColumns).forEachIndexed { rowIdx, rowArticles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowArticles.forEachIndexed { colIdx, article ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        ForYouFeaturedCard(
                                            article = article,
                                            index = rowIdx * feedColumns + colIdx,
                                            isLiked = article.id in likedArticleIds,
                                            cardColor = cardColor,
                                            cardBorder = cardBorder,
                                            onOpen = { readerArticle = article },
                                            onLike = { onToggleLike(article.id) },
                                            onShare = { onShareArticle(article) },
                                            onDismiss = { onDismissArticle(article.id) },
                                            onImageLongPress = onImageLongPress,
                                            onLinkRightClick = onLinkRightClick,
                                            onSaveBookmark = onSaveBookmark,
                                            onDiscussInAi = { onDiscussInAi(article, emptyList()) }
                                        )
                                    }
                                }
                                repeat((feedColumns - rowArticles.size).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        displayedArticles.forEachIndexed { idx, article ->
                            ForYouFeaturedCard(
                                article = article,
                                index = idx,
                                isLiked = article.id in likedArticleIds,
                                cardColor = cardColor,
                                cardBorder = cardBorder,
                                onOpen = { readerArticle = article },
                                onLike = { onToggleLike(article.id) },
                                onShare = { onShareArticle(article) },
                                onDismiss = { onDismissArticle(article.id) },
                                onImageLongPress = onImageLongPress,
                                onLinkRightClick = onLinkRightClick,
                                onSaveBookmark = onSaveBookmark,
                                onDiscussInAi = { onDiscussInAi(article, emptyList()) }
                            )
                        }
                    }
                }

                StartFeedTab.NEWS -> {
                    if (feedColumns > 1) {
                        displayedArticles.chunked(feedColumns).forEachIndexed { rowIdx, rowArticles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowArticles.forEachIndexed { colIdx, article ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        ForYouFeaturedCard(
                                            article = article,
                                            index = rowIdx * feedColumns + colIdx,
                                            isLiked = article.id in likedArticleIds,
                                            cardColor = cardColor,
                                            cardBorder = cardBorder,
                                            onOpen = { readerArticle = article },
                                            onLike = { onToggleLike(article.id) },
                                            onShare = { onShareArticle(article) },
                                            onDismiss = { onDismissArticle(article.id) },
                                            onImageLongPress = onImageLongPress,
                                            onLinkRightClick = onLinkRightClick,
                                            onSaveBookmark = onSaveBookmark,
                                            onDiscussInAi = { onDiscussInAi(article, emptyList()) }
                                        )
                                    }
                                }
                                repeat((feedColumns - rowArticles.size).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        displayedArticles.forEachIndexed { idx, article ->
                            NewsCompactListCard(
                                article = article,
                                index = idx,
                                isLiked = article.id in likedArticleIds,
                                cardColor = cardColor,
                                cardBorder = cardBorder,
                                onOpen = { readerArticle = article },
                                onLike = { onToggleLike(article.id) },
                                onShare = { onShareArticle(article) },
                                onDismiss = { onDismissArticle(article.id) },
                                onImageLongPress = onImageLongPress,
                                onLinkRightClick = onLinkRightClick,
                                onSaveBookmark = onSaveBookmark,
                                onDiscussInAi = { onDiscussInAi(article, emptyList()) }
                            )
                        }
                    }
                }

                StartFeedTab.BILDLICH -> {
                    if (feedColumns > 1) {
                        displayedArticles.chunked(feedColumns).forEachIndexed { rowIdx, rowArticles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                rowArticles.forEachIndexed { colIdx, article ->
                                    Box(modifier = Modifier.weight(1f)) {
                                        BildlichPortraitCard(
                                            article = article,
                                            index = rowIdx * feedColumns + colIdx,
                                            isLiked = article.id in likedArticleIds,
                                            cardColor = cardColor,
                                            cardBorder = cardBorder,
                                            onOpen = { readerArticle = article },
                                            onLike = { onToggleLike(article.id) },
                                            onShare = { onShareArticle(article) },
                                            onDismiss = { onDismissArticle(article.id) },
                                            onImageLongPress = onImageLongPress,
                                            onLinkRightClick = onLinkRightClick,
                                            onSaveBookmark = onSaveBookmark,
                                            onDiscussInAi = { onDiscussInAi(article, emptyList()) }
                                        )
                                    }
                                }
                                repeat((feedColumns - rowArticles.size).coerceAtLeast(0)) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        displayedArticles.forEachIndexed { idx, article ->
                            BildlichPortraitCard(
                                article = article,
                                index = idx,
                                isLiked = article.id in likedArticleIds,
                                cardColor = cardColor,
                                cardBorder = cardBorder,
                                onOpen = { readerArticle = article },
                                onLike = { onToggleLike(article.id) },
                                onShare = { onShareArticle(article) },
                                onDismiss = { onDismissArticle(article.id) },
                                onImageLongPress = onImageLongPress,
                                onLinkRightClick = onLinkRightClick,
                                onSaveBookmark = onSaveBookmark,
                                onDiscussInAi = { onDiscussInAi(article, emptyList()) }
                            )
                        }
                    }
                }

                StartFeedTab.WIDGETS -> Unit
            }

            // Smooth progressive pagination (keeps 60 FPS opening, expands to full 50-100+ list)
            if (visibleCount < baseFiltered.size) {
                val remaining = baseFiltered.size - visibleCount
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = LocalOretmColors.current.accent.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, LocalOretmColors.current.accent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                visibleCount = (visibleCount + NEWS_PAGE_STEP).coerceAtMost(baseFiltered.size)
                            }
                            .testTag("discover_load_more_button")
                    ) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp, horizontal = 10.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Показать ещё ($remaining)",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = LocalOretmColors.current.accent,
                                maxLines = 1
                            )
                        }
                    }
                    if (remaining > NEWS_PAGE_STEP) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = cardColor,
                            border = cardBorder,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { visibleCount = baseFiltered.size }
                                .testTag("discover_show_all_button")
                        ) {
                            Box(
                                modifier = Modifier.padding(vertical = 12.dp, horizontal = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Все (${baseFiltered.size})",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    readerArticle?.let { selected ->
        FeedArticleReaderDialog(
            article = selected,
            isLiked = selected.id in likedArticleIds,
            onDismiss = { readerArticle = null },
            onToggleLike = { onToggleLike(selected.id) },
            onSaveBookmark = onSaveBookmark,
            onDiscussInAi = onDiscussInAi,
            onOpenOriginalSite = onOpenArticle,
            onShare = onShareArticle,
            onImageLongPress = onImageLongPress
        )
    }
}

@Composable
private fun ForYouFeaturedCard(
    article: DiscoverArticle,
    index: Int,
    isLiked: Boolean,
    cardColor: Color,
    cardBorder: BorderStroke,
    onOpen: () -> Unit,
    onLike: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
    onImageLongPress: (String, String?) -> Unit = { _, _ -> },
    onLinkRightClick: (String, String) -> Unit = { _, _ -> },
    onSaveBookmark: (String, String) -> Unit = { _, _ -> },
    onDiscussInAi: () -> Unit = {}
) {
    val accent = Color(article.topic.accentHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .oretmDesktopHoverBorder(
                shape = RoundedCornerShape(20.dp),
                hoverColor = accent.copy(alpha = 0.72f)
            )
            .oretmRightClick {
                if (article.imageUrl.isNotBlank()) onImageLongPress(article.imageUrl, article.url)
                else onLinkRightClick(article.url, article.title)
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpen)
            .testTag("discover_article_$index"),
        shape = RoundedCornerShape(20.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Source header row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(accent),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = article.sourceName.take(1).uppercase(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        ),
                        color = Color.White
                    )
                }
                Text(
                    text = article.sourceName,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = article.topic.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent
                )
            }

            // Large 16:9 Photo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(198.dp)
                    .padding(horizontal = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
            ) {
                ArticlePhotoView(article = article, modifier = Modifier.fillMaxSize(), onImageLongPress = onImageLongPress)
            }

            // Bold headline
            Text(
                text = article.title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Bold,
                    lineHeight = 22.sp
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 4.dp)
            )

            // Reaction footer: Thumbs Up + Share + Time + Dismiss X
            ArticleReactionFooter(
                article = article,
                index = index,
                isLiked = isLiked,
                onLike = onLike,
                onShare = onShare,
                onDismiss = onDismiss,
                onBookmark = { onSaveBookmark(article.title, article.url) },
                onDiscussAi = onDiscussInAi,
                modifier = Modifier.padding(start = 6.dp, end = 4.dp, bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun MostReadTopFiveCard(
    articles: List<DiscoverArticle>,
    onOpenArticle: (String) -> Unit,
    onImageLongPress: (String, String?) -> Unit = { _, _ -> }
) {
    val firstColumn = articles.take(3)
    val secondColumn = articles.drop(3).take(2)

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("most_read_card"),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFF281D13),
        border = BorderStroke(1.dp, Color(0xFF5A3D22).copy(alpha = 0.72f))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        listOf(
                            Color(0xFF3E2916),
                            Color(0xFF211710),
                            Color(0xFF181414)
                        )
                    )
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Самое читаемое",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        ),
                        color = Color.White
                    )
                    Text(
                        text = "Топ-5 сегодня",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFD6B99B)
                    )
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item(key = "most_read_col_1") {
                        Column(
                            modifier = Modifier.width(292.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            firstColumn.forEachIndexed { idx, article ->
                                MostReadRowItem(
                                    rank = idx + 1,
                                    article = article,
                                    onClick = { onOpenArticle(article.url) },
                                    onImageLongPress = onImageLongPress
                                )
                            }
                        }
                    }
                    if (secondColumn.isNotEmpty()) {
                        item(key = "most_read_col_2") {
                            Column(
                                modifier = Modifier.width(292.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                secondColumn.forEachIndexed { idx, article ->
                                    MostReadRowItem(
                                        rank = idx + 4,
                                        article = article,
                                        onClick = { onOpenArticle(article.url) },
                                        onImageLongPress = onImageLongPress
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MostReadRowItem(
    rank: Int,
    article: DiscoverArticle,
    onClick: () -> Unit,
    onImageLongPress: (String, String?) -> Unit = { _, _ -> }
) {
    val badgeColor = when (rank) {
        1 -> Color(0xFFDC2626)
        2 -> Color(0xFFEA580C)
        3 -> Color(0xFFD97706)
        else -> Color(0xFF64748B)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp)
            .testTag("most_read_item_$rank"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(RoundedCornerShape(12.dp))
        ) {
            ArticlePhotoView(article = article, modifier = Modifier.fillMaxSize(), onImageLongPress = onImageLongPress)
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .size(22.dp)
                    .clip(RoundedCornerShape(bottomEnd = 8.dp))
                    .background(badgeColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = rank.toString(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    ),
                    color = Color.White
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = article.title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    lineHeight = 18.sp
                ),
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                OretmMenuIcons.TrendingBarsIcon(size = 13.dp, tint = Color(0xFFF97316))
                Text(
                    text = "${baseViewsLabel(article, rank)} просмотров",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFFD6B99B)
                )
            }
        }
    }
}

@Composable
private fun NewsCompactListCard(
    article: DiscoverArticle,
    index: Int,
    isLiked: Boolean,
    cardColor: Color,
    cardBorder: BorderStroke,
    onOpen: () -> Unit,
    onLike: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
    onImageLongPress: (String, String?) -> Unit = { _, _ -> },
    onLinkRightClick: (String, String) -> Unit = { _, _ -> },
    onSaveBookmark: (String, String) -> Unit = { _, _ -> },
    onDiscussInAi: () -> Unit = {}
) {
    val accent = Color(article.topic.accentHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .oretmDesktopHoverBorder(
                shape = RoundedCornerShape(20.dp),
                hoverColor = accent.copy(alpha = 0.72f)
            )
            .oretmRightClick {
                if (article.imageUrl.isNotBlank()) onImageLongPress(article.imageUrl, article.url)
                else onLinkRightClick(article.url, article.title)
            }
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpen)
            .testTag("discover_article_$index"),
        shape = RoundedCornerShape(20.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 12.dp, top = 12.dp, bottom = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(accent),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = article.sourceName.take(1).uppercase(),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }
                        Text(
                            text = article.sourceName,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 20.sp
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box(
                    modifier = Modifier
                        .size(width = 104.dp, height = 82.dp)
                        .clip(RoundedCornerShape(14.dp))
                ) {
                    ArticlePhotoView(article = article, modifier = Modifier.fillMaxSize(), onImageLongPress = onImageLongPress)
                }
            }

            ArticleReactionFooter(
                article = article,
                index = index,
                isLiked = isLiked,
                onLike = onLike,
                onShare = onShare,
                onDismiss = onDismiss,
                onBookmark = { onSaveBookmark(article.title, article.url) },
                onDiscussAi = onDiscussInAi,
                modifier = Modifier.padding(start = 6.dp, end = 4.dp, bottom = 2.dp)
            )
        }
    }
}

@Composable
private fun BildlichPortraitCard(
    article: DiscoverArticle,
    index: Int,
    isLiked: Boolean,
    cardColor: Color,
    cardBorder: BorderStroke,
    onOpen: () -> Unit,
    onLike: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
    onImageLongPress: (String, String?) -> Unit = { _, _ -> },
    onLinkRightClick: (String, String) -> Unit = { _, _ -> },
    onSaveBookmark: (String, String) -> Unit = { _, _ -> },
    onDiscussInAi: () -> Unit = {}
) {
    val accent = Color(article.topic.accentHex)
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .oretmDesktopHoverBorder(
                shape = RoundedCornerShape(24.dp),
                hoverColor = accent.copy(alpha = 0.72f)
            )
            .oretmRightClick {
                if (article.imageUrl.isNotBlank()) onImageLongPress(article.imageUrl, article.url)
                else onLinkRightClick(article.url, article.title)
            }
            .clip(RoundedCornerShape(24.dp))
            .clickable(onClick = onOpen)
            .testTag("discover_article_$index"),
        shape = RoundedCornerShape(24.dp),
        color = cardColor,
        border = cardBorder
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(340.dp)
            ) {
                ArticlePhotoView(article = article, modifier = Modifier.fillMaxSize(), onImageLongPress = onImageLongPress)
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    Color.Black.copy(alpha = 0.08f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.78f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = "${article.sourceName} • ${article.topic.displayName}",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Text(
                        text = article.title,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            lineHeight = 22.sp
                        ),
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            ArticleReactionFooter(
                article = article,
                index = index,
                isLiked = isLiked,
                onLike = onLike,
                onShare = onShare,
                onDismiss = onDismiss,
                onBookmark = { onSaveBookmark(article.title, article.url) },
                onDiscussAi = onDiscussInAi,
                modifier = Modifier.padding(start = 8.dp, end = 4.dp, top = 2.dp, bottom = 4.dp)
            )
        }
    }
}

@Composable
private fun ArticleReactionFooter(
    article: DiscoverArticle,
    index: Int,
    isLiked: Boolean,
    onLike: () -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
    onBookmark: () -> Unit = {},
    onDiscussAi: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val likesCount = baseLikesCount(article) + if (isLiked) 1 else 0
    val likeColor = if (isLiked) LocalOretmColors.current.accent else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Thumbs up reaction
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(onClick = onLike)
                .padding(horizontal = 6.dp)
                .testTag("discover_like_$index"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OretmMenuIcons.ThumbsUpIcon(size = 16.dp, filled = isLiked, tint = likeColor)
            Text(
                text = likesCount.toString(),
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                color = likeColor
            )
        }

        // 1-click Save to Bookmarks
        IconButton(
            onClick = onBookmark,
            modifier = Modifier.testTag("discover_bookmark_$index")
        ) {
            OretmIcons.Bookmark(size = 16.dp, filled = false, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        // 1-click Discuss in ORETM AI
        Row(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .heightIn(min = 48.dp)
                .clip(RoundedCornerShape(12.dp))
                .clickable(onClick = onDiscussAi)
                .padding(horizontal = 6.dp)
                .testTag("discover_ai_$index"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            OretmMenuIcons.SparkleAi(size = 14.dp, tint = Color(0xFF8B5CF6))
            Text(
                text = "AI",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = Color(0xFF8B5CF6),
                maxLines = 1
            )
        }

        // Share button
        IconButton(
            onClick = onShare,
            modifier = Modifier.testTag("discover_share_$index")
        ) {
            OretmIcons.Share(size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        Text(
            text = article.publishedAgo,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.85f),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 4.dp)
        )

        IconButton(
            onClick = onDismiss,
            modifier = Modifier.testTag("discover_dismiss_$index")
        ) {
            OretmIcons.Close(size = 15.dp, tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f))
        }
    }
}
