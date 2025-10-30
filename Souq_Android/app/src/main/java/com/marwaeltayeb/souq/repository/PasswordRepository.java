package com.marwaeltayeb.souq.repository;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.marwaeltayeb.souq.net.RetrofitClient;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PasswordRepository {

    private static final String TAG = PasswordRepository.class.getSimpleName();

    public LiveData<ResponseBody> updatePassword(String token, String newPassword, int userId) {
        final MutableLiveData<ResponseBody> mutableLiveData = new MutableLiveData<>();

        if (token == null || token.isEmpty()) {
            Log.e(TAG, "updatePassword: Missing or empty token!");
            mutableLiveData.setValue(null);
            return mutableLiveData;
        }

        RetrofitClient.getInstance()
                .getApi()
                .updatePassword(token, newPassword, userId)
                .enqueue(new Callback<ResponseBody>() {
                    @Override
                    public void onResponse(@NonNull Call<ResponseBody> call, @NonNull Response<ResponseBody> response) {
                        Log.d(TAG, "onResponse: Code = " + response.code());

                        if (response.isSuccessful() && response.body() != null) {
                            mutableLiveData.setValue(response.body());
                        } else {
                            Log.e(TAG, "updatePassword: Failed with code " + response.code());
                            mutableLiveData.setValue(null);
                        }
                    }

                    @Override
                    public void onFailure(@NonNull Call<ResponseBody> call, @NonNull Throwable t) {
                        Log.e(TAG, "onFailure: " + t.getMessage(), t);
                        mutableLiveData.setValue(null);
                    }
                });

        return mutableLiveData;
    }
}
