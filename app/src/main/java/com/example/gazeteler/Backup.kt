package com.example.gazeteler

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Yedek dosyası (.json) biçimi: favoriler + kullanıcının eklediği özel kaynaklar. */
object Backup {
    const val FORMAT = 1

    data class FavRef(val id: String, val name: String, val webUrl: String)
    data class Parsed(
        val favs: List<FavRef>,
        val custom: List<Source>,
        val appVersion: String,
        val deleted: List<String> = emptyList()
    )

    fun fix(u: String): String {
        val t = u.trim()
        return if (t.startsWith("http://") || t.startsWith("https://")) t else "https://$t"
    }

    /** Aynı siteyi bulmak için: şema, www ve sondaki / yok sayılır. */
    fun normUrl(u: String): String =
        u.trim().lowercase().removePrefix("https://").removePrefix("http://")
            .removePrefix("www.").trimEnd('/')

    fun export(
        all: List<Source>,
        favs: Set<String>,
        custom: List<Source>,
        deleted: Set<String>,
        appVersion: String
    ): String {
        val root = JSONObject()
        root.put("app", "Gazeteler")
        root.put("format", FORMAT)
        root.put("appVersion", appVersion)
        root.put("exportedAt", SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ssZ", Locale.US).format(Date()))

        val fa = JSONArray()
        all.filter { it.id in favs }.forEach {
            fa.put(JSONObject().put("id", it.id).put("name", it.name).put("webUrl", it.webUrl))
        }
        root.put("favorites", fa)

        val ca = JSONArray()
        custom.forEach {
            ca.put(
                JSONObject()
                    .put("id", it.id)
                    .put("name", it.name)
                    .put("webUrl", it.webUrl)
                    .put("rssUrl", it.rssUrl ?: "")
                    .put("category", it.cat.name)
            )
        }
        root.put("customSources", ca)
        root.put("deletedSources", JSONArray(deleted.toList()))
        return root.toString(2)
    }

    fun parse(text: String): Parsed {
        val o = JSONObject(text)
        if (o.optString("app") != "Gazeteler") {
            throw IllegalArgumentException("Bu dosya bir Gazeteler yedeği değil")
        }
        val favs = ArrayList<FavRef>()
        val fa = o.optJSONArray("favorites")
        if (fa != null) {
            for (i in 0 until fa.length()) {
                val f = fa.optJSONObject(i) ?: continue
                favs += FavRef(f.optString("id"), f.optString("name"), f.optString("webUrl"))
            }
        }
        val custom = ArrayList<Source>()
        val ca = o.optJSONArray("customSources")
        if (ca != null) {
            for (i in 0 until ca.length()) {
                val c = ca.optJSONObject(i) ?: continue
                val name = c.optString("name").trim()
                val web = c.optString("webUrl").trim()
                if (name.isEmpty() || web.isEmpty()) continue
                custom += Source(
                    id = c.optString("id"),
                    name = name,
                    webUrl = web,
                    rssUrl = c.optString("rssUrl").trim().ifBlank { null },
                    cat = runCatching { Cat.valueOf(c.optString("category")) }.getOrDefault(Cat.HABER),
                    custom = true
                )
            }
        }
        val deleted = ArrayList<String>()
        val da = o.optJSONArray("deletedSources")
        if (da != null) {
            for (i in 0 until da.length()) {
                val id = da.optString(i)
                if (id.isNotBlank()) deleted += id
            }
        }
        return Parsed(favs, custom, o.optString("appVersion"), deleted)
    }
}
