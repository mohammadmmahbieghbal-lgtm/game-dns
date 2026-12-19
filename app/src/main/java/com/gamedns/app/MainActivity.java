package com.gamedns.app;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.graphics.Color;
import android.graphics.Typeface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private String selectedName = "Cloudflare";
    private String selectedHost = "one.one.one.one";
    private TextView selectedInfo;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.rgb(10, 18, 35));
        getWindow().setNavigationBarColor(Color.rgb(10, 18, 35));
        getWindow().getDecorView().setSystemUiVisibility(0);
        buildScreen();
    }

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView v = new TextView(this);
        v.setText(value);
        v.setTextSize(size);
        v.setTextColor(color);
        if (bold) v.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return v;
    }

    private void buildScreen() {
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(28), dp(22), dp(20));
        root.setBackgroundColor(Color.rgb(10, 18, 35));

        TextView title = text("GAME DNS", 27, Color.WHITE, true);
        title.setGravity(Gravity.CENTER);
        root.addView(title);

        TextView subtitle = text("تنظیم DNS برای بازی", 15, Color.rgb(160, 180, 210), false);
        subtitle.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams subParams = new LinearLayout.LayoutParams(-1, -2);
        subParams.setMargins(0, dp(8), 0, dp(26));
        root.addView(subtitle, subParams);

        TextView label = text("یک سرویس DNS انتخاب کن", 16, Color.WHITE, true);
        root.addView(label);

        addDnsCard(root, "Cloudflare", "سریع و عمومی", "one.one.one.one");
        addDnsCard(root, "Google", "DNS عمومی گوگل", "dns.google");
        addDnsCard(root, "Quad9", "تمرکز بر امنیت", "dns.quad9.net");

        selectedInfo = text("انتخاب‌شده: Cloudflare\none.one.one.one", 14, Color.rgb(120, 220, 180), true);
        LinearLayout.LayoutParams infoParams = new LinearLayout.LayoutParams(-1, -2);
        infoParams.setMargins(0, dp(20), 0, dp(12));
        root.addView(selectedInfo, infoParams);

        Button copy = new Button(this);
        copy.setText("کپی آدرس DNS");
        copy.setOnClickListener(v -> {
            ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
            cm.setPrimaryClip(ClipData.newPlainText("Private DNS", selectedHost));
            Toast.makeText(this, "آدرس کپی شد", Toast.LENGTH_SHORT).show();
        });
        root.addView(copy, buttonParams());

        Button settings = new Button(this);
        settings.setText("باز کردن تنظیمات DNS گوشی");
        settings.setOnClickListener(v -> openDnsSettings());
        LinearLayout.LayoutParams settingsParams = buttonParams();
        settingsParams.setMargins(0, dp(10), 0, 0);
        root.addView(settings, settingsParams);

        TextView note = text("نکته: این برنامه تنظیم DNS را خودکار تغییر نمی‌دهد؛ برای اعمال آن، آدرس بالا را در بخش Private DNS گوشی وارد کن. DNS کاهش پینگ بازی را تضمین نمی‌کند.", 12, Color.rgb(170, 185, 205), false);
        LinearLayout.LayoutParams noteParams = new LinearLayout.LayoutParams(-1, -2);
        noteParams.setMargins(0, dp(18), 0, 0);
        root.addView(note, noteParams);

        setContentView(root);
    }

    private LinearLayout.LayoutParams buttonParams() {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(52));
        return p;
    }

    private void addDnsCard(LinearLayout root, String name, String description, String host) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(12), dp(16), dp(12));
        card.setBackgroundColor(Color.rgb(25, 38, 62));
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, dp(10), 0, 0);
        root.addView(card, params);

        TextView heading = text(name, 17, Color.WHITE, true);
        card.addView(heading);
        TextView detail = text(description + "  •  " + host, 12, Color.rgb(175, 195, 220), false);
        LinearLayout.LayoutParams detailParams = new LinearLayout.LayoutParams(-1, -2);
        detailParams.setMargins(0, dp(4), 0, 0);
        card.addView(detail, detailParams);

        card.setOnClickListener(v -> {
            selectedName = name;
            selectedHost = host;
            selectedInfo.setText("انتخاب‌شده: " + selectedName + "\n" + selectedHost);
            Toast.makeText(this, name + " انتخاب شد", Toast.LENGTH_SHORT).show();
        });
    }

    private void openDnsSettings() {
        try {
            Intent intent = new Intent("android.settings.PRIVATE_DNS_SETTINGS");
            startActivity(intent);
        } catch (Exception e) {
            try {
                startActivity(new Intent(Settings.ACTION_WIRELESS_SETTINGS));
            } catch (Exception ignored) {
                Toast.makeText(this, "تنظیمات شبکه را از تنظیمات گوشی باز کن", Toast.LENGTH_LONG).show();
            }
        }
    }
}
