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

import java.text.NumberFormat;
import java.util.Locale;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ProductsActivity extends BaseActivity {

    private ProgressBar progressBar;
    private TextView tvEmpty;
    private LinearLayout containerList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_products);

        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        containerList = findViewById(R.id.containerList);

        SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
        String token = prefs.getString("token", "");

        tvEmpty.setOnClickListener(v -> loadProducts(token));
        loadProducts(token);
    }

    private void loadProducts(String token) {
        progressBar.setVisibility(View.VISIBLE);
        containerList.removeAllViews();
        tvEmpty.setVisibility(View.GONE);

        ApiService api = ApiClient.getClient().create(ApiService.class);
        track(api.getProducts("Bearer " + token, 1)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    JsonObject body = response.body();
                    JsonArray data;
                    try { data = ApiData.list(body, "products"); }
                    catch (IllegalArgumentException e) { tvEmpty.setText(e.getMessage()); tvEmpty.setVisibility(View.VISIBLE); return; }

                    if (data == null || data.size() == 0) {
                        tvEmpty.setText("No hay registros. Toca para actualizar.");
                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvEmpty.setVisibility(View.GONE);
                    NumberFormat nf = NumberFormat.getNumberInstance(new Locale("es", "AR"));

                    for (int i = 0; i < data.size(); i++) {
                        JsonObject prod = data.get(i).getAsJsonObject();
                        View card = buildProductCard(prod, nf);
                        containerList.addView(card);
                    }
                } else if (response.code() == 401) {
                    Toast.makeText(ProductsActivity.this, "Sesión expirada", Toast.LENGTH_SHORT).show();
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
                Toast.makeText(ProductsActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private View buildProductCard(JsonObject prod, NumberFormat nf) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.HORIZONTAL);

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

        // Columna izquierda: nombre + categoría
        LinearLayout colLeft = new LinearLayout(this);
        colLeft.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams leftParams = new LinearLayout.LayoutParams(
                0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f
        );
        colLeft.setLayoutParams(leftParams);

        String name = ApiData.text(prod, "name", "Sin nombre");
        TextView tvName = new TextView(this);
        tvName.setText(name);
        tvName.setTextColor(0xFFe2e8f0);
        tvName.setTextSize(15);
        tvName.setPaintFlags(tvName.getPaintFlags() | android.graphics.Paint.FAKE_BOLD_TEXT_FLAG);

        String category = prod.has("category") && !prod.get("category").isJsonNull()
                ? prod.get("category").getAsString() : "";
        TextView tvCat = new TextView(this);
        tvCat.setText(category);
        tvCat.setTextColor(0xFF7c8aaa);
        tvCat.setTextSize(12);

        // Stock
        int stock = (int) ApiData.number(prod, "stock");
        TextView tvStock = new TextView(this);
        tvStock.setText("true".equals(ApiData.text(prod, "unlimited_stock", "false")) ? "Stock ilimitado" : "Stock: " + stock);
        tvStock.setTextColor(stock <= 0 ? 0xFFef4444 : 0xFF1fede8);
        tvStock.setTextSize(12);

        colLeft.addView(tvName);
        colLeft.addView(tvCat);
        colLeft.addView(tvStock);

        // Columna derecha: precio
        double price = ApiData.number(prod, "cost_usd");
        TextView tvPrice = new TextView(this);
        tvPrice.setText("$ " + nf.format(price));
        tvPrice.setTextColor(0xFFa952e7);
        tvPrice.setTextSize(16);
        tvPrice.setPaintFlags(tvPrice.getPaintFlags() | android.graphics.Paint.FAKE_BOLD_TEXT_FLAG);
        tvPrice.setGravity(android.view.Gravity.END | android.view.Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rightParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.MATCH_PARENT
        );
        tvPrice.setLayoutParams(rightParams);

        card.addView(colLeft);
        card.addView(tvPrice);

        return card;
    }
}
