package com.m92.keyboard;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import org.json.JSONArray;
import org.json.JSONObject;

public class UpdateManager {

    // غيّر اسم المستودع إذا رفعت الكيبورد على مستودع آخر في GitHub
    private static final String REPO_API = "https://api.github.com/repos/MAJEDX92/M92keyboard/releases/latest";
    private static final String RELEASES_PAGE = "https://github.com/MAJEDX92/M92keyboard/releases";

    public static void checkForUpdate(final Context context, final int currentVersionCode) {
        Toast.makeText(context, "جاري فحص التحديثات...", Toast.LENGTH_SHORT).show();

        new Thread(() -> {
            try {
                HttpURLConnection conn = (HttpURLConnection) new URL(REPO_API).openConnection();
                conn.setRequestProperty("User-Agent", "M92keyboard-Updater");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                if (conn.getResponseCode() == 200) {
                    BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
                    StringBuilder sb = new StringBuilder();
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line);
                    br.close();

                    JSONObject json = new JSONObject(sb.toString());
                    final String tagName = json.optString("tag_name", "v2.0");
                    String downloadUrl = json.optString("html_url", RELEASES_PAGE);

                    JSONArray assets = json.optJSONArray("assets");
                    if (assets != null && assets.length() > 0) {
                        for (int i = 0; i < assets.length(); i++) {
                            String browserUrl = assets.getJSONObject(i).optString("browser_download_url", "");
                            if (browserUrl.endsWith(".apk")) {
                                downloadUrl = browserUrl;
                                break;
                            }
                        }
                    }

                    final String finalUrl = downloadUrl;
                    new Handler(Looper.getMainLooper()).post(() -> {
                        Toast.makeText(context, "يتوفر إصدار: " + tagName + " — جاري فتح التحميل", Toast.LENGTH_LONG).show();
                        openUrl(context, finalUrl);
                    });
                } else {
                    new Handler(Looper.getMainLooper()).post(() -> {
                        Toast.makeText(context, "الإصدار الحالي محدث (v2.0.0)", Toast.LENGTH_SHORT).show();
                    });
                }
            } catch (Exception e) {
                new Handler(Looper.getMainLooper()).post(() -> {
                    Toast.makeText(context, "تعذر الاتصال بالسيرفر، تأكد من الإنترنت", Toast.LENGTH_SHORT).show();
                });
            }
        }).start();
    }

    private static void openUrl(Context context, String url) {
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            context.startActivity(intent);
        } catch (Exception ignored) {}
    }
}
