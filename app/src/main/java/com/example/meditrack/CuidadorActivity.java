package com.example.meditrack;

import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.meditrack.dto.paciente.paciente.ResponsePacienteDto;
import com.example.meditrack.models.TokenManager;
import com.example.meditrack.network.MedicineApi;
import com.example.meditrack.network.RetrofitCliente;
import com.google.android.material.textfield.TextInputEditText;

import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CuidadorActivity extends AppCompatActivity {

    private TextView tvCuidadorActual;
    private TextInputEditText inputCodigo;
    private MedicineApi api;
    private String token;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cuidador);

        tvCuidadorActual = findViewById(R.id.tvCuidadorActual);
        inputCodigo = findViewById(R.id.inputCodigoCuidador);
        Button btnVincular = findViewById(R.id.btnVincular);
        Button btnCambiar = findViewById(R.id.btnCambiarCuidador);
        Button btnDesvincular = findViewById(R.id.btnDesvincular);

        api = RetrofitCliente.getClient(this).create(MedicineApi.class);

        TokenManager tm = new TokenManager(this);
        token = "Bearer " + tm.getAccessToken();

        cargarDatos();

        btnVincular.setOnClickListener(v -> vincular());
        btnCambiar.setOnClickListener(v -> vincular()); // misma lógica
        btnDesvincular.setOnClickListener(v -> desvincular());
    }

    private void cargarDatos() {
        api.obtenerMisDatos(token).enqueue(new Callback<ResponsePacienteDto>() {
            @Override
            public void onResponse(Call<ResponsePacienteDto> call, Response<ResponsePacienteDto> response) {
                if (!response.isSuccessful()) return;

                ResponsePacienteDto dto = response.body();
                if (dto.getCuidadorName() != null) {
                    tvCuidadorActual.setText("Cuidador actual: " + dto.getCuidadorName());
                } else {
                    tvCuidadorActual.setText("Sin cuidador vinculado");
                }
            }

            @Override
            public void onFailure(Call<ResponsePacienteDto> call, Throwable t) {
                Toast.makeText(CuidadorActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void vincular() {
        String codigo = inputCodigo.getText().toString().trim();
        if (codigo.isEmpty()) {
            Toast.makeText(this, "Ingresa un código", Toast.LENGTH_SHORT).show();
            return;
        }

        api.vincularCuidador(codigo, token).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(CuidadorActivity.this, "Vinculado correctamente", Toast.LENGTH_SHORT).show();
                    cargarDatos();
                } else {
                    Toast.makeText(CuidadorActivity.this, "Código incorrecto", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(CuidadorActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void desvincular() {
        api.desvincularCuidador(token).enqueue(new Callback<Map<String, String>>() {
            @Override
            public void onResponse(Call<Map<String, String>> call, Response<Map<String, String>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Toast.makeText(CuidadorActivity.this, response.body().get("mensaje"), Toast.LENGTH_SHORT).show();
                    cargarDatos();
                } else {
                    Toast.makeText(CuidadorActivity.this, "Error al desvincular", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Map<String, String>> call, Throwable t) {
                Toast.makeText(CuidadorActivity.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }


}
