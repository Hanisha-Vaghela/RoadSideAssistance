package com.example.roadsideassistance;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.util.Patterns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class SignupActivity extends AppCompatActivity {

    // 1. Declare UI variables (private = accessible only inside this file)
    private TextInputLayout tilName, tilEmail, tilPhone, tilPassword, tilConfirmPassword;
    private TextInputEditText etName, etEmail, etPhone, etPassword, etConfirmPassword;
    private MaterialButton btnSignup;
    private TextView tvLoginLink;

    // 2. Rules (Regex Patterns) for Phone and Password
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$");
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(
            "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!._-])(?=\\S+$).{4,}$"
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        // Safely hide the top bar if it exists
        if (getSupportActionBar() != null) {
            getSupportActionBar().hide();
        }

        // Connect XML views to Java variables
        initViews();

        // Remove red errors automatically when user starts typing
        clearErrorsOnTyping();

        // Sign Up button click
        btnSignup.setOnClickListener(v -> {
            if (validateAllFields()) {
                registerUser();
            }
        });

        // "Log In" text click
        tvLoginLink.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }

    // Creates the account in Firebase and saves name + phone in Firestore
    private void registerUser() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        btnSignup.setEnabled(false);

        FirebaseAuth.getInstance().createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    btnSignup.setEnabled(true);
                    if (!task.isSuccessful()) {
                        Toast.makeText(this, "Signup failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                        return;
                    }

                    Map<String, Object> user = new HashMap<>();
                    user.put("name", name);
                    user.put("email", email);
                    user.put("phone", phone);

                    FirebaseFirestore.getInstance()
                            .collection("users")
                            .document(task.getResult().getUser().getUid())
                            .set(user)
                            .addOnFailureListener(e ->
                                    Log.e("Signup", "Could not save profile", e));

                    Toast.makeText(this, "Welcome, " + name + "!", Toast.LENGTH_SHORT).show();

                    Intent intent = new Intent(this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                });
    }

    // Links every XML ID to its Java variable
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

    // Runs all 5 validations together so every invalid box shows its error
    private boolean validateAllFields() {
        boolean nameOk = validateName();
        boolean emailOk = validateEmail();
        boolean phoneOk = validatePhone();
        boolean passwordOk = validatePassword();
        boolean confirmOk = validateConfirmPassword();

        return nameOk && emailOk && phoneOk && passwordOk && confirmOk;
    }

    // Rule 1: Name must not be empty and at least 3 letters
    private boolean validateName() {
        String name = etName.getText().toString().trim();

        if (name.isEmpty()) {
            tilName.setError("Full name is required");
            return false;
        }
        if (name.length() < 3) {
            tilName.setError("Name must be at least 3 characters");
            return false;
        }
        tilName.setError(null); // Clear error
        return true;
    }

    // Rule 2: Email must match standard email format (example@gmail.com)
    private boolean validateEmail() {
        String email = etEmail.getText().toString().trim();

        if (email.isEmpty()) {
            tilEmail.setError("Email is required");
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Enter a valid email");
            return false;
        }
        tilEmail.setError(null);
        return true;
    }

    // Rule 3: Phone must be 10 digits starting with 6, 7, 8, or 9
    private boolean validatePhone() {
        String phone = etPhone.getText().toString().trim();

        if (phone.isEmpty()) {
            tilPhone.setError("Mobile number is required");
            return false;
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            tilPhone.setError("Enter a valid 10-digit number");
            return false;
        }
        tilPhone.setError(null);
        return true;
    }

    // Rule 4: Strong password check
    private boolean validatePassword() {
        String password = etPassword.getText().toString().trim();

        if (password.isEmpty()) {
            tilPassword.setError("Password is required");
            return false;
        }
        if (!PASSWORD_PATTERN.matcher(password).matches()) {
            tilPassword.setError("Use 8+ chars with uppercase, lowercase, number &" +
                    " symbol");
            return false;
        }
        tilPassword.setError(null);
        return true;
    }

    // Rule 5: Confirm Password must match Password
    private boolean validateConfirmPassword() {
        String password = etPassword.getText().toString().trim();
        String confirm = etConfirmPassword.getText().toString().trim();

        if (confirm.isEmpty()) {
            tilConfirmPassword.setError("Please confirm your password");
            return false;
        }
        if (!confirm.equals(password)) {
            tilConfirmPassword.setError("Passwords do not match");
            return false;
        }
        tilConfirmPassword.setError(null);
        return true;
    }

    // Clears red error text the moment the user types in any field
    private void clearErrorsOnTyping() {
        addClearListener(etName, tilName);
        addClearListener(etEmail, tilEmail);
        addClearListener(etPhone, tilPhone);
        addClearListener(etPassword, tilPassword);
        addClearListener(etConfirmPassword, tilConfirmPassword);
    }

    //userexpirence
    private void addClearListener(TextInputEditText editText, TextInputLayout layout) {
        editText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                layout.setError(null); // Hide error while user types
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }
}