package com.example.ecolim2.adapters;

import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecolim2.R;
import com.example.ecolim2.models.ReporteLugar;

import java.io.File;
import java.util.List;

public class ReporteAdapter extends RecyclerView.Adapter<ReporteAdapter.ViewHolder> {

    public interface OnReporteListener {
        void onToggleEstado(ReporteLugar reporte);
        void onDelete(ReporteLugar reporte);
    }

    private final List<ReporteLugar> list;
    private final OnReporteListener  listener;

    public ReporteAdapter(List<ReporteLugar> list, OnReporteListener listener) {
        this.list     = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_reporte, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        ReporteLugar r = list.get(position);

        h.tvDescripcion.setText(r.getDescripcion());
        h.tvFecha.setText(r.getFecha() != null ? r.getFecha() : "");
        h.tvEstado.setText(r.getEstadoIcon() + " " + r.getEstado());

        // Color del estado
        if ("Resuelto".equals(r.getEstado())) {
            h.tvEstado.setTextColor(0xFF2E7D32);
        } else {
            h.tvEstado.setTextColor(0xFFF57C00);
        }

        // Foto
        if (r.getFotoPath() != null && !r.getFotoPath().isEmpty()) {
            File f = new File(r.getFotoPath());
            if (f.exists()) {
                h.ivFoto.setImageURI(Uri.fromFile(f));
                h.ivFoto.setVisibility(View.VISIBLE);
            } else {
                h.ivFoto.setVisibility(View.GONE);
            }
        } else {
            h.ivFoto.setVisibility(View.GONE);
        }

        h.btnToggle.setOnClickListener(v -> listener.onToggleEstado(r));
        h.btnDelete.setOnClickListener(v -> listener.onDelete(r));
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView    tvDescripcion, tvFecha, tvEstado;
        ImageView   ivFoto;
        ImageButton btnToggle, btnDelete;

        ViewHolder(@NonNull View v) {
            super(v);
            tvDescripcion = v.findViewById(R.id.tvDescripcion);
            tvFecha       = v.findViewById(R.id.tvFechaReporte);
            tvEstado      = v.findViewById(R.id.tvEstado);
            ivFoto        = v.findViewById(R.id.ivFotoReporte);
            btnToggle     = v.findViewById(R.id.btnToggleEstado);
            btnDelete     = v.findViewById(R.id.btnDeleteReporte);
        }
    }
}