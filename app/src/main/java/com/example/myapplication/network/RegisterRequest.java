package com.example.myapplication.network;

import com.google.gson.annotations.SerializedName;

public class RegisterRequest {
    @SerializedName("name")
    private final String name;
    @SerializedName("email")
    private final String email;
    @SerializedName("password")
    private final String password;
    @SerializedName("password_confirmation")
    private final String passwordConfirmation;
    @SerializedName("captcha_token")
    private final String captchaToken;
    @SerializedName("expected_monthly_invoices")
    private final int expectedMonthlyInvoices;
    @SerializedName("simultaneous_registers")
    private final int simultaneousRegisters;
    @SerializedName("terms_accepted")
    private final boolean termsAccepted;

    public RegisterRequest(String name, String email, String password, String passwordConfirmation,
                           String captchaToken, int expectedMonthlyInvoices, int simultaneousRegisters,
                           boolean termsAccepted) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.passwordConfirmation = passwordConfirmation;
        this.captchaToken = captchaToken;
        this.expectedMonthlyInvoices = expectedMonthlyInvoices;
        this.simultaneousRegisters = simultaneousRegisters;
        this.termsAccepted = termsAccepted;
    }

    public String getName() { return name; }
    public String getEmail() { return email; }
    public String getPassword() { return password; }
    public String getPasswordConfirmation() { return passwordConfirmation; }
    public String getCaptchaToken() { return captchaToken; }
    public int getExpectedMonthlyInvoices() { return expectedMonthlyInvoices; }
    public int getSimultaneousRegisters() { return simultaneousRegisters; }
    public boolean isTermsAccepted() { return termsAccepted; }
}
