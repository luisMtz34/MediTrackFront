package com.example.meditrack.models;

import android.content.Context;

import androidx.annotation.NonNull;

import com.auth0.android.jwt.JWT;
import com.example.meditrack.network.MedicineApi;

import java.io.IOException;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;


import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;
import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;


public class AuthInterceptor implements Interceptor {
    private final Context context;
    private final TokenManager tokenManager;

    public AuthInterceptor(Context context) {
        this.context = context;
        this.tokenManager = new TokenManager(context);
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        String accessToken = tokenManager.getAccessToken();

        // 🔹 Si el token ya expiró, lo refrescamos antes de enviar la petición
        if (accessToken != null && isTokenExpired(accessToken)) {
            String newToken = refreshAccessToken();
            if (newToken != null) {
                tokenManager.saveTokens(newToken, tokenManager.getRefreshToken());
                accessToken = newToken;
            } else {
                tokenManager.clear(); // refresh falló → cerrar sesión
            }
        }

        Request originalRequest = chain.request();
        Request.Builder builder = originalRequest.newBuilder();

        if (accessToken != null) {
            builder.header("Authorization", "Bearer " + accessToken);
        }

        Response response = chain.proceed(builder.build());

        // 🔹 Si el servidor devuelve 401, intentamos refrescar el token
        if (response.code() == 401) {
            response.close();
            String newToken = refreshAccessToken();

            if (newToken != null) {
                tokenManager.saveTokens(newToken, tokenManager.getRefreshToken());
                Request newRequest = originalRequest.newBuilder()
                        .header("Authorization", "Bearer " + newToken)
                        .build();
                return chain.proceed(newRequest);
            } else {
                tokenManager.clear();
            }
        }

        return response;
    }

    private boolean isTokenExpired(String token) {
        try {
            JWT jwt = new JWT(token);
            Date expiration = jwt.getExpiresAt();
            return expiration != null && expiration.before(new Date());
        } catch (Exception e) {
            return true;
        }
    }

    private String refreshAccessToken() {
        String refreshToken = tokenManager.getRefreshToken();
        if (refreshToken == null) return null;

        try {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl("http://192.168.1.113:8082/")
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            MedicineApi api = retrofit.create(MedicineApi.class);

            Map<String, String> body = new HashMap<>();
            body.put("refreshToken", refreshToken);

            Call<Map<String, String>> call = api.refreshToken(body);
            retrofit2.Response<Map<String, String>> response = call.execute();

            if (response.isSuccessful() && response.body() != null) {
                return response.body().get("accessToken");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return null;
    }
}
