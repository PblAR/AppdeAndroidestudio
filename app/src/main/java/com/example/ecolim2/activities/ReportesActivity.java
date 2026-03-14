package com.example.ecolim2.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecolim2.R;
import com.example.ecolim2.adapters.ReporteAdapter;
import com.example.ecolim2.database.DatabaseHelper;
import com.example.ecolim2.models.ReporteLugar;
import com.example.ecolim2.utils.SessionManager;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.List;

public class ReportesActivity extends AppCompatActivity
        implements ReporteAdapter.OnReporteListener {

    private RecyclerView             rvReportes;
    private TextView                 tvEmpty;
    private FloatingActionButton     fabAdd;
    private ReporteAdapter           adapter;
    private final List<ReporteLugar> reporteList = new ArrayList<>();
    private DatabaseHelper           db;
    private SessionManager           session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reportes);

        db      = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        rvReportes = findViewById(R.id.rvReportes);
        tvEmpty    = findViewById(R.id.tvEmptyReportes);
        fabAdd     = findViewById(R.id.fabAddReporte);

        adapter = new ReporteAdapter(reporteList, this);
        rvReportes.setLayoutManager(new LinearLayoutManager(this));
        rvReportes.setAdapter(adapter);

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddReporteActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReportes();
    }

    private void loadReportes() {
        new Thread(() -> {
            List<ReporteLugar> list = db.getReportesByUser(session.getUserId());
            runOnUiThread(() -> {
                reporteList.clear();
                reporteList.addAll(list);
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
            });
        }).start();
    }

    @Override
    public void onToggleEstado(ReporteLugar reporte) {
        String nuevoEstado = "Pendiente".equals(reporte.getEstado())
                ? "Resuelto" : "Pendiente";
        new AlertDialog.Builder(this)
                .setTitle("Cambiar estado")
                .setMessage("¿Marcar como \"" + nuevoEstado + "\"?")
                .setPositiveButton("Sí", (d, w) -> {
                    db.updateEstadoReporte(reporte.getId(), nuevoEstado);
                    loadReportes();
                    Snackbar.make(rvReportes, "Estado actualizado ✅",
                            Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public void onDelete(ReporteLugar reporte) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar reporte")
                .setMessage("¿Eliminar este reporte?")
                .setPositiveButton("Eliminar", (d, w) -> {
                    db.deleteReporte(reporte.getId());
                    loadReportes();
                    Snackbar.make(rvReportes, "Reporte eliminado",
                            Snackbar.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}