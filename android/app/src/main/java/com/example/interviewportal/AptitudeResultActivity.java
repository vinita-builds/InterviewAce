package com.example.interviewportal;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AptitudeResultActivity extends AppCompatActivity {

    private TextView tvResultTitle;
    private TextView tvCategory;
    private TextView tvScore;
    private TextView tvCorrect;
    private TextView tvWrong;
    private TextView tvUnanswered;
    private TextView tvTimedOut;
    private TextView tvFeedback;

    private Button btnPracticeAgain;
    private Button btnBackDashboard;

    private String category;
    private int score;
    private int total;
    private int correct;
    private int wrong;
    private int unanswered;
    private int timedOut;
    private int percentage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_aptitude_result);

        initializeViews();

        readResultData();

        displayResult();

        setupButtons();
    }

    private void initializeViews() {

        tvResultTitle = findViewById(R.id.tvResultTitle);
        tvCategory = findViewById(R.id.tvCategory);
        tvScore = findViewById(R.id.tvScore);
        tvCorrect = findViewById(R.id.tvCorrect);
        tvWrong = findViewById(R.id.tvWrong);
        tvUnanswered = findViewById(R.id.tvUnanswered);
        tvTimedOut = findViewById(R.id.tvTimedOut);
        tvFeedback = findViewById(R.id.tvFeedback);

        btnPracticeAgain = findViewById(R.id.btnPracticeAgain);
        btnBackDashboard = findViewById(R.id.btnBackDashboard);
    }

    private void readResultData() {

        Intent intent = getIntent();

        category =
                intent.getStringExtra("category");

        score =
                intent.getIntExtra("score", 0);

        total =
                intent.getIntExtra("total", 0);

        correct =
                intent.getIntExtra("correct", 0);

        wrong =
                intent.getIntExtra("wrong", 0);

        unanswered =
                intent.getIntExtra("unanswered", 0);

        timedOut =
                intent.getIntExtra("timedOut", 0);

        percentage =
                intent.getIntExtra("percentage", 0);
    }

    private void displayResult() {

        tvResultTitle.setText("Aptitude Result");

        tvCategory.setText(category);

        tvScore.setText(
                score + " / " + total +
                "  (" + percentage + "%)"
        );

        tvCorrect.setText(
                "Correct: " + correct
        );

        tvWrong.setText(
                "Wrong: " + wrong
        );

        tvUnanswered.setText(
                "Unanswered: " + unanswered
        );

        tvTimedOut.setText(
                "Timed out: " + timedOut
        );

        if (percentage >= 80) {

            tvFeedback.setText(
                    "Excellent performance! Keep practicing to maintain your accuracy."
            );

        } else if (percentage >= 60) {

            tvFeedback.setText(
                    "Good performance. Focus on improving speed and accuracy."
            );

        } else if (percentage >= 40) {

            tvFeedback.setText(
                    "You are making progress. Practice regularly and review explanations."
            );

        } else {

            tvFeedback.setText(
                    "Keep practicing. Start with easier questions and gradually increase difficulty."
            );
        }
    }

    private void setupButtons() {

        btnPracticeAgain.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            AptitudeResultActivity.this,
                            AptitudeActivity.class
                    );

            intent.putExtra(
                    "category",
                    category
            );

            startActivity(intent);

            finish();
        });

        btnBackDashboard.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            AptitudeResultActivity.this,
                            MainActivity.class
                    );

            intent.addFlags(
                    Intent.FLAG_ACTIVITY_CLEAR_TOP |
                    Intent.FLAG_ACTIVITY_SINGLE_TOP
            );

            startActivity(intent);

            finish();
        });
    }
}