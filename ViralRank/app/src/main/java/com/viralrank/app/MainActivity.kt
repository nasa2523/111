package com.viralrank.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

private const val API_URL = "https://getanydata.com/api/boards/douyin/videos-high-like"

data class VideoItem(
    val title: String,
    val author: String,
    val url: String,
    val views: Long,
    val likes: Long,
    val raw: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { ViralRankApp { link ->
            runCatching { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(link))) }
        } }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ViralRankApp(openLink: (String) -> Unit) {
    var videos by remember { mutableStateOf<List<VideoItem>>(emptyList()) }
    var loading by remember { mutableStateOf(true) }
    var error by remember { mutableStateOf<String?>(null) }
    var liked by remember { mutableStateOf(setOf<String>()) }
    var sortByViews by remember { mutableStateOf(true) }
    var refreshTick by remember { mutableStateOf(0) }

    suspend fun load() {
        loading = true
        error = null
        try {
            val result = withContext(Dispatchers.IO) { fetchVideos() }
            videos = if (sortByViews) result.sortedByDescending { it.views } else result
            if (result.isEmpty()) error = "接口已响应，但未识别到视频列表。请检查 AnyData 返回字段结构。"
        } catch (e: Exception) {
            error = "获取数据失败：${e.message ?: "网络错误"}"
        } finally { loading = false }
    }

    LaunchedEffect(sortByViews, refreshTick) { load() }

    MaterialTheme(colorScheme = darkColorScheme(
        background = Color(0xFF08090D),
        surface = Color(0xFF151821),
        primary = Color(0xFFFF375F)
    )) {
        Box(Modifier.fillMaxSize().background(Color(0xFF08090D))) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text("ViralRank", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Black)
                        Text("抖音热门视频发现", color = Color.LightGray, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextButton(onClick = { sortByViews = !sortByViews }) {
                            Text(if (sortByViews) "播放量排序" else "原榜单排序", color = Color.White)
                        }
                        IconButton(onClick = { refreshTick++ }) {
                            Icon(Icons.Default.Refresh, "刷新", tint = Color.White)
                        }
                    }
                }
                if (loading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Color(0xFFFF375F))
                    }
                } else if (videos.isEmpty()) {
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(error ?: "暂无数据", color = Color.White)
                        Spacer(Modifier.height(14.dp))
                        Button(onClick = { refreshTick++ }) { Text("重新加载") }
                        Text("数据源：AnyData 高点赞率榜单", color = Color.Gray, fontSize = 12.sp)
                    }
                } else {
                    val pagerState = rememberPagerState(pageCount = { videos.size })
                    Box(Modifier.fillMaxSize()) {
                        VerticalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            pageSpacing = 8.dp
                        ) { page ->
                            val item = videos[page]
                            VideoPage(
                                item = item,
                                rank = page + 1,
                                total = videos.size,
                                isLiked = liked.contains(item.url),
                                onLike = { liked = if (liked.contains(item.url)) liked - item.url else liked + item.url },
                                onOpen = { if (item.url.isNotBlank()) openLink(item.url) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VideoPage(
    item: VideoItem, rank: Int, total: Int, isLiked: Boolean,
    onLike: () -> Unit, onOpen: () -> Unit
) {
    Box(
        Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 4.dp)
            .background(
                Brush.verticalGradient(listOf(Color(0xFF252A36), Color(0xFF10131B), Color(0xFF08090D))),
                RoundedCornerShape(22.dp)
            )
    ) {
        Column(
            Modifier.fillMaxSize().padding(22.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Surface(color = Color(0xFFFF375F), shape = RoundedCornerShape(20.dp)) {
                    Text("今日榜单  TOP $rank", Modifier.padding(horizontal = 12.dp, vertical = 7.dp), color = Color.White, fontWeight = FontWeight.Bold)
                }
                Text("$rank / $total", color = Color.LightGray)
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Text("▶", color = Color.White, fontSize = 64.sp)
                Spacer(Modifier.height(12.dp))
                Text("视频信息卡片", color = Color.LightGray, fontSize = 14.sp)
                Text("点击下方按钮观看抖音原视频", color = Color.Gray, fontSize = 12.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(item.title.ifBlank { "未提供视频标题" }, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 3, overflow = TextOverflow.Ellipsis)
                Text(if (item.author.isBlank()) "抖音创作者" else "@${item.author}", color = Color.LightGray, fontSize = 13.sp)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text("▶ ${formatCount(item.views)} 播放", color = Color.White, fontWeight = FontWeight.SemiBold)
                        Text("♥ ${formatCount(item.likes)} 点赞", color = Color.LightGray, fontSize = 13.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onLike) {
                            Icon(Icons.Default.Favorite, "收藏", tint = if (isLiked) Color(0xFFFF375F) else Color.White)
                        }
                        IconButton(onClick = onOpen) {
                            Icon(Icons.Default.OpenInNew, "打开原视频", tint = Color.White)
                        }
                    }
                }
                Button(onClick = onOpen, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF375F))) {
                    Text("打开抖音原视频")
                }
                Text("向上滑动浏览下一个 · 数据来自 AnyData", color = Color.Gray, fontSize = 11.sp)
            }
        }
    }
}

private fun fetchVideos(): List<VideoItem> {
    val connection = (URL(API_URL).openConnection() as HttpURLConnection).apply {
        requestMethod = "GET"
        connectTimeout = 15000
        readTimeout = 20000
        setRequestProperty("Accept", "application/json")
        setRequestProperty("User-Agent", "ViralRank-Android/0.1")
    }
    try {
        val code = connection.responseCode
        val stream = if (code in 200..299) connection.inputStream else connection.errorStream
        val body = stream.bufferedReader().use { it.readText() }
        if (code !in 200..299) error("HTTP $code: ${body.take(180)}")
        val root = JSONObject(body)
        val candidates = mutableListOf<JSONObject>()
        collectObjects(root, candidates)
        val found = candidates.mapNotNull { obj ->
            val title = firstString(obj, listOf("name", "title", "desc", "description", "videoTitle"))
            val link = firstString(obj, listOf("url", "link", "shareUrl", "videoUrl", "awemeUrl"))
            if (title.isBlank() && link.isBlank()) return@mapNotNull null
            VideoItem(
                title = title.ifBlank { "抖音视频" },
                author = firstString(obj, listOf("author", "nickname", "authorName", "userName")),
                url = link,
                views = firstNumber(obj, listOf("playCount", "viewCount", "播放量", "plays", "views", "heat")),
                likes = firstNumber(obj, listOf("diggCount", "likeCount", "点赞", "likes", "like")),
                raw = obj.toString()
            )
        }
        return found.distinctBy { if (it.url.isNotBlank()) it.url else it.title }
    } finally { connection.disconnect() }
}

private fun collectObjects(value: Any?, out: MutableList<JSONObject>) {
    when (value) {
        is JSONObject -> {
            out.add(value)
            val keys = value.keys()
            while (keys.hasNext()) collectObjects(value.opt(keys.next()), out)
        }
        is JSONArray -> for (i in 0 until value.length()) collectObjects(value.opt(i), out)
    }
}

private fun firstString(obj: JSONObject, keys: List<String>): String {
    for (key in keys) {
        val value = obj.opt(key)
        if (value is String && value.isNotBlank()) return value
    }
    return ""
}

private fun firstNumber(obj: JSONObject, keys: List<String>): Long {
    for (key in keys) {
        val value = obj.opt(key)
        val parsed = when (value) {
            is Number -> value.toLong()
            is String -> value.replace(",", "").replace("万", "0000").toDoubleOrNull()?.toLong()
            else -> null
        }
        if (parsed != null) return parsed
    }
    return 0L
}

private fun formatCount(value: Long): String = when {
    value >= 100_000_000 -> String.format("%.2f亿", value / 100_000_000.0)
    value >= 10_000 -> String.format("%.1f万", value / 10_000.0)
    else -> value.toString()
}
