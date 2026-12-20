package com.yudi.autoklik;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class MainActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        int pad = 48;
        layout.setPadding(pad, pad, pad, pad);

        TextView judul = new TextView(this);
        judul.setText("Auto Klik Teks");
        judul.setTextSize(24);
        layout.addView(judul);

        TextView labelMode = new TextView(this);
        labelMode.setText("Mode klik:");
        layout.addView(labelMode);

        RadioGroup grupMode = new RadioGroup(this);
        RadioButton modeTeks = new RadioButton(this);
        modeTeks.setText("Teks (cari tulisan)");
        RadioButton modeTitik = new RadioButton(this);
        modeTitik.setText("Titik (koordinat X, Y)");
        RadioButton modeGambar = new RadioButton(this);
        modeGambar.setText("Gambar (cari gambar contoh)");
        grupMode.addView(modeTeks);
        grupMode.addView(modeTitik);
        grupMode.addView(modeGambar);
        String modeAwal = Pengaturan.mode(this);
        if ("titik".equals(modeAwal)) modeTitik.setChecked(true);
        else if ("gambar".equals(modeAwal)) modeGambar.setChecked(true);
        else modeTeks.setChecked(true);
        layout.addView(grupMode);

        TextView labelTeks = new TextView(this);
        labelTeks.setText("Tulisan yang mau diklik otomatis:");
        layout.addView(labelTeks);

        EditText inputTeks = new EditText(this);
        inputTeks.setText(Pengaturan.teksTarget(this));
        inputTeks.setHint("Contoh: Kirim pesan");
        layout.addView(inputTeks);

        TextView labelTitik = new TextView(this);
        labelTitik.setText("Koordinat titik (X dan Y):");
        layout.addView(labelTitik);

        EditText inputX = new EditText(this);
        inputX.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        inputX.setHint("X, contoh 500");
        inputX.setText(String.valueOf(Pengaturan.titikX(this)));
        layout.addView(inputX);

        EditText inputY = new EditText(this);
        inputY.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        inputY.setHint("Y, contoh 1000");
        inputY.setText(String.valueOf(Pengaturan.titikY(this)));
        layout.addView(inputY);

        Button pilihGambar = new Button(this);
        pilihGambar.setText("Pilih Gambar Contoh");
        pilihGambar.setOnClickListener(v -> {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.setType("image/*");
            startActivityForResult(i, 77);
        });
        layout.addView(pilihGambar);

        TextView labelJeda = new TextView(this);
        labelJeda.setText("Jeda antar klik (detik):");
        layout.addView(labelJeda);

        EditText inputJeda = new EditText(this);
        inputJeda.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        inputJeda.setText(String.valueOf(Pengaturan.jedaDetik(this)));
        layout.addView(inputJeda);

        Switch saklar = new Switch(this);
        saklar.setText("Aktifkan auto klik");
        saklar.setChecked(Pengaturan.aktif(this));
        layout.addView(saklar);

        Button simpan = new Button(this);
        simpan.setText("Simpan Pengaturan");
        simpan.setOnClickListener(v -> {
            String teks = inputTeks.getText().toString().trim();
            if (teks.isEmpty()) {
                Toast.makeText(this, "Tulisannya jangan kosong", Toast.LENGTH_SHORT).show();
                return;
            }
            int jeda = 3;
            try { jeda = Integer.parseInt(inputJeda.getText().toString()); } catch (Exception ignored) {}
            Pengaturan.setTeksTarget(this, teks);
            Pengaturan.setMode(this, modeTitik.isChecked() ? "titik"
                    : modeGambar.isChecked() ? "gambar" : "teks");
            try {
                Pengaturan.setTitik(this,
                        Integer.parseInt(inputX.getText().toString()),
                        Integer.parseInt(inputY.getText().toString()));
            } catch (Exception ignored) {}
            Pengaturan.setJedaDetik(this, jeda);
            Pengaturan.setAktif(this, saklar.isChecked());
            Toast.makeText(this, "Tersimpan", Toast.LENGTH_SHORT).show();
        });
        layout.addView(simpan);

        Button akses = new Button(this);
        akses.setText("Buka Pengaturan Aksesibilitas");
        akses.setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));
        layout.addView(akses);

        Button panel = new Button(this);
        panel.setText("Tampilkan Panel Mengambang");
        panel.setOnClickListener(v -> {
            if (Build.VERSION.SDK_INT >= 23 && !Settings.canDrawOverlays(this)) {
                startActivity(new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.parse("package:" + getPackageName())));
                Toast.makeText(this, "Izinkan tampil di atas aplikasi lain dulu", Toast.LENGTH_LONG).show();
            } else {
                startService(new Intent(this, OverlayService.class));
            }
        });
        layout.addView(panel);

        TextView catatan = new TextView(this);
        catatan.setText("\nCara pakai:\n1. Simpan pengaturan.\n" +
                "2. Tekan tombol aksesibilitas, cari \"Auto Klik Teks\", lalu aktifkan.\n" +
                "3. Buka aplikasi lain; tulisan target akan diklik otomatis.\n\n" +
                "Gunakan hanya untuk kebutuhanmu sendiri dan patuhi aturan aplikasi yang dipakai.");
        layout.addView(catatan);

        setContentView(layout);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 77 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            try {
                File tujuan = new File(getFilesDir(), "template.png");
                try (InputStream masuk = getContentResolver().openInputStream(data.getData());
                     FileOutputStream keluar = new FileOutputStream(tujuan)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = masuk.read(buf)) > 0) keluar.write(buf, 0, n);
                }
                Pengaturan.setTemplatePath(this, tujuan.getAbsolutePath());
                Toast.makeText(this, "Gambar contoh tersimpan", Toast.LENGTH_SHORT).show();
            } catch (Exception e) {
                Toast.makeText(this, "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
