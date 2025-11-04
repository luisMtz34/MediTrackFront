package com.example.meditrack;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.auth0.android.jwt.JWT;
import com.example.meditrack.adapters.PacienteAdapter;
import com.example.meditrack.models.ResponsePacienteDto;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeCuidadorActivity extends AppCompatActivity {

    private RecyclerView recyclerPacientes;
    private PacienteAdapter adapter;
    private TextView tvBienvenidoCuidador;
    private FloatingActionButton btnAgregarPaciente;
    private MedicineApi api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home_cuidador);

        // Configurar Toolbar
        Toolbar toolbar = findViewById(R.id.toolbarHomeCuidador);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        // Inicializar vistas
        tvBienvenidoCuidador = findViewById(R.id.tvBienvenidoCuidador);
        recyclerPacientes = findViewById(R.id.recyclerPacientes);
        btnAgregarPaciente = findViewById(R.id.btnAgregarPaciente);
        recyclerPacientes.setLayoutManager(new LinearLayoutManager(this));

        // Inicializar API y token
        api = RetrofitCliente.getClient(this).create(MedicineApi.class);
        TokenManager tokenManager = new TokenManager(this);
        String accessToken = tokenManager.getAccessToken();

        // Mostrar nombre del cuidador desde el token
        if (accessToken != null) {
            JWT jwt = new JWT(accessToken);
            String name = jwt.getClaim("name").asString();
            if (name != null) {
                tvBienvenidoCuidador.setText("Bienvenido, " + name.split(" ")[0]);
            }
        }

        // Cargar pacientes
        cargarPacientes(accessToken);

        // Acción del botón para agregar paciente
        btnAgregarPaciente.setOnClickListener(v -> {
            startActivity(new Intent(this, RegisterPatientActivity.class));
        });
    }

    private void cargarPacientes(String token) {
        api.obtenerPacientesDelCuidador("Bearer " + token).enqueue(new Callback<List<ResponsePacienteDto>>() {
            @Override
            public void onResponse(Call<List<ResponsePacienteDto>> call, Response<List<ResponsePacienteDto>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ResponsePacienteDto> pacientes = response.body();
                    adapter = new PacienteAdapter(pacientes, paciente -> {
                        // Aquí abrir DetallePacienteActivity si quieres
                    });
                    recyclerPacientes.setAdapter(adapter);
                } else {
                    Toast.makeText(HomeCuidadorActivity.this, "No se pudieron cargar los pacientes", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<List<ResponsePacienteDto>> call, Throwable t) {
                Toast.makeText(HomeCuidadorActivity.this, "Error de conexión: " + t.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }


    // Menú superior (3 puntos)
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_home, menu);
        return true;
    }

    // Cerrar sesión
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            TokenManager tokenManager = new TokenManager(this);
            tokenManager.clear();
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
