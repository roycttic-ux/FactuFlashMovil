package com.example.myapplication;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ProgressBar;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import android.view.Gravity;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiData;
import com.example.myapplication.network.ApiService;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DashboardActivity extends BaseActivity {

    private TextView tvWelcome, tvWelcomeSubtitle, tvCurrentMonth, tvMonthlyTotal;
    private TextView tvInvoiceCount, tvProductCount, tvLowStock, tvLowStockSummary, tvLowStockRatio;
    private ProgressBar pbLowStock;
    private ImageView btnLogout, btnRefresh;
    private LinearLayout cardInvoices, cardProducts, layoutSalesByCashier, containerSalesByCashier;
    private Button btnGoInvoices, btnGoProducts, btnGoCustomers;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        tvWelcome      = findViewById(R.id.tvWelcome);
        tvWelcomeSubtitle = findViewById(R.id.tvWelcomeSubtitle);
        tvCurrentMonth = findViewById(R.id.tvCurrentMonth);
        tvMonthlyTotal = findViewById(R.id.tvMonthlyTotal);
        tvInvoiceCount = findViewById(R.id.tvInvoiceCount);
        tvProductCount = findViewById(R.id.tvProductCount);
        tvLowStock     = findViewById(R.id.tvLowStock);
        tvLowStockSummary = findViewById(R.id.tvLowStockSummary);
        tvLowStockRatio = findViewById(R.id.tvLowStockRatio);
        pbLowStock = findViewById(R.id.pbLowStock);
        btnLogout      = findViewById(R.id.btnLogout);
        btnRefresh     = findViewById(R.id.btnRefresh);
        cardInvoices   = findViewById(R.id.cardInvoices);
        cardProducts   = findViewById(R.id.cardProducts);
        layoutSalesByCashier = findViewById(R.id.layoutSalesByCashier);
        containerSalesByCashier = findViewById(R.id.containerSalesByCashier);
        btnGoInvoices  = findViewById(R.id.btnGoInvoices);
        btnGoProducts  = findViewById(R.id.btnGoProducts);
        btnGoCustomers = findViewById(R.id.btnGoCustomers);

        SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
        String userName = prefs.getString("user_name", "Usuario");
        String token    = prefs.getString("token", "");

        tvWelcome.setText("Hola, " + userName);
        tvWelcomeSubtitle.setText("Este es el resumen de tu negocio.");
        java.util.Locale locale = new java.util.Locale("es", "AR");
        String month = new java.text.SimpleDateFormat("MMMM yyyy", locale).format(new java.util.Date());
        tvCurrentMonth.setText(month.toUpperCase(locale));

        // Navegación
        btnLogout.setOnClickListener(v -> logout());
        btnRefresh.setOnClickListener(v -> loadDashboardStats(token));

        cardInvoices.setOnClickListener(v -> goTo(InvoicesActivity.class));
        btnGoInvoices.setOnClickListener(v -> goTo(InvoicesActivity.class));

        cardProducts.setOnClickListener(v -> goTo(ProductsActivity.class));
        btnGoProducts.setOnClickListener(v -> goTo(ProductsActivity.class));

        btnGoCustomers.setOnClickListener(v -> goTo(CustomersActivity.class));

        loadDashboardStats(token);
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
                        tvLowStock.setText(String.valueOf(lowStock));
                        tvLowStock.setTextColor(getColor(lowStock == 0 ? R.color.secondary : R.color.warning));

                        int stockRatio = products == 0 ? 0 : Math.min(100, Math.round(lowStock * 100f / products));
                        tvLowStockRatio.setText(stockRatio + "% del catálogo");
                        pbLowStock.setProgress(stockRatio);
                        if (products == 0) {
                            tvLowStockSummary.setText("Cargá productos para empezar a controlar el stock.");
                        } else if (lowStock == 0) {
                            tvLowStockSummary.setText("Todo el stock está por encima del mínimo configurado.");
                        } else {
                            tvLowStockSummary.setText(lowStock + " de " + products + " productos necesitan revisión.");
                        }
                    }

                    JsonArray salesByCashier = data.has("sales_by_cashier") && data.get("sales_by_cashier").isJsonArray()
                            ? data.getAsJsonArray("sales_by_cashier") : null;
                    updateSalesByCashier(salesByCashier);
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

    private void updateSalesByCashier(JsonArray salesByCashier) {
        containerSalesByCashier.removeAllViews();
        if (salesByCashier == null || salesByCashier.size() < 2) {
            layoutSalesByCashier.setVisibility(View.GONE);
            return;
        }

        layoutSalesByCashier.setVisibility(View.VISIBLE);
        java.util.Locale locale = new java.util.Locale("es", "AR");
        for (int i = 0; i < salesByCashier.size(); i++) {
            JsonObject entry = salesByCashier.get(i).getAsJsonObject();
            JsonObject cashier = entry.has("cashier") && entry.get("cashier").isJsonObject()
                    ? entry.getAsJsonObject("cashier") : null;

            String registerName = ApiData.text(cashier, "cash_register_name", "").trim();
            String cashierName = ApiData.text(cashier, "name", "").trim();
            String title = !registerName.isEmpty() ? registerName
                    : (!cashierName.isEmpty() ? cashierName : "Caja sin asignar");
            String total = String.format(locale, "$ %,.2f", ApiData.number(entry, "total_sales"));
            int invoices = (int) ApiData.number(entry, "total_invoices");

            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.VERTICAL);
            row.setPadding(0, dp(12), 0, dp(12));

            LinearLayout heading = new LinearLayout(this);
            heading.setGravity(Gravity.CENTER_VERTICAL);
            heading.setOrientation(LinearLayout.HORIZONTAL);

            TextView name = new TextView(this);
            name.setLayoutParams(new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1));
            name.setMaxLines(1);
            name.setEllipsize(android.text.TextUtils.TruncateAt.END);
            name.setText(title);
            name.setTextColor(getColor(R.color.text_primary));
            name.setTextSize(14);

            TextView amount = new TextView(this);
            amount.setText(total);
            amount.setTextColor(getColor(R.color.secondary));
            amount.setTextSize(15);
            amount.setTypeface(null, android.graphics.Typeface.BOLD);

            heading.addView(name);
            heading.addView(amount);

            TextView detail = new TextView(this);
            detail.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            detail.setText(invoices + (invoices == 1 ? " factura registrada" : " facturas registradas"));
            detail.setTextColor(getColor(R.color.text_muted));
            detail.setTextSize(11);
            detail.setPadding(0, dp(3), 0, 0);

            row.addView(heading);
            row.addView(detail);
            containerSalesByCashier.addView(row);

            if (i < salesByCashier.size() - 1) {
                View divider = new View(this);
                divider.setBackgroundColor(android.graphics.Color.parseColor("#30FFFFFF"));
                containerSalesByCashier.addView(divider, new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
            }
        }
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density + 0.5f);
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
