package com.example.gazeteler

import android.content.Context
import android.content.Intent
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Switch
import android.os.Bundle
import android.view.ContextThemeWrapper
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebSettings
import android.webkit.WebView
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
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

// NOT: html'in arka planı sayfa zemini (canvas) olarak çizilir ve WebView'de filtreden etkilenmez.
// Bu yüzden zemin doğrudan SİYAH verilir; kutuların kendi beyaz arka planları filtreyle siyaha döner.
// Okuyucu koyu modu: tüm siteler için TEK yöntem (renk eviriği). Siteler WebView içinde
// her zaman "açık tema" olarak çizilir; koyu mod yalnızca bu filtreyle uygulanır.
// Resim/video/iframe ve CSS arka plan resimleri tekrar evrilerek orijinal renklerine döner.
private const val DARK_ON_JS = """
(function () {
  try {
    var ID = 'gazeteler-dark-css';
    var css = 'html{filter:invert(1) hue-rotate(180deg)!important;background-color:#000!important;}' +
      'img,picture,video,canvas,iframe,embed,object,[data-gz-bg="1"]{filter:invert(1) hue-rotate(180deg)!important;}';
    function ensureStyle() {
      var el = document.getElementById(ID);
      if (!el) {
        el = document.createElement('style');
        el.id = ID;
        (document.head || document.documentElement).appendChild(el);
      }
      if (el.textContent !== css) el.textContent = css;
    }
    var SEL = '[style*="background"],[class*="img" i],[class*="image" i],[class*="photo" i],' +
      '[class*="cover" i],[class*="thumb" i],[class*="hero" i],[class*="slide" i],' +
      '[class*="video" i],[class*="banner" i]';
    function mark() {
      var list = document.querySelectorAll(SEL);
      var n = Math.min(list.length, 800);
      for (var i = 0; i < n; i++) {
        var el = list[i];
        if (el.hasAttribute('data-gz-bg') || el.hasAttribute('data-gz-c')) continue;
        var bg = getComputedStyle(el).backgroundImage;
        if (bg && bg.indexOf('url(') !== -1) el.setAttribute('data-gz-bg', '1');
        else el.setAttribute('data-gz-c', '1');
      }
    }
    ensureStyle();
    mark();
    if (window.__gzDarkObs) { try { window.__gzDarkObs.disconnect(); } catch (e) {} }
    var timer = null;
    var obs = new MutationObserver(function () {
      if (timer) return;
      timer = setTimeout(function () { timer = null; ensureStyle(); mark(); }, 300);
    });
    obs.observe(document.documentElement, { childList: true, subtree: true });
    window.__gzDarkObs = obs;
    setTimeout(function () { try { obs.disconnect(); } catch (e) {} }, 15000);
  } catch (e) {}
})();
"""

private const val DARK_OFF_JS = """
(function () {
  try {
    var el = document.getElementById('gazeteler-dark-css');
    if (el) el.remove();
    if (window.__gzDarkObs) { try { window.__gzDarkObs.disconnect(); } catch (e) {} }
    var m = document.querySelectorAll('[data-gz-bg]');
    for (var i = 0; i < m.length; i++) m[i].removeAttribute('data-gz-bg');
  } catch (e) {}
})();
"""

private fun applyReaderDarkCss(webView: WebView, enabled: Boolean) {
    webView.evaluateJavascript(if (enabled) DARK_ON_JS else DARK_OFF_JS, null)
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
    // Açılışta: "Favoriler ile başla" açık ve favori varsa Favoriler, sayfa da ayarlardaki başlangıç sekmesi
    var filter by remember {
        mutableStateOf(if (vm.startWithFavs && vm.all.any { it.id in vm.favs }) Filter.FAV else Filter.ALL)
    }
    var tab by remember { mutableIntStateOf(vm.startTab) }
    var showSettings by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<Source?>(null) }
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
    if (showSettings) {
        SettingsScreen(vm = vm) { showSettings = false }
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
                    label = { Text("Ayarlar") },
                    icon = { Icon(Icons.Outlined.Settings, null) },
                    selected = false,
                    onClick = {
                        scope.launch { drawer.close() }
                        showSettings = true
                    },
                    modifier = Modifier.padding(NavigationDrawerItemDefaults.ItemPadding)
                )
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
                                onDelete = { deleteTarget = s }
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

    deleteTarget?.let { t ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Gazeteyi sil") },
            text = { Text("\"${t.name}\" listeden tamamen silinsin mi? Favorilerden de kaldırılır.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.deleteSource(t)
                    deleteTarget = null
                    say("${t.name} silindi")
                }) { Text("Sil", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Vazgeç") } }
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
                    "Birleştir: mevcut verilerin korunur, aynı ID veya adresli kaynaklar tekrar eklenmez.\n" +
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SourceRow(s: Source, fav: Boolean, onOpen: () -> Unit, onFav: () -> Unit, onDelete: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    var menu by remember { mutableStateOf(false) }
    val dangerColor = Color(0xFFFF5252)

    Box(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(if (menu) dangerColor.copy(alpha = 0.14f) else Color.Transparent)
                .combinedClickable(
                    onClick = onOpen,
                    onLongClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        menu = true
                    }
                )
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
        DropdownMenu(
            expanded = menu,
            onDismissRequest = { menu = false },
            containerColor = Color(0xFF2B1113),
            border = BorderStroke(1.dp, dangerColor.copy(alpha = 0.65f)),
            shape = RoundedCornerShape(14.dp)
        ) {
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(dangerColor.copy(alpha = 0.22f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Delete,
                                contentDescription = null,
                                tint = dangerColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            "Sil",
                            color = dangerColor,
                            fontWeight = FontWeight.SemiBold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                },
                onClick = {
                    menu = false
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    onDelete()
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(vm: MainVm, onBack: () -> Unit) {
    var showStart by remember { mutableStateOf(false) }
    val pages = listOf("Son Dakika", "Gazeteler")
    BackHandler(onBack = onBack)
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Ayarlar") },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Geri") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).fillMaxWidth()) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .clickable { showStart = true }
                    .padding(horizontal = 24.dp, vertical = 16.dp)
            ) {
                Text("Başlangıç sayfası", style = MaterialTheme.typography.titleMedium)
                Text(
                    pages.getOrElse(vm.startTab) { pages[0] },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .clickable { vm.updateStartWithFavs(!vm.startWithFavs) }
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Favoriler ile başla", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Eğer favori listen varsa favoriler ile başla",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.width(16.dp))
                Switch(checked = vm.startWithFavs, onCheckedChange = { vm.updateStartWithFavs(it) })
            }
        }
    }
    if (showStart) {
        AlertDialog(
            onDismissRequest = { showStart = false },
            title = { Text("Başlangıç sayfası") },
            text = {
                Column {
                    pages.forEachIndexed { i, label ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    vm.updateStartTab(i)
                                    showStart = false
                                }
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            RadioButton(
                                selected = vm.startTab == i,
                                onClick = {
                                    vm.updateStartTab(i)
                                    showStart = false
                                }
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(label, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { showStart = false }) { Text("Kapat") } }
        )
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

@Suppress("DEPRECATION")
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

    // Düğmeye basılınca ya da tema değişince koyu modu sayfaya uygula / kaldır
    LaunchedEffect(forceDarkSite) {
        holder[0]?.let { applyReaderDarkCss(it, forceDarkSite) }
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
                // Açık temalı bağlam: WebView, uygulamanın/cihazın karanlık temasını görüp
                // sitelere "prefers-color-scheme: dark" bildirmesin. Koyu modu biz uyguluyoruz.
                WebView(ContextThemeWrapper(c, android.R.style.Theme_DeviceDefault_Light_NoActionBar)).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    // WebView'in kendi otomatik karartmasını kapat (bizim filtreyle çakışıyordu)
                    if (Build.VERSION.SDK_INT >= 33) {
                        settings.isAlgorithmicDarkeningAllowed = false
                    } else if (Build.VERSION.SDK_INT >= 29) {
                        settings.forceDark = WebSettings.FORCE_DARK_OFF
                    }
                    // Arka plan, sayfanın gerçek görünümüne göre: evirik koyu modda siyah, aksi halde beyaz
                    setBackgroundColor(if (currentForceDark) Color.Black.toArgb() else Color.White.toArgb())
                    var earlyFor: String? = null
                    webViewClient = object : AdBlockWebViewClient() {
                        override fun onPageFinished(view: WebView, url: String?) {
                            super.onPageFinished(view, url)
                            if (url != null && url != lastUrl) {
                                lastUrl = url
                                view.post { view.scrollTo(0, 0) }
                                view.postDelayed({ view.scrollTo(0, 0) }, 150)
                                view.postDelayed({ view.scrollTo(0, 0) }, 500)
                            }
                            applyReaderDarkCss(view, currentForceDark)
                        }
                    }
                    webChromeClient = object : WebChromeClient() {
                        override fun onProgressChanged(view: WebView?, newProgress: Int) {
                            if (view != null) {
                                // Sayfa çizilirken (yanıp sönmeyi önlemek için) bir kez, bitince tekrar uygula
                                if (newProgress in 30..99 && view.url != earlyFor) {
                                    earlyFor = view.url
                                    applyReaderDarkCss(view, currentForceDark)
                                } else if (newProgress == 100) {
                                    applyReaderDarkCss(view, currentForceDark)
                                }
                            }
                        }
                    }
                    holder[0] = this
                    loadUrl(page.url)
                }
            },
            update = { w ->
                w.setBackgroundColor(if (forceDarkSite) Color.Black.toArgb() else Color.White.toArgb())
            }
        )
    }
}
