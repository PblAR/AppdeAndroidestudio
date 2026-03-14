package com.example.ecolim2.activities;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.example.ecolim2.R;
import com.example.ecolim2.database.DatabaseHelper;
import com.example.ecolim2.models.Residuo;
import com.example.ecolim2.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddResiduoActivity extends AppCompatActivity {

    private TextInputLayout      tilName, tilCategory, tilQuantity, tilNotes;
    private TextInputEditText    etName, etQuantity, etNotes;
    private AutoCompleteTextView actvCategory;
    private MaterialButton       btnSave;
    private DatabaseHelper       db;
    private SessionManager       session;

    private boolean isEditMode = false;
    private int     editId     = -1;

    private static final String[] CATEGORIES = {
            "Reciclable", "Orgánico", "Peligroso", "Electrónico", "General"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_residuo);

        db      = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        // Toolbar
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Agregar Residuo");
        }

        // Vistas
        tilName      = findViewById(R.id.tilName);
        tilCategory  = findViewById(R.id.tilCategory);
        tilQuantity  = findViewById(R.id.tilQuantity);
        tilNotes     = findViewById(R.id.tilNotes);
        etName       = findViewById(R.id.etName);
        etQuantity   = findViewById(R.id.etQuantity);
        etNotes      = findViewById(R.id.etNotes);
        actvCategory = findViewById(R.id.actvCategory);
        btnSave      = findViewById(R.id.btnSave);

        // ── Dropdown categorías ──────────────────────────────────────────────
        ArrayAdapter<String> catAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                CATEGORIES
        );
        actvCategory.setAdapter(catAdapter);

        // Forzar apertura del dropdown al tocar el campo o el layout
        actvCategory.setOnClickListener(v -> actvCategory.showDropDown());
        actvCategory.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus) actvCategory.showDropDown();
        });
        tilCategory.setEndIconOnClickListener(v -> {
            actvCategory.requestFocus();
            actvCategory.showDropDown();
        });

        // Modo edición
        Bundle extras = getIntent().getExtras();
        if (extras != null && extras.containsKey("residuo_id")) {
            isEditMode = true;
            editId     = extras.getInt("residuo_id", -1);
            if (getSupportActionBar() != null)
                getSupportActionBar().setTitle("Editar Residuo");
            etName.setText(extras.getString("residuo_name", ""));
            actvCategory.setText(extras.getString("residuo_category", ""), false);
            etQuantity.setText(String.valueOf(extras.getDouble("residuo_quantity", 0)));
            etNotes.setText(extras.getString("residuo_notes", ""));
            btnSave.setText("Actualizar");
        }

        btnSave.setOnClickListener(v -> saveResiduo());
    }

    private void saveResiduo() {
        tilName.setError(null);
        tilCategory.setError(null);
        tilQuantity.setError(null);

        String name     = etName.getText()     != null ? etName.getText().toString().trim()     : "";
        String category = actvCategory.getText() != null ? actvCategory.getText().toString().trim() : "";
        String qtyStr   = etQuantity.getText() != null ? etQuantity.getText().toString().trim() : "";
        String notes    = etNotes.getText()    != null ? etNotes.getText().toString().trim()    : "";

        if (TextUtils.isEmpty(name)) {
            tilName.setError("Ingresa el tipo de residuo"); return;
        }
        if (TextUtils.isEmpty(category)) {
            tilCategory.setError("Selecciona una categoría"); return;
        }
        if (TextUtils.isEmpty(qtyStr)) {
            tilQuantity.setError("Ingresa la cantidad"); return;
        }

        double qty;
        try {
            qty = Double.parseDouble(qtyStr);
        } catch (NumberFormatException e) {
            tilQuantity.setError("Cantidad inválida"); return;
        }
        if (qty <= 0) {
            tilQuantity.setError("La cantidad debe ser mayor a 0"); return;
        }

        String date = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());

        if (isEditMode) {
            Residuo r = new Residuo(name, category, qty, notes, date, session.getUserId());
            r.setId(editId);
            if (db.updateResiduo(r)) {
                Toast.makeText(this, "Residuo actualizado ✅", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error al actualizar", Toast.LENGTH_SHORT).show();
            }
        } else {
            Residuo r = new Residuo(name, category, qty, notes, date, session.getUserId());
            if (db.addResiduo(r)) {
                Toast.makeText(this, "Residuo guardado ✅", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}