package com.example.meditrack;


import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

import com.auth0.android.jwt.JWT;
import com.example.meditrack.models.TokenManager;

import java.util.Date;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        TokenManager tokenManager = new TokenManager(this);
        String accessToken = tokenManager.getAccessToken();

        if (accessToken != null) {
            try {
                JWT jwt = new JWT(accessToken);

                Date expiration = jwt.getExpiresAt();
                if (expiration != null && expiration.after(new Date())) {
                    String nombre = jwt.getClaim("name").asString();
                    String rol = jwt.getClaim("rol").asString();

                    Intent intent;
                    if ("CUIDADOR".equalsIgnoreCase(rol)) {
                        intent = new Intent(this, HomeCuidadorActivity.class);
                    } else {
                        intent = new Intent(this, HomeActivity.class);
                    }

                    intent.putExtra("nombreUsuario", nombre);
                    intent.putExtra("rolUsuario", rol);
                    startActivity(intent);
                    finish();
                    return;
                }

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        setContentView(R.layout.activity_main);

        Button btnContinuar = findViewById(R.id.btnContinuar);

        btnContinuar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
        });


    }

}
