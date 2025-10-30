package com.marwaeltayeb.souq.model;

import com.google.gson.annotations.SerializedName;

public class Otp {

    @SerializedName("error")
    private boolean error;

    @SerializedName("message")
    private String message;

    @SerializedName("email")
    private String email;

    @SerializedName("otp_code")
    private String otp_code;

    public Otp() {
        // Default constructor
    }

    // ✅ Constructor for error responses
    public Otp(boolean error, String message) {
        this.error = error;
        this.message = message;
    }

    // ✅ Constructor for message-only responses (optional)
    public Otp(String message) {
        this.error = true;
        this.message = message;
    }

    public boolean isError() {
        return error;
    }

    public String getMessage() {
        return message;
    }

    public String getEmail() {
        return email;
    }

    // ✅ FIXED — Correct field name matches SerializedName("otp_code")
    public String getOtpCode() {
        return otp_code;
    }
}
