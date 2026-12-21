package com.example.gazeteler

import android.webkit.WebResourceRequest
import android.webkit.WebResourceResponse
import android.webkit.WebView
import android.webkit.WebViewClient
import java.io.ByteArrayInputStream

/**
 * Reader içindeki WebView için reklam/izleme engelleyici.
 * 1) Bilinen reklam ve izleme alan adlarına giden istekleri boş yanıtla keser.
 * 2) Sayfa yüklenince reklam kapsayıcılarını, yapışkan alt bantları ve tam ekran perdeleri gizler.
 */
open class AdBlockWebViewClient : WebViewClient() {

    private val blockedHosts = listOf(
        "doubleclick", "googlesyndication", "googleadservices", "adservice",
        "adsystem", "adserver", "smartadserver", "openx", "publift", "teads",
        "lijit", "yieldmo", "revcontent", "criteo", "gemius", "taboola",
        "outbrain", "mgid", "adnxs", "rubiconproject", "pubmatic", "imasdk",
        "yandex", "mediamarkt"
    )

    private fun isBlocked(host: String?): Boolean {
        if (host.isNullOrEmpty()) return false
        val h = host.lowercase()
        return blockedHosts.any { h.contains(it) }
    }

    override fun shouldInterceptRequest(view: WebView, request: WebResourceRequest): WebResourceResponse? {
        // Sayfanın kendisini asla kesme, sadece alt kaynakları (script, iframe, görsel, XHR)
        if (!request.isForMainFrame && isBlocked(request.url.host)) {
            return WebResourceResponse("text/plain", "utf-8", ByteArrayInputStream(ByteArray(0)))
        }
        return super.shouldInterceptRequest(view, request)
    }

    override fun onPageFinished(view: WebView, url: String?) {
        super.onPageFinished(view, url)
        view.evaluateJavascript(HIDE_JS, null)
    }

    companion object {
        // overflow/kaydırma kilidini açar; haber gövdesini (article, main, h1) içeren
        // ya da ekrandan çok büyük içerik kapsayıcılarını gizlemez.
        private val HIDE_JS = """
(function () {
  try {
    if (window.__gzObs) { try { window.__gzObs.disconnect(); } catch (e) {} }
    var SELECTORS = [
      "ins.adsbygoogle",
      "[id*='google_ads' i]",
      "[class*='ad-banner' i]",
      "[class*='sticky-ad' i]",
      "[class*='sticky_ad' i]",
      "[class*='bottom-ad' i]",
      "[class*='anchor-ad' i]",
      "[class*='floating-ad' i]",
      "[class*='sponsor' i]",
      "[class*='reklam' i]",
      "[id*='reklam' i]",
      "[class*='backdrop' i]",
      "[class*='modal-backdrop' i]",
      "[class*='paywall' i]",
      "[id*='cookie-overlay' i]",
      "[class*='cmp-backdrop' i]"
    ];
    var SELS = SELECTORS.join(',');
    var STYLE_ID = '__gz_adblock_css';
    if (!document.getElementById(STYLE_ID)) {
      var st = document.createElement('style');
      st.id = STYLE_ID;
      st.textContent =
        SELS + "{display:none !important;visibility:hidden !important;pointer-events:none !important;}" +
        "html,body{overflow:auto !important;position:static !important;}";
      (document.head || document.documentElement).appendChild(st);
    }
    var AD_SRC = /(^|[\/._-])ads?([\/._?=&-]|$)|doubleclick|googlesyndication|adservice|adsystem|mediamarkt/i;

    function isBottomFixedBanner(el) {
      var cs = window.getComputedStyle(el);
      if (cs.position !== 'fixed' && cs.position !== 'sticky') return false;
      var rect = el.getBoundingClientRect();
      var nearBottom = (window.innerHeight - rect.bottom) <= 24;
      var compactHeight = rect.height > 0 && rect.height <= 180;
      return nearBottom && compactHeight;
    }

    function isFullscreenOverlay(el) {
      var cs = window.getComputedStyle(el);
      if (cs.position !== 'fixed' && cs.position !== 'sticky') return false;
      var z = parseInt(cs.zIndex, 10);
      var rect = el.getBoundingClientRect();
      var coversViewport = rect.width >= window.innerWidth * 0.85 && rect.height >= window.innerHeight * 0.75;
      var looksLikeBackdrop =
        cs.backgroundColor.indexOf('rgba') === 0 ||
        cs.pointerEvents === 'none' ||
        (!isNaN(z) && z >= 999);
      return coversViewport && looksLikeBackdrop;
    }

    function safeToHide(el) {
      if (!el || el === document.body || el === document.documentElement) return false;
      if (el.getAttribute('data-gz') === '1') return false;
      if (el.querySelector('article,main,h1')) return false;
      if (el.offsetHeight > window.innerHeight * 1.5 && !isFullscreenOverlay(el)) return false;
      return true;
    }
    function hide(el) {
      if (!safeToHide(el)) return;
      el.style.setProperty('display', 'none', 'important');
      el.style.setProperty('pointer-events', 'none', 'important');
      el.setAttribute('data-gz', '1');
    }
    function unlockScroll() {
      [document.documentElement, document.body].forEach(function (node) {
        if (!node) return;
        node.style.setProperty('overflow', 'auto', 'important');
        node.style.setProperty('overflow-y', 'auto', 'important');
        node.style.setProperty('position', 'static', 'important');
      });
    }
    function sweep() {
      document.querySelectorAll(SELS).forEach(hide);
      document.querySelectorAll('iframe').forEach(function (f) {
        var src = f.getAttribute('src') || '';
        if (src && AD_SRC.test(src)) hide(f);
      });
      document.querySelectorAll('div,section,aside,footer').forEach(function (el) {
        if (isBottomFixedBanner(el) || isFullscreenOverlay(el)) hide(el);
      });
      unlockScroll();
    }

    sweep();
    var timer = null;
    var obs = new MutationObserver(function () {
      if (timer) return;
      timer = setTimeout(function () { timer = null; sweep(); }, 200);
    });
    obs.observe(document.documentElement, { childList: true, subtree: true });
    window.__gzObs = obs;
    window.addEventListener('scroll', sweep, { passive: true });
    setTimeout(function () {
      try { obs.disconnect(); } catch (e) {}
      window.removeEventListener('scroll', sweep);
    }, 30000);
  } catch (e) {}
})();
"""
    }
}
