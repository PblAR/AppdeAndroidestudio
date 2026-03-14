package com.example.ecolim2.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ecolim2.R;
import com.example.ecolim2.models.Residuo;

import java.util.List;

public class ResiduoAdapter extends RecyclerView.Adapter<ResiduoAdapter.ViewHolder> {

    public interface OnResiduoListener {
        void onEdit(Residuo residuo);
        void onDelete(Residuo residuo);
    }

    private final List<Residuo> list;
    private final OnResiduoListener listener;

    public ResiduoAdapter(List<Residuo> list, OnResiduoListener listener) {
        this.list     = list;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_residuo, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Residuo r = list.get(position);
        holder.tvIcon.setText(r.getCategoryIcon());
        holder.tvName.setText(r.getName());
        holder.tvCategory.setText(r.getCategory());
        holder.tvDate.setText(r.getDate() != null ? r.getDate() : "");
        holder.tvQty.setText(String.format("%.1f kg", r.getQuantity()));
        holder.btnEdit.setOnClickListener(v -> listener.onEdit(r));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(r));
    }

    @Override
    public int getItemCount() { return list.size(); }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView    tvIcon, tvName, tvCategory, tvDate, tvQty;
        ImageButton btnEdit, btnDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvIcon     = itemView.findViewById(R.id.tvCategoryIcon);
            tvName     = itemView.findViewById(R.id.tvResiduoName);
            tvCategory = itemView.findViewById(R.id.tvResiduoCategory);
            tvDate     = itemView.findViewById(R.id.tvResiduoDate);
            tvQty      = itemView.findViewById(R.id.tvResiduoQty);
            btnEdit    = itemView.findViewById(R.id.btnEdit);
            btnDelete  = itemView.findViewById(R.id.btnDelete);
        }
    }
}