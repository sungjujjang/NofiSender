package com.sungjujjang.nofi;

import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.content.SharedPreferences;

import java.util.HashSet;
import java.util.Set;

import okhttp3.MediaType;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.Call;
import okhttp3.Callback;
import java.io.IOException;

public class MyNotificationListener extends NotificationListenerService {

    @Override
    public void onNotificationPosted(StatusBarNotification sbn) {
        try {
            String packageName = sbn.getPackageName();
            CharSequence titleChar = sbn.getNotification().extras.getCharSequence("android.title");
            CharSequence textChar = sbn.getNotification().extras.getCharSequence("android.text");

            String title = titleChar != null ? titleChar.toString() : "";
            String text = textChar != null ? textChar.toString() : "";

            // 선택 앱 확인
            SharedPreferences prefs = getSharedPreferences("AppPrefs", MODE_PRIVATE);
            Set<String> rawSet = prefs.getStringSet("selected_apps", null);
            Set<String> selectedApps = new HashSet<>();
            if (rawSet != null) selectedApps.addAll(rawSet);

            if (!selectedApps.contains(packageName)) {
                return; // 선택 앱이 아니면 종료
            }

            // URL 불러오기
            SharedPreferences prefsUrl = getSharedPreferences("url", MODE_PRIVATE);
            String savedUrl = prefsUrl.getString("savedUrl", "");
            if (savedUrl == null || savedUrl.isEmpty()) return;

            // JSON 생성
            String json = String.format("{\"title\": \"%s\", \"content\": \"%s\"}", title, text);

            // OkHttp 비동기 POST
            OkHttpClient client = new OkHttpClient();
            RequestBody body = RequestBody.create(
                    json,
                    MediaType.parse("application/json; charset=utf-8")
            );

            Request request = new Request.Builder()
                    .url(savedUrl)
                    .post(body)
                    .build();

            client.newCall(request).enqueue(new Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    // 실패 무시
                }

                @Override
                public void onResponse(Call call, Response response) {
                    response.close(); // 성공 무시
                }
            });

        } catch (Exception ignored) {
            // 알림 처리 중 에러 무시
        }
    }

    @Override
    public void onNotificationRemoved(StatusBarNotification sbn) {
        // 알림 삭제 시
    }
}
