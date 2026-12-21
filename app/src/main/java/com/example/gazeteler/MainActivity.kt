package com.example.gazeteler

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.Article
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator
import java.util.Locale
import kotlin.math.abs

private fun openInExternalBrowser(context: Context, url: String) {
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    try {
        context.startActivity(intent)
    } catch (_: ActivityNotFoundException) {
    }
}

private val SOURCE_ICON_KEYS: Set<String> = setOf(
    "amerikaninsesi", "anadoluajansi", "ankahaber", "birgun", "birikim", "cgtnturk",
    "demokrathaber", "dirilispostasi", "finansgundem", "googletr", "gunes", "halktv",
    "independentturkish", "korkusuzmedya", "ligtv", "mackolik", "meteoroloji", "milligazete",
    "skorsozcu", "sokgazetesi", "sol", "sozcu", "sporx", "star", "t24", "teknokulis",
    "tele1", "teyitorg", "yeniasya", "yenimesaj", "abcgazetesi", "ajansspor", "aksam",
    "almonitortr", "artigercek", "aydinlik", "bbcturkce", "bianet", "bloomberg", "chip",
    "cnnturk", "cumhuriyet", "daktilo1984", "diken", "donanimhaber", "dwtr", "dovizcom",
    "dunya", "ekonomim", "ensonhaber", "euronews", "eurosport", "evrensel", "f5haber",
    "fanatik", "fotomac", "fotospor", "futbolarena", "gazeteoksijen", "gazetepencere",
    "gercekgundem", "goal", "haberaktuel", "haber7", "haberler", "haberturk", "hurriyet",
    "internethaber", "investingtr", "karar", "kisadalga", "logtr", "medyafaresi",
    "medyaradar", "medyascope", "memurlarnet", "milliyet", "mynet", "nefes", "ntv",
    "ntvspor", "odatv", "onedio", "ortadogu", "paraanaliz", "posta", "sabah", "serbestiyet",
    "shiftdelete", "sondakika", "sputniknewstr", "takvim", "technopat", "teknolojioku",
    "teknoseyir", "toplumsal", "trt", "tv100", "turkgun", "turkiyegazetesi", "vatan",
    "webrazzi", "webtekno", "yeniasir", "yenisafak", "yenicag", "yurtgazetesi"
)

private val SOURCE_ICON_ALIASES: Map<String, String> = mapOf(
    "abcgazetesi" to "abcgazetesi",
    "almonitor" to "almonitortr",
    "amerikaninsesi" to "amerikaninsesi",
    "voaturkce" to "amerikaninsesi",
    "anadoluajansi" to "anadoluajansi",
    "aa" to "anadoluajansi",
    "ankahaber" to "ankahaber",
    "bbcturkce" to "bbcturkce",
    "bbc" to "bbcturkce",
    "beinsports" to "ligtv",
    "bloomberght" to "bloomberg",
    "cnnturk" to "cnnturk",
    "dovizcom" to "dovizcom",
    "dwturkce" to "dwtr",
    "dw" to "dwtr",
    "gazetevatan" to "vatan",
    "goaltr" to "goal",
    "googlehaberler" to "googletr",
    "haberlercom" to "haberler",
    "halktv" to "halktv",
    "independentturkce" to "independentturkish",
    "indyturk" to "independentturkish",
    "investingcom" to "investingtr",
    "kisadalga" to "kisadalga",
    "korkusuzmedya" to "korkusuzmedya",
    "log" to "logtr",
    "mackolik" to "mackolik",
    "medyaradar" to "medyaradar",
    "memurlarnet" to "memurlarnet",
    "ntvspor" to "ntvspor",
    "odatv" to "odatv",
    "ortadogu" to "ortadogu",
    "sok" to "sokgazetesi",
    "sozcuspor" to "skorsozcu",
    "sputnik" to "sputniknewstr",
    "teknokulis" to "teknokulis",
    "teknolojioku" to "teknolojioku",
    "teknoseyir" to "teknoseyir",
    "teyitorg" to "teyitorg",
    "trthaber" to "trt",
    "turkiyegazetesi" to "turkiyegazetesi",
    "yeniasir" to "yeniasir",
    "yenicag" to "yenicag",
    "yenisafak" to "yenisafak",
    "yurt" to "yurtgazetesi"
)

private fun normalizeIconKey(raw: String): String {
    val cleaned = raw.lowercase(Locale("tr", "TR"))
        .replace("ç", "c")
        .replace("ğ", "g")
        .replace("ı", "i")
        .replace("ö", "o")
        .replace("ş", "s")
        .replace("ü", "u")
        .replace(Regex("[^a-z0-9]"), "")
    return SOURCE_ICON_ALIASES[cleaned] ?: cleaned
}

private fun resolveSourceIconKey(sourceId: String, name: String, webUrl: String): String? {
    val cleanId = sourceId.removePrefix("d:").removePrefix("c:")
    for (candidate in listOf(cleanId, name)) {
        val key = normalizeIconKey(candidate)
        if (key in SOURCE_ICON_KEYS) return key
    }
    val host = runCatching { Uri.parse(webUrl).host?.lowercase(Locale.ROOT)?.removePrefix("www.") }.getOrNull()
    if (!host.isNullOrBlank()) {
        val hostKey = normalizeIconKey(host.substringBefore("."))
        if (hostKey in SOURCE_ICON_KEYS) return hostKey
    }
    return null
}

private suspend fun loadEmbeddedIconBitmap(context: Context, iconKey: String): ImageBitmap? =
    withContext(Dispatchers.IO) {
        runCatching {
            context.assets.open("source_icons/$iconKey.png").use { input ->
                BitmapFactory.decodeStream(input)?.asImageBitmap()
            }
        }.getOrNull()
    }

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppTheme { App() } }
    }
}

data class Page(val title: String, val url: String)

enum class Filter(val label: String, val icon: ImageVector) {
    ALL("Tüm Gazeteler", Icons.Outlined.Public),
    FAV("Favoriler", Icons.Filled.Star),
    HABER("Haberler", Icons.AutoMirrored.Outlined.Article),
    TEKNOLOJI("Teknoloji", Icons.Outlined.Computer),
    SPOR("Spor", Icons.Outlined.SportsSoccer)
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    val scheme = if (isSystemInDarkTheme())
        darkColorScheme(
            primary = Color(0xFF80CBC4),
            background = Color(0xFF14181A),
            surface = Color(0xFF14181A)
        )
    else lightColorScheme(primary = Color(0xFF00796B))
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(vm: MainVm = viewModel()) {
    var filter by remember { mutableStateOf(Filter.ALL) }
    var tab by remember { mutableIntStateOf(0) }
    var page by remember { mutableStateOf<Page?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val collator = remember { Collator.getInstance(Locale("tr", "TR")) }

    val p = page
    if (p != null) {
        Reader(p) { page = null }
        return
    }

    val srcs = vm.all
        .filter {
            when (filter) {
                Filter.ALL -> true
                Filter.FAV -> it.id in vm.favs
                Filter.HABER -> it.cat == Cat.HABER
                Filter.TEKNOLOJI -> it.cat == Cat.TEKNOLOJI
                Filter.SPOR -> it.cat == Cat.SPOR
            }
        }
        .sortedWith { a, b -> collator.compare(a.name, b.name) }
    val names = srcs.map { it.name }.toSet()
    val news = vm.headlines.filter { it.source in names }

    ModalNavigationDrawer(
        drawerState = drawer,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(Modifier.height(24.dp))
                Text(
                    "Gazeteler",
                    style = MaterialTheme.typography.headlineMedium,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
                )
                Filter.entries.forEach { f ->
                    NavigationDrawerItem(
                        label = { Text(f.label) },
                        icon = { Icon(f.icon, null) },
                        selected = f == filter,
                        onClick = {
                            filter = f
                            scope.launch { drawer.close() }
                        },
                        modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(filter.label) },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawer.open() } }) {
                            Icon(Icons.Filled.Menu, "Menü")
                        }
                    },
                    actions = {
                        IconButton(onClick = { showAdd = true }) {
                            Icon(Icons.Outlined.NoteAdd, "Gazete ekle")
                        }
                        Box {
                            IconButton(onClick = { menu = true }) {
                                Icon(Icons.Filled.MoreVert, "Diğer")
                            }
                            DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                                DropdownMenuItem(
                                    text = { Text("Yenile") },
                                    onClick = { menu = false; vm.refresh() }
                                )
                            }
                        }
                    }
                )
            }
        ) { pad ->
            Column(Modifier.padding(pad)) {
                TabRow(selectedTabIndex = tab) {
                    Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Son Dakika") })
                    Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Gazeteler") })
                }
                if (tab == 0) {
                    PullToRefreshBox(isRefreshing = vm.loading, onRefresh = { vm.refresh() }) {
                        LazyColumn(Modifier.fillMaxSize()) {
                            if (news.isEmpty()) {
                                item {
                                    Text(
                                        if (vm.loading) "Yükleniyor…" else "Haber yok. Aşağı çekip yenile.",
                                        modifier = Modifier.padding(24.dp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            items(news) { h ->
                                HeadlineRow(h) { page = Page(h.source, h.link) }
                            }
                        }
                    }
                } else {
                    LazyColumn(Modifier.fillMaxSize()) {
                        if (srcs.isEmpty()) {
                            item {
                                Text(
                                    "Henüz favori yok. ★ ile ekleyebilirsin.",
                                    modifier = Modifier.padding(24.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        items(srcs) { s ->
                            SourceRow(
                                s = s,
                                fav = s.id in vm.favs,
                                onOpen = { page = Page(s.name, s.webUrl) },
                                onFav = { vm.toggleFav(s.id) },
                                onDelete = { vm.removeCustom(s.id) }
                            )
                            HorizontalDivider()
                        }
                    }
                }
            }
        }
    }

    if (showAdd) {
        AddDialog(
            onDismiss = { showAdd = false },
            onAdd = { n, w, r, c ->
                vm.addCustom(n, w, r, c)
                showAdd = false
            }
        )
    }
}

@Composable
fun HeadlineRow(h: Headline, onClick: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Text(h.title, style = MaterialTheme.typography.bodyLarge, maxLines = 3, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Text(
            listOfNotNull(h.source, ago(h.time).takeIf { it.isNotEmpty() }).joinToString(" · "),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
    HorizontalDivider()
}

@Composable
fun SourceRow(s: Source, fav: Boolean, onOpen: () -> Unit, onFav: () -> Unit, onDelete: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpen)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Avatar(name = s.name, sourceId = s.id, webUrl = s.webUrl)
        Spacer(Modifier.width(16.dp))
        Text(s.name, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
        if (s.custom) {
            IconButton(onClick = onDelete) {
                Icon(Icons.Filled.Delete, "Sil", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        IconButton(onClick = onFav) {
            Icon(
                if (fav) Icons.Filled.Star else Icons.Filled.StarBorder,
                "Favori",
                tint = if (fav) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun Avatar(name: String, sourceId: String = "", webUrl: String = "") {
    val ctx = LocalContext.current
    val iconKey = remember(sourceId, name, webUrl) {
        resolveSourceIconKey(sourceId, name, webUrl)
    }
    val bitmap by produceState<ImageBitmap?>(initialValue = null, key1 = iconKey) {
        value = if (iconKey != null) loadEmbeddedIconBitmap(ctx, iconKey) else null
    }

    Box(
        Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                if (bitmap != null) Color(0xFFF4F6F7)
                else Color.hsv((abs(name.hashCode()) % 360).toFloat(), 0.55f, 0.65f)
            ),
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = name,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                contentScale = ContentScale.Fit
            )
        } else {
            Text(
                name.first().uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
fun AddDialog(onDismiss: () -> Unit, onAdd: (String, String, String, Cat) -> Unit) {
    var name by remember { mutableStateOf("") }
    var web by remember { mutableStateOf("") }
    var rss by remember { mutableStateOf("") }
    var cat by remember { mutableStateOf(Cat.HABER) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Gazete ekle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name, onValueChange = { name = it },
                    label = { Text("Gazete Adı") }, singleLine = true
                )
                OutlinedTextField(
                    value = web, onValueChange = { web = it },
                    label = { Text("Gazete Web URL") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                )
                OutlinedTextField(
                    value = rss, onValueChange = { rss = it },
                    label = { Text("RSS URL (isteğe bağlı)") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri)
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Cat.entries.forEach { c ->
                        FilterChip(
                            selected = cat == c,
                            onClick = { cat = c },
                            label = { Text(c.label, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = name.isNotBlank() && web.isNotBlank(),
                onClick = { onAdd(name.trim(), web.trim(), rss.trim(), cat) }
            ) { Text("Tamam") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Reader(page: Page, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val holder = remember { arrayOfNulls<WebView>(1) }
    var loadError by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(true) }
    var progress by remember { mutableIntStateOf(0) }
    var retryKey by remember { mutableIntStateOf(0) }
    val readerBgColor = MaterialTheme.colorScheme.background

    LaunchedEffect(page.url, retryKey, isLoading, loadError) {
        if (isLoading && !loadError) {
            delay(12_000L)
            if (isLoading && !loadError) {
                holder[0]?.stopLoading()
                isLoading = false
                loadError = true
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            holder[0]?.let { w ->
                w.stopLoading()
                (w.parent as? ViewGroup)?.removeView(w)
                w.destroy()
            }
            holder[0] = null
        }
    }

    BackHandler {
        val w = holder[0]
        if (w != null && w.canGoBack()) {
            loadError = false
            isLoading = true
            w.goBack()
        } else {
            onBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(page.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") }
                },
                actions = {
                    IconButton(onClick = {
                        val url = holder[0]?.url ?: page.url
                        openInExternalBrowser(ctx, url)
                    }) { Icon(Icons.Outlined.OpenInBrowser, "Tarayıcıda aç") }
                }
            )
        }
    ) { pad ->
        Box(
            modifier = Modifier
                .padding(pad)
                .fillMaxSize()
                .background(readerBgColor)
        ) {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { c ->
                    WebView(c).apply {
                        val webView = this
                        setBackgroundColor(readerBgColor.toArgb())
                        settings.javaScriptEnabled = true
                        settings.domStorageEnabled = true
                        settings.mixedContentMode = WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE
                        settings.cacheMode = WebSettings.LOAD_DEFAULT
                        CookieManager.getInstance().apply {
                            setAcceptCookie(true)
                            setAcceptThirdPartyCookies(webView, true)
                        }
                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                                isLoading = newProgress < 100
                            }
                        }
                        val adBlock = AdBlockWebViewClient()
                        webViewClient = object : WebViewClient() {
                            override fun shouldInterceptRequest(
                                view: WebView,
                                request: WebResourceRequest
                            ): WebResourceResponse? = adBlock.shouldInterceptRequest(view, request)

                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                super.onPageStarted(view, url, favicon)
                                loadError = false
                                isLoading = true
                            }

                            override fun onPageFinished(view: WebView, url: String?) {
                                adBlock.onPageFinished(view, url)
                                isLoading = false
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                super.onReceivedError(view, request, error)
                                if (request?.isForMainFrame == true) {
                                    isLoading = false
                                    loadError = true
                                }
                            }

                            override fun onReceivedHttpError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                errorResponse: WebResourceResponse?
                            ) {
                                super.onReceivedHttpError(view, request, errorResponse)
                                if (request?.isForMainFrame == true && (errorResponse?.statusCode ?: 0) >= 400) {
                                    isLoading = false
                                    loadError = true
                                }
                            }
                        }
                        holder[0] = this
                        loadUrl(page.url)
                    }
                }
            )

            if (isLoading && !loadError) {
                LinearProgressIndicator(
                    progress = { (progress / 100f).coerceIn(0.05f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopCenter)
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(readerBgColor.copy(alpha = 0.72f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator()
                        Spacer(Modifier.height(12.dp))
                        Text(
                            text = "Sayfa yükleniyor…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (loadError) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(readerBgColor)
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Sayfa uygulama içinde yüklenemedi.",
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = page.url,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(20.dp))
                    Button(onClick = {
                        openInExternalBrowser(ctx, page.url)
                    }) {
                        Text("Tarayıcıda Aç")
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(onClick = {
                        loadError = false
                        isLoading = true
                        progress = 0
                        retryKey += 1
                        holder[0]?.loadUrl(page.url)
                    }) {
                        Text("Tekrar Dene")
                    }
                }
            }
        }
    }
}