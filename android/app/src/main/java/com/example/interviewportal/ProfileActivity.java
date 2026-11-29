package com.example.interviewportal;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class ProfileActivity extends AppCompatActivity {

    private EditText etName;
    private EditText etCollege;

    private Spinner spinnerStream;
    private Spinner spinnerExperience;
    private Spinner spinnerDifficulty;

    private CheckBox cbJava;
    private CheckBox cbPython;
    private CheckBox cbDBMS;
    private CheckBox cbSQL;
    private CheckBox cbDSA;
    private CheckBox cbWeb;
    private CheckBox cbNetworking;

    private Button btnSaveProfile;

    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_profile);

        initializeViews();
        setupSpinners();
        loadExistingProfile();

        btnSaveProfile.setOnClickListener(v -> saveProfile());
    }

    private void initializeViews() {

        etName = findViewById(R.id.etName);
        etCollege = findViewById(R.id.etCollege);

        spinnerStream = findViewById(R.id.spinnerStream);
        spinnerExperience = findViewById(R.id.spinnerExperience);
        spinnerDifficulty = findViewById(R.id.spinnerDifficulty);

        cbJava = findViewById(R.id.cbJava);
        cbPython = findViewById(R.id.cbPython);
        cbDBMS = findViewById(R.id.cbDBMS);
        cbSQL = findViewById(R.id.cbSQL);
        cbDSA = findViewById(R.id.cbDSA);
        cbWeb = findViewById(R.id.cbWeb);
        cbNetworking = findViewById(R.id.cbNetworking);

        btnSaveProfile = findViewById(R.id.btnSaveProfile);

        prefs = getSharedPreferences(
                "InterviewAceData",
                MODE_PRIVATE
        );
    }

    private void setupSpinners() {

        String[] streams = {
                "Select Stream",
                "Information Technology",
                "Computer Science",
                "Electronics",
                "Mechanical",
                "Commerce",
                "Other"
        };

        String[] experienceLevels = {
                "Select Experience Level",
                "Beginner",
                "Intermediate",
                "Advanced"
        };

        String[] difficulties = {
                "Select Difficulty",
                "Easy",
                "Medium",
                "Hard",
                "Adaptive"
        };

        ArrayAdapter<String> streamAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        streams
                );

        streamAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerStream.setAdapter(streamAdapter);

        ArrayAdapter<String> experienceAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        experienceLevels
                );

        experienceAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerExperience.setAdapter(experienceAdapter);

        ArrayAdapter<String> difficultyAdapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        difficulties
                );

        difficultyAdapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinnerDifficulty.setAdapter(difficultyAdapter);
    }

    private void loadExistingProfile() {

        String savedName =
                prefs.getString("profile_name", "");

        String savedCollege =
                prefs.getString("profile_college", "");

        String savedStream =
                prefs.getString("profile_stream", "");

        String savedExperience =
                prefs.getString("profile_experience", "");

        String savedDifficulty =
                prefs.getString("profile_difficulty", "");

        etName.setText(savedName);
        etCollege.setText(savedCollege);

        selectSpinnerValue(
                spinnerStream,
                savedStream
        );

        selectSpinnerValue(
                spinnerExperience,
                savedExperience
        );

        selectSpinnerValue(
                spinnerDifficulty,
                savedDifficulty
        );

        String subjects =
                prefs.getString("profile_subjects", "");

        cbJava.setChecked(subjects.contains("Java"));
        cbPython.setChecked(subjects.contains("Python"));
        cbDBMS.setChecked(subjects.contains("DBMS"));
        cbSQL.setChecked(subjects.contains("SQL"));
        cbDSA.setChecked(subjects.contains("Data Structures and Algorithms"));
        cbWeb.setChecked(subjects.contains("Web Development"));
        cbNetworking.setChecked(subjects.contains("Computer Networking"));
    }

    private void selectSpinnerValue(
            Spinner spinner,
            String value
    ) {

        if (value == null || value.isEmpty()) {
            return;
        }

        for (int i = 0; i < spinner.getCount(); i++) {

            if (spinner.getItemAtPosition(i)
                    .toString()
                    .equals(value)) {

                spinner.setSelection(i);
                break;
            }
        }
    }

    private void saveProfile() {

        String name =
                etName.getText()
                        .toString()
                        .trim();

        String college =
                etCollege.getText()
                        .toString()
                        .trim();

        String stream =
                spinnerStream
                        .getSelectedItem()
                        .toString();

        String experience =
                spinnerExperience
                        .getSelectedItem()
                        .toString();

        String difficulty =
                spinnerDifficulty
                        .getSelectedItem()
                        .toString();

        if (name.isEmpty()) {

            etName.setError("Please enter your name");
            etName.requestFocus();
            return;
        }

        if (stream.equals("Select Stream")) {

            Toast.makeText(
                    this,
                    "Please select your stream",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (experience.equals("Select Experience Level")) {

            Toast.makeText(
                    this,
                    "Please select your experience level",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        String subjects =
                getSelectedSubjects();

        if (subjects.isEmpty()) {

            Toast.makeText(
                    this,
                    "Please select at least one practice area",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        prefs.edit()
                .putString("profile_name", name)
                .putString("profile_college", college)
                .putString("profile_stream", stream)
                .putString("profile_experience", experience)
                .putString("profile_difficulty", difficulty)
                .putString("profile_subjects", subjects)
                .putBoolean("profile_completed", true)
                .apply();

        Toast.makeText(
                this,
                "Profile saved successfully!",
                Toast.LENGTH_SHORT
        ).show();

        setResult(RESULT_OK);
        finish();
    }

    private String getSelectedSubjects() {

        StringBuilder subjects =
                new StringBuilder();

        if (cbJava.isChecked()) {
            subjects.append("Java, ");
        }

        if (cbPython.isChecked()) {
            subjects.append("Python, ");
        }

        if (cbDBMS.isChecked()) {
            subjects.append("DBMS, ");
        }

        if (cbSQL.isChecked()) {
            subjects.append("SQL, ");
        }

        if (cbDSA.isChecked()) {
            subjects.append(
                    "Data Structures and Algorithms, "
            );
        }

        if (cbWeb.isChecked()) {
            subjects.append(
                    "Web Development, "
            );
        }

        if (cbNetworking.isChecked()) {
            subjects.append(
                    "Computer Networking, "
            );
        }

        String result =
                subjects.toString().trim();

        if (result.endsWith(",")) {
            result =
                    result.substring(
                            0,
                            result.length() - 1
                    );
        }

        return result;
    }
}