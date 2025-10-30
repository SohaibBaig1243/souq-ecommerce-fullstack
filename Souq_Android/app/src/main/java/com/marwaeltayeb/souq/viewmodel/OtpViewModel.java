package com.marwaeltayeb.souq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.marwaeltayeb.souq.model.Otp;
import com.marwaeltayeb.souq.repository.OtpRepository;

/**
 * ViewModel class to manage OTP-related data.
 * It communicates with the repository to fetch OTP codes.
 */
public class OtpViewModel extends ViewModel {

    private final OtpRepository otpRepository;

    // Constructor initializes repository
    public OtpViewModel() {
        otpRepository = new OtpRepository();
    }

    /**
     * Requests OTP code for given email using the provided token.
     *
     * @param token authorization token
     * @param email user's email
     * @return LiveData containing OTP response
     */
    public LiveData<Otp> getOtpCode(String token, String email) {
        return otpRepository.getOtpCode(token, email);
    }
}
