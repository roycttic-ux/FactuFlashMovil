package com.example.myapplication.network;

import com.google.gson.annotations.SerializedName;

public class LoginRequest {
    private String email;
    private String password;
    @SerializedName("captcha_token")
    private String captchaToken;

    public LoginRequest(String email, String password, String captchaToken) {
        this.email = email;
        this.password = password;
        this.captchaToken = captchaToken;
    }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public String getCaptchaToken() { return captchaToken; }
    public void setCaptchaToken(String captchaToken) { this.captchaToken = captchaToken; }
}
