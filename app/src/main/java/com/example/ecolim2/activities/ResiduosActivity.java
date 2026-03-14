package com.example.ecolim2.activities;

import android.content.Intent;
import android.graphics.Color;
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
import com.example.ecolim2.adapters.ResiduoAdapter;
import com.example.ecolim2.database.DatabaseHelper;
import com.example.ecolim2.models.Residuo;
import com.example.ecolim2.utils.SessionManager;
import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResiduosActivity extends AppCompatActivity
        implements ResiduoAdapter.OnResiduoListener {

    private PieChart              pieChart;
    private RecyclerView          rvResiduos;
    private TextView              tvEmpty;
    private FloatingActionButton  fabAdd;
    private ResiduoAdapter        adapter;
    private final List<Residuo>   residuoList = new ArrayList<>();
    private DatabaseHelper        db;
    private SessionManager        session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_residuos);

        db      = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        pieChart   = findViewById(R.id.pieChart);
        rvResiduos = findViewById(R.id.rvResiduos);
        tvEmpty    = findViewById(R.id.tvEmpty);
        fabAdd     = findViewById(R.id.fabAdd);

        adapter = new ResiduoAdapter(residuoList, this);
        rvResiduos.setLayoutManager(new LinearLayoutManager(this));
        rvResiduos.setAdapter(adapter);

        fabAdd.setOnClickListener(v ->
                startActivity(new Intent(this, AddResiduoActivity.class)));

        setupPieChart();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadResiduos();
    }

    private void loadResiduos() {
        new Thread(() -> {
            List<Residuo> list = db.getResiduosByUser(session.getUserId());
            runOnUiThread(() -> {
                residuoList.clear();
                residuoList.addAll(list);
                adapter.notifyDataSetChanged();
                tvEmpty.setVisibility(list.isEmpty() ? View.VISIBLE : View.GONE);
                updatePieChart();
            });
        }).start();
    }

    private void setupPieChart() {
        pieChart.setUsePercentValues(true);
        pieChart.getDescription().setEnabled(false);
        pieChart.setDrawHoleEnabled(true);
        pieChart.setHoleColor(Color.WHITE);
        pieChart.setHoleRadius(48f);
        pieChart.setTransparentCircleRadius(52f);
        pieChart.setDrawEntryLabels(false);
        pieChart.getLegend().setEnabled(true);
        pieChart.setNoDataText("Sin datos aún");
    }

    private void updatePieChart() {
        if (residuoList.isEmpty()) { pieChart.clear(); pieChart.invalidate(); return; }

        Map<String, Float> map = new HashMap<>();
        for (Residuo r : residuoList)
            map.put(r.getCategory(),
                    map.getOrDefault(r.getCategory(), 0f) + (float) r.getQuantity());

        List<PieEntry> entries = new ArrayList<>();
        for (Map.Entry<String, Float> e : map.entrySet())
            entries.add(new PieEntry(e.getValue(), e.getKey()));

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(
                Color.parseColor("#2E7D32"), Color.parseColor("#66BB6A"),
                Color.parseColor("#FF8F00"), Color.parseColor("#EF5350"),
                Color.parseColor("#1976D2"));
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(6f);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(Color.WHITE);

        pieChart.setData(new PieData(dataSet));
        pieChart.animateY(800);
        pieChart.invalidate();
    }

    @Override
    public void onEdit(Residuo r) {
        Intent i = new Intent(this, AddResiduoActivity.class);
        i.putExtra("residuo_id",       r.getId());
        i.putExtra("residuo_name",     r.getName());
        i.putExtra("residuo_category", r.getCategory());
        i.putExtra("residuo_quantity", r.getQuantity());
        i.putExtra("residuo_notes",    r.getNotes());
        startActivity(i);
    }

    @Override
    public void onDelete(Residuo r) {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar residuo")
                .setMessage("¿Eliminar \"" + r.getName() + "\"?")
                .setPositiveButton("Eliminar", (d, w) -> {
                    db.deleteResiduo(r.getId());
                    loadResiduos();
                    Snackbar.make(rvResiduos, "Residuo eliminado",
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