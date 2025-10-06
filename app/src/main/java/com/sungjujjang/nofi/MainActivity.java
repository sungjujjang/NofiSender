package com.sungjujjang.nofi;

import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class MainActivity extends AppCompatActivity {

    private ListView listView;
    private EditText editText;
    private Button saveButton;
    private AppListAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        listView = findViewById(R.id.appListView);
        editText = findViewById(R.id.editTextText3);
        saveButton = findViewById(R.id.button4);

        SharedPreferences prefs = getSharedPreferences("url", MODE_PRIVATE);
        String savedUrl = prefs.getString("savedUrl", "");
        editText.setText(savedUrl);

        saveButton.setOnClickListener(v -> {
            String text = editText.getText().toString().trim();
            prefs.edit().putString("savedUrl", text).apply();
            Toast.makeText(this, "URL 저장 완료", Toast.LENGTH_SHORT).show();
        });

        // 🔔 알림 접근 권한 체크
        if (!isNotificationServiceEnabled()) {
            Toast.makeText(this, "알림 접근 권한을 허용해주세요.", Toast.LENGTH_LONG).show();
            startActivity(new Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS));
        }

        loadAppList();
    }

    private void loadAppList() {
        PackageManager pm = getPackageManager();
        List<ApplicationInfo> apps = pm.getInstalledApplications(PackageManager.GET_META_DATA);

        adapter = new AppListAdapter(this, apps);
        listView.setAdapter(adapter);
    }

    // 알림 접근 권한 체크
    private boolean isNotificationServiceEnabled() {
        String pkgName = getPackageName();
        final String flat = Settings.Secure.getString(getContentResolver(),
                "enabled_notification_listeners");
        if (!TextUtils.isEmpty(flat)) {
            final String[] names = flat.split(":");
            for (String name : names) {
                ComponentName cn = ComponentName.unflattenFromString(name);
                if (cn != null && TextUtils.equals(pkgName, cn.getPackageName())) {
                    return true;
                }
            }
        }
        return false;
    }
}