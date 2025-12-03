package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.meditrack.adapters.MedicinasAdapter;
import com.example.meditrack.dto.paciente.medicina.ResponseMedicinaDto;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;


public class MisMedicinasActivity extends AppCompatActivity {

    private FloatingActionButton btnAddMed;
    private RecyclerView recyclerMedicinas;
    private MedicinasAdapter adapter;
    private MedicineApi api;

    @Override
    protected void onResume() {
        super.onResume();
        cargarMedicinas();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicines);

        btnAddMed = findViewById(R.id.btnAgregarMedicina);
        recyclerMedicinas = findViewById(R.id.recyclerMedicinas);

        recyclerMedicinas.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MedicinasAdapter(new ArrayList<>(), medicinaSeleccionada -> {
            Intent intent = new Intent(MisMedicinasActivity.this, DetalleMedicinaActivity.class);

            // Pasamos datos
            intent.putExtra("id", medicinaSeleccionada.getId());
            intent.putExtra("nombre", medicinaSeleccionada.getNombre());
            intent.putExtra("forma", medicinaSeleccionada.getDosageForm());
            intent.putExtra("fecha", medicinaSeleccionada.getExpirationDate().getTime());

            startActivity(intent);
        });
        recyclerMedicinas.setAdapter(adapter);

        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        btnAddMed.setOnClickListener(v -> {
            Intent intent = new Intent(MisMedicinasActivity.this, RegistrarMedicinaActivity.class);
            startActivity(intent);
        });

        cargarMedicinas();
    }

    private void cargarMedicinas() {
        api.obtenerMisMedicinas().enqueue(new Callback<List<ResponseMedicinaDto>>() {
            @Override
            public void onResponse(Call<List<ResponseMedicinaDto>> call, Response<List<ResponseMedicinaDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    adapter.setMedicinas(response.body());
                } else {
                    Toast.makeText(MisMedicinasActivity.this, "Error al cargar medicinas: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ResponseMedicinaDto>> call, Throwable t) {
                Toast.makeText(MisMedicinasActivity.this, "Fallo de conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
