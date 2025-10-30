package com.marwaeltayeb.souq.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.marwaeltayeb.souq.repository.PasswordRepository;

import okhttp3.ResponseBody;

public class PasswordViewModel extends ViewModel {

    private final PasswordRepository passwordRepository;

    // Constructor — initializes repository once
    public PasswordViewModel() {
        this.passwordRepository = new PasswordRepository();
    }

    /**
     * Update user's password using token, new password, and userId.
     * Returns LiveData<ResponseBody> so UI can observe network result.
     */
    public LiveData<ResponseBody> updatePassword(String token, String newPassword, int userId) {
        if (token == null) token = ""; // prevent null pointer
        if (newPassword == null) newPassword = "";
        return passwordRepository.updatePassword(token.trim(), newPassword.trim(), userId);
    }
}
