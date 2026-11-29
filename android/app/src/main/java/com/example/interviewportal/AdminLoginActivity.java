package com.example.interviewportal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class AdminLoginActivity extends AppCompatActivity {

    private EditText etAdminEmail;
    private EditText etAdminPassword;
    private Button btnAdminLogin;
    private Button btnAdminBack;
    private TextView tvAdminLoginError;

    private static final String PREF_NAME = "InterviewAceAdmin";
    private static final String KEY_ADMIN_LOGGED_IN = "admin_logged_in";

    // College/demo admin credentials only.
    private static final String ADMIN_EMAIL = "admin@interviewace.com";
    private static final String ADMIN_PASSWORD = "Admin@123";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_admin_login);

        initializeViews();
        setupPasswordField();
        setupButtons();
    }

    private void initializeViews() {

        etAdminEmail = findViewById(R.id.etAdminEmail);
        etAdminPassword = findViewById(R.id.etAdminPassword);
        btnAdminLogin = findViewById(R.id.btnAdminLogin);
        btnAdminBack = findViewById(R.id.btnAdminBack);
        tvAdminLoginError = findViewById(R.id.tvAdminLoginError);
    }

    private void setupPasswordField() {

        etAdminPassword.setInputType(
                InputType.TYPE_CLASS_TEXT
                        | InputType.TYPE_TEXT_VARIATION_PASSWORD
        );
    }

    private void setupButtons() {

        btnAdminLogin.setOnClickListener(v -> loginAdmin());

        btnAdminBack.setOnClickListener(v -> finish());
    }

    private void loginAdmin() {

        String email = etAdminEmail.getText()
                .toString()
                .trim();

        String password = etAdminPassword.getText()
                .toString()
                .trim();

        tvAdminLoginError.setText("");

        if (email.isEmpty()) {

            tvAdminLoginError.setText(
                    "Please enter admin email."
            );

            etAdminEmail.requestFocus();
            return;
        }

        if (password.isEmpty()) {

            tvAdminLoginError.setText(
                    "Please enter admin password."
            );

            etAdminPassword.requestFocus();
            return;
        }

        if (!email.equalsIgnoreCase(ADMIN_EMAIL)
                || !password.equals(ADMIN_PASSWORD)) {

            tvAdminLoginError.setText(
                    "Invalid admin email or password."
            );

            Toast.makeText(
                    this,
                    "Admin login failed",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        SharedPreferences preferences =
                getSharedPreferences(
                        PREF_NAME,
                        MODE_PRIVATE
                );

        preferences.edit()
                .putBoolean(KEY_ADMIN_LOGGED_IN, true)
                .putString("admin_email", ADMIN_EMAIL)
                .putString("admin_role", "ADMIN")
                .apply();

        Toast.makeText(
                this,
                "Admin login successful",
                Toast.LENGTH_SHORT
        ).show();

        Intent intent =
                new Intent(
                        AdminLoginActivity.this,
                        AdminDashboardActivity.class
                );

        startActivity(intent);
        finish();
    }
}