package com.example.meditrack.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meditrack.R;
import com.example.meditrack.models.Servicio;

import java.util.List;

public class ServicioAdapter extends RecyclerView.Adapter<ServicioAdapter.ViewHolder> {
    private Context context;
    private List<Servicio> listaServicios;
    private OnItemClickListener listener;

    // Constructor con listener
    public ServicioAdapter(Context context, List<Servicio> listaServicios, OnItemClickListener listener) {
        this.context = context;
        this.listaServicios = listaServicios;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context).inflate(R.layout.item_servicio, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Servicio servicio = listaServicios.get(position);
        holder.bind(servicio, listener);
    }

    @Override
    public int getItemCount() {
        return listaServicios.size();
    }

    public interface OnItemClickListener {
        void onItemClick(Servicio servicio);
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView nombre;
        ImageView icono;
        View fondo;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            nombre = itemView.findViewById(R.id.tvTitulo);
            icono = itemView.findViewById(R.id.imgIcono);
            fondo = itemView;
        }

        public void bind(final Servicio servicio, final OnItemClickListener listener) {
            nombre.setText(servicio.getNombre());
            icono.setImageResource(servicio.getIcono());
            fondo.setBackgroundColor(servicio.getColor());

            itemView.setOnClickListener(v -> listener.onItemClick(servicio));
        }
    }
}
