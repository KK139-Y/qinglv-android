package com.qinglv.ledger;

import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Insets;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Base64;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.webkit.JavascriptInterface;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import org.json.JSONArray;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;

public class MainActivity extends Activity {
    private static final int REQ_EXPORT_FILE = 1001;
    private static final int REQ_IMPORT_JSON = 1002;
    private static final int REQ_PICK_IMAGE = 1003;

    private WebView webView;
    private android.widget.FrameLayout rootLayout;
    private DatabaseHelper dbHelper;
    private File receiptDir;
    private String pendingExportContent = null;
    private String pendingExportMime = "application/json";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        dbHelper = new DatabaseHelper(this);
        receiptDir = new File(getFilesDir(), "receipts");

        boolean dark = isNightMode();
        int pageBg = Color.parseColor(dark ? "#121214" : "#F6F6F7");
        Window window = getWindow();

        // Android 11+ 走 edge-to-edge，用 WindowInsets 给 WebView 让出状态栏/导航栏/输入法区域；
        // Android 10 及以下保持系统默认 fitsSystemWindows，只给系统栏上色。
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController controller = window.getInsetsController();
            if (controller != null) {
                int mask = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS
                        | WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
                controller.setSystemBarsAppearance(dark ? 0 : mask, mask);
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            window.setStatusBarColor(pageBg);
            window.setNavigationBarColor(pageBg);
            int flags = dark ? 0 : View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (!dark && Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                flags |= View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            window.getDecorView().setSystemUiVisibility(flags);
        }

        rootLayout = new android.widget.FrameLayout(this);
        rootLayout.setBackgroundColor(pageBg);

        webView = new WebView(this);
        webView.setBackgroundColor(pageBg);
        webView.setOverScrollMode(View.OVER_SCROLL_NEVER);

        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setSupportZoom(false);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);

        webView.addJavascriptInterface(new NativeBridge(), "QingLvNative");
        webView.setWebViewClient(new WebViewClient());
        webView.loadUrl("file:///android_asset/index.html");

        rootLayout.addView(webView, new android.widget.FrameLayout.LayoutParams(
                android.view.ViewGroup.LayoutParams.MATCH_PARENT, android.view.ViewGroup.LayoutParams.MATCH_PARENT));

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            // 在容器上处理 inset，避免 WebView 内部对 WindowInsets 的自有分发干扰
            rootLayout.setOnApplyWindowInsetsListener((v, insets) -> {
                Insets bars = insets.getInsets(WindowInsets.Type.systemBars()
                        | WindowInsets.Type.ime() | WindowInsets.Type.displayCutout());
                if (v.getPaddingLeft() != bars.left || v.getPaddingTop() != bars.top
                        || v.getPaddingRight() != bars.right || v.getPaddingBottom() != bars.bottom) {
                    v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
                }
                android.util.Log.d("QingLvInsets", "insets l=" + bars.left + " t=" + bars.top
                        + " r=" + bars.right + " b=" + bars.bottom);
                return WindowInsets.CONSUMED;
            });
        }

        setContentView(rootLayout);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            rootLayout.requestApplyInsets();
        }
    }

    private boolean isNightMode() {
        int mode = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        return mode == Configuration.UI_MODE_NIGHT_YES;
    }

    @Override
    protected void onDestroy() {
        if (dbHelper != null) {
            dbHelper.close();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (webView != null) {
            webView.evaluateJavascript("window.__handleBack && window.__handleBack()", value -> {
                if (!"true".equals(value)) {
                    runOnUiThread(MainActivity.super::onBackPressed);
                }
            });
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            pendingExportContent = null;
            return;
        }
        Uri uri = data.getData();

        if (requestCode == REQ_EXPORT_FILE) {
            if (pendingExportContent == null) return;
            try (OutputStream os = getContentResolver().openOutputStream(uri)) {
                if (os != null) {
                    if ("text/csv".equals(pendingExportMime)) {
                        // 写入 UTF-8 BOM，确保 Excel 打开中文不乱码
                        os.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
                    }
                    os.write(pendingExportContent.getBytes(StandardCharsets.UTF_8));
                    os.flush();
                    Toast.makeText(this, "导出成功", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "导出失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
            } finally {
                pendingExportContent = null;
            }
        } else if (requestCode == REQ_IMPORT_JSON) {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) return;
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int n;
                while ((n = is.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                String json = baos.toString("UTF-8");
                String b64 = Base64.encodeToString(json.getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                runOnUiThread(() -> webView.evaluateJavascript("window.__onImportJson && window.__onImportJson('" + b64 + "')", null));
            } catch (Exception e) {
                Toast.makeText(this, "读取备份失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        } else if (requestCode == REQ_PICK_IMAGE) {
            try (InputStream is = getContentResolver().openInputStream(uri)) {
                if (is == null) return;
                Bitmap raw = BitmapFactory.decodeStream(is);
                if (raw == null) return;
                int maxSide = 960;
                int w = raw.getWidth();
                int h = raw.getHeight();
                Bitmap scaled = raw;
                if (w > maxSide || h > maxSide) {
                    float scale = Math.min((float) maxSide / w, (float) maxSide / h);
                    scaled = Bitmap.createScaledBitmap(raw, Math.max(1, Math.round(w * scale)), Math.max(1, Math.round(h * scale)), true);
                }
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                scaled.compress(Bitmap.CompressFormat.JPEG, 72, baos);
                String dataUrl = "data:image/jpeg;base64," + Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
                runOnUiThread(() -> webView.evaluateJavascript("window.__onImagePicked && window.__onImagePicked('" + dataUrl + "')", null));
                if (scaled != raw) scaled.recycle();
                raw.recycle();
            } catch (Exception e) {
                Toast.makeText(this, "读取图片失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
            }
        }
    }

    private static boolean isSafeReceiptName(String name) {
        return name != null && !name.isEmpty() && name.length() <= 96
                && name.matches("[A-Za-z0-9._-]+") && !name.contains("..");
    }

    public class NativeBridge {
        @JavascriptInterface
        public String dbGet(String key) {
            try {
                String v = dbHelper.getValue(key);
                return v == null ? "" : v;
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public void dbSet(String key, String value) {
            try {
                dbHelper.setValue(key, value);
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public String saveReceipt(String dataUrl) {
            try {
                if (dataUrl == null) return "";
                int comma = dataUrl.indexOf(',');
                String b64 = comma >= 0 ? dataUrl.substring(comma + 1) : dataUrl;
                byte[] bytes = Base64.decode(b64, Base64.DEFAULT);
                if (bytes == null || bytes.length == 0) return "";
                if (!receiptDir.exists()) receiptDir.mkdirs();
                String ext = dataUrl.startsWith("data:image/png") ? ".png" : ".jpg";
                String name = "r_" + System.currentTimeMillis() + "_" + (int) (Math.random() * 100000) + ext;
                File f = new File(receiptDir, name);
                try (FileOutputStream fos = new FileOutputStream(f)) {
                    fos.write(bytes);
                }
                return name;
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public String readReceipt(String name) {
            if (!isSafeReceiptName(name)) return "";
            File f = new File(receiptDir, name);
            if (!f.isFile()) return "";
            try (FileInputStream fis = new FileInputStream(f);
                 ByteArrayOutputStream baos = new ByteArrayOutputStream()) {
                byte[] buf = new byte[8192];
                int n;
                while ((n = fis.read(buf)) != -1) {
                    baos.write(buf, 0, n);
                }
                String mime = name.endsWith(".png") ? "image/png" : "image/jpeg";
                return "data:" + mime + ";base64," + Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP);
            } catch (Exception e) {
                return "";
            }
        }

        @JavascriptInterface
        public void gcReceipts(String jsonNames) {
            try {
                if (!receiptDir.isDirectory()) return;
                HashSet<String> keep = new HashSet<>();
                JSONArray arr = new JSONArray(jsonNames == null ? "[]" : jsonNames);
                for (int i = 0; i < arr.length(); i++) {
                    String n = arr.optString(i, "");
                    if (!n.isEmpty()) keep.add(n);
                }
                File[] files = receiptDir.listFiles();
                if (files == null) return;
                for (File f : files) {
                    if (f.isFile() && !keep.contains(f.getName())) f.delete();
                }
            } catch (Exception ignored) {
            }
        }

        @JavascriptInterface
        public boolean isDarkMode() {
            return isNightMode();
        }

        @JavascriptInterface
        public void shareFile(String filename, String mimeType, String content) {
            runOnUiThread(() -> {
                try {
                    File dir = new File(getCacheDir(), "share");
                    if (!dir.exists()) dir.mkdirs();
                    String safe = filename == null ? "qinglv.txt" : filename.replaceAll("[^A-Za-z0-9._\\u4e00-\\u9fff-]", "_");
                    File f = new File(dir, safe);
                    try (FileOutputStream fos = new FileOutputStream(f)) {
                        if ("text/csv".equals(mimeType)) {
                            // CSV 加 UTF-8 BOM，微信/Excel 打开中文不乱码
                            fos.write(new byte[]{(byte) 0xEF, (byte) 0xBB, (byte) 0xBF});
                        }
                        fos.write((content == null ? "" : content).getBytes(StandardCharsets.UTF_8));
                    }
                    Uri uri = new Uri.Builder().scheme("content").authority(ShareProvider.AUTHORITY).appendPath(safe).build();
                    Intent send = new Intent(Intent.ACTION_SEND);
                    send.setType(mimeType == null ? "*/*" : mimeType);
                    send.putExtra(Intent.EXTRA_STREAM, uri);
                    send.putExtra(Intent.EXTRA_SUBJECT, safe);
                    send.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    Intent chooser = Intent.createChooser(send, "分享账单");
                    chooser.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                    startActivity(chooser);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "分享失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void haptic(int type) {
            runOnUiThread(() -> {
                if (webView == null) return;
                int feedback = HapticFeedbackConstants.KEYBOARD_TAP;
                if (type == 1) feedback = HapticFeedbackConstants.VIRTUAL_KEY;
                else if (type == 2) feedback = HapticFeedbackConstants.LONG_PRESS;
                webView.performHapticFeedback(feedback, HapticFeedbackConstants.FLAG_IGNORE_GLOBAL_SETTING);
            });
        }

        @JavascriptInterface
        public void exportFile(String filename, String mimeType, String content) {
            runOnUiThread(() -> {
                pendingExportContent = content;
                pendingExportMime = mimeType;
                Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType(mimeType);
                intent.putExtra(Intent.EXTRA_TITLE, filename);
                try {
                    startActivityForResult(intent, REQ_EXPORT_FILE);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "无法打开文件选择器", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void importJson() {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("*/*");
                try {
                    startActivityForResult(intent, REQ_IMPORT_JSON);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "无法打开文件选择器", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void pickImage() {
            runOnUiThread(() -> {
                Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
                intent.addCategory(Intent.CATEGORY_OPENABLE);
                intent.setType("image/*");
                try {
                    startActivityForResult(intent, REQ_PICK_IMAGE);
                } catch (Exception e) {
                    Toast.makeText(MainActivity.this, "无法打开相册", Toast.LENGTH_SHORT).show();
                }
            });
        }

        @JavascriptInterface
        public void toast(String msg) {
            runOnUiThread(() -> Toast.makeText(MainActivity.this, msg, Toast.LENGTH_SHORT).show());
        }
    }
}
