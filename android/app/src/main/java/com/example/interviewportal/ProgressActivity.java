package com.example.interviewportal;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class ProgressActivity extends AppCompatActivity {

    private static final String PREF_NAME =
            "InterviewAceProfile";

    private SharedPreferences preferences;
    private InterviewAceDatabaseHelper databaseHelper;

    private TextView tvProgressWelcome;
    private TextView tvOverallScore;
    private TextView tvPerformanceLevel;
    private TextView tvTotalAttempts;

    private TextView tvHrAttempts;
    private TextView tvTechnicalAttempts;
    private TextView tvAptitudeAttempts;
    private TextView tvCommunicationAttempts;
    private TextView tvBodyLanguageAttempts;

    private TextView tvStrengths;
    private TextView tvImprovements;
    private TextView tvRecommendations;

    private Button btnProgressBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(
                R.layout.activity_progress
        );

        preferences =
                getSharedPreferences(
                        PREF_NAME,
                        Context.MODE_PRIVATE
                );

        databaseHelper = new InterviewAceDatabaseHelper(this);

        initializeViews();
        setupButtons();
        loadProgressData();
    }

    private void initializeViews() {

        tvProgressWelcome =
                findViewById(
                        R.id.tvProgressWelcome
                );

        tvOverallScore =
                findViewById(
                        R.id.tvOverallScore
                );

        tvPerformanceLevel =
                findViewById(
                        R.id.tvPerformanceLevel
                );

        tvTotalAttempts =
                findViewById(
                        R.id.tvTotalAttempts
                );

        tvHrAttempts =
                findViewById(
                        R.id.tvHrAttempts
                );

        tvTechnicalAttempts =
                findViewById(
                        R.id.tvTechnicalAttempts
                );

        tvAptitudeAttempts =
                findViewById(
                        R.id.tvAptitudeAttempts
                );

        tvCommunicationAttempts =
                findViewById(
                        R.id.tvCommunicationAttempts
                );

        tvBodyLanguageAttempts =
                findViewById(
                        R.id.tvBodyLanguageAttempts
                );

        tvStrengths =
                findViewById(
                        R.id.tvStrengths
                );

        tvImprovements =
                findViewById(
                        R.id.tvImprovements
                );

        tvRecommendations =
                findViewById(
                        R.id.tvRecommendations
                );

        btnProgressBack =
                findViewById(
                        R.id.btnProgressBack
                );
    }

    private void setupButtons() {

        if (btnProgressBack != null) {

            btnProgressBack.setOnClickListener(
                    v -> finish()
            );
        }
    }

    private void loadProgressData() {

        String name =
                preferences.getString(
                        "profile_name",
                        "Student"
                );

        if (TextUtils.isEmpty(name)) {
            name = "Student";
        }

        tvProgressWelcome.setText(
                "Here is your learning and interview progress, "
                        + name + "."
        );

        int hrAttempts =
                databaseHelper.getInterviewAttemptCountByCategory(
                        "HR"
                );

        int technicalAttempts =
                databaseHelper.getInterviewAttemptCountByCategory(
                        "Technical"
                );

        int interviewAttempts =
                databaseHelper.getInterviewAttemptCount();

        int aptitudeAttempts =
                preferences.getInt(
                        "aptitude_attempts",
                        0
                );

        int communicationAttempts =
                preferences.getInt(
                        "communication_attempts",
                        0
                );

        int bodyLanguageAttempts =
                preferences.getInt(
                        "body_language_attempts",
                        0
                );

        int totalAttempts =
                interviewAttempts +
                        aptitudeAttempts +
                        communicationAttempts +
                        bodyLanguageAttempts;

        int interviewAverage =
                (int) Math.round(
                        databaseHelper.getAverageInterviewScore()
                );

        int aptitudeTotalScore =
                preferences.getInt(
                        "aptitude_total_score",
                        0
                );

        int aptitudeTotalQuestions =
                preferences.getInt(
                        "aptitude_total_questions",
                        0
                );

        int aptitudeAverage = 0;

        if (aptitudeTotalQuestions > 0) {
            aptitudeAverage =
                    (aptitudeTotalScore * 100)
                            / aptitudeTotalQuestions;
        }

        int communicationTotalScore =
                getCommunicationTotalScore(
                        communicationAttempts
                );

        int communicationAverage = 0;

        if (communicationAttempts > 0) {
            communicationAverage =
                    communicationTotalScore /
                            communicationAttempts;
        }

        int bodyLanguageTotalScore =
                preferences.getInt(
                        "body_language_total_score",
                        0
                );

        int bodyLanguageAverage = 0;

        if (bodyLanguageAttempts > 0) {
            bodyLanguageAverage =
                    bodyLanguageTotalScore /
                            bodyLanguageAttempts;
        }

        int totalScorePoints = 0;
        int scoreCategories = 0;

        if (interviewAttempts > 0) {
            totalScorePoints += interviewAverage;
            scoreCategories++;
        }

        if (aptitudeAttempts > 0) {
            totalScorePoints += aptitudeAverage;
            scoreCategories++;
        }

        if (communicationAttempts > 0) {
            totalScorePoints += communicationAverage;
            scoreCategories++;
        }

        if (bodyLanguageAttempts > 0) {
            totalScorePoints += bodyLanguageAverage;
            scoreCategories++;
        }

        int overallScore = 0;

        if (scoreCategories > 0) {
            overallScore =
                    totalScorePoints /
                            scoreCategories;
        }

        tvOverallScore.setText(
                overallScore + "%"
        );

        tvPerformanceLevel.setText(
                getPerformanceLevel(
                        overallScore
                )
        );

        tvTotalAttempts.setText(
                String.valueOf(
                        totalAttempts
                )
        );

        tvHrAttempts.setText(
                String.valueOf(
                        hrAttempts
                )
        );

        tvTechnicalAttempts.setText(
                String.valueOf(
                        technicalAttempts
                )
        );

        tvAptitudeAttempts.setText(
                String.valueOf(
                        aptitudeAttempts
                )
        );

        tvCommunicationAttempts.setText(
                String.valueOf(
                        communicationAttempts
                )
        );

        tvBodyLanguageAttempts.setText(
                String.valueOf(
                        bodyLanguageAttempts
                )
        );

        loadPersonalizedContent(
                overallScore,
                interviewAverage,
                aptitudeAverage,
                communicationAverage,
                bodyLanguageAverage,
                hrAttempts,
                technicalAttempts,
                aptitudeAttempts,
                communicationAttempts,
                bodyLanguageAttempts
        );
    }

    private String getPerformanceLevel(
            int score
    ) {

        if (score >= 85) {

            return "Excellent Performance";

        } else if (score >= 70) {

            return "Very Good Performance";

        } else if (score >= 60) {

            return "Good Performance";

        } else if (score >= 40) {

            return "Needs Improvement";

        } else if (score > 0) {

            return "Keep Practising";

        } else {

            return "No Performance Data Yet";
        }
    }

    private void loadPersonalizedContent(
            int overallScore,
            int interviewAverage,
            int aptitudeAverage,
            int communicationAverage,
            int bodyLanguageAverage,
            int hrAttempts,
            int technicalAttempts,
            int aptitudeAttempts,
            int communicationAttempts,
            int bodyLanguageAttempts
    ) {

        String strengths;
        String improvements;
        String recommendations;

        // -----------------------------------------------------
        // STRENGTHS
        // -----------------------------------------------------

        StringBuilder strengthsBuilder =
                new StringBuilder();

        if (interviewAverage >= 80) {

            strengthsBuilder.append(
                    "• Strong interview performance\n"
            );
        }

        if (aptitudeAverage >= 80) {

            strengthsBuilder.append(
                    "• Strong aptitude problem-solving skills\n"
            );
        }

        if (communicationAverage >= 80) {

            strengthsBuilder.append(
                    "• Good communication decision-making\n"
            );
        }

        if (bodyLanguageAverage >= 80) {

            strengthsBuilder.append(
                    "• Good body-language practice score\n"
            );
        }

        if (hrAttempts > 0) {

            strengthsBuilder.append(
                    "• HR interview practice completed\n"
            );
        }

        if (technicalAttempts > 0) {

            strengthsBuilder.append(
                    "• Technical interview practice completed\n"
            );
        }

        if (aptitudeAttempts > 0) {

            strengthsBuilder.append(
                    "• Aptitude practice completed\n"
            );
        }

        if (communicationAttempts > 0) {

            strengthsBuilder.append(
                    "• Communication practice completed\n"
            );
        }

        if (bodyLanguageAttempts > 0) {

            strengthsBuilder.append(
                    "• Body-language analysis practice completed\n"
            );
        }

        if (strengthsBuilder.length() == 0) {

            strengthsBuilder.append(
                    "• You have started building your interview preparation.\n"
            );

            strengthsBuilder.append(
                    "• Keep practising regularly to create stronger performance data."
            );
        }

        strengths =
                strengthsBuilder.toString();

        // -----------------------------------------------------
        // IMPROVEMENTS
        // -----------------------------------------------------

        StringBuilder improvementsBuilder =
                new StringBuilder();

        if (interviewAverage > 0 &&
                interviewAverage < 70) {

            improvementsBuilder.append(
                    "• Improve interview answer structure\n"
            );
        }

        if (aptitudeAttempts > 0 &&
                aptitudeAverage < 70) {

            improvementsBuilder.append(
                    "• Practise aptitude questions and review explanations\n"
            );
        }

        if (communicationAttempts > 0 &&
                communicationAverage < 70) {

            improvementsBuilder.append(
                    "• Improve communication and answer clarity\n"
            );
        }

        if (bodyLanguageAttempts > 0 &&
                bodyLanguageAverage < 70) {

            improvementsBuilder.append(
                    "• Practise eye contact, posture and face visibility\n"
            );
        }

        if (hrAttempts == 0) {

            improvementsBuilder.append(
                    "• Complete an HR interview practice session\n"
            );
        }

        if (technicalAttempts == 0) {

            improvementsBuilder.append(
                    "• Complete a Technical interview practice session\n"
            );
        }

        if (aptitudeAttempts == 0) {

            improvementsBuilder.append(
                    "• Try the Aptitude Practice module\n"
            );
        }

        if (communicationAttempts == 0) {

            improvementsBuilder.append(
                    "• Try the Communication Practice module\n"
            );
        }

        if (bodyLanguageAttempts == 0) {

            improvementsBuilder.append(
                    "• Try the Body Language Analyzer module\n"
            );
        }

        if (improvementsBuilder.length() == 0) {

            improvementsBuilder.append(
                    "• Continue regular practice to maintain your performance.\n"
            );

            improvementsBuilder.append(
                    "• Try more advanced questions and review previous results."
            );
        }

        improvements =
                improvementsBuilder.toString();

        // -----------------------------------------------------
        // RECOMMENDATIONS
        // -----------------------------------------------------

        StringBuilder recommendationsBuilder =
                new StringBuilder();

        if (overallScore >= 80) {

            recommendationsBuilder.append(
                    "1. Continue practising advanced interview questions.\n"
            );

            recommendationsBuilder.append(
                    "2. Review previous performance and refine your answers.\n"
            );

            recommendationsBuilder.append(
                    "3. Analyse your resume before applying for internships or jobs.\n"
            );

            recommendationsBuilder.append(
                    "4. Maintain regular communication practice."
            );

        } else if (overallScore >= 60) {

            recommendationsBuilder.append(
                    "1. Practise interview questions regularly.\n"
            );

            recommendationsBuilder.append(
                    "2. Focus on your lowest-scoring practice area.\n"
            );

            recommendationsBuilder.append(
                    "3. Improve answer structure and time management.\n"
            );

            recommendationsBuilder.append(
                    "4. Review your results after every practice session."
            );

        } else {

            recommendationsBuilder.append(
                    "1. Start with beginner-level interview questions.\n"
            );

            recommendationsBuilder.append(
                    "2. Practise communication and technical fundamentals.\n"
            );

            recommendationsBuilder.append(
                    "3. Complete short practice sessions regularly.\n"
            );

            recommendationsBuilder.append(
                    "4. Review feedback after every attempt."
            );
        }

        recommendations =
                recommendationsBuilder.toString();

        tvStrengths.setText(
                strengths
        );

        tvImprovements.setText(
                improvements
        );

        tvRecommendations.setText(
                recommendations
        );
    }

    private int getCommunicationTotalScore(
            int attempts
    ) {

        if (attempts <= 0) {

            return 0;
        }

        int lastScore =
                preferences.getInt(
                        "last_communication_score",
                        0
                );

        return lastScore *
                attempts;
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
            databaseHelper = null;
        }

        super.onDestroy();
    }

    @Override
    protected void onResume() {

        super.onResume();

        if (preferences != null) {

            loadProgressData();
        }
    }
}