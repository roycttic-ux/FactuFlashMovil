package com.example.myapplication;
import com.example.myapplication.network.*;
import com.google.gson.*;
import org.junit.Test;
import static org.junit.Assert.*;
public class ApiDataTest {
    private JsonObject object(String json) { return new Gson().fromJson(json, JsonObject.class); }
    @Test public void recipientsUseLaravelKey() {
        JsonObject item = ApiData.list(object("{'recipients':[{'name':'Cliente','document_id':'20123456789'}]}"), "recipients").get(0).getAsJsonObject();
        assertEquals("20123456789",ApiData.text(item,"document_id",""));
    }
    @Test public void pricesAcceptLaravelDecimalStrings() {
        assertEquals(1299.50,ApiData.number(object("{'cost_usd':'1299.50'}"),"cost_usd"),0.001);
    }
    @Test public void nullableFieldsDoNotCrash() {
        JsonObject o=object("{'name':null,'stock':null,'created_at':null,'invoice_number':null}");
        assertEquals("Sin nombre",ApiData.text(o,"name","Sin nombre"));
        assertEquals(0,ApiData.number(o,"stock"),0);
        assertEquals("",ApiData.date(o));
        assertEquals("#1",ApiData.text(o,"invoice_number","#1"));
    }
    @Test public void shortDatesDoNotCrash() { assertEquals("2026",ApiData.date(object("{'created_at':'2026'}"))); }
    @Test public void supportsPaginatedData() { assertEquals(1,ApiData.list(object("{'data':[{}]}"),"products").size()); }
    @Test(expected=IllegalArgumentException.class) public void unexpectedContractIsNotEmptyList() { ApiData.list(object("{'message':'Error'}"),"products"); }
    @Test public void emptyAuthResponseIsInvalid() { assertFalse(new Gson().fromJson("{}",AuthResponse.class).isValid()); }
    @Test public void validAuthResponse() { assertTrue(new Gson().fromJson("{'token':'test','user':{'name':'Prueba'}}",AuthResponse.class).isValid()); }
}