package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiData;
import com.example.myapplication.network.ApiService;
import com.example.myapplication.network.AuthResponse;
import com.example.myapplication.network.LoginRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class LoginActivity extends BaseActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin, btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Si ya hay token, ir al panel directamente.
        SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
        if (!prefs.getString("token", "").trim().isEmpty()) {
            startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
            finish();
            return;
        }

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> login());

        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));
    }

    private void login() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (email.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Por favor completá todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        btnLogin.setEnabled(false);
        btnLogin.setText("Verificando...");
        TurnstileDialog.show(this, new TurnstileDialog.Callback() {
            @Override
            public void onToken(String token) {
                submitLogin(email, password, token);
            }

            @Override
            public void onCancelled() {
                if (isFinishing() || isDestroyed()) return;
                btnLogin.setEnabled(true);
                btnLogin.setText("Iniciar sesión");
            }
        });
    }

    private void submitLogin(String email, String password, String captchaToken) {
        btnLogin.setText("Iniciando...");
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        Call<AuthResponse> call = track(apiService.login(new LoginRequest(email, password, captchaToken)));

        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                btnLogin.setEnabled(true);
                btnLogin.setText("Iniciar sesión");

                if (response.isSuccessful() && response.body() != null && response.body().isValid()) {
                    AuthResponse authResponse = response.body();
                    SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
                    prefs.edit()
                            .putString("token", authResponse.getToken())
                            .putString("user_name", authResponse.getUser().getName())
                            .apply();

                    Toast.makeText(LoginActivity.this,
                            "¡Bienvenido " + authResponse.getUser().getName() + "!",
                            Toast.LENGTH_SHORT).show();
                    startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
                    finish();
                } else {
                    Toast.makeText(LoginActivity.this, ApiData.error(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable error) {
                if (call.isCanceled() || isFinishing() || isDestroyed()) return;
                btnLogin.setEnabled(true);
                btnLogin.setText("Iniciar sesión");
                Toast.makeText(LoginActivity.this, "Error de red: " + error.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
