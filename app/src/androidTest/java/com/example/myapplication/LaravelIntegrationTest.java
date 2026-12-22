package com.example.myapplication;

import android.content.Context;
import android.content.Intent;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import com.example.myapplication.network.*;
import com.google.gson.JsonObject;
import org.junit.Test;
import org.junit.runner.RunWith;
import static org.junit.Assert.*;
import static org.junit.Assume.assumeTrue;
import static androidx.test.espresso.Espresso.*;
import static androidx.test.espresso.action.ViewActions.*;
import static androidx.test.espresso.assertion.ViewAssertions.*;
import static androidx.test.espresso.matcher.ViewMatchers.*;

@RunWith(AndroidJUnit4.class)
public class LaravelIntegrationTest {
    // Esta suite apunta solamente a la API local y a una base aislada.
    private void requireLocalBackend() {
        assumeTrue(BuildConfig.API_BASE_URL.equals("http://10.0.2.2:8765/api/v1/"));
    }
    private void awaitText(String text) throws Exception {
        long end=System.currentTimeMillis()+20000;
        Throwable last=null;
        while(System.currentTimeMillis()<end) {
            try { onView(withText(text)).check(matches(isDisplayed())); return; }
            catch (androidx.test.espresso.NoMatchingViewException | AssertionError e) { last=e; Thread.sleep(200); }
        }
        throw new AssertionError("No apareció: "+text,last);
    }
    private void awaitView(int id) throws Exception {
        long end=System.currentTimeMillis()+20000;
        Throwable last=null;
        while(System.currentTimeMillis()<end) {
            try { onView(withId(id)).check(matches(isDisplayed())); return; }
            catch (androidx.test.espresso.NoMatchingViewException | AssertionError e) { last=e; Thread.sleep(200); }
        }
        throw new AssertionError("No apareció la vista con id "+id,last);
    }
    @Test public void actualLaravelAuthenticationAndRevocation() throws Exception {
        requireLocalBackend();
        ApiService api=ApiClient.getClient().create(ApiService.class);
        String captcha="XXXX.DUMMY.TOKEN.XXXX";
        assertEquals(422,api.login(new LoginRequest("mobile-test@example.test","incorrecta",captcha)).execute().code());
        retrofit2.Response<AuthResponse> response=api.login(new LoginRequest("mobile-test@example.test","Mobile-Test-2026!",captcha)).execute();
        assertTrue(response.isSuccessful());
        assertTrue(response.body().isValid());
        String token="Bearer "+response.body().getToken();
        assertTrue(api.getMe(token).execute().isSuccessful());
        assertTrue(api.getDashboardStats(token).execute().isSuccessful());
        assertEquals("Producto de prueba móvil",ApiData.list(api.getProducts(token,1).execute().body(),"products").get(0).getAsJsonObject().get("name").getAsString());
        assertEquals("20123456789",ApiData.list(api.getCustomers(token,1).execute().body(),"recipients").get(0).getAsJsonObject().get("document_id").getAsString());
        assertTrue(api.getInvoices(token,1).execute().isSuccessful());
        assertTrue(api.logout(token).execute().isSuccessful());
        assertEquals(401,api.getMe(token).execute().code());
    }
    @Test public void screensReadActualLaravelRecords() throws Exception {
        requireLocalBackend();
        Context context=InstrumentationRegistry.getInstrumentation().getTargetContext();
        context.getSharedPreferences("factuflash_prefs",Context.MODE_PRIVATE).edit().clear().commit();
        InstrumentationRegistry.getInstrumentation().startActivitySync(
            new Intent(context,LoginActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        onView(withId(R.id.etEmail)).perform(replaceText("mobile-test@example.test"));
        onView(withId(R.id.etPassword)).perform(replaceText("Mobile-Test-2026!"),androidx.test.espresso.action.ViewActions.closeSoftKeyboard());
        onView(withId(R.id.btnLogin)).perform(click());
        awaitText("Actualizar datos");
        onView(withId(R.id.btnGoProducts)).perform(scrollTo(),click());
        awaitText("Producto de prueba móvil");
        awaitText("$ 1.299,5");
        androidx.test.espresso.Espresso.pressBack();
        onView(withId(R.id.btnGoCustomers)).perform(scrollTo(),click());
        awaitText("Cliente de prueba móvil");
        awaitText("CUIT/DNI: 20123456789");
        androidx.test.espresso.Espresso.pressBack();
        onView(withId(R.id.btnGoInvoices)).perform(scrollTo(),click());
        awaitText("No hay registros. Toca para actualizar.");
        androidx.test.espresso.Espresso.pressBack();
        onView(withId(R.id.btnLogout)).perform(click());
        awaitView(R.id.btnLogin);
        assertEquals("",context.getSharedPreferences("factuflash_prefs",Context.MODE_PRIVATE).getString("token",""));
        onView(withId(R.id.btnRegister)).perform(scrollTo(),click());
        awaitText("Abrir registro seguro");
    }
}
