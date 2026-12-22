package com.gmm.modmenu;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private static final int REQ_OVERLAY = 71;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);

        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(32, 48, 32, 32);
        box.setBackgroundColor(0xFF10131B);

        TextView title = new TextView(this);
        title.setText("GMM  •  VISUAL OVERLAY");
        title.setTextColor(0xFF62E6FF);
        title.setTextSize(22);
        box.addView(title);

        TextView desc = new TextView(this);
        desc.setText("Плавающая визуальная панель поверх экрана. Она не подключается к игровым данным и не меняет механику игры.");
        desc.setTextColor(0xFFE2E8F0);
        desc.setPadding(0, 18, 0, 24);
        box.addView(desc);

        Button start = new Button(this);
        start.setText("Включить плавающую панель");
        box.addView(start);
        start.setOnClickListener(v -> requestOverlayAndStart());

        setContentView(box);
    }

    private void requestOverlayAndStart() {
        if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                Uri.parse("package:" + getPackageName())
            );
            startActivityForResult(intent, REQ_OVERLAY);
        } else {
            startOverlay();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_OVERLAY &&
            (Build.VERSION.SDK_INT < 23 || Settings.canDrawOverlays(this))) {
            startOverlay();
        }
    }

    private void startOverlay() {
        Intent intent = new Intent(this, OverlayService.class);
        if (Build.VERSION.SDK_INT >= 26) {
            startForegroundService(intent);
        } else {
            startService(intent);
        }
        finish();
    }
}
