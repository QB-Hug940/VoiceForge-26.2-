
package com.qbclub.voiceforge

import android.app.Activity
import android.os.Bundle
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import android.speech.tts.TextToSpeech
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale

class MainActivity : Activity(), TextToSpeech.OnInitListener {

    private lateinit var webView: WebView
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        tts = TextToSpeech(this, this)

        webView = WebView(this)
        webView.settings.javaScriptEnabled = true
        webView.settings.domStorageEnabled = true
        webView.webChromeClient = WebChromeClient()
        webView.webViewClient = WebViewClient()

        webView.addJavascriptInterface(VoiceBridge(), "VoiceForge")

        setContentView(webView)
        webView.loadUrl("file:///android_asset/index.html")
    }

    override fun onInit(status: Int) {
        ttsReady = status == TextToSpeech.SUCCESS
        if (ttsReady) {
            tts?.language = Locale.getDefault()
        }
    }

    inner class VoiceBridge {

        @JavascriptInterface
        fun isReady(): Boolean = ttsReady

        @JavascriptInterface
        fun getVoices(): String {
            val result = JSONArray()

            if (!ttsReady) return result.toString()

            tts?.voices?.forEach { voice ->
                val item = JSONObject()
                item.put("name", voice.name)
                item.put("locale", voice.locale.toLanguageTag())
                item.put("quality", voice.quality)
                result.put(item)
            }

            return result.toString()
        }

        @JavascriptInterface
        fun speak(text: String, voiceName: String, speed: Float, pitch: Float) {
            if (!ttsReady) return

            val engine = tts ?: return

            val voice = engine.voices?.find {
                it.name == voiceName
            }

            if (voice != null) engine.voice = voice

            engine.setSpeechRate(speed.coerceIn(0.5f, 2f))
            engine.setPitch(pitch.coerceIn(0.5f, 2f))
            engine.speak(
                text,
                TextToSpeech.QUEUE_FLUSH,
                null,
                "VoiceForgeSpeech"
            )
        }

        @JavascriptInterface
        fun stop() {
            tts?.stop()
        }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}
