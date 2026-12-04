package com.example.myapplication.network;
import com.google.gson.*;
import retrofit2.Response;
public final class ApiData {
    public static String text(JsonObject o, String key, String fallback) {
        if (o == null || !o.has(key) || !o.get(key).isJsonPrimitive()) return fallback;
        return o.get(key).getAsString();
    }
    public static double number(JsonObject o, String key) {
        try { return Double.parseDouble(text(o, key, "0")); }
        catch (NumberFormatException e) { return 0; }
    }
    public static JsonArray list(JsonObject o, String key) {
        if (o != null && o.has(key) && o.get(key).isJsonArray()) return o.getAsJsonArray(key);
        if (o != null && o.has("data") && o.get("data").isJsonArray()) return o.getAsJsonArray("data");
        throw new IllegalArgumentException("Respuesta del servidor incompatible");
    }
    public static String date(JsonObject o) {
        String date = text(o, "created_at", "");
        return date.substring(0, Math.min(10, date.length()));
    }
    public static String error(Response<?> response) {
        try {
            JsonObject body = new Gson().fromJson(response.errorBody().string(), JsonObject.class);
            if (body.has("errors") && body.get("errors").isJsonObject()) {
                for (java.util.Map.Entry<String, JsonElement> entry : body.getAsJsonObject("errors").entrySet())
                    if (entry.getValue().isJsonArray() && entry.getValue().getAsJsonArray().size() > 0)
                        return entry.getValue().getAsJsonArray().get(0).getAsString();
            }
            return text(body, "message", text(body, "error", "Error del servidor (" + response.code() + ")"));
        } catch (Exception e) { return "Respuesta no válida del servidor (" + response.code() + "). Intenta nuevamente."; }
    }
}