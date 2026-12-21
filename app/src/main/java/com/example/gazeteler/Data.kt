package com.example.gazeteler

import android.content.Context
import android.util.Xml
import org.json.JSONArray
import org.json.JSONObject
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Locale

enum class Cat(val label: String) {
    HABER("Haberler"), TEKNOLOJI("Teknoloji"), SPOR("Spor")
}

data class Source(
    val id: String,
    val name: String,
    val webUrl: String,
    val rssUrl: String?,
    val cat: Cat,
    val custom: Boolean = false
)

data class Headline(val title: String, val link: String, val time: Long, val source: String)

// ad|site|rss|kategori (H=haber, T=teknoloji, S=spor). RSS yoksa "-"
private const val DEFAULTS = """
ABC Gazetesi|https://abcgazetesi.com.tr|https://www.abcgazetesi.com/rss|H
Akşam|https://www.aksam.com.tr|https://www.aksam.com.tr/rss/rss.asp|H
Al-Monitor|https://www.al-monitor.com|https://www.al-monitor.com/rss|H
Amerikanın Sesi|https://www.voaturkce.com|-|H
Anadolu Ajansı|https://www.aa.com.tr|https://www.aa.com.tr/tr/rss/default?cat=guncel|H
Anka Haber|https://ankahaber.net|-|H
Artı Gerçek|https://www.artigercek.com|https://www.artigercek.com/rss|H
Aydınlık|https://www.aydinlik.com.tr|https://www.aydinlik.com.tr/rss|H
BBC Türkçe|https://www.bbc.com/turkce|https://feeds.bbci.co.uk/turkce/rss.xml|H
Bianet|https://bianet.org|https://bianet.org/bianet.rss|H
BirGün|https://www.birgun.net|https://www.birgun.net/xml/rss.xml|H
Bloomberg HT|https://www.bloomberght.com|https://www.bloomberght.com/rss|H
CNN Türk|https://www.cnnturk.com|https://www.cnnturk.com/feed/rss/all/news|H
Cumhuriyet|https://www.cumhuriyet.com.tr|https://www.cumhuriyet.com.tr/rss/son_dakika.xml|H
Döviz.com|https://www.doviz.com|https://haber.doviz.com/rss|H
Dünya|https://www.dunya.com|https://www.dunya.com/rss|H
DW Türkçe|https://www.dw.com/tr/|https://rss.dw.com/xml/rss-tur-all|H
Euronews|https://tr.euronews.com|https://tr.euronews.com/rss|H
Habertürk|https://www.haberturk.com|https://www.haberturk.com/rss|H
Halk TV|https://halktv.com.tr|https://halktv.com.tr/rss|H
Hürriyet|https://www.hurriyet.com.tr|https://www.hurriyet.com.tr/rss/anasayfa|H
Medyascope|https://medyascope.tv|https://medyascope.tv/feed/|H
Milliyet|https://www.milliyet.com.tr|https://www.milliyet.com.tr/rss/rssnew/gundemrss.xml|H
NTV|https://www.ntv.com.tr|https://www.ntv.com.tr/son-dakika.rss|H
Sabah|https://www.sabah.com.tr|https://www.sabah.com.tr/rss/anasayfa.xml|H
Sözcü|https://www.sozcu.com.tr|https://www.sozcu.com.tr/feeds-rss-category-sozcu|H
T24|https://t24.com.tr|-|H
TRT Haber|https://www.trthaber.com|https://www.trthaber.com/sondakika.rss|H
Yeni Şafak|https://www.yenisafak.com|https://www.yenisafak.com/rss?take=60|H
Chip|https://www.chip.com.tr|https://www.chip.com.tr/rss|T
Diken|https://www.diken.com.tr|https://www.diken.com.tr/feed|T
DonanımHaber|https://www.donanimhaber.com|https://www.donanimhaber.com/rss/anasayfa|T
ShiftDelete|https://shiftdelete.net|https://shiftdelete.net/rss|T
Technopat|https://www.technopat.net|https://www.technopat.net/feed/|T
Webrazzi|https://webrazzi.com|https://webrazzi.com/feed|T
Webtekno|https://www.webtekno.com|https://www.webtekno.com/rss.xml|T
Ajansspor|https://ajansspor.com|https://ajansspor.com/feed|S
beIN Sports|https://beinsports.com.tr|-|S
Fanatik|https://www.fanatik.com.tr|-|S
Fotomaç|https://www.fotomac.com.tr|https://www.fotomac.com.tr/rss/son24saat.xml|S
Fotospor|https://www.fotospor.com.tr/|https://www.fotospor.com.tr/feed/rss_sondakika.xml|S
Maçkolik|https://www.mackolik.com|-|S
NTV Spor|https://www.ntvspor.net|https://www.ntvspor.net/rss/anasayfa|S
Sporx|https://www.sporx.com|-|S
"""

fun defaultSources(): List<Source> =
    DEFAULTS.lines().filter { it.isNotBlank() }.map { l ->
        val p = l.split("|")
        Source(
            id = "d:" + p[0],
            name = p[0],
            webUrl = p[1],
            rssUrl = p[2].takeIf { it != "-" },
            cat = when (p[3]) {
                "T" -> Cat.TEKNOLOJI
                "S" -> Cat.SPOR
                else -> Cat.HABER
            }
        )
    }

class Store(ctx: Context) {
    private val sp = ctx.getSharedPreferences("gazeteler", Context.MODE_PRIVATE)

    fun favorites(): Set<String> = sp.getStringSet("fav", emptySet())!!.toSet()

    fun saveFavorites(s: Set<String>) {
        sp.edit().putStringSet("fav", s).apply()
    }

    fun custom(): List<Source> {
        val arr = JSONArray(sp.getString("custom", "[]"))
        return (0 until arr.length()).map {
            val o = arr.getJSONObject(it)
            Source(
                id = o.getString("id"),
                name = o.getString("name"),
                webUrl = o.getString("web"),
                rssUrl = o.optString("rss").ifBlank { null },
                cat = Cat.valueOf(o.getString("cat")),
                custom = true
            )
        }
    }

    fun saveCustom(list: List<Source>) {
        val arr = JSONArray()
        list.forEach {
            arr.put(
                JSONObject()
                    .put("id", it.id)
                    .put("name", it.name)
                    .put("web", it.webUrl)
                    .put("rss", it.rssUrl ?: "")
                    .put("cat", it.cat.name)
            )
        }
        sp.edit().putString("custom", arr.toString()).apply()
    }
}

object Rss {
    private val formats = listOf(
        "EEE, dd MMM yyyy HH:mm:ss Z",
        "EEE, dd MMM yyyy HH:mm:ss zzz",
        "dd MMM yyyy HH:mm:ss Z",
        "yyyy-MM-dd'T'HH:mm:ssXXX",
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX",
        "yyyy-MM-dd HH:mm:ss"
    )

    private fun parseDate(s: String?): Long {
        if (s.isNullOrBlank()) return 0
        for (f in formats) {
            try {
                return SimpleDateFormat(f, Locale.ENGLISH).parse(s.trim())!!.time
            } catch (_: Exception) {
            }
        }
        return 0
    }

    fun fetch(src: Source): List<Headline> {
        val url = src.rssUrl ?: return emptyList()
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 8000
        c.readTimeout = 8000
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", "Mozilla/5.0 (Android) Gazeteler/1.0")
        try {
            return c.inputStream.use { parse(it, src.name) }
        } finally {
            c.disconnect()
        }
    }

    private fun parse(ins: InputStream, name: String): List<Headline> {
        val p = Xml.newPullParser()
        p.setFeature(XmlPullParser.FEATURE_PROCESS_NAMESPACES, false)
        p.setInput(ins, null)
        val out = ArrayList<Headline>()
        var title: String? = null
        var link: String? = null
        var date: String? = null
        var inItem = false
        var ev = p.eventType
        while (ev != XmlPullParser.END_DOCUMENT) {
            if (ev == XmlPullParser.START_TAG) {
                when (p.name) {
                    "item", "entry" -> {
                        inItem = true; title = null; link = null; date = null
                    }
                    "title" -> if (inItem) title = p.nextText().trim()
                    "link" -> if (inItem) {
                        val href = p.getAttributeValue(null, "href")
                        if (href != null) {
                            val rel = p.getAttributeValue(null, "rel")
                            if (rel == null || rel == "alternate") link = href
                        } else {
                            link = p.nextText().trim()
                        }
                    }
                    "pubDate", "published", "updated", "dc:date" ->
                        if (inItem) date = p.nextText()
                }
            } else if (ev == XmlPullParser.END_TAG && (p.name == "item" || p.name == "entry")) {
                inItem = false
                val t = title
                val l = link
                if (!t.isNullOrBlank() && !l.isNullOrBlank()) {
                    out += Headline(t, l, parseDate(date), name)
                }
            }
            ev = p.next()
        }
        return out
    }
}

fun ago(t: Long): String {
    if (t <= 0) return ""
    val m = (System.currentTimeMillis() - t) / 60000
    return when {
        m < 1 -> "şimdi"
        m < 60 -> "$m dk"
        m < 1440 -> "${m / 60} sa"
        else -> "${m / 1440} g"
    }
}
