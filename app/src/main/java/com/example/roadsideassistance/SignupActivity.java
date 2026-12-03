package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.regex.Pattern;

public class SignupActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilEmail, tilPhone, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private MaterialButton btnSignup;
    private TextView tvLoginLink;

    // Indian 10-digit mobile number starting with 6, 7, 8, or 9
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$");

    // Password: Min 8 chars, at least 1 uppercase, 1 lowercase, 1 digit, 1 special char, no spaces
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!._-])(?=\\S+$).{8,}$"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        initViews();
        setupRealTimeErrorClearing();

        btnSignup.setOnClickListener(v -> {
            if (validateAllFields()) {
                performSignup();
            }
        });

        tvLoginLink.setOnClickListener(v -> {
            // Navigate to LoginActivity if created, or finish()
            finish();
        });
    }

    private void initViews() {
        tilName = findViewById(R.id.til_name);
        tilEmail = findViewById(R.id.til_email);
        tilPhone = findViewById(R.id.til_phone);
        tilPassword = findViewById(R.id.til_password);
        tilConfirmPassword = findViewById(R.id.til_confirm_password);

        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etPassword = findViewById(R.id.et_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        btnSignup = findViewById(R.id.btn_signup);
        tvLoginLink = findViewById(R.id.tv_login_link);
    }

    private boolean validateName() {
        String name = getText(etName);
        if (name.isEmpty()) {
            tilName.setError("Full name is required");
            return false;
        } else if (name.length() < 3) {
            tilName.setError("Name must be at least 3 characters");
            return false;
        } else if (!name.matches("^[a-zA-Z\\s]+$")) {
            tilName.setError("Name can only contain letters and spaces");
            return false;
        }
        tilName.setError(null);
        return true;
    }

    private boolean validateEmail() {
        String email = getText(etEmail);
        if (email.isEmpty()) {
            tilEmail.setError("Email address is required");
            return false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email address");
            return false;
        }
        tilEmail.setError(null);
        return true;
    }

    private boolean validatePhone() {
        String phone = getText(etPhone);
        if (phone.isEmpty()) {
            tilPhone.setError("Mobile number is required");
            return false;
        } else if (!PHONE_PATTERN.matcher(phone).matches()) {
            tilPhone.setError("Enter a valid 10-digit mobile number");
            return false;
        }
        tilPhone.setError(null);
        return true;
    }

    private boolean validatePassword() {
        String password = getText(etPassword);
        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            return false;
        } else if (password.length() < 8) {
            tilPassword.setError("Password must be at least 8 characters");
            return false;
        } else if (!PASSWORD_PATTERN.matcher(password).matches()) {
            tilPassword.setError("Include uppercase, lowercase, number & special character (@#$%^&+=!)");
            return false;
        }
        tilPassword.setError(null);
        return true;
    }

    private boolean validateConfirmPassword() {
        String password = getText(etPassword);
        String confirmPassword = getText(etConfirmPassword);
        if (confirmPassword.isEmpty()) {
            tilConfirmPassword.setError("Please confirm your password");
            return false;
        } else if (!confirmPassword.equals(password)) {
            tilConfirmPassword.setError("Passwords do not match");
            return false;
        }
        tilConfirmPassword.setError(null);
        return true;
    }

    private boolean validateAllFields() {
        // Run all checks so every invalid field displays its error simultaneously
        boolean isNameValid = validateName();
        boolean isEmailValid = validateEmail();
        boolean isPhoneValid = validatePhone();
        boolean isPasswordValid = validatePassword();
        boolean isConfirmValid = validateConfirmPassword();

        return isNameValid && isEmailValid && isPhoneValid && isPasswordValid && isConfirmValid;
    }

    private void performSignup() {
        String fullName = getText(etName);
        String email = getText(etEmail);
        String fullPhone = "+91" + getText(etPhone);

        // TODO: Connect FirebaseAuth or your REST API here
        Toast.makeText(this, "Account created for " + fullName, Toast.LENGTH_SHORT).show();

        Intent intent = new Intent(SignupActivity.this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    private String getText(TextInputEditText editText) {
        return editText.getText() != null ? editText.getText().toString().trim() : "";
    }

    private void setupRealTimeErrorClearing() {
        clearErrorOnType(etName, tilName);
        clearErrorOnType(etEmail, tilEmail);
        clearErrorOnType(etPhone, tilPhone);
        clearErrorOnType(etPassword, tilPassword);
        clearErrorOnType(etConfirmPassword, tilConfirmPassword);
    }

    private void clearErrorOnType(TextInputEditText editText, TextInputLayout layout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (layout.getError() != null) {
                    layout.setError(null);
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
}