package com.example.myapplication;

import android.app.Activity;
import android.app.AlertDialog;
import android.graphics.Color;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import org.json.JSONObject;

final class TurnstileDialog {
    private static final String TAG = "FactuFlashTurnstile";

    interface Callback {
        void onToken(String token);
        void onCancelled();
    }

    private TurnstileDialog() {}

    static void show(Activity activity, Callback callback) {
        show(activity, "iniciar sesión", callback);
    }

    static void show(Activity activity, String action, Callback callback) {
        final boolean[] completed = {false};
        final AlertDialog[] dialogRef = new AlertDialog[1];
        final boolean[] injected = {false};
        Handler mainHandler = new Handler(Looper.getMainLooper());

        LinearLayout content = new LinearLayout(activity);
        content.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(activity, 16);
        content.setPadding(pad, pad, pad, 0);

        TextView instructions = new TextView(activity);
        instructions.setText("Comprobá que sos una persona para " + action + ".");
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
                ViewGroup.LayoutParams.MATCH_PARENT, dp(activity, 100)));

        TextView waitMessage = new TextView(activity);
        waitMessage.setText("Esperá a que termine la validación para continuar. Puede tardar unos segundos.");
        waitMessage.setTextColor(Color.DKGRAY);
        waitMessage.setTextSize(12);
        waitMessage.setGravity(Gravity.CENTER);
        waitMessage.setPadding(dp(activity, 8), dp(activity, 6), dp(activity, 8), dp(activity, 10));
        content.addView(waitMessage, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dialogRef[0] = new AlertDialog.Builder(activity)
                .setTitle("Verificación de seguridad")
                .setView(content)
                .setNegativeButton("Cancelar", (dialog, which) -> dialog.dismiss())
                .create();

        Runnable fail = () -> {
            if (completed[0] || activity.isFinishing()) return;
            completed[0] = true;
            mainHandler.removeCallbacksAndMessages(null);
            dialogRef[0].dismiss();
            Toast.makeText(activity, "No se pudo completar la verificación. Intentá de nuevo.", Toast.LENGTH_LONG).show();
            callback.onCancelled();
        };
        Runnable timeout = () -> {
            if (completed[0] || activity.isFinishing()) return;
            completed[0] = true;
            mainHandler.removeCallbacksAndMessages(null);
            dialogRef[0].dismiss();
            Toast.makeText(activity,
                    "La validación no respondió después de un minuto. Revisá tu conexión e intentá de nuevo.",
                    Toast.LENGTH_LONG).show();
            callback.onCancelled();
        };

        webView.setWebViewClient(new WebViewClient() {
            private boolean handleUrl(String value) {
                Uri uri = Uri.parse(value);
                if (!"factuflash".equals(uri.getScheme()) || !"turnstile".equals(uri.getHost())) return false;

                if ("error".equals(uri.getLastPathSegment())) {
                    String errorCode = uri.getQueryParameter("code");
                    Log.w(TAG, "Cloudflare Turnstile error: " + (errorCode == null ? "sin código" : errorCode));
                    if (errorCode != null && !errorCode.trim().isEmpty()) {
                        Toast.makeText(activity,
                                "Cloudflare no pudo validar el desafío (código " + errorCode + "). Intentá de nuevo.",
                                Toast.LENGTH_LONG).show();
                        completed[0] = true;
                        mainHandler.removeCallbacksAndMessages(null);
                        dialogRef[0].dismiss();
                        callback.onCancelled();
                        return true;
                    }
                    fail.run();
                    return true;
                }

                String token = uri.getQueryParameter("token");
                if (token == null || token.trim().isEmpty()) {
                    fail.run();
                    return true;
                }
                mainHandler.removeCallbacksAndMessages(null);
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

            @Override
            public void onPageFinished(WebView view, String url) {
                if (injected[0] || !url.startsWith(BuildConfig.TURNSTILE_PAGE_URL)) return;
                injected[0] = true;
                String script = "(function(){"
                        + "document.body.innerHTML='';"
                        + "document.body.style.cssText='margin:0;min-height:76px;display:flex;align-items:center;justify-content:center;background:#fff';"
                        + "window.factuflashTurnstileSuccess=function(token){window.location.href='factuflash://turnstile?token='+encodeURIComponent(token);};"
                        + "window.factuflashTurnstileError=function(code){window.location.href='factuflash://turnstile/error?code='+encodeURIComponent(code||'sin-codigo');return true;};"
                        + "window.factuflashTurnstileExpired=function(){return window.factuflashTurnstileError('expired');};"
                        + "window.factuflashTurnstileTimeout=function(){return window.factuflashTurnstileError('timeout');};"
                        + "var widget=document.createElement('div');widget.className='cf-turnstile';"
                        + "widget.setAttribute('data-sitekey'," + JSONObject.quote(BuildConfig.TURNSTILE_SITE_KEY) + ");"
                        + "widget.setAttribute('data-theme','light');"
                        + "widget.setAttribute('data-callback','factuflashTurnstileSuccess');"
                        + "widget.setAttribute('data-error-callback','factuflashTurnstileError');"
                        + "widget.setAttribute('data-expired-callback','factuflashTurnstileExpired');"
                        + "widget.setAttribute('data-timeout-callback','factuflashTurnstileTimeout');"
                        + "document.body.appendChild(widget);"
                        + "var challenge=document.createElement('script');challenge.src='https://challenges.cloudflare.com/turnstile/v0/api.js';"
                        + "challenge.async=true;document.head.appendChild(challenge);"
                        + "})();";
                view.evaluateJavascript(script, null);
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request,
                                        android.webkit.WebResourceError error) {
                if (request.isForMainFrame()) fail.run();
            }
        });

        dialogRef[0].setOnDismissListener(dialog -> {
            webView.stopLoading();
            webView.destroy();
            mainHandler.removeCallbacksAndMessages(null);
            if (!completed[0]) {
                completed[0] = true;
                callback.onCancelled();
            }
        });

        dialogRef[0].show();
        mainHandler.postDelayed(() -> {
            if (!completed[0] && dialogRef[0] != null && dialogRef[0].isShowing()) {
                waitMessage.setText("La validación sigue en curso. No cierres esta ventana; al terminar, la operación continuará.");
            }
        }, 15_000);
        mainHandler.postDelayed(timeout, 60_000);

        webView.loadUrl(BuildConfig.TURNSTILE_PAGE_URL);
    }

    private static int dp(Activity activity, int value) {
        return (int) (value * activity.getResources().getDisplayMetrics().density + 0.5f);
    }
}
