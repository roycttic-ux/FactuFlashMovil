package com.example.myapplication;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.net.Uri;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

final class TurnstileDialog {
    interface Callback {
        void onToken(String token);
        void onCancelled();
    }

    private TurnstileDialog() {}

    static void show(Activity activity, Callback callback) {
        final boolean[] completed = {false};
        final AlertDialog[] dialogRef = new AlertDialog[1];

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 16);
        content.setPadding(pad, pad, pad, 0);

        TextView instructions = new TextView(activity);
        instructions.setText("Comprobá que sos una persona para iniciar sesión.");
        instructions.setTextColor(Color.DKGRAY);
        instructions.setTextSize(14);
        content.addView(instructions, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        WebView webView = new WebView(activity);
        webView.setBackgroundColor(Color.TRANSPARENT);
        webView.getSettings().setJavaScriptEnabled(true);
        webView.getSettings().setDomStorageEnabled(true);
        CookieManager.getInstance().setAcceptCookie(true);
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        content.addView(webView, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 120)));

        dialogRef[0] = new AlertDialog.Builder(activity)
                .setTitle("Verificación de seguridad")
                .setView(content)
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .create();

        Runnable fail = () -> {
            if (completed[0] || activity.isFinishing()) return;
            completed[0] = true;
            dialogRef[0].dismiss();
            Toast.makeText(activity, "No se pudo completar la verificación. Revisá la conexión e intentá de nuevo.", Toast.LENGTH_LONG).show();
            callback.onCancelled();
        };

        webView.setWebViewClient(new WebViewClient() {
            private boolean handleUrl(String value) {
                Uri uri = Uri.parse(value);
                if (!"factuflash".equals(uri.getScheme()) || !"turnstile".equals(uri.getHost())) return false;

                if ("error".equals(uri.getLastPathSegment())) {
                    fail.run();
                    return true;
                }

                String token = uri.getQueryParameter("token");
                if (token == null || token.trim().isEmpty()) {
                    fail.run();
                    return true;
                }
                completed[0] = true;
                dialogRef[0].dismiss();
                callback.onToken(token);
                return true;
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return handleUrl(request.getUrl().toString());
            }

            @Override
            public boolean shouldOverrideUrlLoading(WebView view, String url) {
                return handleUrl(url);
            }
        });

        dialogRef[0].setOnDismissListener(dialog -> {
            webView.stopLoading();
            webView.destroy();
            if (!completed[0]) {
                completed[0] = true;
                callback.onCancelled();
            }
        });

        String siteKey = BuildConfig.TURNSTILE_SITE_KEY;
        String html = "<!doctype html><html><head><meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">"
                + "<script src=\"https://challenges.cloudflare.com/turnstile/v0/api.js?render=explicit\" async defer></script>"
                + "</head><body style=\"margin:8px;font-family:sans-serif\"><div id=\"widget\"></div><script>"
                + "function renderWidget(){if(!window.turnstile){setTimeout(renderWidget,150);return;}"
                + "window.turnstile.render('#widget',{sitekey:'" + siteKey + "',callback:function(token){"
                + "window.location.href='factuflash://turnstile?token='+encodeURIComponent(token);},"
                + "'error-callback':function(){window.location.href='factuflash://turnstile/error';},"
                + "'expired-callback':function(){window.location.href='factuflash://turnstile/error';}});}"
                + "window.addEventListener('load',renderWidget);</script></body></html>";

        dialogRef[0].show();
        webView.loadDataWithBaseURL("https://factuflash.com.ar/", html, "text/html", "UTF-8", null);
    }

    private static int dp(Activity activity, int value) {
        return (int) (value * activity.getResources().getDisplayMetrics().density + 0.5f);
    }
}
