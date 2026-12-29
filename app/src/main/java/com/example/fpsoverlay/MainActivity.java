package com.example.fpsoverlay;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(48, 160, 48, 48);
        EditText text = field(root, "Chữ nổi", "");
        EditText min = field(root, "FPS thấp nhất", "88");
        EditText max = field(root, "FPS cao nhất", "90");

        Button start = new Button(this);
        start.setText("Bật");
        start.setOnClickListener(v -> {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Cho phép hiển thị trên ứng dụng khác rồi bấm Bật lại", Toast.LENGTH_LONG).show();
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
                return;
            }
            startForegroundService(new Intent(this, OverlayService.class)
                    .putExtra("text", text.getText().toString())
                    .putExtra("min", number(min, 88))
                    .putExtra("max", number(max, 90)));
        });
        root.addView(start);

        Button stop = new Button(this);
        stop.setText("Tắt");
        stop.setOnClickListener(v -> stopService(new Intent(this, OverlayService.class)));
        root.addView(stop);
        setContentView(root);
    }

    private EditText field(LinearLayout root, String hint, String value) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setText(value);
        root.addView(e);
        return e;
    }

    private int number(EditText e, int fallback) {
        try { return Integer.parseInt(e.getText().toString().trim()); }
        catch (NumberFormatException ex) { return fallback; }
    }
}
