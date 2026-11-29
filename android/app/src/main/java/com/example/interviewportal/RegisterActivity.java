package com.example.interviewportal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class RegisterActivity extends AppCompatActivity {

    private EditText etFullName;
    private EditText etEmail;
    private EditText etPassword;
    private EditText etConfirmPassword;
    private EditText etSkills;

    private Spinner spinnerEducation;
    private Spinner spinnerStream;
    private Spinner spinnerLevel;

    private Button btnRegister;
    private Button btnGoToLogin;

    private SharedPreferences preferences;
    private InterviewAceDatabaseHelper databaseHelper;

    private static final String PREF_NAME = "InterviewAceProfile";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_register);

        preferences = getSharedPreferences(
                PREF_NAME,
                MODE_PRIVATE
        );

        databaseHelper = new InterviewAceDatabaseHelper(this);

        initializeViews();
        setupSpinners();
        setupButtons();
    }

    private void initializeViews() {

        etFullName = findViewById(R.id.etFullName);
        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        etSkills = findViewById(R.id.etSkills);

        spinnerEducation = findViewById(R.id.spinnerEducation);
        spinnerStream = findViewById(R.id.spinnerStream);
        spinnerLevel = findViewById(R.id.spinnerLevel);

        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.btnGoToLogin);
    }

    private void setupSpinners() {

        String[] educationOptions = {
                "Select Education Level",
                "Diploma",
                "Undergraduate",
                "Postgraduate"
        };

        String[] streamOptions = {
                "Select Stream",
                "Information Technology",
                "Computer Science",
                "Engineering",
                "Commerce",
                "Arts",
                "Science",
                "Other"
        };

        String[] levelOptions = {
                "Select Skill Level",
                "Beginner",
                "Intermediate",
                "Advanced"
        };

        ArrayAdapter<String> educationAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        educationOptions
                );

        educationAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerEducation.setAdapter(educationAdapter);

        ArrayAdapter<String> streamAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        streamOptions
                );

        streamAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerStream.setAdapter(streamAdapter);

        ArrayAdapter<String> levelAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        levelOptions
                );

        levelAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerLevel.setAdapter(levelAdapter);
    }

    private void setupButtons() {

        btnRegister.setOnClickListener(
                view -> registerUser()
        );

        btnGoToLogin.setOnClickListener(
                view -> goToLogin()
        );
    }

    private void registerUser() {

        String fullName =
                etFullName.getText()
                        .toString()
                        .trim();

        String email =
                etEmail.getText()
                        .toString()
                        .trim();

        String password =
                etPassword.getText()
                        .toString();

        String confirmPassword =
                etConfirmPassword.getText()
                        .toString();

        String skills =
                etSkills.getText()
                        .toString()
                        .trim();

        String education =
                spinnerEducation.getSelectedItem()
                        .toString();

        String stream =
                spinnerStream.getSelectedItem()
                        .toString();

        String level =
                spinnerLevel.getSelectedItem()
                        .toString();

        // =========================================================
        // NAME VALIDATION
        // =========================================================

        if (TextUtils.isEmpty(fullName)) {

            etFullName.setError(
                    "Enter your full name"
            );

            etFullName.requestFocus();
            return;
        }

        if (fullName.length() < 2) {

            etFullName.setError(
                    "Name must contain at least 2 characters"
            );

            etFullName.requestFocus();
            return;
        }

        if (fullName.length() > 60) {

            etFullName.setError(
                    "Name is too long"
            );

            etFullName.requestFocus();
            return;
        }

        // Allows letters, spaces, dots, apostrophes and hyphens.
        if (!fullName.matches(
                "^[\\p{L}][\\p{L} .'-]*$"
        )) {

            etFullName.setError(
                    "Enter a valid name using letters only"
            );

            etFullName.requestFocus();
            return;
        }

        // =========================================================
        // EMAIL VALIDATION
        // =========================================================

        if (TextUtils.isEmpty(email)) {

            etEmail.setError(
                    "Enter your email address"
            );

            etEmail.requestFocus();
            return;
        }

        if (!email.contains("@")) {

            etEmail.setError(
                    "Email must contain @"
            );

            etEmail.requestFocus();
            return;
        }

        if (!email.contains(".")) {

            etEmail.setError(
                    "Enter a valid email with a domain"
            );

            etEmail.requestFocus();
            return;
        }

        if (!Patterns.EMAIL_ADDRESS
                .matcher(email)
                .matches()) {

            etEmail.setError(
                    "Enter a valid email address"
            );

            etEmail.requestFocus();
            return;
        }

        // =========================================================
        // PASSWORD VALIDATION
        // =========================================================

        if (TextUtils.isEmpty(password)) {

            etPassword.setError(
                    "Create a password"
            );

            etPassword.requestFocus();
            return;
        }

        if (password.length() < 6) {

            etPassword.setError(
                    "Password must contain at least 6 characters"
            );

            etPassword.requestFocus();
            return;
        }

        if (password.length() > 50) {

            etPassword.setError(
                    "Password is too long"
            );

            etPassword.requestFocus();
            return;
        }

        // =========================================================
        // CONFIRM PASSWORD VALIDATION
        // =========================================================

        if (TextUtils.isEmpty(confirmPassword)) {

            etConfirmPassword.setError(
                    "Confirm your password"
            );

            etConfirmPassword.requestFocus();
            return;
        }

        if (!password.equals(confirmPassword)) {

            etConfirmPassword.setError(
                    "Passwords do not match"
            );

            etConfirmPassword.requestFocus();
            return;
        }

        // =========================================================
        // EDUCATION VALIDATION
        // =========================================================

        if (education.equals(
                "Select Education Level"
        )) {

            Toast.makeText(
                    this,
                    "Please select your education level.",
                    Toast.LENGTH_SHORT
            ).show();

            spinnerEducation.requestFocus();
            return;
        }

        // =========================================================
        // STREAM VALIDATION
        // =========================================================

        if (stream.equals(
                "Select Stream"
        )) {

            Toast.makeText(
                    this,
                    "Please select your stream.",
                    Toast.LENGTH_SHORT
            ).show();

            spinnerStream.requestFocus();
            return;
        }

        // =========================================================
        // SKILLS VALIDATION
        // =========================================================

        if (TextUtils.isEmpty(skills)) {

            etSkills.setError(
                    "Enter at least one technical skill"
            );

            etSkills.requestFocus();
            return;
        }

        if (skills.length() < 2) {

            etSkills.setError(
                    "Enter a valid technical skill"
            );

            etSkills.requestFocus();
            return;
        }

        if (skills.length() > 250) {

            etSkills.setError(
                    "Skills information is too long"
            );

            etSkills.requestFocus();
            return;
        }

        // =========================================================
        // LEVEL VALIDATION
        // =========================================================

        if (level.equals(
                "Select Skill Level"
        )) {

            Toast.makeText(
                    this,
                    "Please select your skill level.",
                    Toast.LENGTH_SHORT
            ).show();

            spinnerLevel.requestFocus();
            return;
        }

        // =========================================================
        // DUPLICATE EMAIL CHECK
        // =========================================================

        if (databaseHelper.userExists(email)) {

            Toast.makeText(
                    this,
                    "An account with this email already exists.",
                    Toast.LENGTH_LONG
            ).show();

            etEmail.setError(
                    "Email already registered"
            );

            etEmail.requestFocus();
            return;
        }

        // =========================================================
        // REGISTER USER
        // =========================================================

        String registeredDate =
                new SimpleDateFormat(
                        "dd MMM yyyy, hh:mm a",
                        Locale.getDefault()
                ).format(new Date());

        long userId =
                databaseHelper.addUser(
                        fullName,
                        email,
                        education,
                        stream,
                        skills,
                        level,
                        registeredDate
                );

        if (userId == -1) {

            Toast.makeText(
                    this,
                    "Registration failed. Please try again.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        // =========================================================
        // SAVE PROFILE
        // =========================================================

        SharedPreferences.Editor editor =
                preferences.edit();

        editor.putString(
                "profile_name",
                fullName
        );

        editor.putString(
                "profile_email",
                email
        );

        editor.putString(
                "profile_password",
                password
        );

        editor.putString(
                "profile_education",
                education
        );

        editor.putString(
                "profile_stream",
                stream
        );

        editor.putString(
                "profile_skills",
                skills
        );

        editor.putString(
                "profile_level",
                level
        );

        editor.putBoolean(
                "profile_registered",
                true
        );

        editor.putBoolean(
                "is_logged_in",
                true
        );

        editor.putString(
                "username",
                fullName
        );

        editor.putString(
                "user_role",
                "USER"
        );

        editor.apply();

        Toast.makeText(
                this,
                "Registration successful!",
                Toast.LENGTH_SHORT
        ).show();

        // =========================================================
        // OPEN DASHBOARD
        // =========================================================

        Intent intent =
                new Intent(
                        RegisterActivity.this,
                        MainActivity.class
                );

        intent.putExtra(
                "registration_complete",
                true
        );

        startActivity(intent);

        finish();
    }

    private void goToLogin() {

        Intent intent =
                new Intent(
                        RegisterActivity.this,
                        MainActivity.class
                );

        startActivity(intent);

        finish();
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
        }

        super.onDestroy();
    }
}