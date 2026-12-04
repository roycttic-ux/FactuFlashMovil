package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplication.network.ApiClient;
import com.example.myapplication.network.ApiData;
import com.example.myapplication.network.ApiService;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CustomersActivity extends BaseActivity {

    private ProgressBar progressBar;
    private TextView tvEmpty;
    private LinearLayout containerList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_customers);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        containerList = findViewById(R.id.containerList);

        SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
        String token = prefs.getString("token", "");

        tvEmpty.setOnClickListener(v -> loadCustomers(token));
        loadCustomers(token);
    }

    private void loadCustomers(String token) {
        progressBar.setVisibility(View.VISIBLE);
        containerList.removeAllViews();
        tvEmpty.setVisibility(View.GONE);

        ApiService api = ApiClient.getClient().create(ApiService.class);
        track(api.getCustomers("Bearer " + token, 1)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    JsonObject body = response.body();
                    JsonArray data;
                    try { data = ApiData.list(body, "recipients"); }
                    catch (IllegalArgumentException e) { tvEmpty.setText(e.getMessage()); tvEmpty.setVisibility(View.VISIBLE); return; }

                    if (data == null || data.size() == 0) {
                        tvEmpty.setText("No hay registros. Toca para actualizar.");
                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvEmpty.setVisibility(View.GONE);

                    for (int i = 0; i < data.size(); i++) {
                        JsonObject cust = data.get(i).getAsJsonObject();
                        View card = buildCustomerCard(cust);
                        containerList.addView(card);
                    }
                } else if (response.code() == 401) {
                    Toast.makeText(CustomersActivity.this, "Sesión expirada", Toast.LENGTH_SHORT).show();
                    expireSession();
                } else {
                    tvEmpty.setText(ApiData.error(response) + "\nToca para reintentar.");
                    tvEmpty.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onFailure(Call<JsonObject> call, Throwable t) {
                if (call.isCanceled() || isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);
                tvEmpty.setText("Sin conexión. Toca para reintentar.");
                tvEmpty.setVisibility(View.VISIBLE);
                Toast.makeText(CustomersActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private View buildCustomerCard(JsonObject cust) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);

        int bg = getResources().getIdentifier("bg_card", "drawable", getPackageName());
        card.setBackgroundResource(bg);

        int dp16 = (int)(16 * getResources().getDisplayMetrics().density);
        int dp12 = (int)(12 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(0, 0, 0, dp12);
        card.setLayoutParams(params);
        card.setPadding(dp16, dp16, dp16, dp16);

        // Nombre
        String name = ApiData.text(cust, "name", "Sin nombre");
        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextColor(0xFFe2e8f0);
        tvName.setTextSize(16);
        tvName.setPaintFlags(tvName.getPaintFlags() | android.graphics.Paint.FAKE_BOLD_TEXT_FLAG);

        // Email
        String email = cust.has("email") && !cust.get("email").isJsonNull()
                ? cust.get("email").getAsString() : "";
        if (!email.isEmpty()) {
            TextView tvEmail = new TextView(this);
            tvEmail.setText(email);
            tvEmail.setTextColor(0xFF7c8aaa);
            tvEmail.setTextSize(13);
            card.addView(tvName);
            card.addView(tvEmail);
        } else {
            card.addView(tvName);
        }

        // CUIT / DNI
        String taxId = cust.has("document_id") && !cust.get("document_id").isJsonNull()
                ? cust.get("document_id").getAsString() : "";
        if (!taxId.isEmpty()) {
            TextView tvTaxId = new TextView(this);
            tvTaxId.setText("CUIT/DNI: " + taxId);
            tvTaxId.setTextColor(0xFF1fede8);
            tvTaxId.setTextSize(12);
            card.addView(tvTaxId);
        }

        // Teléfono
        String phone = cust.has("phone") && !cust.get("phone").isJsonNull()
                ? cust.get("phone").getAsString() : "";
        if (!phone.isEmpty()) {
            TextView tvPhone = new TextView(this);
            tvPhone.setText("📞 " + phone);
            tvPhone.setTextColor(0xFF7c8aaa);
            tvPhone.setTextSize(12);
            card.addView(tvPhone);
        }

        return card;
    }
}
