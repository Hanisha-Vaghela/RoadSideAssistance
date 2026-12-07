package com.example.roadsideassistance;

import android.os.Bundle;
import android.util.Patterns;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;

public class ForgotPasswordActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_forgot_password);

        TextInputLayout tilEmail = findViewById(R.id.til_email);
        TextInputEditText etEmail = findViewById(R.id.et_email);
        MaterialButton btnReset = findViewById(R.id.btn_reset_password);

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());
        findViewById(R.id.tv_back_to_login).setOnClickListener(v -> finish());

        btnReset.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();

            if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.setError("Enter a valid email");
                return;
            }

            tilEmail.setError(null);
            btnReset.setEnabled(false);

            FirebaseAuth.getInstance().sendPasswordResetEmail(email)
                    .addOnCompleteListener(this, task -> {
                        btnReset.setEnabled(true);
//                        firebase successfully processes the request this block is run , user na email ma link moklay pachhi
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "If this email is registered, a reset link has been sent. Check spam too.",
                                    Toast.LENGTH_LONG).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Error: " + task.getException().getMessage(),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
        });
    }
}
