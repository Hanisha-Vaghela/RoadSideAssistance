package com.example.roadsideassistance;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.EmailAuthProvider;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class ChangePasswordActivity extends AppCompatActivity {

    private TextInputLayout tilOld, tilNew, tilConfirm;
    private TextInputEditText etOld, etNew, etConfirm;
    private MaterialButton btnUpdate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_change_password);

        tilOld = findViewById(R.id.til_old_password);
        tilNew = findViewById(R.id.til_new_password);
        tilConfirm = findViewById(R.id.til_confirm_password);
        etOld = findViewById(R.id.et_old_password);
        etNew = findViewById(R.id.et_new_password);
        etConfirm = findViewById(R.id.et_confirm_password);
        btnUpdate = findViewById(R.id.btn_update_password);

        btnUpdate.setOnClickListener(v -> changePassword());
    }

    private void changePassword() {
        String oldPass = etOld.getText().toString().trim();
        String newPass = etNew.getText().toString().trim();
        String confirm = etConfirm.getText().toString().trim();

        tilOld.setError(null);
        tilNew.setError(null);
        tilConfirm.setError(null);

        if (oldPass.isEmpty()) {
            tilOld.setError("Enter your old password");
            return;
        }
        // Same rule as the signup screen
        if (!newPass.matches("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!._-])(?=\\S+$).{8,}$")) {
            tilNew.setError("Use 8+ chars with uppercase, lowercase, number & symbol");
            return;
        }
        if (!newPass.equals(confirm)) {
            tilConfirm.setError("Passwords do not match");
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || user.getEmail() == null) {
            Toast.makeText(this, "Please log in again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
//   ( || or operator)
        btnUpdate.setEnabled(false);

        // Step 1: verify the old password. Step 2: set the new one.
        AuthCredential credential = EmailAuthProvider.getCredential(user.getEmail(), oldPass);
//       EmailAuthProvider.getCredential("user@gmail.com", "Hello@123");

        user.reauthenticate(credential).addOnCompleteListener(this, auth -> {
//            Authentication failed.
            if (!auth.isSuccessful()) {
                btnUpdate.setEnabled(true);
                tilOld.setError("Could not verify old password");
                Toast.makeText(this, auth.getException().getMessage(), Toast.LENGTH_LONG).show();
                return; //Stop here. Do not change the password.
            }
            user.updatePassword(newPass).addOnCompleteListener(this, update -> {
                btnUpdate.setEnabled(true);
                if (update.isSuccessful()) {
                    Toast.makeText(this, "Password changed", Toast.LENGTH_SHORT).show();
                    finish();
                } else {
                    Toast.makeText(this, "Error: " + update.getException().getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });
        });
    }
}
