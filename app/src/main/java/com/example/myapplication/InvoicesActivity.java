package com.example.myapplication;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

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

public class InvoicesActivity extends BaseActivity {

    private RecyclerView recyclerView;
    private ProgressBar progressBar;
    private TextView tvEmpty;
    private LinearLayout containerList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoices);

        // Back button
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());

        progressBar = findViewById(R.id.progressBar);
        tvEmpty = findViewById(R.id.tvEmpty);
        containerList = findViewById(R.id.containerList);

        SharedPreferences prefs = getSharedPreferences("factuflash_prefs", MODE_PRIVATE);
        String token = prefs.getString("token", "");

        tvEmpty.setOnClickListener(v -> loadInvoices(token));
        loadInvoices(token);
    }

    private void loadInvoices(String token) {
        progressBar.setVisibility(View.VISIBLE);
        containerList.removeAllViews();
        tvEmpty.setVisibility(View.GONE);

        ApiService api = ApiClient.getClient().create(ApiService.class);
        track(api.getInvoices("Bearer " + token, 1)).enqueue(new Callback<JsonObject>() {
            @Override
            public void onResponse(Call<JsonObject> call, Response<JsonObject> response) {
                if (isFinishing() || isDestroyed()) return;
                progressBar.setVisibility(View.GONE);

                if (response.isSuccessful() && response.body() != null) {
                    JsonObject body = response.body();
                    JsonArray data;
                    try { data = ApiData.list(body, "invoices"); }
                    catch (IllegalArgumentException e) { tvEmpty.setText(e.getMessage()); tvEmpty.setVisibility(View.VISIBLE); return; }

                    if (data == null || data.size() == 0) {
                        tvEmpty.setText("No hay registros. Toca para actualizar.");
                        tvEmpty.setVisibility(View.VISIBLE);
                        return;
                    }

                    tvEmpty.setVisibility(View.GONE);
                    NumberFormat nf = NumberFormat.getNumberInstance(new Locale("es", "AR"));

                    for (int i = 0; i < data.size(); i++) {
                        JsonObject inv = data.get(i).getAsJsonObject();
                        View card = buildInvoiceCard(inv, nf);
                        containerList.addView(card);
                    }
                } else if (response.code() == 401) {
                    Toast.makeText(InvoicesActivity.this, "Sesión expirada", Toast.LENGTH_SHORT).show();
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
                Toast.makeText(InvoicesActivity.this, "Error de red: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }

    private View buildInvoiceCard(JsonObject inv, NumberFormat nf) {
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

        // Número de factura
        String invoiceNum = ApiData.text(inv, "invoice_number", "#" + ApiData.text(inv, "id", ""));
        TextView tvNum = new TextView(this);
        tvNum.setText(invoiceNum);
        tvNum.setTextColor(0xFFe2e8f0);
        tvNum.setTextSize(16);
        tvNum.setPaintFlags(tvNum.getPaintFlags() | android.graphics.Paint.FAKE_BOLD_TEXT_FLAG);

        // Cliente
        String clientName = "Sin cliente";
        if (inv.has("recipient") && !inv.get("recipient").isJsonNull()) {
            JsonObject recipient = inv.getAsJsonObject("recipient");
            clientName = ApiData.text(recipient, "name", "Sin cliente");
        }
        TextView tvClient = new TextView(this);
        tvClient.setText(clientName);
        tvClient.setTextColor(0xFF7c8aaa);
        tvClient.setTextSize(14);

        // Total
        double total = ApiData.number(inv, "total_local");
        TextView tvTotal = new TextView(this);
        tvTotal.setText("$ " + nf.format(total));
        tvTotal.setTextColor(0xFFa952e7);
        tvTotal.setTextSize(18);
        tvTotal.setPaintFlags(tvTotal.getPaintFlags() | android.graphics.Paint.FAKE_BOLD_TEXT_FLAG);

        // Fecha
        String date = ApiData.date(inv);
        TextView tvDate = new TextView(this);
        tvDate.setText(date);
        tvDate.setTextColor(0xFF7c8aaa);
        tvDate.setTextSize(12);

        card.addView(tvNum);
        card.addView(tvClient);
        card.addView(tvTotal);
        card.addView(tvDate);

        return card;
    }
}
