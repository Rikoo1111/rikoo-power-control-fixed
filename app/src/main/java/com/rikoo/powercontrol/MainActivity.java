package com.rikoo.powercontrol;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private boolean isServiceEnabled() {
        String enabled = Settings.Secure.getString(
                getContentResolver(), Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        if (enabled == null) return false;
        String target = new ComponentName(this, PowerAccessibilityService.class)
                .flattenToString();
        TextUtils.SimpleStringSplitter splitter = new TextUtils.SimpleStringSplitter(':');
        splitter.setString(enabled);
        while (splitter.hasNext()) {
            if (target.equalsIgnoreCase(splitter.next())) return true;
        }
        return false;
    }

    private void runPowerAction(int action) {
        if (!isServiceEnabled()) {
            new AlertDialog.Builder(this)
                    .setTitle("Aktifkan aksesibilitas")
                    .setMessage("Agar tombol daya berfungsi, aktifkan RIKOO Power Control di Pengaturan > Aksesibilitas > Aplikasi yang didownload. Setelah aktif, kembali ke aplikasi.")
                    .setPositiveButton("Buka pengaturan", (d, w) ->
                            startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)))
                    .setNegativeButton("Batal", null)
                    .show();
            return;
        }
        PowerAccessibilityService service = PowerAccessibilityService.getInstance();
        if (service == null) {
            Toast.makeText(this, "Layanan belum aktif. Aktifkan aksesibilitas lalu coba lagi.", Toast.LENGTH_LONG).show();
            return;
        }
        if (action == PowerAccessibilityService.ACTION_REBOOT) {
            new AlertDialog.Builder(this)
                    .setTitle("Restart perangkat?")
                    .setMessage("HP akan dimulai ulang sekarang.")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Restart", (d, w) -> service.doAction(action))
                    .show();
        } else {
            service.doAction(action);
        }
    }

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 36, 28, 36);
        root.setBackgroundColor(0xFFF4F6FA);

        TextView title = new TextView(this);
        title.setText("RIKOO\nPOWER CONTROL");
        title.setTextSize(27);
        title.setTextColor(0xFF172033);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 30);
        root.addView(title);

        Button shutdown = new Button(this);
        shutdown.setText("SHUTDOWN  •  Menu daya");
        shutdown.setAllCaps(false);
        root.addView(shutdown, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 64));
        shutdown.setOnClickListener(v -> runPowerAction(PowerAccessibilityService.ACTION_POWER_MENU));

        Button restart = new Button(this);
        restart.setText("RESTART  •  Mulai ulang");
        restart.setAllCaps(false);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 64);
        rp.topMargin = 18;
        root.addView(restart, rp);
        restart.setOnClickListener(v -> runPowerAction(PowerAccessibilityService.ACTION_REBOOT));

        TextView note = new TextView(this);
        note.setText("Aplikasi offline. Tidak perlu root. Aksesibilitas diperlukan agar Android mengizinkan kontrol daya. Shutdown meminta konfirmasi melalui menu sistem.");
        note.setTextSize(13);
        note.setTextColor(0xFF5B6474);
        note.setGravity(Gravity.CENTER);
        note.setPadding(8, 28, 8, 0);
        root.addView(note);

        setContentView(root);
    }
}
