package com.example.myapplication;
import android.content.Intent;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.graphics.Insets;
import java.util.ArrayList;
import retrofit2.Call;
public abstract class BaseActivity extends AppCompatActivity {
    private final ArrayList<Call<?>> requests = new ArrayList<>();
    protected <T> Call<T> track(Call<T> call) { requests.add(call); return call; }
    @Override public void setContentView(int layout) {
        super.setContentView(layout);
        View root = ((ViewGroup)findViewById(android.R.id.content)).getChildAt(0);
        int l=root.getPaddingLeft(), t=root.getPaddingTop(), r=root.getPaddingRight(), b=root.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets bars=insets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.ime());
            v.setPadding(l+bars.left, t+bars.top, r+bars.right, b+bars.bottom);
            return insets;
        });
        ViewCompat.requestApplyInsets(root);
    }
    protected void expireSession() {
        getSharedPreferences("factuflash_prefs", MODE_PRIVATE).edit().clear().apply();
        startActivity(new Intent(this, LoginActivity.class)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
    @Override protected void onDestroy() {
        for (Call<?> call : requests) call.cancel();
        requests.clear();
        super.onDestroy();
    }
}