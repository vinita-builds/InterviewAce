package com.example.interviewportal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class AdminDashboardActivity extends AppCompatActivity {

    private static final String ADMIN_PREF = "InterviewAceAdmin";
    private static final String PROFILE_PREF = "InterviewAceProfile";

    private TextView tvAdminWelcome;
    private TextView tvTotalUsers;
    private TextView tvHrAttempts;
    private TextView tvTechnicalAttempts;
    private TextView tvAptitudeAttempts;
    private TextView tvCommunicationAttempts;
    private TextView tvBodyLanguageAttempts;
    private TextView tvResumeAnalyses;
    private TextView tvAverageInterviewScore;

    private Button btnAdminUsers;
    private Button btnAdminAnalytics;
    private Button btnAdminQuestions;
    private Button btnAdminLogout;

    private InterviewAceDatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!isAdminLoggedIn()) {
            redirectToAdminLogin();
            return;
        }

        setContentView(R.layout.activity_admin_dashboard);

        databaseHelper = new InterviewAceDatabaseHelper(this);

        initializeViews();
        setupButtons();
        loadDashboardData();
    }

    @Override
    protected void onResume() {
        super.onResume();

        if (!isAdminLoggedIn()) {
            redirectToAdminLogin();
            return;
        }

        if (tvTotalUsers != null) {
            loadDashboardData();
        }
    }

    private boolean isAdminLoggedIn() {
        SharedPreferences preferences =
                getSharedPreferences(
                        ADMIN_PREF,
                        MODE_PRIVATE
                );

        boolean loggedIn =
                preferences.getBoolean(
                        "admin_logged_in",
                        false
                );

        String role =
                preferences.getString(
                        "admin_role",
                        ""
                );

        return loggedIn && "ADMIN".equals(role);
    }

    private void redirectToAdminLogin() {
        Intent intent =
                new Intent(
                        this,
                        AdminLoginActivity.class
                );

        startActivity(intent);
        finish();
    }

    private void initializeViews() {
        tvAdminWelcome =
                findViewById(R.id.tvAdminWelcome);

        tvTotalUsers =
                findViewById(R.id.tvTotalUsers);

        tvHrAttempts =
                findViewById(R.id.tvAdminHrAttempts);

        tvTechnicalAttempts =
                findViewById(R.id.tvAdminTechnicalAttempts);

        tvAptitudeAttempts =
                findViewById(R.id.tvAdminAptitudeAttempts);

        tvCommunicationAttempts =
                findViewById(R.id.tvAdminCommunicationAttempts);

        tvBodyLanguageAttempts =
                findViewById(R.id.tvAdminBodyLanguageAttempts);

        tvResumeAnalyses =
                findViewById(R.id.tvAdminResumeAnalyses);

        tvAverageInterviewScore =
                findViewById(R.id.tvAdminAverageInterviewScore);

        btnAdminUsers =
                findViewById(R.id.btnAdminUsers);

        btnAdminAnalytics =
                findViewById(R.id.btnAdminAnalytics);

        btnAdminQuestions =
                findViewById(R.id.btnAdminQuestions);

        btnAdminLogout =
                findViewById(R.id.btnAdminLogout);
    }

    private void setupButtons() {

        btnAdminUsers.setOnClickListener(v -> {
            Intent intent =
                    new Intent(
                            AdminDashboardActivity.this,
                            UserManagementActivity.class
                    );

            startActivity(intent);
        });

        btnAdminAnalytics.setOnClickListener(v ->
                showAnalytics()
        );

        btnAdminQuestions.setOnClickListener(v ->
                showQuestionManagement()
        );

        btnAdminLogout.setOnClickListener(v ->
                logoutAdmin()
        );
    }

    private void loadDashboardData() {
        SharedPreferences profile =
                getSharedPreferences(
                        PROFILE_PREF,
                        MODE_PRIVATE
                );

        SharedPreferences adminPreferences =
                getSharedPreferences(
                        ADMIN_PREF,
                        MODE_PRIVATE
                );

        String adminEmail =
                adminPreferences.getString(
                        "admin_email",
                        "admin@interviewace.com"
                );

        tvAdminWelcome.setText(
                "Welcome, Administrator\n" + adminEmail
        );

        int totalUsers = 0;
        int hrAttempts = 0;
        int technicalAttempts = 0;
        int aptitudeAttempts = 0;
        int communicationAttempts = 0;
        int bodyLanguageAttempts = 0;
        int resumeAnalyses = 0;
        double averageInterviewScore = 0.0;

        if (databaseHelper != null) {
            totalUsers = databaseHelper.getUserCount();
            hrAttempts = databaseHelper.getInterviewAttemptCountByCategory("HR");
            technicalAttempts = databaseHelper.getInterviewAttemptCountByCategory("Technical");
            averageInterviewScore = databaseHelper.getAverageInterviewScore();
        }

        aptitudeAttempts =
                profile.getInt(
                        "aptitude_attempts",
                        0
                );

        communicationAttempts =
                profile.getInt(
                        "communication_attempts",
                        0
                );

        bodyLanguageAttempts =
                profile.getInt(
                        "body_language_attempts",
                        0
                );

        resumeAnalyses =
                profile.getInt(
                        "resume_analysis_attempts",
                        0
                );

        tvTotalUsers.setText(
                String.valueOf(totalUsers)
        );

        tvHrAttempts.setText(
                String.valueOf(hrAttempts)
        );

        tvTechnicalAttempts.setText(
                String.valueOf(technicalAttempts)
        );

        tvAptitudeAttempts.setText(
                String.valueOf(aptitudeAttempts)
        );

        tvCommunicationAttempts.setText(
                String.valueOf(communicationAttempts)
        );

        tvBodyLanguageAttempts.setText(
                String.valueOf(bodyLanguageAttempts)
        );

        tvResumeAnalyses.setText(
                String.valueOf(resumeAnalyses)
        );

        tvAverageInterviewScore.setText(
                String.format(
                        java.util.Locale.US,
                        "%.1f%%",
                        averageInterviewScore
                )
        );
    }

    private void showAnalytics() {
        SharedPreferences profile =
                getSharedPreferences(PROFILE_PREF, MODE_PRIVATE);

        int hr = 0;
        int technical = 0;
        int aptitude = profile.getInt("aptitude_attempts", 0);
        int communication = profile.getInt("communication_attempts", 0);
        int bodyLanguage = profile.getInt("body_language_attempts", 0);
        int resume = profile.getInt("resume_analysis_attempts", 0);

        double averageInterviewScore = 0.0;
        int totalInterviewQuestions = 0;
        int totalCorrectInterviewAnswers = 0;
        int totalTimedOutInterviewQuestions = 0;

        if (databaseHelper != null) {
            hr = databaseHelper.getInterviewAttemptCountByCategory("HR");
            technical = databaseHelper.getInterviewAttemptCountByCategory("Technical");
            averageInterviewScore = databaseHelper.getAverageInterviewScore();
            totalInterviewQuestions = databaseHelper.getTotalInterviewQuestionsAnswered();
            totalCorrectInterviewAnswers = databaseHelper.getTotalCorrectInterviewAnswers();
            totalTimedOutInterviewQuestions = databaseHelper.getTotalTimedOutInterviewQuestions();
        }

        int total = hr + technical + aptitude + communication + bodyLanguage + resume;
        int maximum = Math.max(hr, Math.max(technical, Math.max(aptitude,
                Math.max(communication, Math.max(bodyLanguage, resume)))));

        String mostUsed;
        if (total == 0) {
            mostUsed = "No activity yet.";
        } else if (maximum == hr) {
            mostUsed = "HR Interview";
        } else if (maximum == technical) {
            mostUsed = "Technical Interview";
        } else if (maximum == aptitude) {
            mostUsed = "Aptitude";
        } else if (maximum == communication) {
            mostUsed = "Communication Practice";
        } else if (maximum == bodyLanguage) {
            mostUsed = "Body Language Analyzer";
        } else {
            mostUsed = "Resume Analyzer";
        }

        String analyticsMessage =
                "Total Practice Activities: " + total
                        + "\n\nHR Interviews: " + hr
                        + "\nTechnical Interviews: " + technical
                        + "\nAptitude Sessions: " + aptitude
                        + "\nCommunication Sessions: " + communication
                        + "\nBody Language Sessions: " + bodyLanguage
                        + "\nResume Analyses: " + resume
                        + "\n\nAverage Interview Score: "
                        + String.format(java.util.Locale.US, "%.1f%%", averageInterviewScore)
                        + "\nInterview Questions Recorded: " + totalInterviewQuestions
                        + "\nCorrect Interview Answers Recorded: " + totalCorrectInterviewAnswers
                        + "\nInterview Timeouts: " + totalTimedOutInterviewQuestions
                        + "\n\nMost Used Feature: " + mostUsed;

        new AlertDialog.Builder(this)
                .setTitle("Application Analytics")
                .setMessage(analyticsMessage)
                .setPositiveButton("CLOSE", null)
                .show();
    }

    private void showQuestionManagement() {

        int totalQuestions =
                databaseHelper.getQuestionCount();

        new AlertDialog.Builder(this)
                .setTitle("Question Management")
                .setMessage(
                        "Total Questions: "
                                + totalQuestions
                                + "\n\nChoose an action."
                )
                .setPositiveButton(
                        "VIEW ALL QUESTIONS",
                        (dialog, which) ->
                                showAllQuestions()
                )
                .setNegativeButton(
                        "ADD NEW QUESTION",
                        (dialog, which) ->
                                showAddQuestionDialog()
                )
                .setNeutralButton(
                        "CLOSE",
                        null
                )
                .show();
    }

    private void showAllQuestions() {

        Cursor cursor =
                databaseHelper.getAllQuestions();

        if (cursor == null ||
                cursor.getCount() == 0) {

            if (cursor != null) {
                cursor.close();
            }

            new AlertDialog.Builder(this)
                    .setTitle("Questions")
                    .setMessage(
                            "No questions found in the database."
                    )
                    .setPositiveButton(
                            "OK",
                            null
                    )
                    .show();

            return;
        }

        int idIndex =
                cursor.getColumnIndex("id");

        int categoryIndex =
                cursor.getColumnIndex("category");

        int questionIndex =
                cursor.getColumnIndex("question");

        int optionAIndex =
                cursor.getColumnIndex("option_a");

        int optionBIndex =
                cursor.getColumnIndex("option_b");

        int optionCIndex =
                cursor.getColumnIndex("option_c");

        int optionDIndex =
                cursor.getColumnIndex("option_d");

        int correctIndex =
                cursor.getColumnIndex("correct_answer");

        int explanationIndex =
                cursor.getColumnIndex("explanation");

        int difficultyIndex =
                cursor.getColumnIndex("difficulty");

        StringBuilder questionList =
                new StringBuilder();

        while (cursor.moveToNext()) {

            long id =
                    cursor.getLong(idIndex);

            String category =
                    cursor.getString(categoryIndex);

            String question =
                    cursor.getString(questionIndex);

            String optionA =
                    cursor.getString(optionAIndex);

            String optionB =
                    cursor.getString(optionBIndex);

            String optionC =
                    cursor.getString(optionCIndex);

            String optionD =
                    cursor.getString(optionDIndex);

            String correct =
                    cursor.getString(correctIndex);

            String explanation =
                    cursor.getString(explanationIndex);

            String difficulty =
                    cursor.getString(difficultyIndex);

            questionList
                    .append("ID: ")
                    .append(id)
                    .append("\n")
                    .append("Category: ")
                    .append(category)
                    .append("\n")
                    .append("Question: ")
                    .append(question)
                    .append("\n")
                    .append("A. ")
                    .append(optionA)
                    .append("\n")
                    .append("B. ")
                    .append(optionB)
                    .append("\n")
                    .append("C. ")
                    .append(optionC)
                    .append("\n")
                    .append("D. ")
                    .append(optionD)
                    .append("\n")
                    .append("Correct Answer: ")
                    .append(correct)
                    .append("\n")
                    .append("Difficulty: ")
                    .append(difficulty)
                    .append("\n")
                    .append("Explanation: ")
                    .append(explanation)
                    .append("\n\n");
        }

        cursor.close();

        new AlertDialog.Builder(this)
                .setTitle(
                        "All Questions"
                )
                .setMessage(
                        questionList.toString()
                )
                .setPositiveButton(
                        "CLOSE",
                        null
                )
                .show();
    }

    private void showAddQuestionDialog() {

        LinearLayout formLayout =
                createQuestionFormLayout();

        Spinner categorySpinner =
                (Spinner) formLayout.getChildAt(0);

        EditText questionInput =
                (EditText) formLayout.getChildAt(1);

        EditText optionAInput =
                (EditText) formLayout.getChildAt(2);

        EditText optionBInput =
                (EditText) formLayout.getChildAt(3);

        EditText optionCInput =
                (EditText) formLayout.getChildAt(4);

        EditText optionDInput =
                (EditText) formLayout.getChildAt(5);

        Spinner correctSpinner =
                (Spinner) formLayout.getChildAt(6);

        EditText explanationInput =
                (EditText) formLayout.getChildAt(7);

        Spinner difficultySpinner =
                (Spinner) formLayout.getChildAt(8);

        ScrollView scrollView =
                new ScrollView(this);

        scrollView.setPadding(
                10,
                10,
                10,
                10
        );

        scrollView.addView(formLayout);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle(
                                "Add New Question"
                        )
                        .setView(scrollView)
                        .setNegativeButton(
                                "CANCEL",
                                null
                        )
                        .setPositiveButton(
                                "ADD",
                                null
                        )
                        .create();

        dialog.setOnShowListener(d -> {

            Button addButton =
                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    );

            addButton.setOnClickListener(v -> {

                String category =
                        categorySpinner
                                .getSelectedItem()
                                .toString();

                String question =
                        questionInput
                                .getText()
                                .toString()
                                .trim();

                String optionA =
                        optionAInput
                                .getText()
                                .toString()
                                .trim();

                String optionB =
                        optionBInput
                                .getText()
                                .toString()
                                .trim();

                String optionC =
                        optionCInput
                                .getText()
                                .toString()
                                .trim();

                String optionD =
                        optionDInput
                                .getText()
                                .toString()
                                .trim();

                String correct =
                        correctSpinner
                                .getSelectedItem()
                                .toString();

                String explanation =
                        explanationInput
                                .getText()
                                .toString()
                                .trim();

                String difficulty =
                        difficultySpinner
                                .getSelectedItem()
                                .toString();

                if (question.isEmpty()
                        || optionA.isEmpty()
                        || optionB.isEmpty()
                        || optionC.isEmpty()
                        || optionD.isEmpty()
                        || explanation.isEmpty()) {

                    Toast.makeText(
                            this,
                            "Please fill all fields.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                long result =
                        databaseHelper.addQuestion(
                                category,
                                question,
                                optionA,
                                optionB,
                                optionC,
                                optionD,
                                correct,
                                explanation,
                                difficulty
                        );

                if (result > 0) {

                    Toast.makeText(
                            this,
                            "Question added successfully.",
                            Toast.LENGTH_SHORT
                    ).show();

                    dialog.dismiss();

                } else {

                    Toast.makeText(
                            this,
                            "Failed to add question.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });

        dialog.show();
    }

    private void showEditQuestionDialog(
            long id,
            String oldCategory,
            String oldQuestion,
            String oldOptionA,
            String oldOptionB,
            String oldOptionC,
            String oldOptionD,
            String oldCorrect,
            String oldExplanation,
            String oldDifficulty
    ) {

        LinearLayout formLayout =
                createQuestionFormLayout();

        Spinner categorySpinner =
                (Spinner) formLayout.getChildAt(0);

        EditText questionInput =
                (EditText) formLayout.getChildAt(1);

        EditText optionAInput =
                (EditText) formLayout.getChildAt(2);

        EditText optionBInput =
                (EditText) formLayout.getChildAt(3);

        EditText optionCInput =
                (EditText) formLayout.getChildAt(4);

        EditText optionDInput =
                (EditText) formLayout.getChildAt(5);

        Spinner correctSpinner =
                (Spinner) formLayout.getChildAt(6);

        EditText explanationInput =
                (EditText) formLayout.getChildAt(7);

        Spinner difficultySpinner =
                (Spinner) formLayout.getChildAt(8);

        questionInput.setText(
                oldQuestion
        );

        optionAInput.setText(
                oldOptionA
        );

        optionBInput.setText(
                oldOptionB
        );

        optionCInput.setText(
                oldOptionC
        );

        optionDInput.setText(
                oldOptionD
        );

        explanationInput.setText(
                oldExplanation
        );

        setSpinnerValue(
                categorySpinner,
                oldCategory
        );

        setSpinnerValue(
                correctSpinner,
                oldCorrect
        );

        setSpinnerValue(
                difficultySpinner,
                oldDifficulty
        );

        ScrollView scrollView =
                new ScrollView(this);

        scrollView.setPadding(
                10,
                10,
                10,
                10
        );

        scrollView.addView(formLayout);

        AlertDialog dialog =
                new AlertDialog.Builder(this)
                        .setTitle(
                                "Edit Question"
                        )
                        .setView(scrollView)
                        .setNegativeButton(
                                "CANCEL",
                                null
                        )
                        .setPositiveButton(
                                "UPDATE",
                                null
                        )
                        .create();

        dialog.setOnShowListener(d -> {

            Button updateButton =
                    dialog.getButton(
                            AlertDialog.BUTTON_POSITIVE
                    );

            updateButton.setOnClickListener(v -> {

                String category =
                        categorySpinner
                                .getSelectedItem()
                                .toString();

                String question =
                        questionInput
                                .getText()
                                .toString()
                                .trim();

                String optionA =
                        optionAInput
                                .getText()
                                .toString()
                                .trim();

                String optionB =
                        optionBInput
                                .getText()
                                .toString()
                                .trim();

                String optionC =
                        optionCInput
                                .getText()
                                .toString()
                                .trim();

                String optionD =
                        optionDInput
                                .getText()
                                .toString()
                                .trim();

                String correct =
                        correctSpinner
                                .getSelectedItem()
                                .toString();

                String explanation =
                        explanationInput
                                .getText()
                                .toString()
                                .trim();

                String difficulty =
                        difficultySpinner
                                .getSelectedItem()
                                .toString();

                if (question.isEmpty()
                        || optionA.isEmpty()
                        || optionB.isEmpty()
                        || optionC.isEmpty()
                        || optionD.isEmpty()
                        || explanation.isEmpty()) {

                    Toast.makeText(
                            this,
                            "Please fill all fields.",
                            Toast.LENGTH_SHORT
                    ).show();

                    return;
                }

                int result =
                        databaseHelper.updateQuestion(
                                (int) id,
                                category,
                                question,
                                optionA,
                                optionB,
                                optionC,
                                optionD,
                                correct,
                                explanation,
                                difficulty
                        );

                if (result > 0) {

                    Toast.makeText(
                            this,
                            "Question updated successfully.",
                            Toast.LENGTH_SHORT
                    ).show();

                    dialog.dismiss();

                } else {

                    Toast.makeText(
                            this,
                            "Failed to update question.",
                            Toast.LENGTH_SHORT
                    ).show();
                }
            });
        });

        dialog.show();
    }

    private LinearLayout createQuestionFormLayout() {

        LinearLayout formLayout =
                new LinearLayout(this);

        formLayout.setOrientation(
                LinearLayout.VERTICAL
        );

        formLayout.setPadding(
                20,
                10,
                20,
                10
        );

        Spinner categorySpinner =
                createSpinner(
                        new String[]{
                                "HR",
                                "Technical",
                                "Quantitative Aptitude",
                                "Logical Reasoning",
                                "Verbal Ability",
                                "Data Interpretation"
                        }
                );

        EditText questionInput =
                createEditText("Question");

        EditText optionAInput =
                createEditText("Option A");

        EditText optionBInput =
                createEditText("Option B");

        EditText optionCInput =
                createEditText("Option C");

        EditText optionDInput =
                createEditText("Option D");

        Spinner correctSpinner =
                createSpinner(
                        new String[]{
                                "A",
                                "B",
                                "C",
                                "D"
                        }
                );

        EditText explanationInput =
                createEditText("Explanation");

        Spinner difficultySpinner =
                createSpinner(
                        new String[]{
                                "Beginner",
                                "Intermediate",
                                "Advanced"
                        }
                );

        formLayout.addView(
                categorySpinner
        );

        formLayout.addView(
                questionInput
        );

        formLayout.addView(
                optionAInput
        );

        formLayout.addView(
                optionBInput
        );

        formLayout.addView(
                optionCInput
        );

        formLayout.addView(
                optionDInput
        );

        formLayout.addView(
                correctSpinner
        );

        formLayout.addView(
                explanationInput
        );

        formLayout.addView(
                difficultySpinner
        );

        return formLayout;
    }

    private EditText createEditText(
            String hint
    ) {

        EditText editText =
                new EditText(this);

        editText.setHint(hint);

        editText.setTextSize(15);

        editText.setPadding(
                20,
                15,
                20,
                15
        );

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(
                0,
                8,
                0,
                8
        );

        editText.setLayoutParams(
                params
        );

        if (hint.equals("Question")
                || hint.equals("Explanation")) {

            editText.setInputType(
                    InputType.TYPE_CLASS_TEXT |
                            InputType.TYPE_TEXT_FLAG_MULTI_LINE
            );

            editText.setMinLines(3);

            editText.setGravity(
                    Gravity.TOP
            );
        }

        return editText;
    }

    private Spinner createSpinner(
            String[] values
    ) {

        Spinner spinner =
                new Spinner(this);

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_spinner_item,
                        values
                );

        adapter.setDropDownViewResource(
                android.R.layout.simple_spinner_dropdown_item
        );

        spinner.setAdapter(adapter);

        LinearLayout.LayoutParams params =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        params.setMargins(
                0,
                8,
                0,
                8
        );

        spinner.setLayoutParams(
                params
        );

        return spinner;
    }

    private void setSpinnerValue(
            Spinner spinner,
            String value
    ) {

        ArrayAdapter adapter =
                (ArrayAdapter) spinner.getAdapter();

        for (int i = 0;
             i < adapter.getCount();
             i++) {

            if (value.equals(
                    adapter.getItem(i).toString()
            )) {

                spinner.setSelection(i);
                break;
            }
        }
    }

    private void confirmDeleteQuestion(
            long questionId
    ) {

        new AlertDialog.Builder(this)
                .setTitle(
                        "Delete Question"
                )
                .setMessage(
                        "Are you sure you want to delete this question?"
                )
                .setNegativeButton(
                        "CANCEL",
                        null
                )
                .setPositiveButton(
                        "DELETE",
                        (dialog, which) -> {

                            int result =
                                    databaseHelper.deleteQuestion(
                                            (int) questionId
                                    );

                            if (result > 0) {

                                Toast.makeText(
                                        this,
                                        "Question deleted successfully.",
                                        Toast.LENGTH_SHORT
                                ).show();

                            } else {

                                Toast.makeText(
                                        this,
                                        "Failed to delete question.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }
                )
                .show();
    }

    private void logoutAdmin() {

        new AlertDialog.Builder(this)
                .setTitle(
                        "Admin Logout"
                )
                .setMessage(
                        "Are you sure you want to logout?"
                )
                .setNegativeButton(
                        "CANCEL",
                        null
                )
                .setPositiveButton(
                        "LOGOUT",
                        (dialog, which) -> {

                            SharedPreferences preferences =
                                    getSharedPreferences(
                                            ADMIN_PREF,
                                            MODE_PRIVATE
                                    );

                            preferences.edit()
                                    .clear()
                                    .apply();

                            Toast.makeText(
                                    this,
                                    "Admin logged out",
                                    Toast.LENGTH_SHORT
                            ).show();

                            Intent intent =
                                    new Intent(
                                            this,
                                            AdminLoginActivity.class
                                    );

                            intent.setFlags(
                                    Intent.FLAG_ACTIVITY_NEW_TASK |
                                            Intent.FLAG_ACTIVITY_CLEAR_TASK
                            );

                            startActivity(intent);

                            finish();
                        }
                )
                .show();
    }

    @Override
    public void onBackPressed() {

        new AlertDialog.Builder(this)
                .setTitle(
                        "Admin Dashboard"
                )
                .setMessage(
                        "Do you want to logout from the admin panel?"
                )
                .setNegativeButton(
                        "CANCEL",
                        null
                )
                .setPositiveButton(
                        "LOGOUT",
                        (dialog, which) ->
                                logoutAdmin()
                )
                .show();
    }

    @Override
    protected void onDestroy() {

        if (databaseHelper != null) {
            databaseHelper.close();
            databaseHelper = null;
        }

        super.onDestroy();
    }
}