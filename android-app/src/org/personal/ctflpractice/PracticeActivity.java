package org.personal.ctflpractice;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Insets;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

public final class PracticeActivity extends Activity {
    private static final String PAGE = "https://appassets.androidplatform.net/ctfl-practice.html";
    private FrameLayout content;
    private WebView practice;
    private SpeechBridge speech;

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        content = new FrameLayout(this);
        content.setBackgroundColor(Color.WHITE);
        setContentView(content);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            WindowInsetsController controller = getWindow().getInsetsController();
            if (controller != null) {
                int lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(lightBars, lightBars);
            }
            content.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                @Override
                public WindowInsets onApplyWindowInsets(View view, WindowInsets insets) {
                    Insets edges = insets.getInsets(WindowInsets.Type.systemBars()
                            | WindowInsets.Type.displayCutout());
                    view.setPadding(edges.left, edges.top, edges.right, edges.bottom);
                    return insets;
                }
            });
        }

        String html;
        try {
            html = readPracticePage();
        } catch (IOException error) {
            TextView message = new TextView(this);
            message.setText("The practice questions could not be opened. Please reinstall the app.");
            content.addView(message);
            return;
        }

        practice = new WebView(this);
        WebSettings settings = practice.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(false);
        settings.setAllowContentAccess(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        speech = new SpeechBridge(this, practice);
        practice.addJavascriptInterface(speech, "AndroidTTS");
        practice.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return true;
            }
        });
        content.addView(practice, new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        practice.loadDataWithBaseURL(PAGE, html, "text/html", "UTF-8", PAGE);
    }

    private String readPracticePage() throws IOException {
        try (InputStream input = getAssets().open("CTFL-practice.html")) {
            ByteArrayOutputStream bytes = new ByteArrayOutputStream();
            byte[] buffer = new byte[8192];
            int count;
            while ((count = input.read(buffer)) != -1) {
                bytes.write(buffer, 0, count);
            }
            return new String(bytes.toByteArray(), StandardCharsets.UTF_8);
        }
    }

    @Override
    protected void onDestroy() {
        if (speech != null) {
            speech.shutdown();
        }
        if (practice != null) {
            content.removeView(practice);
            practice.destroy();
        }
        super.onDestroy();
    }
}
