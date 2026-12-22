package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.Patterns;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiData;
import com.example.myapplication.network.ApiService;
import com.example.myapplication.network.AuthResponse;
import com.example.myapplication.network.RegisterRequest;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class RegisterActivity extends BaseActivity {
    private EditText etName, etEmail, etPassword, etPasswordConfirm;
    private EditText etMonthlyInvoices, etRegisters;
    private Button btnRegisterSubmit;
    private CheckBox cbAcceptTerms;
    private static final String TERMS_URL = "https://factuflash.com.ar/app/#/terminos";

    @Override
    protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_register);

        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etPasswordConfirm = findViewById(R.id.etPasswordConfirm);
        etMonthlyInvoices = findViewById(R.id.etMonthlyInvoices);
        etRegisters = findViewById(R.id.etRegisters);
        btnRegisterSubmit = findViewById(R.id.btnRegisterSubmit);
        cbAcceptTerms = findViewById(R.id.cbAcceptTerms);

        btnRegisterSubmit.setOnClickListener(v -> validateAndRegister());
        findViewById(R.id.tvReadTerms).setOnClickListener(v -> {
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(TERMS_URL)));
            } catch (android.content.ActivityNotFoundException exception) {
                Toast.makeText(this, "No encontramos una aplicación para abrir los términos.", Toast.LENGTH_LONG).show();
            }
        });
        findViewById(R.id.btnBackLogin).setOnClickListener(v -> finish());
    }

    private void validateAndRegister() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String passwordConfirm = etPasswordConfirm.getText().toString();

        if (name.isEmpty() || name.length() > 100) {
            etName.setError(name.isEmpty() ? "Ingresá tu nombre completo." : "Usá hasta 100 caracteres.");
            etName.requestFocus();
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            etEmail.setError("Ingresá un correo válido.");
            etEmail.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("La contraseña debe tener al menos 6 caracteres.");
            etPassword.requestFocus();
            return;
        }
        if (!password.equals(passwordConfirm)) {
            etPasswordConfirm.setError("Las contraseñas no coinciden.");
            etPasswordConfirm.requestFocus();
            return;
        }
        if (!cbAcceptTerms.isChecked()) {
            cbAcceptTerms.setError("Aceptá los términos para crear la cuenta.");
            cbAcceptTerms.requestFocus();
            return;
        }

        Integer monthlyInvoices = readInteger(etMonthlyInvoices, "Indicá las facturas mensuales.");
        if (monthlyInvoices == null || monthlyInvoices < 0) return;
        Integer registers = readInteger(etRegisters, "Indicá al menos una caja.");
        if (registers == null || registers < 1) return;

        if (monthlyInvoices > 1000 || registers > 3) {
            openPersonalizedPlanContact(monthlyInvoices, registers);
            return;
        }

        setSubmitting(true, "Verificando seguridad...");
        TurnstileDialog.show(this, "crear la cuenta", new TurnstileDialog.Callback() {
            @Override
            public void onToken(String token) {
                submitRegistration(name, email, password, passwordConfirm, monthlyInvoices, registers, token);
            }

            @Override
            public void onCancelled() {
                if (!isFinishing() && !isDestroyed()) setSubmitting(false, "Crear cuenta gratis");
            }
        });
    }

    private Integer readInteger(EditText field, String errorMessage) {
        String value = field.getText().toString().trim();
        try {
            if (value.isEmpty()) throw new NumberFormatException();
            return Integer.parseInt(value);
        } catch (NumberFormatException exception) {
            field.setError(errorMessage);
            field.requestFocus();
            return null;
        }
    }

    private void openPersonalizedPlanContact(int monthlyInvoices, int registers) {
        String message = "Hola, quiero consultar por una solución personalizada de FactuFlash. Estimo "
                + monthlyInvoices + " facturas por mes y " + registers + " cajas simultáneas.";
        String url = "https://wa.me/5492954326436?text=" + Uri.encode(message);
        new android.app.AlertDialog.Builder(this)
                .setTitle("Consultá por un plan personalizado")
                .setMessage("El registro estándar contempla hasta 1.000 facturas mensuales y 3 cajas simultáneas. Escribinos y revisamos tu caso.")
                .setNegativeButton("Volver", null)
                .setPositiveButton("Consultar por WhatsApp", (dialog, which) -> {
                    try {
                        startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
                    } catch (android.content.ActivityNotFoundException exception) {
                        Toast.makeText(this, "No encontramos una aplicación para abrir WhatsApp.", Toast.LENGTH_LONG).show();
                    }
                })
                .show();
    }

    private void submitRegistration(String name, String email, String password, String passwordConfirm,
                                    int monthlyInvoices, int registers, String captchaToken) {
        setSubmitting(true, "Creando cuenta...");
        ApiService api = ApiClient.getClient().create(ApiService.class);
        Call<AuthResponse> call = track(api.register(new RegisterRequest(
                name, email, password, passwordConfirm, captchaToken, monthlyInvoices, registers, true)));

        call.enqueue(new Callback<AuthResponse>() {
            @Override
            public void onResponse(Call<AuthResponse> call, Response<AuthResponse> response) {
                if (isFinishing() || isDestroyed()) return;
                setSubmitting(false, "Crear cuenta gratis");

                if (response.isSuccessful() && response.body() != null && response.body().isValid()) {
                    AuthResponse auth = response.body();
                    getSharedPreferences("factuflash_prefs", MODE_PRIVATE).edit()
                            .putString("token", auth.getToken())
                            .putString("user_name", auth.getUser().getName())
                            .putString("user_email", auth.getUser().getEmail())
                            .putString("user_role", auth.getUser().getRole())
                            .apply();

                    Toast.makeText(RegisterActivity.this, "Cuenta creada. Ya podés usar FactuFlash.", Toast.LENGTH_SHORT).show();
                    Intent dashboard = new Intent(RegisterActivity.this, DashboardActivity.class)
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(dashboard);
                    finish();
                    return;
                }

                Toast.makeText(RegisterActivity.this, ApiData.error(response), Toast.LENGTH_LONG).show();
            }

            @Override
            public void onFailure(Call<AuthResponse> call, Throwable error) {
                if (call.isCanceled() || isFinishing() || isDestroyed()) return;
                setSubmitting(false, "Crear cuenta gratis");
                Toast.makeText(RegisterActivity.this,
                        "No pudimos conectar con FactuFlash. Revisá tu conexión e intentá de nuevo.",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setSubmitting(boolean submitting, String label) {
        btnRegisterSubmit.setEnabled(!submitting);
        btnRegisterSubmit.setText(label);
    }
}
