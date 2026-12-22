package com.example.gazeteler

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

class MainVm(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    private val cache = HeadlineCache(app)
    private val defaults = defaultSources()
    private var job: Job? = null

    var custom by mutableStateOf(store.custom())
        private set
    var favs by mutableStateOf(store.favorites())
        private set
    var headlines by mutableStateOf<List<Headline>>(emptyList())
        private set
    var loading by mutableStateOf(true)
        private set

    var deletedIds by mutableStateOf(store.deletedIds())
        private set
    var startTab by mutableStateOf(store.startTab())
        private set
    var startWithFavs by mutableStateOf(store.startWithFavs())
        private set

    val all: List<Source> get() = defaults.filter { it.id !in deletedIds } + custom

    fun updateStartTab(i: Int) {
        startTab = i
        store.saveStartTab(i)
    }

    fun updateStartWithFavs(b: Boolean) {
        startWithFavs = b
        store.saveStartWithFavs(b)
    }

    /** Gazeteyi tamamen siler: özel kaynak listeden çıkar, varsayılan olan "silinenler"e eklenir. */
    fun deleteSource(s: Source) {
        if (s.custom) {
            removeCustom(s.id)
        } else {
            deletedIds = deletedIds + s.id
            favs = favs - s.id
            store.saveDeletedIds(deletedIds)
            store.saveFavorites(favs)
        }
        headlines = headlines.filter { it.source != s.name }
    }

    init {
        // 1) Önbelleği hemen göster  2) ağ güncellemesini arka planda başlat
        viewModelScope.launch {
            val cached = withContext(Dispatchers.IO) { cache.load() }
            if (cached.isNotEmpty()) headlines = cached
            refresh()
        }
    }

    fun toggleFav(id: String) {
        favs = if (id in favs) favs - id else favs + id
        store.saveFavorites(favs)
    }

    fun addCustom(name: String, web: String, rss: String, cat: Cat) {
        val s = Source(
            id = "c:" + System.currentTimeMillis(),
            name = name,
            webUrl = Backup.fix(web),
            rssUrl = rss.takeIf { it.isNotBlank() }?.let { Backup.fix(it) },
            cat = cat,
            custom = true
        )
        custom = custom + s
        store.saveCustom(custom)
        refresh()
    }

    fun removeCustom(id: String) {
        custom = custom.filter { it.id != id }
        favs = favs - id
        store.saveCustom(custom)
        store.saveFavorites(favs)
    }

    /**
     * Tüm kaynakları paralel çeker. Her kaynak geldikçe liste hemen güncellenir;
     * yavaş ya da hata veren kaynak diğerlerini bekletmez, eski (önbellekteki) başlıkları korunur.
     */
    fun refresh() {
        job?.cancel()
        loading = true
        val list = all.filter { it.rssUrl != null }
        val names = list.map { it.name }.toSet()
        val old = headlines.filter { it.source in names }.groupBy { it.source }

        job = viewModelScope.launch {
            val fresh = HashMap<String, List<Headline>>()
            fun publish() {
                headlines = (old.filterKeys { it !in fresh }.values.flatten() + fresh.values.flatten())
                    .distinctBy { it.link }
                    .sortedByDescending { it.time }
            }

            // Çok yavaş kaynaklar için yenileme göstergesini en geç 10 sn sonra kapat
            val timer = launch { delay(10_000); loading = false }
            val sem = Semaphore(10)
            coroutineScope {
                list.map { s ->
                    async(Dispatchers.IO) {
                        val r = sem.withPermit {
                            try {
                                Rss.fetch(s)
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                null
                            }
                        }
                        if (!r.isNullOrEmpty()) {
                            withContext(Dispatchers.Main) {
                                fresh[s.name] = r
                                publish()
                            }
                        }
                    }
                }.awaitAll()
            }
            timer.cancel()
            publish()
            loading = false
            val snapshot = headlines
            withContext(Dispatchers.IO) { cache.save(snapshot) }
        }
    }

    // ---------- Yedekleme ----------

    fun exportBackup(uri: Uri, onDone: (String) -> Unit) {
        val json = Backup.export(all, favs, custom, deletedIds, BuildConfig.VERSION_NAME)
        val favCount = all.count { it.id in favs }
        val customCount = custom.size
        viewModelScope.launch {
            val msg = withContext(Dispatchers.IO) {
                try {
                    getApplication<Application>().contentResolver.openOutputStream(uri, "wt")!!
                        .use { it.write(json.toByteArray(Charsets.UTF_8)) }
                    "Yedek kaydedildi: $favCount favori, $customCount özel kaynak"
                } catch (e: Exception) {
                    "Yedek alınamadı"
                }
            }
            onDone(msg)
        }
    }

    fun readBackup(uri: Uri, onResult: (Backup.Parsed?, String?) -> Unit) {
        viewModelScope.launch {
            val r: Pair<Backup.Parsed?, String?> = withContext(Dispatchers.IO) {
                try {
                    val text = getApplication<Application>().contentResolver.openInputStream(uri)!!
                        .use { it.readBytes().toString(Charsets.UTF_8) }
                    Pair(Backup.parse(text), null)
                } catch (e: IllegalArgumentException) {
                    Pair(null, e.message)
                } catch (e: Exception) {
                    Pair(null, "Geçersiz yedek dosyası")
                }
            }
            onResult(r.first, r.second)
        }
    }

    /** overwrite=false: birleştir (ID/URL eşleşenler tekrar eklenmez); true: mevcut veriyi yedekle değiştir. */
    fun applyBackup(bk: Backup.Parsed, overwrite: Boolean): String {
        val defaultIds = defaults.map { it.id }.toSet()
        val importedDeleted = bk.deleted.filter { it in defaultIds }.toSet()
        val newDeleted = if (overwrite) importedDeleted else deletedIds + importedDeleted
        val activeDefaults = defaults.filter { it.id !in newDeleted }
        val idMap = HashMap<String, String>()
        val result = ArrayList<Source>()
        if (!overwrite) result += custom
        var added = 0
        var skipped = 0

        bk.custom.forEach { s ->
            val web = Backup.fix(s.webUrl)
            val key = Backup.normUrl(web)
            val sameId = activeDefaults.firstOrNull { Backup.normUrl(it.webUrl) == key }?.id
                ?: result.firstOrNull { Backup.normUrl(it.webUrl) == key }?.id
            if (sameId != null) {
                idMap[s.id] = sameId
                skipped++
            } else {
                var id = s.id
                if (id.isBlank() || id.startsWith("d:") || result.any { it.id == id }) {
                    id = "c:" + System.currentTimeMillis() + "-" + added
                }
                idMap[s.id] = id
                result += s.copy(id = id, webUrl = web, rssUrl = s.rssUrl?.let { Backup.fix(it) }, custom = true)
                added++
            }
        }

        val pool = activeDefaults + result
        val validIds = pool.map { it.id }.toSet()
        val importedFavs = bk.favs.mapNotNull { f ->
            idMap[f.id]
                ?: f.id.takeIf { it in validIds }
                ?: pool.firstOrNull {
                    f.webUrl.isNotBlank() && Backup.normUrl(it.webUrl) == Backup.normUrl(f.webUrl)
                }?.id
        }.toSet()

        val oldFavs = favs
        val newFavs = (if (overwrite) importedFavs else favs + importedFavs)
            .filter { it in validIds }.toSet()

        custom = result
        favs = newFavs
        deletedIds = newDeleted
        store.saveDeletedIds(newDeleted)
        store.saveCustom(custom)
        store.saveFavorites(favs)
        refresh()

        return if (overwrite) {
            "Yedek geri yüklendi: ${newFavs.size} favori, ${result.size} özel kaynak" +
                if (newDeleted.isNotEmpty()) ", ${newDeleted.size} silinmiş gazete" else ""
        } else {
            "Birleştirildi: $added yeni kaynak, ${(newFavs - oldFavs).size} yeni favori" +
                if (skipped > 0) " ($skipped kaynak zaten vardı)" else ""
        }
    }
}
