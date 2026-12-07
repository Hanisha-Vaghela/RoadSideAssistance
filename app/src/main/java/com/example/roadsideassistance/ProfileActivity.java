package com.example.roadsideassistance;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.regex.Pattern;

public class ProfileActivity extends AppCompatActivity {

    private static final Pattern PHONE_PATTERN = Pattern.compile("^[6-9]\\d{9}$");
    private TextView tvName, tvEmail, tvPhone;
    private View viewGroup, editGroup;
    private TextInputLayout tilName, tilPhone;
    private TextInputEditText etName, etPhone;
    private MaterialButton btnEdit, btnSave, btnCancel;

    private DocumentReference userRef;
    private String currentName = "", currentPhone = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        tvName = findViewById(R.id.tv_profile_name);
        tvEmail = findViewById(R.id.tv_profile_email);
        tvPhone = findViewById(R.id.tv_profile_phone);
        viewGroup = findViewById(R.id.group_view);
        editGroup = findViewById(R.id.group_edit);
        tilName = findViewById(R.id.til_edit_name);
        tilPhone = findViewById(R.id.til_edit_phone);
        etName = findViewById(R.id.et_edit_name);
        etPhone = findViewById(R.id.et_edit_phone);
        btnEdit = findViewById(R.id.btn_edit_profile);
        btnSave = findViewById(R.id.btn_save_profile);
        btnCancel = findViewById(R.id.btn_cancel_edit);

        findViewById(R.id.iv_back).setOnClickListener(v -> finish());

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null) {
            Toast.makeText(this, "Please log in again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // The profile lives at users/{UID}, the same document Signup creates
        userRef = FirebaseFirestore.getInstance().collection("users").document(user.getUid());
        tvEmail.setText(user.getEmail());

        btnEdit.setOnClickListener(v -> showEditMode(true));
        btnCancel.setOnClickListener(v -> showEditMode(false));
        btnSave.setOnClickListener(v -> saveProfile());

        loadProfile();
    }

    // Reads the latest data from Firestore every time the screen opens
    private void loadProfile() {
        btnEdit.setEnabled(false);
        userRef.get().addOnCompleteListener(this, task -> {
            if (!task.isSuccessful()) {
                Toast.makeText(this, "Could not load profile: " + task.getException().getMessage(),
                        Toast.LENGTH_LONG).show();
                return;
            }
            if (task.getResult().exists()) {
                currentName = valueOf(task.getResult().getString("name"));
                currentPhone = valueOf(task.getResult().getString("phone"));
                showValues();
                btnEdit.setEnabled(true);
            } else {
                Toast.makeText(this, "No profile found for this account", Toast.LENGTH_LONG).show();
            }
        });
    }

    private void showValues() {
        tvName.setText(currentName);
        tvPhone.setText(currentPhone.isEmpty() ? "" : "+91 " + currentPhone);
    }

    private void showEditMode(boolean editing) {
        viewGroup.setVisibility(editing ? View.GONE : View.VISIBLE);
        editGroup.setVisibility(editing ? View.VISIBLE : View.GONE);
        if (editing) {
            etName.setText(currentName);
            etPhone.setText(currentPhone);
            tilName.setError(null);
            tilPhone.setError(null);
        }
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();

        tilName.setError(null);
        tilPhone.setError(null);

        // Same rules as the signup screen
        if (name.length() < 3) {
            tilName.setError("Name must be at least 3 characters");
            return;
        }
        if (!PHONE_PATTERN.matcher(phone).matches()) {
            tilPhone.setError("Enter a valid 10-digit number");
            return;
        }

        btnSave.setEnabled(false);

        // update() changes only these two fields and keeps email as it is
        Map<String, Object> changes = new HashMap<>();
        changes.put("name", name);
        changes.put("phone", phone);

        userRef.update(changes).addOnCompleteListener(this, task -> {
            btnSave.setEnabled(true);
            if (task.isSuccessful()) {
                currentName = name;
                currentPhone = phone;
                showValues();
                showEditMode(false);
                Toast.makeText(this, "Profile updated", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Update failed: " + task.getException().getMessage(),
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private String valueOf(String s) {
        return s == null ? "" : s;
    }
}
