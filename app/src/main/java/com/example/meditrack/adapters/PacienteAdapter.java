package com.example.meditrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meditrack.R;
import com.example.meditrack.dto.paciente.paciente.ResponsePacienteDto;

import java.util.List;

public class PacienteAdapter extends RecyclerView.Adapter<PacienteAdapter.PacienteViewHolder> {

    public interface OnPacienteClickListener {
        void onClick(ResponsePacienteDto paciente);
    }

    private List<ResponsePacienteDto> pacientes;
    private OnPacienteClickListener listener;

    public PacienteAdapter(List<ResponsePacienteDto> pacientes, OnPacienteClickListener listener) {
        this.pacientes = pacientes;
        this.listener = listener;
    }

    @NonNull
    @Override
    public PacienteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_paciente, parent, false);
        return new PacienteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PacienteViewHolder holder, int position) {
        ResponsePacienteDto paciente = pacientes.get(position);
        holder.tvNombre.setText(paciente.getName());
        holder.tvDetalles.setText("Número de teléfono: " + paciente.getphoneNumber());
        holder.itemView.setOnClickListener(v -> listener.onClick(paciente));
    }

    @Override
    public int getItemCount() {
        return pacientes.size();
    }

    static class PacienteViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvDetalles;

        public PacienteViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombrePaciente);
            tvDetalles = itemView.findViewById(R.id.tvDetallesPaciente);
        }
    }
}
