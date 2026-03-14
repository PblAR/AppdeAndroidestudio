package com.example.ecolim2.activities;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;

import com.example.ecolim2.R;
import com.example.ecolim2.database.DatabaseHelper;
import com.example.ecolim2.utils.ExcelExporter;
import com.example.ecolim2.utils.SessionManager;
import com.google.android.material.snackbar.Snackbar;

public class DashboardActivity extends AppCompatActivity {

    private SessionManager session;
    private DatabaseHelper db;

    private TextView  tvUserName, tvUserSpecialty, tvTotalResiduos, tvTotalKg;
    private CardView  cardResiduos, cardReporte, cardEditProfile, cardLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        session = new SessionManager(this);
        db      = DatabaseHelper.getInstance(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        tvUserName      = findViewById(R.id.tvUserName);
        tvUserSpecialty = findViewById(R.id.tvUserSpecialty);
        tvTotalResiduos = findViewById(R.id.tvTotalResiduos);
        tvTotalKg       = findViewById(R.id.tvTotalKg);
        cardResiduos    = findViewById(R.id.cardResiduos);
        cardReporte     = findViewById(R.id.cardReporte);
        cardEditProfile = findViewById(R.id.cardEditProfile);
        cardLogout      = findViewById(R.id.cardLogout);

        cardResiduos.setOnClickListener(v ->
                startActivity(new Intent(this, ResiduosActivity.class)));
        cardReporte.setOnClickListener(v -> exportarExcel());
        cardEditProfile.setOnClickListener(v ->
                startActivity(new Intent(this, EditProfileActivity.class)));
        cardLogout.setOnClickListener(v -> confirmLogout());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        tvUserName.setText(session.getUserName());
        tvUserSpecialty.setText(session.getUserSpecialty());

        int userId = session.getUserId();
        new Thread(() -> {
            int    total = db.countResiduosByUser(userId);
            double kg    = db.totalKgByUser(userId);
            runOnUiThread(() -> {
                tvTotalResiduos.setText(String.valueOf(total));
                tvTotalKg.setText(String.format("%.1f kg", kg));
            });
        }).start();
    }

    private void exportarExcel() {
        int userId = session.getUserId();
        new Thread(() -> {
            String path = ExcelExporter.export(this,
                    db.getResiduosByUser(userId), session.getUserName());
            runOnUiThread(() -> {
                if (path != null) {
                    Snackbar.make(findViewById(android.R.id.content),
                            "✅ Excel guardado en:\n" + path,
                            Snackbar.LENGTH_LONG).show();
                } else {
                    Snackbar.make(findViewById(android.R.id.content),
                            "❌ Error al generar el reporte",
                            Snackbar.LENGTH_SHORT).show();
                }
            });
        }).start();
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Deseas cerrar tu sesión?")
                .setPositiveButton("Sí", (d, w) -> {
                    session.logout();
                    startActivity(new Intent(this, LoginActivity.class));
                    finishAffinity();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}