package com.example.meditrack;

import android.content.DialogInterface;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetalleMedicinaActivity extends AppCompatActivity {

    private Long id;
    private MedicineApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detalle_medicina);

        TextView tvNombre = findViewById(R.id.tvNombre);
        TextView tvForma = findViewById(R.id.tvForma);
        TextView tvFecha = findViewById(R.id.tvFecha);

        Button btnEditar = findViewById(R.id.btnEditar);
        Button btnEliminar = findViewById(R.id.btnEliminar);

        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        // Recibir datos
        id = getIntent().getLongExtra("id", -1);
        String nombre = getIntent().getStringExtra("nombre");
        String forma = getIntent().getStringExtra("forma");
        long fechaMillis = getIntent().getLongExtra("fecha", 0);

        Date fechaExp = new Date(fechaMillis);

        // Mostrar datos
        tvNombre.setText("Nombre: " + nombre);
        tvForma.setText("Forma: " + forma);

        String fechaFormateada =
                new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        .format(fechaExp);

        tvFecha.setText("Expira: " + fechaFormateada);

        // EDITAR 🔥
        btnEditar.setOnClickListener(v -> {
            Intent intent = new Intent(DetalleMedicinaActivity.this, EditarMedicinaActivity.class);
            intent.putExtra("id", id);
            intent.putExtra("nombre", nombre);
            intent.putExtra("forma", forma);
            intent.putExtra("fecha", fechaMillis);
            startActivity(intent);
        });

        // ELIMINAR 🔥
        btnEliminar.setOnClickListener(v -> confirmarEliminacion());
    }

    private void confirmarEliminacion() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar medicina")
                .setMessage("¿Estás seguro? Esta acción no se puede deshacer.")
                .setPositiveButton("Eliminar", (dialog, which) -> eliminarMedicina())
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void eliminarMedicina() {
        api.eliminarMedicina(id).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(DetalleMedicinaActivity.this, "Medicina eliminada", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(DetalleMedicinaActivity.this, "Error al eliminar: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Toast.makeText(DetalleMedicinaActivity.this, "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
