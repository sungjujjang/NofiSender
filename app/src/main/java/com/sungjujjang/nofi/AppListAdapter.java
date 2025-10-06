package com.sungjujjang.nofi;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;

import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AppListAdapter extends BaseAdapter {

    private Context context;
    private List<ApplicationInfo> appList;
    private PackageManager pm;
    private Set<String> selectedPackages;
    private SharedPreferences prefs;

    public AppListAdapter(Context context, List<ApplicationInfo> appList) {
        this.context = context;
        this.pm = context.getPackageManager();
        this.prefs = context.getSharedPreferences("AppPrefs", Context.MODE_PRIVATE);
        this.selectedPackages = new HashSet<>(prefs.getStringSet("selected_apps", new HashSet<>()));

        // 이름순 정렬
        Collections.sort(appList, new Comparator<ApplicationInfo>() {
            @Override
            public int compare(ApplicationInfo a1, ApplicationInfo a2) {
                String name1 = pm.getApplicationLabel(a1).toString();
                String name2 = pm.getApplicationLabel(a2).toString();
                return name1.compareToIgnoreCase(name2);
            }
        });

        this.appList = appList;
    }

    @Override
    public int getCount() {
        return appList.size();
    }

    @Override
    public Object getItem(int position) {
        return appList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.list_item, parent, false);
        }

        ApplicationInfo appInfo = appList.get(position);

        TextView appName = convertView.findViewById(R.id.appName);
        ImageView appIcon = convertView.findViewById(R.id.appIcon);
        CheckBox checkBox = convertView.findViewById(R.id.appCheckBox);

        appName.setText(pm.getApplicationLabel(appInfo));
        appIcon.setImageDrawable(pm.getApplicationIcon(appInfo));

        String packageName = appInfo.packageName;
        checkBox.setOnCheckedChangeListener(null);
        checkBox.setChecked(selectedPackages.contains(packageName));

        checkBox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                selectedPackages.add(packageName);
            } else {
                selectedPackages.remove(packageName);
            }
            saveSelectedApps();
        });

        return convertView;
    }

    private void saveSelectedApps() {
        prefs.edit().putStringSet("selected_apps", selectedPackages).apply();
    }
}
