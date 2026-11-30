package ir.pegah.monitor;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

/** پوسته‌ی ساده: صفحه‌ی مانیتورینگ را بدون نوار آدرس و بدون نشان Chrome نمایش می‌دهد. */
public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.parseColor("#0B3A9E"));
        web = new WebView(this);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);

        final String start = getString(R.string.start_url);
        final String host = Uri.parse(start).getHost();
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView v, WebResourceRequest r) {
                Uri u = r.getUrl();
                if (u.getHost() != null && u.getHost().equals(host)) {
                    return false;                                   // داخل خود برنامه
                }
                startActivity(new Intent(Intent.ACTION_VIEW, u));   // لینک بیرونی در مرورگر
                return true;
            }

            @Override
            public void onReceivedError(WebView v, WebResourceRequest r, WebResourceError e) {
                if (r.isForMainFrame()) {
                    String html = "<html dir='rtl'><body style='font-family:sans-serif;text-align:center;padding:48px 16px;color:#334'>"
                            + "<h3>اتصال به اینترنت برقرار نیست</h3>"
                            + "<p><a href='" + start + "' style='color:#0b3a9e;font-size:18px'>تلاش دوباره</a></p></body></html>";
                    v.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null);
                }
            }
        });
        web.loadUrl(start);
    }

    @Override
    public void onBackPressed() {
        // اگر صفحه‌ی جزئیات دستگاه باز است، اول همان بسته شود
        web.evaluateJavascript(
                "(function(){var s=document.getElementById('sheet');if(s&&s.style.display==='block'){document.getElementById('back').click();return 1}return 0})()",
                value -> {
                    if (!"1".equals(value)) {
                        if (web.canGoBack()) {
                            web.goBack();
                        } else {
                            finish();
                        }
                    }
                });
    }

    @Override
    protected void onResume() {
        super.onResume();
        web.onResume();
    }

    @Override
    protected void onPause() {
        web.onPause();
        super.onPause();
    }
}
