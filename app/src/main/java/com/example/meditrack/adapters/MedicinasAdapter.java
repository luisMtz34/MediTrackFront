package com.example.meditrack.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meditrack.R;
import com.example.meditrack.dto.paciente.medicina.ResponseMedicinaDto;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class MedicinasAdapter extends RecyclerView.Adapter<MedicinasAdapter.MedicinaViewHolder> {

    private List<ResponseMedicinaDto> medicinas;
    private OnMedicinaClickListener listener;

    // 🔥 Interface para manejar clics
    public interface OnMedicinaClickListener {
        void onMedicinaClick(ResponseMedicinaDto medicina);
    }

    // Constructor actualizado para aceptar el listener
    public MedicinasAdapter(List<ResponseMedicinaDto> medicinas, OnMedicinaClickListener listener) {
        this.medicinas = medicinas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public MedicinaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_medicina, parent, false);
        return new MedicinaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedicinaViewHolder holder, int position) {
        ResponseMedicinaDto med = medicinas.get(position);

        holder.tvNombre.setText(med.getNombre());
        holder.tvForma.setText(med.getDosageForm());
        holder.tvFecha.setText(new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                .format(med.getExpirationDate()));

        // 🔥 Evento de clic
        holder.itemView.setOnClickListener(v -> listener.onMedicinaClick(med));
    }

    @Override
    public int getItemCount() {
        return medicinas.size();
    }

    public static class MedicinaViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvForma, tvFecha;

        public MedicinaViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombreMedicina);
            tvForma = itemView.findViewById(R.id.tvFormaDosificacion);
            tvFecha = itemView.findViewById(R.id.tvFechaExpiracion);
        }
    }

    public void setMedicinas(List<ResponseMedicinaDto> medicinas) {
        this.medicinas = medicinas;
        notifyDataSetChanged();
    }
}
