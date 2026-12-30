package com.example.webviewwallets;

import android.app.Activity;
import android.app.Dialog;
import android.content.pm.PackageInfo;
import android.net.Uri;
import android.os.Bundle;
import android.os.Message;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.browser.customtabs.CustomTabsIntent;
import androidx.webkit.WebSettingsCompat;
import androidx.webkit.WebViewCompat;
import androidx.webkit.WebViewFeature;

public class MainActivity extends Activity {
    private static final int SAME_SCREEN = 0;
    private static final int POPUP = 1;

    private EditText urlField;
    private Spinner newTabMode;
    private CheckBox paymentRequest;
    private CheckBox googlePayUserAgent;
    private CheckBox thirdPartyCookies;
    private TextView status;
    private FrameLayout container;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setFitsSystemWindows(true);

        urlField = new EditText(this);
        urlField.setSingleLine(true);
        urlField.setText("https://tcheagow.github.io/testes-wallets/?externalToken=");

        newTabMode = new Spinner(this);
        newTabMode.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"Nova aba: padrão (mesma tela)", "Nova aba: popup WebView", "Nova aba: Custom Tab"}));

        paymentRequest = checkBox("Ligar Payment Request");
        googlePayUserAgent = checkBox("User agent GOOGLE_PAY_SUPPORTED");
        thirdPartyCookies = checkBox("Aceitar cookies de terceiros");

        Button load = new Button(this);
        load.setText("Carregar (recria o WebView)");
        load.setOnClickListener(view -> reload());

        status = new TextView(this);
        container = new FrameLayout(this);

        layout.addView(urlField);
        layout.addView(newTabMode);
        layout.addView(paymentRequest);
        layout.addView(googlePayUserAgent);
        layout.addView(thirdPartyCookies);
        layout.addView(load);
        layout.addView(status);
        layout.addView(container, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1));
        setContentView(layout);
    }

    private CheckBox checkBox(String title) {
        CheckBox result = new CheckBox(this);
        result.setText(title);
        return result;
    }

    private void reload() {
        container.removeAllViews();
        WebView webView = makeWebView();
        container.addView(webView);

        PackageInfo info = WebViewCompat.getCurrentWebViewPackage(this);
        status.setText("WebView " + (info == null ? "?" : info.versionName)
                + " | Payment Request suportado: " + WebViewFeature.isFeatureSupported(WebViewFeature.PAYMENT_REQUEST));
        webView.loadUrl(urlField.getText().toString());
    }

    private WebView makeWebView() {
        WebView webView = new WebView(this);
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);

        boolean handlesNewWindow = newTabMode.getSelectedItemPosition() != SAME_SCREEN;
        settings.setSupportMultipleWindows(handlesNewWindow);
        settings.setJavaScriptCanOpenWindowsAutomatically(handlesNewWindow);

        if (paymentRequest.isChecked() && WebViewFeature.isFeatureSupported(WebViewFeature.PAYMENT_REQUEST)) {
            WebSettingsCompat.setPaymentRequestEnabled(settings, true);
        }
        if (googlePayUserAgent.isChecked()) {
            settings.setUserAgentString(settings.getUserAgentString() + " GOOGLE_PAY_SUPPORTED");
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, thirdPartyCookies.isChecked());

        webView.setWebViewClient(new WebViewClient());
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onCreateWindow(WebView view, boolean isDialog, boolean isUserGesture, Message resultMsg) {
                WebView child;
                if (newTabMode.getSelectedItemPosition() == POPUP) {
                    child = makeWebView();
                    Dialog dialog = new Dialog(MainActivity.this, android.R.style.Theme_DeviceDefault_Light_NoActionBar);
                    dialog.setContentView(child);
                    child.setTag(dialog);
                    dialog.show();
                } else {
                    // WebView descartável, só para descobrir a URL e entregar ao Custom Tab
                    child = new WebView(MainActivity.this);
                    child.setWebViewClient(new WebViewClient() {
                        @Override
                        public boolean shouldOverrideUrlLoading(WebView popup, WebResourceRequest request) {
                            Uri url = request.getUrl();
                            new CustomTabsIntent.Builder().build().launchUrl(MainActivity.this, url);
                            return true;
                        }
                    });
                }
                ((WebView.WebViewTransport) resultMsg.obj).setWebView(child);
                resultMsg.sendToTarget();
                status.setText("Pediu nova aba");
                return true;
            }

            @Override
            public void onCloseWindow(WebView window) {
                if (window.getTag() instanceof Dialog) ((Dialog) window.getTag()).dismiss();
            }
        });
        return webView;
    }
}
