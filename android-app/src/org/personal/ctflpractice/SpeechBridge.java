package org.personal.ctflpractice;

import android.content.Context;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.speech.tts.UtteranceProgressListener;
import android.speech.tts.Voice;
import android.webkit.JavascriptInterface;
import android.webkit.WebView;
import java.util.Locale;
import java.util.Set;
import org.json.JSONArray;
import org.json.JSONObject;

/**
 * Gives the practice page Android's own text-to-speech engine, because the
 * WebView has no speechSynthesis of its own. The page sees it as window.AndroidTTS
 * and gets progress back through window.__tts(id, event).
 */
final class SpeechBridge implements TextToSpeech.OnInitListener {
    private final WebView web;
    private final TextToSpeech tts;
    private volatile boolean ready;

    SpeechBridge(Context context, WebView web) {
        this.web = web;
        this.tts = new TextToSpeech(context.getApplicationContext(), this);
    }

    @Override
    public void onInit(int status) {
        ready = status == TextToSpeech.SUCCESS;
        if (!ready) {
            send("", "failed");
            return;
        }
        tts.setOnUtteranceProgressListener(new UtteranceProgressListener() {
            @Override public void onStart(String id) { send(id, "start"); }
            @Override public void onDone(String id) { send(id, "done"); }
            @Override public void onError(String id) { send(id, "error"); }
            @Override public void onError(String id, int code) { send(id, "error"); }
            @Override public void onStop(String id, boolean interrupted) { }
        });
        send("", "ready");
    }

    private void send(final String id, final String event) {
        web.post(new Runnable() {
            @Override public void run() {
                web.evaluateJavascript("window.__tts&&window.__tts('" + id + "','" + event + "')", null);
            }
        });
    }

    @JavascriptInterface
    public boolean isReady() {
        return ready;
    }

    /** English voices that are installed, as JSON: name, lang, local, quality. */
    @JavascriptInterface
    public String voices() {
        JSONArray list = new JSONArray();
        if (!ready) return list.toString();
        try {
            Set<Voice> all = tts.getVoices();
            if (all == null) return list.toString();
            for (Voice v : all) {
                Locale locale = v.getLocale();
                if (locale == null || !"en".equals(locale.getLanguage())) continue;
                Set<String> features = v.getFeatures();
                if (features != null && features.contains(TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED)) continue;
                JSONObject o = new JSONObject();
                o.put("name", v.getName());
                o.put("lang", locale.toLanguageTag());
                o.put("local", !v.isNetworkConnectionRequired());
                o.put("quality", v.getQuality());
                list.put(o);
            }
        } catch (Exception ignored) {
            // an engine that cannot list voices still speaks with its default one
        }
        return list.toString();
    }

    @JavascriptInterface
    public void speak(String id, String text, String voiceName, String lang, float rate) {
        if (!ready) {
            send(id, "error");
            return;
        }
        Voice chosen = null;
        if (voiceName != null && !voiceName.isEmpty()) {
            try {
                for (Voice v : tts.getVoices()) {
                    if (voiceName.equals(v.getName())) { chosen = v; break; }
                }
            } catch (Exception ignored) { }
        }
        if (chosen != null) {
            tts.setVoice(chosen);
        } else {
            tts.setLanguage(Locale.forLanguageTag(lang == null || lang.isEmpty() ? "en-GB" : lang));
        }
        tts.setSpeechRate(rate > 0 ? rate : 1f);
        if (tts.speak(text, TextToSpeech.QUEUE_FLUSH, new Bundle(), id) != TextToSpeech.SUCCESS) {
            send(id, "error");
        }
    }

    @JavascriptInterface
    public void stop() {
        if (ready) tts.stop();
    }

    void shutdown() {
        ready = false;
        tts.stop();
        tts.shutdown();
    }
}
