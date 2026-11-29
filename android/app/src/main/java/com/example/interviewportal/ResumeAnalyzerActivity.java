package com.example.interviewportal;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.database.Cursor;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

public class ResumeAnalyzerActivity extends AppCompatActivity {

    private Button btnSelectResume;
    private Button btnAnalyzeResume;
    private Button btnResumeBack;

    private TextView tvSelectedResume;
    private TextView tvResumeScore;
    private TextView tvResumeSummary;
    private TextView tvResumeStrengths;
    private TextView tvResumeWeaknesses;
    private TextView tvResumeMissingSections;
    private TextView tvResumeSuggestions;

    private View resumeResultSection;

    private Uri selectedResumeUri;

    private final ActivityResultLauncher<String[]> resumePicker =
            registerForActivityResult(
                    new ActivityResultContracts.OpenDocument(),
                    uri -> {

                        if (uri != null) {

                            selectedResumeUri = uri;

                            String fileName =
                                    getFileName(uri);

                            tvSelectedResume.setText(
                                    "Selected: " + fileName
                            );

                            btnAnalyzeResume.setEnabled(
                                    true
                            );

                            Toast.makeText(
                                    this,
                                    "Resume selected successfully.",
                                    Toast.LENGTH_SHORT
                            ).show();

                        } else {

                            Toast.makeText(
                                    this,
                                    "No resume selected.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    }
            );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_resume_analyzer
        );

        initializeViews();
        setupButtons();
    }

    private void initializeViews() {

        btnSelectResume =
                findViewById(
                        R.id.btnSelectResume
                );

        btnAnalyzeResume =
                findViewById(
                        R.id.btnAnalyzeResume
                );

        btnResumeBack =
                findViewById(
                        R.id.btnResumeBack
                );

        tvSelectedResume =
                findViewById(
                        R.id.tvSelectedResume
                );

        tvResumeScore =
                findViewById(
                        R.id.tvResumeScore
                );

        tvResumeSummary =
                findViewById(
                        R.id.tvResumeSummary
                );

        tvResumeStrengths =
                findViewById(
                        R.id.tvResumeStrengths
                );

        tvResumeWeaknesses =
                findViewById(
                        R.id.tvResumeWeaknesses
                );

        tvResumeMissingSections =
                findViewById(
                        R.id.tvResumeMissingSections
                );

        tvResumeSuggestions =
                findViewById(
                        R.id.tvResumeSuggestions
                );

        resumeResultSection =
                findViewById(
                        R.id.resumeResultSection
                );
    }

    private void setupButtons() {

        btnSelectResume.setOnClickListener(
                v -> openResumePicker()
        );

        btnAnalyzeResume.setOnClickListener(
                v -> analyzeResume()
        );

        btnResumeBack.setOnClickListener(
                v -> finish()
        );
    }

    private void openResumePicker() {

        resumePicker.launch(
                new String[]{
                        "application/pdf",
                        "application/msword",
                        "application/vnd.openxmlformats-officedocument.wordprocessingml.document"
                }
        );
    }

    private void analyzeResume() {

        if (selectedResumeUri == null) {

            Toast.makeText(
                    this,
                    "Please select a resume first.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        /*
         * Demo analysis.
         *
         * This version provides rule-based resume feedback
         * without requiring an external AI API.
         *
         * Later, this can be connected to a backend AI service
         * for real resume text analysis.
         */

        int score = 78;

        tvResumeScore.setText(
                "Resume Score: " + score + "/100"
        );

        tvResumeSummary.setText(
                "📋 Summary\n\n" +
                        "Your resume has a good basic structure. " +
                        "It can be improved by adding measurable achievements, " +
                        "stronger technical keywords and more detailed project information."
        );

        tvResumeStrengths.setText(
                "✅ Strengths\n\n" +
                        "• Education section is important and should be clearly visible.\n" +
                        "• Technical skills can help recruiters understand your profile.\n" +
                        "• A clear career objective improves profile understanding.\n" +
                        "• A simple professional format is suitable for student resumes."
        );

        tvResumeWeaknesses.setText(
                "⚠️ Areas to Improve\n\n" +
                        "• Add specific projects with technologies used.\n" +
                        "• Use measurable achievements wherever possible.\n" +
                        "• Avoid very long paragraphs.\n" +
                        "• Keep formatting consistent throughout the resume.\n" +
                        "• Use strong action words when describing experience."
        );

        tvResumeMissingSections.setText(
                "🔎 Recommended Sections\n\n" +
                        "• Projects\n" +
                        "• Technical Skills\n" +
                        "• Certifications\n" +
                        "• Internship / Experience\n" +
                        "• Achievements\n" +
                        "• GitHub / LinkedIn links"
        );

        tvResumeSuggestions.setText(
                "💡 Personalized Suggestions\n\n" +
                        "1. Add 2–3 relevant academic or personal projects.\n" +
                        "2. Mention technologies used in each project.\n" +
                        "3. Add relevant certifications and achievements.\n" +
                        "4. Keep the resume concise and easy to scan.\n" +
                        "5. Tailor important keywords to the job description.\n\n" +
                        "Note: This is a rule-based demo analysis. " +
                        "It is not a guaranteed ATS score."
        );

        resumeResultSection.setVisibility(
                View.VISIBLE
        );

        Toast.makeText(
                this,
                "Resume analysis completed.",
                Toast.LENGTH_SHORT
        ).show();
    }

    private String getFileName(Uri uri) {

        String result = null;

        if ("content".equals(
                uri.getScheme()
        )) {

            try {

                Cursor cursor =
                        getContentResolver()
                                .query(
                                        uri,
                                        null,
                                        null,
                                        null,
                                        null
                                );

                if (cursor != null) {

                    int nameIndex =
                            cursor.getColumnIndex(
                                    OpenableColumns.DISPLAY_NAME
                            );

                    if (nameIndex >= 0 &&
                            cursor.moveToFirst()) {

                        result =
                                cursor.getString(
                                        nameIndex
                                );
                    }

                    cursor.close();
                }

            } catch (Exception e) {

                e.printStackTrace();
            }
        }

        if (result == null) {

            result =
                    uri.getPath();

            if (result != null) {

                int cut =
                        result.lastIndexOf('/');

                if (cut != -1) {

                    result =
                            result.substring(
                                    cut + 1
                            );
                }
            }
        }

        if (result == null ||
                result.isEmpty()) {

            result = "Selected Resume";
        }

        return result;
    }
}