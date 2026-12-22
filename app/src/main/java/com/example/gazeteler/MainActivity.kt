package com.example.gazeteler

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.Contrast
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.OpenInBrowser
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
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
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.Collator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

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

private val OledDarkScheme = darkColorScheme(
    primary = Color(0xFF80CBC4),
    background = Color(0xFF000000),
    surface = Color(0xFF000000),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF090B0C),
    surfaceContainer = Color(0xFF101315),
    surfaceContainerHigh = Color(0xFF161A1D),
    surfaceContainerHighest = Color(0xFF1D2226)
)

private val NATIVE_DARK_HOSTS = listOf(
    "bloomberght.com"
)

private val INVERT_DARK_HOSTS = listOf(
    "aksam.com.tr"
)

private fun applyReaderDarkCss(webView: WebView, enabled: Boolean) {
    val currentUrl = webView.url.orEmpty()
    val host = runCatching { Uri.parse(currentUrl).host?.lowercase(Locale.ROOT).orEmpty() }.getOrDefault("")
    val isNativeDark = NATIVE_DARK_HOSTS.any { host.contains(it) }
    val isInvertSite = INVERT_DARK_HOSTS.any { host.contains(it) }

    val js = if (!enabled || isNativeDark) {
        """
        (function() {
          const el = document.getElementById('gazeteler-oled-css');
          if (el) el.remove();
        })();
        """.trimIndent()
    } else if (isInvertSite) {
        """
        (function() {
          const id = 'gazeteler-oled-css';
          let el = document.getElementById(id);
          if (!el) {
            el = document.createElement('style');
            el.id = id;
            (document.head || document.documentElement).appendChild(el);
          }
          el.textContent = `
            html { filter: invert(0.92) hue-rotate(180deg) !important; background: #000 !important; color-scheme: dark !important; }
            img, video, picture, canvas, svg, [style*="background-image"] {
              filter: invert(1) hue-rotate(180deg) !important;
            }
          `;
        })();
        """.trimIndent()
    } else {
        """
        (function() {
          const id = 'gazeteler-oled-css';
          let el = document.getElementById(id);
          if (!el) {
            el = document.createElement('style');
            el.id = id;
            (document.head || document.documentElement).appendChild(el);
          }
          el.textContent = `
            :root { color-scheme: dark !important; }
            html, body {
              background-color: #0b0d0f !important;
              color: #e6eaee !important;
            }
            main, article, section, header, footer, nav, aside,
            [class*="card"], [class*="news"], [class*="headline"], [class*="list"], [class*="bar"] {
              background-color: #0b0d0f !important;
              color: #e6eaee !important;
              border-color: #22282e !important;
            }
            a, h1, h2, h3, h4, p, span, li {
              color: inherit !important;
            }
            input, textarea, select, button {
              background-color: #15191d !important;
              color: #f0f3f5 !important;
              border-color: #2c333a !important;
            }
            img, video, picture, canvas, svg {
              filter: none !important;
              opacity: 1 !important;
            }
          `;
        })();
        """.trimIndent()
    }
    webView.evaluateJavascript(js, null)
    if (!enabled || isNativeDark) {
        webView.post { webView.invalidate() }
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = Store(applicationContext)
        setContent {
            var themeMode by remember { mutableStateOf(store.themeMode()) }
            val isDark = when (themeMode) {
                ThemeMode.SYSTEM -> isSystemInDarkTheme()
                ThemeMode.LIGHT -> false
                ThemeMode.OLED -> true
            }
            AppTheme(isDark = isDark) {
                App(
                    themeMode = themeMode,
                    isDarkTheme = isDark,
                    onThemeModeChange = { mode ->
                        themeMode = mode
                        store.saveThemeMode(mode)
                    }
                )
            }
        }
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
fun AppTheme(isDark: Boolean, content: @Composable () -> Unit) {
    val scheme = if (isDark) OledDarkScheme else lightColorScheme(primary = Color(0xFF00796B))
    MaterialTheme(colorScheme = scheme, content = content)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun App(
    themeMode: ThemeMode,
    isDarkTheme: Boolean,
    onThemeModeChange: (ThemeMode) -> Unit,
    vm: MainVm = viewModel()
) {
    var filter by remember { mutableStateOf(Filter.ALL) }
    var tab by remember { mutableIntStateOf(0) }
    var page by remember { mutableStateOf<Page?>(null) }
    var showAdd by remember { mutableStateOf(false) }
    var showTheme by remember { mutableStateOf(false) }
    var menu by remember { mutableStateOf(false) }
    val drawer = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val collator = remember { Collator.getInstance(Locale("tr", "TR")) }
    val snackbar = remember { SnackbarHostState() }
    var showBackup by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var pendingImport by remember { mutableStateOf<Backup.Parsed?>(null) }
    fun say(msg: String) {
        scope.launch { snackbar.showSnackbar(msg) }
    }
    val exportLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) vm.exportBackup(uri) { say(it) }
    }
    val importLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) vm.readBackup(uri) { parsed, err ->
            if (parsed != null) pendingImport = parsed else say(err ?: "Dosya okunamadı")
        }
    }

    val p = page
    if (p != null) {
        Reader(page = p, isDarkTheme = isDarkTheme) { page = null }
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
                Spacer(Modifier.weight(1f))
                HorizontalDivider(Modifier.padding(horizontal = 28.dp, vertical = 8.dp))
                NavigationDrawerItem(
                    label = { Text("Tema: ${themeMode.label}") },
                    icon = { Icon(Icons.Outlined.Palette, null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawer.close() }
                        showTheme = true
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Yedekleme") },
                    icon = { Icon(Icons.Outlined.Backup, null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawer.close() }
                        showBackup = true
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                NavigationDrawerItem(
                    label = { Text("Hakkında") },
                    icon = { Icon(Icons.Outlined.Info, null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawer.close() }
                        showAbout = true
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
                Spacer(Modifier.height(12.dp))
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbar) },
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
                            items(news, key = { it.link }) { h ->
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
                        items(srcs, key = { it.id }) { s ->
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

    if (showTheme) {
        ThemeDialog(
            current = themeMode,
            onDismiss = { showTheme = false },
            onSelect = { mode ->
                onThemeModeChange(mode)
                showTheme = false
            }
        )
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

    if (showBackup) {
        BackupDialog(
            onDismiss = { showBackup = false },
            onExport = {
                showBackup = false
                val stamp = SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(Date())
                exportLauncher.launch("gazeteler-yedek-$stamp.json")
            },
            onImport = {
                showBackup = false
                importLauncher.launch(arrayOf("*/*"))
            }
        )
    }

    pendingImport?.let { bk ->
        ImportDialog(
            bk = bk,
            onDismiss = { pendingImport = null },
            onMerge = {
                say(vm.applyBackup(bk, false))
                pendingImport = null
            },
            onOverwrite = {
                say(vm.applyBackup(bk, true))
                pendingImport = null
            }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("Hakkında") },
            text = { Text("Yapım Murat BOSTANCI ® 2026 Ver. ${BuildConfig.VERSION_NAME}") },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("Tamam") } }
        )
    }
}

@Composable
fun ThemeDialog(
    current: ThemeMode,
    onDismiss: () -> Unit,
    onSelect: (ThemeMode) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tema seç") },
        text = {
            Column {
                ThemeMode.entries.forEach { mode ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onSelect(mode) }
                            .padding(vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = mode == current, onClick = { onSelect(mode) })
                        Spacer(Modifier.width(12.dp))
                        Text(mode.label, style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
fun BackupDialog(onDismiss: () -> Unit, onExport: () -> Unit, onImport: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yedekleme") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Favoriler ve eklediğin kaynaklar tek bir .json dosyasına kaydedilir.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onExport, modifier = Modifier.fillMaxWidth()) {
                    Text("Yedek Al (Dışa Aktar)")
                }
                OutlinedButton(onClick = onImport, modifier = Modifier.fillMaxWidth()) {
                    Text("Yedeği Geri Yükle (İçe Aktar)")
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}

@Composable
fun ImportDialog(
    bk: Backup.Parsed,
    onDismiss: () -> Unit,
    onMerge: () -> Unit,
    onOverwrite: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yedeği geri yükle") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Dosyada ${bk.custom.size} özel kaynak ve ${bk.favs.size} favori var.",
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    "Birleştir: mevcut verilerin korunur, aynı ID veya adresli kaynaklar tekrar eklenmez.
" +
                        "Üzerine yaz: mevcut favoriler ve özel kaynaklar silinir, yedektekiler yüklenir.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Button(onClick = onMerge, modifier = Modifier.fillMaxWidth()) {
                    Text("Birleştir")
                }
                OutlinedButton(onClick = onOverwrite, modifier = Modifier.fillMaxWidth()) {
                    Text("Üzerine yaz")
                }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("İptal") } }
    )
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
fun Reader(page: Page, isDarkTheme: Boolean, onBack: () -> Unit) {
    val ctx = LocalContext.current
    val holder = remember { arrayOfNulls<WebView>(1) }
    var forceDarkSite by remember(page.url, isDarkTheme) { mutableStateOf(isDarkTheme) }
    val currentForceDark by rememberUpdatedState(forceDarkSite)
    var lastUrl by remember(page.url) { mutableStateOf<String?>(null) }

    LaunchedEffect(page.url) {
        lastUrl = null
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
        if (w != null && w.canGoBack()) w.goBack() else onBack()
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
                        forceDarkSite = !forceDarkSite
                        holder[0]?.let { applyReaderDarkCss(it, forceDarkSite) }
                    }) {
                        Icon(
                            Icons.Outlined.Contrast,
                            contentDescription = "Karanlık sayfa",
                            tint = if (forceDarkSite) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                        )
                    }
                    IconButton(onClick = {
                        val url = holder[0]?.url ?: page.url
                        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    }) { Icon(Icons.Outlined.OpenInBrowser, "Tarayıcıda aç") }
                }
            )
        }
    ) { pad ->
        AndroidView(
            modifier = Modifier.padding(pad).fillMaxSize(),
            factory = { c ->
                WebView(c).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    setBackgroundColor(if (isDarkTheme) Color.Black.toArgb() else Color.White.toArgb())
                    webViewClient = object : AdBlockWebViewClient() {
                        override fun onPageFinished(view: WebView, url: String?) {
                            super.onPageFinished(view, url)
                            if (url != null && url != lastUrl) {
                                lastUrl = url
                                view.post { resetReaderScrollToTop(view) }
                                view.postDelayed({ resetReaderScrollToTop(view) }, 150)
                                view.postDelayed({ resetReaderScrollToTop(view) }, 500)
                            }
                            applyReaderDarkCss(view, currentForceDark)
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            if (newProgress == 100 && view != null) {
                                applyReaderDarkCss(view, currentForceDark)
                            }
                        }
                    }
                    holder[0] = this
                    loadUrl(page.url)
                }
            },
            update = { w ->
                w.setBackgroundColor(if (isDarkTheme) Color.Black.toArgb() else Color.White.toArgb())
                applyReaderDarkCss(w, forceDarkSite)
            }
        )
    }
}
