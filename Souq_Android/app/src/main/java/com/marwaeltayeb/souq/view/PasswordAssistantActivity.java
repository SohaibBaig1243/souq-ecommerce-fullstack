package com.marwaeltayeb.souq.view;

import static com.marwaeltayeb.souq.utils.Constant.EMAIL;
import static com.marwaeltayeb.souq.utils.Constant.OTP;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.databinding.DataBindingUtil;
import androidx.lifecycle.ViewModelProvider;

import com.marwaeltayeb.souq.R;
import com.marwaeltayeb.souq.databinding.ActivityPasswordAssistantBinding;
import com.marwaeltayeb.souq.storage.LoginUtils;
import com.marwaeltayeb.souq.viewmodel.OtpViewModel;

public class PasswordAssistantActivity extends AppCompatActivity implements View.OnClickListener {

    private ActivityPasswordAssistantBinding binding;
    private OtpViewModel otpViewModel;
    private String userEmail;
    private String otpCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = DataBindingUtil.setContentView(this, R.layout.activity_password_assistant);

        // ✅ Safe ViewModel initialization
        otpViewModel = new ViewModelProvider(this).get(OtpViewModel.class);

        binding.proceed.setOnClickListener(this);
    }

    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.proceed) {
            checkUserEmail();
        }
    }

    private void checkUserEmail() {
        String emailEntered = binding.emailAddress.getText().toString().trim();

        if (TextUtils.isEmpty(emailEntered)) {
            binding.emailAddress.setError("Please enter your email");
            return;
        }

        String token = LoginUtils.getInstance(this).getUserToken();

        // ✅ Observe LiveData safely
        otpViewModel.getOtpCode(token, emailEntered).observe(this, otpResponse -> {
            if (otpResponse == null) {
                Toast.makeText(this, "No response from server", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!otpResponse.isError()) {
                userEmail = otpResponse.getEmail();
                otpCode = otpResponse.getOtpCode();
                goToAuthenticationActivity();
            } else {
                binding.emailAddress.setError(otpResponse.getMessage());
            }
        });
    }
// Done With Api Key Attached Binding = ApiOfuser = user.js
    private void goToAuthenticationActivity() {
        Intent intent = new Intent(this, AuthenticationActivity.class);
        intent.putExtra(EMAIL, userEmail);
        intent.putExtra(OTP, otpCode);
        startActivity(intent);
    }
}
