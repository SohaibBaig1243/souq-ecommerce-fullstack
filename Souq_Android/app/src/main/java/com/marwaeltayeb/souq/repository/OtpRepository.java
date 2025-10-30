package com.marwaeltayeb.souq.repository;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.marwaeltayeb.souq.model.Otp;
import com.marwaeltayeb.souq.net.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class OtpRepository {

    private static final String TAG = OtpRepository.class.getSimpleName();

    public LiveData<Otp> getOtpCode(String token, String email) {
        final MutableLiveData<Otp> mutableLiveData = new MutableLiveData<>();
        RetrofitClient.getInstance().getApi().getOtp(token, email).enqueue(new Callback<Otp>() {
            @Override
            public void onResponse(@NonNull Call<Otp> call, @NonNull Response<Otp> response) {
                Log.d(TAG, "onResponse: " + response.code());

                if (response.isSuccessful() && response.body() != null) {
                    mutableLiveData.setValue(response.body());
                } else {
                    String message = "Invalid email or OTP request failed";
                    mutableLiveData.setValue(new Otp(true, message));
                }
            }

            @Override
            public void onFailure(@NonNull Call<Otp> call, @NonNull Throwable t) {
                Log.e(TAG, "onFailure: " + t.getMessage());
                mutableLiveData.setValue(new Otp(true, "Network failure: " + t.getMessage()));
            }
        });

        return mutableLiveData;
    }
}
