package com.example.fpsoverlay;

import android.app.*;
import android.content.Intent;
import android.graphics.*;
import android.os.*;
import android.view.*;
import android.widget.TextView;

public class OverlayService extends Service {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final java.util.Random random = new java.util.Random();
    private WindowManager windows;
    private TextView view;
    private String text = "";
    private int min = 88, max = 90;

    private final Runnable tick = new Runnable() {
        public void run() {
            int fps = min + random.nextInt(max - min + 1);
            view.setText("FPS " + fps + (text.isEmpty() ? "" : "\n" + text));
            handler.postDelayed(this, 1000);
        }
    };

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        getSystemService(NotificationManager.class).createNotificationChannel(
                new NotificationChannel("overlay", "Overlay", NotificationManager.IMPORTANCE_LOW));
        startForeground(1, new Notification.Builder(this, "overlay")
                .setSmallIcon(android.R.drawable.ic_menu_view)
                .setContentTitle("FPS Overlay đang chạy").build());
        if (intent != null) {
            String t = intent.getStringExtra("text");
            text = t == null ? "" : t;
            int a = intent.getIntExtra("min", 88), b = intent.getIntExtra("max", 90);
            min = Math.max(0, Math.min(Math.min(a, b), 999));
            max = Math.max(min, Math.min(Math.max(a, b), 999));
        }
        if (view == null) addView();
        handler.removeCallbacks(tick);
        tick.run();
        return START_NOT_STICKY;
    }

    private void addView() {
        windows = getSystemService(WindowManager.class);
        view = new TextView(this);
        view.setTextColor(Color.GREEN);
        view.setShadowLayer(4, 1, 1, Color.BLACK);
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(-2, -2,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.START;
        p.x = 40;
        p.y = 80;
        float[] d = new float[4];
        view.setOnTouchListener((v, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                d[0] = e.getRawX(); d[1] = e.getRawY(); d[2] = p.x; d[3] = p.y;
            } else if (e.getAction() == MotionEvent.ACTION_MOVE) {
                p.x = (int) (d[2] + e.getRawX() - d[0]);
                p.y = (int) (d[3] + e.getRawY() - d[1]);
                windows.updateViewLayout(view, p);
            }
            return true;
        });
        windows.addView(view, p);
    }

    @Override
    public void onDestroy() {
        handler.removeCallbacks(tick);
        if (view != null) windows.removeView(view);
        view = null;
    }

    @Override
    public IBinder onBind(Intent intent) { return null; }
}
