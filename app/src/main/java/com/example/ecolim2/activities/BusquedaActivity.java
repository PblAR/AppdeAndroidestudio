package com.example.ecolim2.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class BusquedaActivity extends AppCompatActivity
        implements ResiduoAdapter.OnResiduoListener {

    private TextInputEditText    etBuscar;
    private RecyclerView         rvResultados;
    private TextView             tvResultInfo;
    private ResiduoAdapter       adapter;
    private final List<Residuo>  resultList = new ArrayList<>();
    private DatabaseHelper       db;
    private SessionManager       session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_busqueda);

        db      = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null)
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        etBuscar     = findViewById(R.id.etBuscar);
        rvResultados = findViewById(R.id.rvResultados);
        tvResultInfo = findViewById(R.id.tvResultInfo);

        adapter = new ResiduoAdapter(resultList, this);
        rvResultados.setLayoutManager(new LinearLayoutManager(this));
        rvResultados.setAdapter(adapter);

        // Búsqueda en tiempo real
        etBuscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) {}
            @Override public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().trim();
                if (query.isEmpty()) {
                    resultList.clear();
                    adapter.notifyDataSetChanged();
                    tvResultInfo.setText("Escribe para buscar residuos...");
                    tvResultInfo.setVisibility(View.VISIBLE);
                } else {
                    buscar(query);
                }
            }
        });

        // Foco automático
        etBuscar.requestFocus();
        tvResultInfo.setText("Escribe para buscar residuos...");
    }

    private void buscar(String query) {
        new Thread(() -> {
            List<Residuo> list = db.searchResiduosByName(session.getUserId(), query);
            runOnUiThread(() -> {
                resultList.clear();
                resultList.addAll(list);
                adapter.notifyDataSetChanged();
                if (list.isEmpty()) {
                    tvResultInfo.setText("Sin resultados para \"" + query + "\"");
                    tvResultInfo.setVisibility(View.VISIBLE);
                } else {
                    tvResultInfo.setText(list.size() + " resultado(s) encontrado(s)");
                    tvResultInfo.setVisibility(View.VISIBLE);
                }
            });
        }).start();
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
                    buscar(etBuscar.getText() != null
                            ? etBuscar.getText().toString() : "");
                    Snackbar.make(rvResultados, "Residuo eliminado",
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