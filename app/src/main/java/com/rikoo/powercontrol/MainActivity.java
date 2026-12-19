
package com.rikoo.powercontrol;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {

    private boolean isServiceEnabled() {
        String enabled = Settings.Secure.getString(
                getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);

        if (enabled == null) return false;

        String target = new ComponentName(
                this, PowerAccessibilityService.class).flattenToString();

        TextUtils.SimpleStringSplitter splitter =
                new TextUtils.SimpleStringSplitter(':');
        splitter.setString(enabled);

        while (splitter.hasNext()) {
            if (target.equalsIgnoreCase(splitter.next())) return true;
        }
        return false;
    }

    private Button createButton(String text, int color) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(18);
        button.setTypeface(null, Typeface.BOLD);
        button.setAllCaps(false);
        button.setGravity(Gravity.CENTER);

        GradientDrawable shape = new GradientDrawable();
        shape.setColor(color);
        shape.setCornerRadius(24);
        button.setBackground(shape);
        button.setElevation(6);

        return button;
    }

    private void runPowerAction(int action) {
        if (!isServiceEnabled()) {
            new AlertDialog.Builder(this)
                    .setTitle("Aktifkan Aksesibilitas")
                    .setMessage("Aktifkan layanan RIKOO Power Control di pengaturan Aksesibilitas, lalu kembali ke aplikasi.")
                    .setPositiveButton("Buka Pengaturan", (d, w) ->
                            startActivity(new Intent(
                                    Settings.ACTION_ACCESSIBILITY_SETTINGS)))
                    .setNegativeButton("Batal", null)
                    .show();
            return;
        }

        PowerAccessibilityService service =
                PowerAccessibilityService.getInstance();

        if (service == null) {
            Toast.makeText(this, "Layanan belum aktif.",
                    Toast.LENGTH_LONG).show();
            return;
        }

        if (action == PowerAccessibilityService.ACTION_REBOOT) {
            new AlertDialog.Builder(this)
                    .setTitle("Restart Perangkat?")
                    .setMessage("Menu daya Android akan dibuka. Pilih Restart di sana.")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Lanjutkan",
                            (d, w) -> service.doAction(action))
                    .show();
        } else {
            service.doAction(action);
        }
    }

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(28, 36, 28, 36);
        root.setBackgroundColor(Color.rgb(244, 247, 252));

        TextView title = new TextView(this);
        title.setText("RIKOO\nPOWER CONTROL");
        title.setTextSize(28);
        title.setTextColor(Color.rgb(23, 40, 70));
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, 42);
        root.addView(title);

        Button shutdown = createButton(
                "SHUTDOWN", Color.rgb(30, 100, 210));

        root.addView(shutdown, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, 68));

        shutdown.setOnClickListener(v ->
                runPowerAction(PowerAccessibilityService.ACTION_POWER_MENU));

        Button restart = createButton(
                "RESTART", Color.rgb(210, 65, 65));

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, 68);
        params.topMargin = 22;

        root.addView(restart, params);

        restart.setOnClickListener(v ->
                runPowerAction(PowerAccessibilityService.ACTION_REBOOT));

        TextView note = new TextView(this);
        note.setText("Pilih Shutdown atau Restart untuk membuka menu daya Android.");
        note.setTextSize(14);
        note.setTextColor(Color.DKGRAY);
        note.setGravity(Gravity.CENTER);
        note.setPadding(8, 32, 8, 0);
        root.addView(note);

        setContentView(root);
    }
}
