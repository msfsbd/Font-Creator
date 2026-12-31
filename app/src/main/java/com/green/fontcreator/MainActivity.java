package com.green.fontcreator;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.ContentValues;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.provider.Settings;
import android.util.Base64;
import android.view.View;
import android.webkit.ConsoleMessage;
import android.webkit.CookieManager;
import android.webkit.JavascriptInterface;
import android.webkit.ValueCallback;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;

import com.green.fontcreator.databinding.ActivityMainBinding;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

public class MainActivity extends AppCompatActivity {
    private ActivityMainBinding binding;
    private static final String ASSET_INDEX_URL = "file:///android_asset/FontCreatorMobile.html";

    private ValueCallback<Uri[]> filePathCallback;
    private ActivityResultLauncher<Intent> fileChooserLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        checkStoragePermission();
        registerFileChooserLauncher();
        setupWebView();
        setupSwipeRefresh();
        setupBackPress();
        setupHeaderButtons();

        if (savedInstanceState != null) {
            binding.webView.restoreState(savedInstanceState);
        } else {
            binding.webView.loadUrl(ASSET_INDEX_URL);
        }
    }

    private void checkStoragePermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            if (!Environment.isExternalStorageManager()) {
                try {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION);
                    intent.setData(Uri.parse("package:" + getPackageName()));
                    startActivity(intent);
                } catch (Exception e) {
                    Intent intent = new Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION);
                    startActivity(intent);
                }
            }
        }
    }

    private void registerFileChooserLauncher() {
        fileChooserLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (filePathCallback == null) return;

                Uri[] results;
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    Intent data = result.getData();
                    if (data.getDataString() != null) {
                        results = new Uri[]{Uri.parse(data.getDataString())};
                    } else if (data.getClipData() != null) {
                        int count = data.getClipData().getItemCount();
                        results = new Uri[count];
                        for (int i = 0; i < count; i++) {
                            results[i] = data.getClipData().getItemAt(i).getUri();
                        }
                    } else {
                        results = null;
                    }
                } else {
                    results = null;
                }
                filePathCallback.onReceiveValue(results);
                filePathCallback = null;
            }
        );
    }

    @SuppressLint("SetJavaScriptEnabled")
    @SuppressWarnings("deprecation")
    private void setupWebView() {
        WebView webView = binding.webView;
        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setAllowFileAccessFromFileURLs(true);
        settings.setAllowUniversalAccessFromFileURLs(true);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);

        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true);
        webView.addJavascriptInterface(new WebAppInterface(), "AndroidHost");

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                String url = request.getUrl().toString();
                if (url.startsWith("file:///android_asset/")) {
                    return false;
                }
                Intent intent = new Intent(Intent.ACTION_VIEW, request.getUrl());
                startActivity(intent);
                return true;
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                binding.swipeRefresh.setRefreshing(false);
            }
        });

        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (newProgress < 100) {
                    binding.progressBar.setVisibility(View.VISIBLE);
                    binding.progressBar.setProgress(newProgress);
                } else {
                    binding.progressBar.setVisibility(View.GONE);
                    binding.swipeRefresh.setRefreshing(false);
                }
            }

            @Override
            public boolean onShowFileChooser(WebView webView, ValueCallback<Uri[]> filePathCallback, FileChooserParams fileChooserParams) {
                if (MainActivity.this.filePathCallback != null) {
                    MainActivity.this.filePathCallback.onReceiveValue(null);
                }
                MainActivity.this.filePathCallback = filePathCallback;

                Intent intent = fileChooserParams.createIntent();
                try {
                    fileChooserLauncher.launch(intent);
                } catch (Exception e) {
                    MainActivity.this.filePathCallback = null;
                    Toast.makeText(MainActivity.this, "File chooser error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    return false;
                }
                return true;
            }

            @Override
            public boolean onConsoleMessage(ConsoleMessage consoleMessage) {
                return super.onConsoleMessage(consoleMessage);
            }
        });

        webView.setDownloadListener((url, userAgent, contentDisposition, mimetype, contentLength) -> {
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW);
                intent.setData(Uri.parse(url));
                startActivity(intent);
            } catch (Exception e) {
                Toast.makeText(MainActivity.this, "Download error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSwipeRefresh() {
        binding.swipeRefresh.setEnabled(false);
        binding.swipeRefresh.setOnRefreshListener(() -> binding.webView.reload());
    }

    private void setupHeaderButtons() {
        binding.btnMenu.setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, v);
            popup.getMenu().add(0, 1, 0, "Refresh");
            popup.getMenu().add(0, 2, 0, "Clear Cache & Reload");
            popup.getMenu().add(0, 3, 0, "Save Project (.fcm)");
            popup.getMenu().add(0, 4, 0, "Export Font (.ttf/.otf)");
            popup.getMenu().add(0, 5, 0, "About Developer");

            popup.setOnMenuItemClickListener(item -> {
                int id = item.getItemId();
                if (id == 1) {
                    binding.webView.reload();
                    return true;
                } else if (id == 2) {
                    binding.webView.clearCache(true);
                    binding.webView.reload();
                    Toast.makeText(this, "Cache cleared & reloaded", Toast.LENGTH_SHORT).show();
                    return true;
                } else if (id == 3) {
                    binding.webView.evaluateJavascript("document.getElementById('save').click();", null);
                    return true;
                } else if (id == 4) {
                    binding.webView.evaluateJavascript("document.getElementById('export').click();", null);
                    return true;
                } else if (id == 5) {
                    showAboutDialog();
                    return true;
                }
                return false;
            });
            popup.show();
        });
    }

    private void showAboutDialog() {
        new AlertDialog.Builder(this)
            .setTitle("Font Creator Studio")
            .setMessage("Created by Gobinda Majumder\n\nSave Locations:\n• Fonts: Internal storage/FCM/\n• Projects: Internal storage/FCM/Project/")
            .setPositiveButton("OK", null)
            .show();
    }

    private void setupBackPress() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (binding.webView.canGoBack()) {
                    binding.webView.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    private class WebAppInterface {
        @JavascriptInterface
        @SuppressWarnings("unused")
        public void saveFile(String fileName, String base64Data) {
            try {
                byte[] fileBytes = Base64.decode(base64Data, Base64.DEFAULT);
                boolean isProject = fileName.toLowerCase().endsWith(".fcm");
                String directSubFolder = isProject ? "FCM/Project" : "FCM";
                String mediaSubFolder = isProject ? "Download/FCM/Project" : "Download/FCM";

                boolean saved = false;
                String savedPath = "";

                // Attempt 1: Direct File Access
                try {
                    File targetDir = new File(Environment.getExternalStorageDirectory(), directSubFolder);
                    if (targetDir.exists() || targetDir.mkdirs()) {
                        File targetFile = new File(targetDir, fileName);
                        try (FileOutputStream fos = new FileOutputStream(targetFile)) {
                            fos.write(fileBytes);
                            fos.flush();
                            saved = true;
                            savedPath = directSubFolder + "/" + fileName;
                        }
                    }
                } catch (Exception ignored) {
                }

                // Attempt 2: MediaStore Fallback (Valid primary directory Download/FCM)
                if (!saved) {
                    ContentValues values = new ContentValues();
                    values.put(MediaStore.MediaColumns.DISPLAY_NAME, fileName);
                    values.put(MediaStore.MediaColumns.RELATIVE_PATH, mediaSubFolder);
                    Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
                    if (uri != null) {
                        try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                            if (os != null) {
                                os.write(fileBytes);
                                os.flush();
                                saved = true;
                                savedPath = mediaSubFolder + "/" + fileName;
                            }
                        }
                    }
                }

                final String resultMsg = saved ? "Saved: " + savedPath : "Failed to save file";
                runOnUiThread(() -> Toast.makeText(MainActivity.this, resultMsg, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                runOnUiThread(() -> Toast.makeText(MainActivity.this, "Save error: " + e.getMessage(), Toast.LENGTH_LONG).show());
            }
        }
    }
}
