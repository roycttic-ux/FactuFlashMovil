package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiData;
import com.example.myapplication.network.ApiService;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends BaseActivity {

    private TextView tvWelcome, tvMonthlyTotal, tvInvoiceCount, tvProductCount, tvLowStock;
    private ImageView btnLogout;
    private LinearLayout cardInvoices, cardProducts;
    private Button btnGoInvoices, btnGoProducts, btnGoCustomers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvWelcome      = findViewById(R.id.tvWelcome);
        tvMonthlyTotal = findViewById(R.id.tvMonthlyTotal);
        tvInvoiceCount = findViewById(R.id.tvInvoiceCount);
        tvProductCount = findViewById(R.id.tvProductCount);
        tvLowStock     = findViewById(R.id.tvLowStock);
        btnLogout      = findViewById(R.id.btnLogout);
        cardInvoices   = findViewById(R.id.cardInvoices);
        cardProducts   = findViewById(R.id.cardProducts);
        btnGoInvoices  = findViewById(R.id.btnGoInvoices);
        btnGoProducts  = findViewById(R.id.btnGoProducts);
        btnGoCustomers = findViewById(R.id.btnGoCustomers);

        SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
        String userName = prefs.getString("user_name", "Usuario");
        String token    = prefs.getString("token", "");

        tvWelcome.setText("Hola, " + userName + " 👋");

        // Navegación
        btnLogout.setOnClickListener(v -> logout());

        cardInvoices.setOnClickListener(v -> goTo(InvoicesActivity.class));
        btnGoInvoices.setOnClickListener(v -> goTo(InvoicesActivity.class));

        cardProducts.setOnClickListener(v -> goTo(ProductsActivity.class));
        btnGoProducts.setOnClickListener(v -> goTo(ProductsActivity.class));

        btnGoCustomers.setOnClickListener(v -> goTo(CustomersActivity.class));

        loadDashboardStats(token);
        android.widget.Button refresh = new android.widget.Button(this);
        refresh.setText("Actualizar datos");
        refresh.setOnClickListener(v -> loadDashboardStats(token));
        ((android.widget.LinearLayout)((android.view.ViewGroup)findViewById(android.R.id.content)).getChildAt(0)).addView(refresh, 1);
    }

    private void goTo(Class<?> target) {
        startActivity(new Intent(DashboardActivity.this, target));
    }

    private void loadDashboardStats(String token) {
        ApiService apiService = ApiClient.getClient().create(ApiService.class);
        Call<JsonObject> call = track(apiService.getDashboardStats("Bearer " + token));

        call.enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isFinishing() || isDestroyed()) return;
                if (response.isSuccessful() && response.body() != null) {
                    JsonObject data  = response.body();
                    JsonObject stats = data.getAsJsonObject("stats");

                    if (stats != null) {
                        double total    = ApiData.number(stats, "monthly_total");
                        int invoices    = (int) ApiData.number(stats, "invoice_count");
                        int products    = (int) ApiData.number(stats, "product_count");
                        int lowStock    = (int) ApiData.number(stats, "low_stock_count");

                        tvMonthlyTotal.setText(String.format(new java.util.Locale("es", "AR"), "$ %,.2f", total));
                        tvInvoiceCount.setText(String.valueOf(invoices));
                        tvProductCount.setText(String.valueOf(products));
                        tvLowStock.setText(lowStock + " productos");
                    }
                } else if (response.code() == 401) {
                    Toast.makeText(DashboardActivity.this, "Sesión expirada", Toast.LENGTH_SHORT).show();
                    expireSession();
                } else {
                    Toast.makeText(DashboardActivity.this, ApiData.error(response), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (call.isCanceled() || isFinishing() || isDestroyed()) return;
                Toast.makeText(DashboardActivity.this, "Sin conexión: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void logout() {
        String token = getSharedPreferences("factuflash_prefs", MODE_PRIVATE).getString("token", "");
        btnLogout.setEnabled(false);
        track(ApiClient.getClient().create(ApiService.class).logout("Bearer " + token))
            .enqueue(new Callback<JsonObject>() {
                public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                    if (isFinishing() || isDestroyed()) return;
                    if (response.isSuccessful() || response.code() == 401) expireSession();
                    else { btnLogout.setEnabled(true); Toast.makeText(DashboardActivity.this, ApiData.error(response), Toast.LENGTH_LONG).show(); }
                }
                public void onFailure(Call<JsonObject> call, Throwable error) {
                    if (call.isCanceled() || isFinishing() || isDestroyed()) return;
                    btnLogout.setEnabled(true);
                    Toast.makeText(DashboardActivity.this, "No se pudo cerrar la sesión en el servidor. Reintenta con conexión.", Toast.LENGTH_LONG).show();
                }
            });
    }
}
