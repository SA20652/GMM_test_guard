package com.gmm.modmenu;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Service;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class OverlayService extends Service {
    private WindowManager windowManager;
    private View bubble;
    private View panel;
    private boolean expanded;

    private int dp(float value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
    }

    @Override
    public void onCreate() {
        super.onCreate();
        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        if (Build.VERSION.SDK_INT >= 26) {
            String channelId = "gmm_visual_overlay";
            NotificationChannel channel = new NotificationChannel(
                channelId, "GMM visual overlay", NotificationManager.IMPORTANCE_LOW
            );
            ((NotificationManager) getSystemService(NOTIFICATION_SERVICE))
                .createNotificationChannel(channel);

            Notification notification = new Notification.Builder(this, channelId)
                .setContentTitle("GMM Visual Overlay")
                .setContentText("Плавающая панель активна")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .build();
            startForeground(17, notification);
        }

        showBubble();
    }

    private WindowManager.LayoutParams makeParams(int width, int height) {
        int type = Build.VERSION.SDK_INT >= 26
            ? WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            : WindowManager.LayoutParams.TYPE_PHONE;

        return new WindowManager.LayoutParams(
            width,
            height,
            type,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                | WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        );
    }

    private GradientDrawable background(int fill, int border) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(fill);
        drawable.setCornerRadius(dp(18));
        drawable.setStroke(dp(1), border);
        return drawable;
    }

    private TextView makeText(String value, int size, int color) {
        TextView text = new TextView(this);
        text.setText(value);
        text.setTextSize(size);
        text.setTextColor(color);
        return text;
    }

    private void showBubble() {
        TextView button = makeText("G", 20, Color.WHITE);
        button.setGravity(Gravity.CENTER);
        button.setTypeface(null, Typeface.BOLD);
        button.setBackground(background(0xEE111827, 0xFF55DDF5));
        bubble = button;

        WindowManager.LayoutParams params = makeParams(dp(54), dp(54));
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = dp(18);
        params.y = dp(180);

        button.setOnTouchListener(new View.OnTouchListener() {
            private int startX, startY, originX, originY;
            private boolean moved;

            @Override
            public boolean onTouch(View view, MotionEvent event) {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    startX = (int) event.getRawX();
                    startY = (int) event.getRawY();
                    originX = params.x;
                    originY = params.y;
                    moved = false;
                    return true;
                }
                if (event.getAction() == MotionEvent.ACTION_MOVE) {
                    int dx = (int) event.getRawX() - startX;
                    int dy = (int) event.getRawY() - startY;
                    if (Math.abs(dx) > dp(5) || Math.abs(dy) > dp(5)) moved = true;
                    params.x = originX + dx;
                    params.y = originY + dy;
                    windowManager.updateViewLayout(button, params);
                    return true;
                }
                if (event.getAction() == MotionEvent.ACTION_UP) {
                    if (!moved) togglePanel();
                    return true;
                }
                return true;
            }
        });

        windowManager.addView(button, params);
    }

    private void togglePanel() {
        if (expanded) {
            removePanel();
            return;
        }

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(14), dp(16), dp(12));
        root.setBackground(background(0xF5121826, 0xFF55DDF5));

        TextView header = makeText("GMM  /  VISUAL MENU", 16, 0xFF62E6FF);
        header.setTypeface(null, Typeface.BOLD);
        root.addView(header);

        TextView subtitle = makeText("OVERLAY DEMO  •  v1.0", 10, 0xFF91A4B7);
        subtitle.setPadding(0, dp(3), 0, dp(12));
        root.addView(subtitle);

        addDemoOption(root, "Компактный вид");
        addDemoOption(root, "Подсветка панели");
        addDemoOption(root, "Показывать подсказки");

        TextView note = makeText(
            "Только оформление интерфейса. Игровые параметры не изменяются.",
            10, 0xFFFFC56B
        );
        note.setPadding(0, dp(12), 0, dp(10));
        root.addView(note);

        TextView close = makeText("Закрыть меню", 13, Color.WHITE);
        close.setGravity(Gravity.CENTER);
        close.setPadding(0, dp(9), 0, dp(4));
        close.setBackground(background(0xFF263449, 0xFF425A78));
        close.setOnClickListener(v -> removePanel());
        root.addView(close);

        panel = root;
        WindowManager.LayoutParams params = makeParams(dp(270), WindowManager.LayoutParams.WRAP_CONTENT);
        params.gravity = Gravity.TOP | Gravity.START;
        params.x = dp(82);
        params.y = dp(180);
        windowManager.addView(panel, params);
        expanded = true;
    }

    private void addDemoOption(LinearLayout root, String label) {
        android.widget.Switch option = new android.widget.Switch(this);
        option.setText(label);
        option.setTextColor(Color.WHITE);
        option.setTextSize(13);
        option.setPadding(0, dp(5), 0, dp(5));
        option.setChecked(false);
        option.setOnCheckedChangeListener((button, checked) ->
            Toast.makeText(this, "Демо-переключатель оформления", Toast.LENGTH_SHORT).show()
        );
        root.addView(option);
    }

    private void removePanel() {
        if (panel != null) {
            windowManager.removeView(panel);
            panel = null;
        }
        expanded = false;
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        removePanel();
        if (bubble != null) {
            windowManager.removeView(bubble);
            bubble = null;
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
}
