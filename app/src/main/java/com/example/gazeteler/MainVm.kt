package com.example.gazeteler

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext

class MainVm(app: Application) : AndroidViewModel(app) {
    private val store = Store(app)
    private val defaults = defaultSources()

    var custom by mutableStateOf(store.custom())
        private set
    var favs by mutableStateOf(store.favorites())
        private set
    var headlines by mutableStateOf<List<Headline>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set

    val all: List<Source> get() = defaults + custom

    init {
        refresh()
    }

    fun toggleFav(id: String) {
        favs = if (id in favs) favs - id else favs + id
        store.saveFavorites(favs)
    }

    fun addCustom(name: String, web: String, rss: String, cat: Cat) {
        fun fix(u: String) = if (u.startsWith("http://") || u.startsWith("https://")) u else "https://$u"
        val s = Source(
            id = "c:" + System.currentTimeMillis(),
            name = name,
            webUrl = fix(web),
            rssUrl = rss.takeIf { it.isNotBlank() }?.let { fix(it) },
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

    fun refresh() {
        if (loading) return
        loading = true
        viewModelScope.launch {
            val sem = Semaphore(8)
            val list = all.filter { it.rssUrl != null }
            val res = withContext(Dispatchers.IO) {
                list.map { s ->
                    async {
                        sem.withPermit {
                            try {
                                Rss.fetch(s).take(15)
                            } catch (e: Exception) {
                                emptyList()
                            }
                        }
                    }
                }.awaitAll().flatten()
            }
            headlines = res.distinctBy { it.link }.sortedByDescending { it.time }
            loading = false
        }
    }
}
