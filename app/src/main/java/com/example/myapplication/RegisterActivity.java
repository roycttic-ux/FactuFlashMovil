package com.example.myapplication;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

public class RegisterActivity extends BaseActivity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_register);
        // The existing web registration obtains a genuine Turnstile token.
        android.widget.ScrollView scroll = (android.widget.ScrollView)((android.view.ViewGroup)findViewById(android.R.id.content)).getChildAt(0);
        LinearLayout root = (LinearLayout)scroll.getChildAt(0);
        root.removeAllViews();
        TextView explanation = new TextView(this);
        explanation.setText("Crea tu cuenta en el registro seguro de FactuFlash. Al terminar, vuelve a esta aplicación e ingresa con tu correo y contraseña.");
        explanation.setTextSize(18);
        explanation.setTextColor(0xFFe2e8f0);
        root.addView(explanation);
        Button register = new Button(this);
        register.setText("Abrir registro seguro");
        register.setOnClickListener(v -> {
            try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://factuflash.com.ar/app/#/register"))); }
            catch (ActivityNotFoundException e) { Toast.makeText(this, "Instala un navegador para abrir el registro.", Toast.LENGTH_LONG).show(); }
        });
        root.addView(register);
        Button back = new Button(this);
        back.setText("Volver a iniciar sesión");
        back.setOnClickListener(v -> finish());
        root.addView(back);
    }
}