package com.example.myapplication.network;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class LoginRequestTest {
    @Test
    public void includesTurnstileTokenInApiPayload() {
        String json = new Gson().toJson(
                new LoginRequest("ulises@example.test", "clave-de-prueba", "token-turnstile")
        );
        JsonObject payload = new JsonParser().parse(json).getAsJsonObject();

        assertEquals("ulises@example.test", payload.get("email").getAsString());
        assertEquals("clave-de-prueba", payload.get("password").getAsString());
        assertTrue(payload.has("captcha_token"));
        assertEquals("token-turnstile", payload.get("captcha_token").getAsString());
    }
}
