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
import com.google.gson.JsonObject;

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

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        btnLogin.setOnClickListener(v -> login());

        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RegisterActivity.class)));

        // También se valida el rol en sesiones existentes, incluidas las creadas
        // con versiones anteriores de la app que todavía no guardaban el rol localmente.
        SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
        String token = prefs.getString("token", "").trim();
        if (!token.isEmpty()) {
            String savedRole = prefs.getString("user_role", "").trim();
            if ("cashier".equalsIgnoreCase(savedRole)) {
                clearLocalSession();
                revokeToken(token);
                showCashierAccessMessage();
            } else {
                verifyExistingSession(token);
            }
        }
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
                    AuthResponse.User user = authResponse.getUser();
                    String role = user.getRole();
                    if (!isAllowedMobileRole(role)) {
                        revokeToken(authResponse.getToken());
                        if ("cashier".equalsIgnoreCase(role)) {
                            showCashierAccessMessage();
                        } else {
                            showUnknownRoleMessage();
                        }
                        return;
                    }

                    SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
                    prefs.edit()
                            .putString("token", authResponse.getToken())
                            .putString("user_name", user.getName())
                            .putString("user_email", user.getEmail())
                            .putString("user_role", role)
                            .apply();

                    openDashboard();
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

    private void verifyExistingSession(String token) {
        setLoginChecking(true);
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        Call<JsonObject> call = track(apiService.getMe("Bearer " + token));
        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isFinishing() || isDestroyed()) return;
                setLoginChecking(false);

                JsonObject body = response.body();
                JsonObject user = body != null && body.has("user") && body.get("user").isJsonObject()
                        ? body.getAsJsonObject("user") : null;
                String role = user != null && user.has("role") && !user.get("role").isJsonNull()
                        ? user.get("role").getAsString() : "";

                if (response.isSuccessful() && isAllowedMobileRole(role)) {
                    SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
                    SharedPreferences.Editor edit = prefs.edit().putString("user_role", role);
                    if (user.has("name") && !user.get("name").isJsonNull()) {
                        edit.putString("user_name", user.get("name").getAsString());
                    }
                    if (user.has("email") && !user.get("email").isJsonNull()) {
                        edit.putString("user_email", user.get("email").getAsString());
                    }
                    edit.apply();
                    openDashboard();
                } else if (response.isSuccessful() && "cashier".equalsIgnoreCase(role)) {
                    clearLocalSession();
                    revokeToken(token);
                    showCashierAccessMessage();
                } else if (response.code() == 401) {
                    clearLocalSession();
                } else {
                    clearLocalSession();
                    showUnknownRoleMessage();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable error) {
                if (call.isCanceled() || isFinishing() || isDestroyed()) return;
                setLoginChecking(false);
                Toast.makeText(LoginActivity.this,
                        "Conectate a internet para verificar el tipo de cuenta.", Toast.LENGTH_LONG).show();
            }
        });
    }

    private boolean isAllowedMobileRole(String role) {
        return "owner".equalsIgnoreCase(role) || "admin".equalsIgnoreCase(role);
    }

    private void openDashboard() {
        startActivity(new Intent(LoginActivity.this, DashboardActivity.class));
        finish();
    }

    private void setLoginChecking(boolean checking) {
        btnLogin.setEnabled(!checking);
        btnLogin.setText(checking ? "Verificando cuenta..." : "Iniciar sesión");
        etEmail.setEnabled(!checking);
        etPassword.setEnabled(!checking);
    }

    private void clearLocalSession() {
        getSharedPreferences("factuflash_prefs", MODE_PRIVATE).edit().clear().apply();
    }

    private void revokeToken(String token) {
        if (token == null || token.trim().isEmpty()) return;
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        apiService.logout("Bearer " + token).enqueue(new Callback<JsonObject>() {
            @Override public void onResponse(Call<JsonObject> call, Response<JsonObject> response) { }
            @Override public void onFailure(Call<JsonObject> call, Throwable error) { }
        });
    }

    private void showCashierAccessMessage() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("Acceso móvil no disponible")
                .setMessage("Esta aplicación móvil no está habilitada para cuentas de cajero. Iniciá sesión con una cuenta titular o administradora. Para operar la caja, usá FactuFlash Web.")
                .setPositiveButton("Entendido", null)
                .show();
    }

    private void showUnknownRoleMessage() {
        new android.app.AlertDialog.Builder(this)
                .setTitle("No pudimos verificar la cuenta")
                .setMessage("La aplicación móvil está disponible para cuentas titulares y administradoras. Iniciá sesión nuevamente o contactá al titular de la cuenta.")
                .setPositiveButton("Entendido", null)
                .show();
    }
}
