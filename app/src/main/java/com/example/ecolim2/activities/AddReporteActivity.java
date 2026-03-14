package com.example.ecolim2.activities;

import android.Manifest;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.TextUtils;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import com.example.ecolim2.R;
import com.example.ecolim2.database.DatabaseHelper;
import com.example.ecolim2.models.ReporteLugar;
import com.example.ecolim2.utils.SessionManager;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class AddReporteActivity extends AppCompatActivity {

    private TextInputLayout   tilDescripcion;
    private TextInputEditText etDescripcion;
    private ImageView         ivFotoPreview;
    private MaterialButton    btnTomarFoto, btnGuardar;
    private DatabaseHelper    db;
    private SessionManager    session;
    private String            fotoPath = "";
    private Uri               fotoUri;

    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), success -> {
                if (success && fotoUri != null) {
                    ivFotoPreview.setImageURI(fotoUri);
                    ivFotoPreview.setVisibility(android.view.View.VISIBLE);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_reporte);

        db      = DatabaseHelper.getInstance(this);
        session = new SessionManager(this);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Nuevo Reporte");
        }

        tilDescripcion = findViewById(R.id.tilDescripcion);
        etDescripcion  = findViewById(R.id.etDescripcion);
        ivFotoPreview  = findViewById(R.id.ivFotoPreview);
        btnTomarFoto   = findViewById(R.id.btnTomarFoto);
        btnGuardar     = findViewById(R.id.btnGuardarReporte);

        btnTomarFoto.setOnClickListener(v -> checkCameraPermission());
        btnGuardar.setOnClickListener(v -> guardarReporte());
    }

    private void checkCameraPermission() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, 100);
        } else {
            abrirCamara();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] results) {
        super.onRequestPermissionsResult(requestCode, permissions, results);
        if (requestCode == 100 && results.length > 0
                && results[0] == PackageManager.PERMISSION_GRANTED) {
            abrirCamara();
        } else {
            Toast.makeText(this, "Permiso de cámara necesario", Toast.LENGTH_SHORT).show();
        }
    }

    private void abrirCamara() {
        try {
            File fotoFile = crearArchivoFoto();
            fotoPath = fotoFile.getAbsolutePath();
            fotoUri = FileProvider.getUriForFile(this,
                    getApplicationContext().getPackageName() + ".fileprovider", fotoFile);
            cameraLauncher.launch(fotoUri);
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Error al abrir cámara", Toast.LENGTH_SHORT).show();
        }
    }

    private File crearArchivoFoto() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss",
                Locale.getDefault()).format(new Date());
        String nombre = "REPORTE_" + timeStamp;
        File dir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(nombre, ".jpg", dir);
    }

    private void guardarReporte() {
        tilDescripcion.setError(null);
        String desc = etDescripcion.getText() != null
                ? etDescripcion.getText().toString().trim() : "";

        if (TextUtils.isEmpty(desc)) {
            tilDescripcion.setError("Ingresa una descripción");
            return;
        }

        String fecha = new SimpleDateFormat("dd/MM/yyyy HH:mm",
                Locale.getDefault()).format(new Date());

        ReporteLugar reporte = new ReporteLugar(
                desc, fotoPath, "Pendiente", fecha, session.getUserId());

        if (db.addReporte(reporte)) {
            Toast.makeText(this, "Reporte guardado ✅", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Error al guardar", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) { finish(); return true; }
        return super.onOptionsItemSelected(item);
    }
}