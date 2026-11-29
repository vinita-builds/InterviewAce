package com.example.interviewportal;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AptitudeActivity extends AppCompatActivity {

    private TextView tvCategory;
    private TextView tvQuestionNumber;
    private TextView tvTimer;
    private TextView tvQuestion;
    private TextView tvDifficulty;

    private RadioGroup radioGroupOptions;

    private RadioButton option1;
    private RadioButton option2;
    private RadioButton option3;
    private RadioButton option4;

    private Button btnSubmit;
    private Button btnNext;
    private Button btnExit;

    private final List<Question> questions = new ArrayList<>();
    private final List<Question> questionBank = new ArrayList<>();

    private int currentQuestion = 0;
    private int score = 0;
    private int correctAnswers = 0;
    private int wrongAnswers = 0;
    private int unansweredAnswers = 0;
    private int timedOutAnswers = 0;

    private boolean answerSubmitted = false;
    private boolean resultShown = false;

    private CountDownTimer countDownTimer;

    private static final int QUESTION_TIME_SECONDS = 40;
    private static final int QUESTIONS_PER_ATTEMPT = 5;

    private String selectedCategory = "Quantitative Aptitude";

    private InterviewAceDatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_aptitude);

        initializeViews();

        selectedCategory =
                getIntent().getStringExtra("category");

        if (selectedCategory == null
                || selectedCategory.trim().isEmpty()) {

            selectedCategory =
                    "Quantitative Aptitude";
        }

        databaseHelper =
                new InterviewAceDatabaseHelper(this);

        loadQuestions(selectedCategory);

        if (questions.isEmpty()) {

            Toast.makeText(
                    this,
                    "No questions available.",
                    Toast.LENGTH_LONG
            ).show();

            finish();
            return;
        }

        setupButtons();

        showQuestion();
    }

    private void initializeViews() {

        tvCategory =
                findViewById(R.id.tvCategory);

        tvQuestionNumber =
                findViewById(R.id.tvQuestionNumber);

        tvTimer =
                findViewById(R.id.tvTimer);

        tvQuestion =
                findViewById(R.id.tvQuestion);

        tvDifficulty =
                findViewById(R.id.tvDifficulty);

        radioGroupOptions =
                findViewById(R.id.radioGroupOptions);

        option1 =
                findViewById(R.id.option1);

        option2 =
                findViewById(R.id.option2);

        option3 =
                findViewById(R.id.option3);

        option4 =
                findViewById(R.id.option4);

        btnSubmit =
                findViewById(R.id.btnSubmit);

        btnNext =
                findViewById(R.id.btnNext);

        btnExit =
                findViewById(R.id.btnExit);
    }

    private void setupButtons() {

        btnSubmit.setOnClickListener(
                v -> submitAnswer(false)
        );

        btnNext.setOnClickListener(v -> {

            if (!answerSubmitted) {

                Toast.makeText(
                        AptitudeActivity.this,
                        "Please submit your answer first.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            goToNextQuestion();
        });

        btnExit.setOnClickListener(
                v -> finish()
        );
    }

    private void showQuestion() {

        if (currentQuestion >= questions.size()) {

            showResult();

            return;
        }

        Question question =
                questions.get(currentQuestion);

        answerSubmitted = false;

        radioGroupOptions.clearCheck();

        tvCategory.setText(
                selectedCategory
        );

        tvQuestionNumber.setText(
                "Question "
                        + (currentQuestion + 1)
                        + " of "
                        + questions.size()
        );

        tvQuestion.setText(
                question.question
        );

        tvDifficulty.setText(
                "Difficulty: "
                        + question.difficulty
        );

        option1.setText(
                question.options[0]
        );

        option2.setText(
                question.options[1]
        );

        option3.setText(
                question.options[2]
        );

        option4.setText(
                question.options[3]
        );

        btnSubmit.setEnabled(true);

        btnNext.setEnabled(false);

        option1.setEnabled(true);
        option2.setEnabled(true);
        option3.setEnabled(true);
        option4.setEnabled(true);

        startTimer();
    }

    private void startTimer() {

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        tvTimer.setText("40s");

        countDownTimer =
                new CountDownTimer(
                        QUESTION_TIME_SECONDS * 1000L,
                        1000
                ) {

                    @Override
                    public void onTick(
                            long millisUntilFinished
                    ) {

                        long seconds =
                                (millisUntilFinished + 999)
                                        / 1000;

                        tvTimer.setText(
                                seconds + "s"
                        );
                    }

                    @Override
                    public void onFinish() {

                        if (!answerSubmitted) {

                            submitAnswer(true);
                        }
                    }
                }.start();
    }

    private void submitAnswer(
            boolean timedOut
    ) {

        if (answerSubmitted) {
            return;
        }

        answerSubmitted = true;

        if (countDownTimer != null) {

            countDownTimer.cancel();
            countDownTimer = null;
        }

        Question question =
                questions.get(currentQuestion);

        int selectedId =
                radioGroupOptions
                        .getCheckedRadioButtonId();

        if (timedOut) {

            unansweredAnswers++;

            timedOutAnswers++;

            Toast.makeText(
                    this,
                    "Time is over.",
                    Toast.LENGTH_SHORT
            ).show();

        } else if (selectedId == -1) {

            unansweredAnswers++;

            Toast.makeText(
                    this,
                    "No option selected.",
                    Toast.LENGTH_SHORT
            ).show();

        } else {

            RadioButton selectedButton =
                    findViewById(selectedId);

            String selectedAnswer =
                    selectedButton
                            .getText()
                            .toString();

            if (selectedAnswer.equals(
                    question.correctAnswer
            )) {

                score++;

                correctAnswers++;

                Toast.makeText(
                        this,
                        "Correct answer!",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                wrongAnswers++;

                Toast.makeText(
                        this,
                        "Wrong answer.",
                        Toast.LENGTH_SHORT
                ).show();
            }
        }

        showAnswerExplanation(question);

        btnSubmit.setEnabled(false);

        btnNext.setEnabled(true);

        option1.setEnabled(false);
        option2.setEnabled(false);
        option3.setEnabled(false);
        option4.setEnabled(false);
    }

    private void showAnswerExplanation(
            Question question
    ) {

        String message =
                "Correct answer: "
                        + question.correctAnswer
                        + "\n\nExplanation: "
                        + question.explanation;

        Toast.makeText(
                this,
                message,
                Toast.LENGTH_LONG
        ).show();
    }

    private void goToNextQuestion() {

        currentQuestion++;

        if (currentQuestion < questions.size()) {

            showQuestion();

        } else {

            showResult();
        }
    }

    private void showResult() {

        if (resultShown) {
            return;
        }

        resultShown = true;

        if (countDownTimer != null) {

            countDownTimer.cancel();
            countDownTimer = null;
        }

        int totalQuestions =
                questions.size();

        int percentage = 0;

        if (totalQuestions > 0) {

            percentage =
                    (score * 100)
                            / totalQuestions;
        }

        saveAptitudeAttempt(
                percentage,
                totalQuestions
        );

        Intent intent =
                new Intent(
                        AptitudeActivity.this,
                        AptitudeResultActivity.class
                );

        intent.putExtra(
                "category",
                selectedCategory
        );

        intent.putExtra(
                "score",
                score
        );

        intent.putExtra(
                "total",
                totalQuestions
        );

        intent.putExtra(
                "correct",
                correctAnswers
        );

        intent.putExtra(
                "wrong",
                wrongAnswers
        );

        intent.putExtra(
                "unanswered",
                unansweredAnswers
        );

        intent.putExtra(
                "timedOut",
                timedOutAnswers
        );

        intent.putExtra(
                "percentage",
                percentage
        );

        startActivity(intent);

        finish();
    }

    private void saveAptitudeAttempt(
            int percentage,
            int totalQuestions
    ) {

        SharedPreferences prefs =
                getSharedPreferences(
                        "InterviewAceProfile",
                        MODE_PRIVATE
                );

        int previousAttempts =
                prefs.getInt(
                        "aptitude_attempts",
                        0
                );

        int previousTotalScore =
                prefs.getInt(
                        "aptitude_total_score",
                        0
                );

        int previousTotalQuestions =
                prefs.getInt(
                        "aptitude_total_questions",
                        0
                );

        int newAttempts =
                previousAttempts + 1;

        int newTotalScore =
                previousTotalScore + score;

        int newTotalQuestions =
                previousTotalQuestions
                        + totalQuestions;

        prefs.edit()
                .putInt(
                        "aptitude_attempts",
                        newAttempts
                )
                .putInt(
                        "aptitude_total_score",
                        newTotalScore
                )
                .putInt(
                        "aptitude_total_questions",
                        newTotalQuestions
                )
                .putInt(
                        "last_aptitude_score",
                        percentage
                )
                .putString(
                        "last_aptitude_category",
                        selectedCategory
                )
                .putInt(
                        "last_aptitude_correct",
                        correctAnswers
                )
                .putInt(
                        "last_aptitude_wrong",
                        wrongAnswers
                )
                .putInt(
                        "last_aptitude_unanswered",
                        unansweredAnswers
                )
                .putInt(
                        "last_aptitude_timed_out",
                        timedOutAnswers
                )
                .apply();
    }

    /*
     * ---------------------------------------------------------
     * QUESTION LOADING
     * ---------------------------------------------------------
     */

    private void loadQuestions(
            String category
    ) {

        questions.clear();
        questionBank.clear();

        /*
         * First try database questions.
         * If database contains questions for this category,
         * they will be used.
         */
        loadDatabaseQuestions(category);

        /*
         * Add the built-in question bank as well.
         * This guarantees that the app has many questions
         * even when the database contains none.
         */
        loadDefaultQuestions(category);

        /*
         * Remove duplicate questions.
         */
        removeDuplicateQuestions();

        /*
         * Randomize the complete category bank.
         */
        Collections.shuffle(questionBank);

        /*
         * Select only 5 unique questions for this attempt.
         */
        int numberToSelect =
                Math.min(
                        QUESTIONS_PER_ATTEMPT,
                        questionBank.size()
                );

        for (int i = 0;
             i < numberToSelect;
             i++) {

            questions.add(
                    questionBank.get(i)
            );
        }
    }

    private void removeDuplicateQuestions() {

        List<Question> uniqueQuestions =
                new ArrayList<>();

        for (Question question : questionBank) {

            boolean duplicate = false;

            for (Question existing : uniqueQuestions) {

                if (existing.question.equalsIgnoreCase(
                        question.question
                )) {

                    duplicate = true;
                    break;
                }
            }

            if (!duplicate) {
                uniqueQuestions.add(question);
            }
        }

        questionBank.clear();
        questionBank.addAll(uniqueQuestions);
    }

    private void loadDatabaseQuestions(
            String category
    ) {

        if (databaseHelper == null) {
            return;
        }

        Cursor cursor = null;

        try {

            cursor =
                    databaseHelper
                            .getQuestionsByCategory(
                                    category
                            );

            if (cursor == null) {
                return;
            }

            int questionIndex =
                    cursor.getColumnIndex(
                            "question"
                    );

            int optionAIndex =
                    cursor.getColumnIndex(
                            "option_a"
                    );

            int optionBIndex =
                    cursor.getColumnIndex(
                            "option_b"
                    );

            int optionCIndex =
                    cursor.getColumnIndex(
                            "option_c"
                    );

            int optionDIndex =
                    cursor.getColumnIndex(
                            "option_d"
                    );

            int correctIndex =
                    cursor.getColumnIndex(
                            "correct_answer"
                    );

            int explanationIndex =
                    cursor.getColumnIndex(
                            "explanation"
                    );

            int difficultyIndex =
                    cursor.getColumnIndex(
                            "difficulty"
                    );

            if (questionIndex == -1
                    || optionAIndex == -1
                    || optionBIndex == -1
                    || optionCIndex == -1
                    || optionDIndex == -1
                    || correctIndex == -1) {

                return;
            }

            while (cursor.moveToNext()) {

                String question =
                        cursor.getString(
                                questionIndex
                        );

                String optionA =
                        cursor.getString(
                                optionAIndex
                        );

                String optionB =
                        cursor.getString(
                                optionBIndex
                        );

                String optionC =
                        cursor.getString(
                                optionCIndex
                        );

                String optionD =
                        cursor.getString(
                                optionDIndex
                        );

                String correctAnswer =
                        cursor.getString(
                                correctIndex
                        );

                String explanation = "";

                if (explanationIndex != -1) {

                    explanation =
                            cursor.getString(
                                    explanationIndex
                            );
                }

                String difficulty =
                        "Beginner";

                if (difficultyIndex != -1) {

                    String dbDifficulty =
                            cursor.getString(
                                    difficultyIndex
                            );

                    if (dbDifficulty != null
                            && !dbDifficulty.trim().isEmpty()) {

                        difficulty =
                                dbDifficulty;
                    }
                }

                if (question == null
                        || optionA == null
                        || optionB == null
                        || optionC == null
                        || optionD == null
                        || correctAnswer == null) {

                    continue;
                }

                String actualCorrectAnswer =
                        getCorrectAnswerText(
                                correctAnswer,
                                optionA,
                                optionB,
                                optionC,
                                optionD
                        );

                questionBank.add(
                        new Question(
                                question,
                                new String[]{
                                        optionA,
                                        optionB,
                                        optionC,
                                        optionD
                                },
                                actualCorrectAnswer,
                                difficulty,
                                explanation == null
                                        ? ""
                                        : explanation
                        )
                );
            }

        } catch (Exception e) {

            Toast.makeText(
                    this,
                    "Using built-in aptitude questions.",
                    Toast.LENGTH_SHORT
            ).show();

        } finally {

            if (cursor != null) {
                cursor.close();
            }
        }
    }

    private String getCorrectAnswerText(
            String correctAnswer,
            String optionA,
            String optionB,
            String optionC,
            String optionD
    ) {

        String answer =
                correctAnswer.trim();

        if (answer.equalsIgnoreCase("A")) {
            return optionA;
        }

        if (answer.equalsIgnoreCase("B")) {
            return optionB;
        }

        if (answer.equalsIgnoreCase("C")) {
            return optionC;
        }

        if (answer.equalsIgnoreCase("D")) {
            return optionD;
        }

        return answer;
    }

    private void loadDefaultQuestions(
            String category
    ) {

        switch (category) {

            case "Logical Reasoning":

                loadLogicalQuestions();
                break;

            case "Verbal Ability":

                loadVerbalQuestions();
                break;

            case "Data Interpretation":

                loadDataInterpretationQuestions();
                break;

            case "Quantitative Aptitude":

            default:

                loadQuantitativeQuestions();
                break;
        }
    }

    /*
     * ---------------------------------------------------------
     * 20 QUANTITATIVE APTITUDE QUESTIONS
     * ---------------------------------------------------------
     */

    private void loadQuantitativeQuestions() {        addQuestion(
                "What is 25% of 200?",
                new String[]{
                        "50",
                        "75",
                        "25",
                        "40"
                },
                "50",
                "Easy",
                "25% of 200 = 25/100 Ã 200 = 50."
        );        addQuestion(
                "If a number is increased from 100 to 120, what is the percentage increase?",
                new String[]{
                        "25%",
                        "10%",
                        "20%",
                        "15%"
                },
                "20%",
                "Easy",
                "Increase = 120 - 100 = 20. Percentage increase = 20/100 Ã 100 = 20%."
        );        addQuestion(
                "A train travels 120 km in 2 hours. What is its average speed?",
                new String[]{
                        "40 km/h",
                        "60 km/h",
                        "50 km/h",
                        "80 km/h"
                },
                "60 km/h",
                "Easy",
                "Speed = Distance / Time = 120 / 2 = 60 km/h."
        );        addQuestion(
                "What is the average of 10, 20 and 30?",
                new String[]{
                        "15",
                        "20",
                        "30",
                        "25"
                },
                "20",
                "Easy",
                "Average = (10 + 20 + 30) / 3 = 20."
        );        addQuestion(
                "If 5 pens cost â¹100, what is the cost of 1 pen?",
                new String[]{
                        "â¹20",
                        "â¹25",
                        "â¹10",
                        "â¹15"
                },
                "â¹20",
                "Easy",
                "Cost of one pen = â¹100 / 5 = â¹20."
        );        addQuestion(
                "What is 15% of 300?",
                new String[]{
                        "45",
                        "50",
                        "30",
                        "60"
                },
                "45",
                "Easy",
                "15% of 300 = 15/100 Ã 300 = 45."
        );        addQuestion(
                "A shirt costs â¹800. If a discount of 10% is given, what is the selling price?",
                new String[]{
                        "â¹700",
                        "â¹760",
                        "â¹720",
                        "â¹740"
                },
                "â¹720",
                "Easy",
                "10% of â¹800 is â¹80. Selling price = â¹800 - â¹80 = â¹720."
        );        addQuestion(
                "What is the simple interest on â¹1,000 at 10% per year for 2 years?",
                new String[]{
                        "â¹150",
                        "â¹200",
                        "â¹250",
                        "â¹100"
                },
                "â¹200",
                "Easy",
                "SI = P Ã R Ã T / 100 = 1000 Ã 10 Ã 2 / 100 = â¹200."
        );        addQuestion(
                "A person travels 60 km at 30 km/h. How much time does the journey take?",
                new String[]{
                        "1 hour",
                        "4 hours",
                        "2 hours",
                        "3 hours"
                },
                "2 hours",
                "Easy",
                "Time = Distance / Speed = 60 / 30 = 2 hours."
        );        addQuestion(
                "What is the ratio of 20 to 30 in simplest form?",
                new String[]{
                        "3:4",
                        "4:5",
                        "1:2",
                        "2:3"
                },
                "2:3",
                "Easy",
                "Divide both terms by their common factor 10. The ratio becomes 2:3."
        );        addQuestion(
                "If 8 workers complete a job in 10 days, how many worker-days are required?",
                new String[]{
                        "90",
                        "80",
                        "70",
                        "60"
                },
                "80",
                "Medium",
                "Worker-days = Workers Ã Days = 8 Ã 10 = 80."
        );        addQuestion(
                "A number is divided by 5 and the result is 12. What is the number?",
                new String[]{
                        "55",
                        "60",
                        "50",
                        "65"
                },
                "60",
                "Easy",
                "Number = 12 Ã 5 = 60."
        );        addQuestion(
                "What is the square of 15?",
                new String[]{
                        "200",
                        "250",
                        "225",
                        "125"
                },
                "225",
                "Easy",
                "15 Ã 15 = 225."
        );        addQuestion(
                "If 3 notebooks cost â¹90, what will 7 notebooks cost at the same rate?",
                new String[]{
                        "â¹270",
                        "â¹180",
                        "â¹240",
                        "â¹210"
                },
                "â¹210",
                "Medium",
                "One notebook costs â¹90 / 3 = â¹30. Seven cost â¹30 Ã 7 = â¹210."
        );        addQuestion(
                "A number increases from 50 to 75. What is the percentage increase?",
                new String[]{
                        "60%",
                        "50%",
                        "25%",
                        "40%"
                },
                "50%",
                "Easy",
                "Increase = 25. Percentage increase = 25/50 Ã 100 = 50%."
        );        addQuestion(
                "What is 2/5 of 100?",
                new String[]{
                        "50",
                        "30",
                        "20",
                        "40"
                },
                "40",
                "Easy",
                "2/5 Ã 100 = 40."
        );        addQuestion(
                "A car covers 240 km in 4 hours. What is its average speed?",
                new String[]{
                        "80 km/h",
                        "40 km/h",
                        "60 km/h",
                        "50 km/h"
                },
                "60 km/h",
                "Easy",
                "Speed = 240 / 4 = 60 km/h."
        );        addQuestion(
                "The cost price of an item is â¹500 and the selling price is â¹600. What is the profit?",
                new String[]{
                        "â¹100",
                        "â¹150",
                        "â¹75",
                        "â¹50"
                },
                "â¹100",
                "Easy",
                "Profit = Selling Price - Cost Price = â¹600 - â¹500 = â¹100."
        );        addQuestion(
                "What is the next number in the sequence 5, 10, 15, 20, ?",
                new String[]{
                        "30",
                        "24",
                        "22",
                        "25"
                },
                "25",
                "Easy",
                "The sequence increases by 5 each time."
        );        addQuestion(
                "If 40% of a number is 80, what is the number?",
                new String[]{
                        "180",
                        "220",
                        "200",
                        "160"
                },
                "200",
                "Medium",
                "40% of the number = 80, so the number = 80 Ã 100 / 40 = 200."
        );
    }

    /*
     * ---------------------------------------------------------
     * 20 LOGICAL REASONING QUESTIONS
     * ---------------------------------------------------------
     */

    private void loadLogicalQuestions() {        addQuestion(
                "Find the next number: 2, 4, 6, 8, ?",
                new String[]{
                        "11",
                        "12",
                        "9",
                        "10"
                },
                "10",
                "Easy",
                "Each number increases by 2."
        );        addQuestion(
                "Find the odd one out.",
                new String[]{
                        "Mango",
                        "Carrot",
                        "Apple",
                        "Banana"
                },
                "Carrot",
                "Easy",
                "Apple, mango and banana are fruits. Carrot is a vegetable."
        );        addQuestion(
                "If CAT is coded as DBU, how is DOG coded?",
                new String[]{
                        "DPE",
                        "EPH",
                        "EOH",
                        "FPH"
                },
                "EPH",
                "Medium",
                "Each letter is shifted one position forward: DâE, OâP, GâH."
        );        addQuestion(
                "Find the next number: 3, 6, 12, 24, ?",
                new String[]{
                        "42",
                        "50",
                        "48",
                        "36"
                },
                "48",
                "Easy",
                "Each number is multiplied by 2."
        );        addQuestion(
                "Book is to Reading as Fork is to:",
                new String[]{
                        "Running",
                        "Sleeping",
                        "Writing",
                        "Eating"
                },
                "Eating",
                "Easy",
                "A book is associated with reading, while a fork is associated with eating."
        );        addQuestion(
                "Find the next number: 1, 4, 9, 16, ?",
                new String[]{
                        "30",
                        "25",
                        "20",
                        "24"
                },
                "25",
                "Easy",
                "These are square numbers: 1Â², 2Â², 3Â², 4Â², 5Â²."
        );        addQuestion(
                "Which word does not belong to the group?",
                new String[]{
                        "Lily",
                        "Lotus",
                        "Rose",
                        "Mango"
                },
                "Mango",
                "Easy",
                "Rose, lotus and lily are flowers. Mango is a fruit."
        );        addQuestion(
                "If A = 1, B = 2, C = 3, what is the value of CAB?",
                new String[]{
                        "6",
                        "8",
                        "7",
                        "5"
                },
                "6",
                "Easy",
                "C = 3, A = 1 and B = 2. Total = 3 + 1 + 2 = 6."
        );        addQuestion(
                "Find the next number: 10, 20, 40, 80, ?",
                new String[]{
                        "100",
                        "160",
                        "140",
                        "120"
                },
                "160",
                "Easy",
                "Each number is doubled."
        );        addQuestion(
                "If PEN is coded as QFO, how is BOOK coded?",
                new String[]{
                        "DPPM",
                        "CQQM",
                        "APOK",
                        "CPPL"
                },
                "CPPL",
                "Medium",
                "Each letter is shifted one position forward."
        );        addQuestion(
                "Which number does not belong to the group?",
                new String[]{
                        "2",
                        "9",
                        "6",
                        "4"
                },
                "9",
                "Easy",
                "2, 4 and 6 are even numbers. 9 is odd."
        );        addQuestion(
                "Find the next number: 100, 90, 80, 70, ?",
                new String[]{
                        "55",
                        "65",
                        "50",
                        "60"
                },
                "60",
                "Easy",
                "Each number decreases by 10."
        );        addQuestion(
                "If all roses are flowers and some flowers are red, which statement is definitely true?",
                new String[]{
                        "No roses are red",
                        "All roses are red",
                        "All flowers are roses",
                        "All roses are flowers"
                },
                "All roses are flowers",
                "Medium",
                "The first statement directly gives that roses are flowers."
        );        addQuestion(
                "Find the missing number: 2, 5, 8, 11, ?",
                new String[]{
                        "15",
                        "14",
                        "12",
                        "13"
                },
                "14",
                "Easy",
                "Each number increases by 3."
        );        addQuestion(
                "Which is different from the others?",
                new String[]{
                        "Monday",
                        "March",
                        "January",
                        "May"
                },
                "Monday",
                "Easy",
                "January, March and May are months. Monday is a day."
        );        addQuestion(
                "If today is Monday, what day will it be after 3 days?",
                new String[]{
                        "Tuesday",
                        "Friday",
                        "Thursday",
                        "Wednesday"
                },
                "Thursday",
                "Easy",
                "Three days after Monday is Thursday."
        );        addQuestion(
                "Find the next number: 1, 3, 6, 10, ?",
                new String[]{
                        "12",
                        "15",
                        "14",
                        "16"
                },
                "15",
                "Medium",
                "The differences are +2, +3, +4, so the next difference is +5."
        );        addQuestion(
                "If SOUTH is coded as TPVUI, how is EAST coded?",
                new String[]{
                        "FBTU",
                        "EAST",
                        "FBSU",
                        "GCTU"
                },
                "FBTU",
                "Medium",
                "Each letter is shifted one position forward."
        );        addQuestion(
                "Find the next number: 7, 14, 21, 28, ?",
                new String[]{
                        "35",
                        "30",
                        "32",
                        "42"
                },
                "35",
                "Easy",
                "The sequence increases by 7."
        );        addQuestion(
                "Which pair has the same relationship as Bird : Nest?",
                new String[]{
                        "Bee : Hive",
                        "Lion : Water",
                        "Dog : Milk",
                        "Fish : Tree"
                },
                "Bee : Hive",
                "Easy",
                "A nest is the home of a bird, and a hive is the home of bees."
        );
    }

    /*
     * ---------------------------------------------------------
     * 20 VERBAL ABILITY QUESTIONS
     * ---------------------------------------------------------
     */

    private void loadVerbalQuestions() {        addQuestion(
                "Choose the synonym of 'Happy'.",
                new String[]{
                        "Sad",
                        "Weak",
                        "Angry",
                        "Joyful"
                },
                "Joyful",
                "Easy",
                "Joyful means happy."
        );        addQuestion(
                "Choose the antonym of 'Difficult'.",
                new String[]{
                        "Tough",
                        "Complex",
                        "Hard",
                        "Simple"
                },
                "Simple",
                "Easy",
                "Simple is the opposite of difficult."
        );        addQuestion(
                "Choose the correctly spelled word.",
                new String[]{
                        "Succesful",
                        "Successfull",
                        "Sucessful",
                        "Successful"
                },
                "Successful",
                "Easy",
                "The correct spelling is Successful."
        );        addQuestion(
                "Complete the sentence: She ___ to college every day.",
                new String[]{
                        "going",
                        "goes",
                        "gone",
                        "go"
                },
                "goes",
                "Easy",
                "For 'She', the simple present form is 'goes'."
        );        addQuestion(
                "What is the meaning of 'Brief'?",
                new String[]{
                        "Long",
                        "Difficult",
                        "Short",
                        "Slow"
                },
                "Short",
                "Easy",
                "Brief means short in duration or length."
        );        addQuestion(
                "Choose the synonym of 'Begin'.",
                new String[]{
                        "Start",
                        "End",
                        "Close",
                        "Stop"
                },
                "Start",
                "Easy",
                "Begin and start have similar meanings."
        );        addQuestion(
                "Choose the antonym of 'Ancient'.",
                new String[]{
                        "Old",
                        "Past",
                        "Modern",
                        "Historic"
                },
                "Modern",
                "Easy",
                "Modern is the opposite of ancient."
        );        addQuestion(
                "Choose the correctly spelled word.",
                new String[]{
                        "Necessary",
                        "Neccessary",
                        "Necassary",
                        "Necesary"
                },
                "Necessary",
                "Easy",
                "The correct spelling is Necessary."
        );        addQuestion(
                "Complete the sentence: They ___ playing cricket.",
                new String[]{
                        "are",
                        "am",
                        "be",
                        "is"
                },
                "are",
                "Easy",
                "The subject 'They' takes 'are'."
        );        addQuestion(
                "Choose the synonym of 'Rapid'.",
                new String[]{
                        "Slow",
                        "Quiet",
                        "Fast",
                        "Weak"
                },
                "Fast",
                "Easy",
                "Rapid means fast or quick."
        );        addQuestion(
                "Choose the antonym of 'Expand'.",
                new String[]{
                        "Contract",
                        "Grow",
                        "Extend",
                        "Increase"
                },
                "Contract",
                "Medium",
                "Contract means to become smaller, opposite to expand."
        );        addQuestion(
                "Choose the correct sentence.",
                new String[]{
                        "He goes to school.",
                        "He go to school.",
                        "He gone to school.",
                        "He going to school."
                },
                "He goes to school.",
                "Easy",
                "With the singular subject 'He', the correct present-tense verb is 'goes'."
        );        addQuestion(
                "What is the plural of 'Child'?",
                new String[]{
                        "Childes",
                        "Childs",
                        "Childrens",
                        "Children"
                },
                "Children",
                "Easy",
                "The correct plural form of child is children."
        );        addQuestion(
                "Choose the synonym of 'Difficult'.",
                new String[]{
                        "Hard",
                        "Clear",
                        "Easy",
                        "Simple"
                },
                "Hard",
                "Easy",
                "Hard can mean difficult."
        );        addQuestion(
                "Complete the sentence: I have ___ apple.",
                new String[]{
                        "a",
                        "the",
                        "no",
                        "an"
                },
                "an",
                "Easy",
                "We use 'an' before a word beginning with a vowel sound."
        );        addQuestion(
                "Choose the antonym of 'Accept'.",
                new String[]{
                        "Allow",
                        "Reject",
                        "Approve",
                        "Receive"
                },
                "Reject",
                "Easy",
                "Reject is the opposite of accept."
        );        addQuestion(
                "Choose the correctly spelled word.",
                new String[]{
                        "Enviroment",
                        "Environment",
                        "Envirnment",
                        "Enviornment"
                },
                "Environment",
                "Medium",
                "The correct spelling is Environment."
        );        addQuestion(
                "What is the past tense of 'Write'?",
                new String[]{
                        "Writing",
                        "Written",
                        "Wrote",
                        "Writed"
                },
                "Wrote",
                "Easy",
                "The simple past tense of write is wrote."
        );        addQuestion(
                "Choose the synonym of 'Important'.",
                new String[]{
                        "Significant",
                        "Minor",
                        "Small",
                        "Weak"
                },
                "Significant",
                "Medium",
                "Significant means important or meaningful."
        );        addQuestion(
                "Complete the sentence: Neither Ram nor Shyam ___ present.",
                new String[]{
                        "be",
                        "were",
                        "are",
                        "is"
                },
                "is",
                "Medium",
                "With 'neither...nor' referring to singular subjects here, 'is' is used."
        );
    }

    /*
     * ---------------------------------------------------------
     * 20 DATA INTERPRETATION QUESTIONS
     * ---------------------------------------------------------
     */

    private void loadDataInterpretationQuestions() {        addQuestion(
                "A shop sold 20 books on Monday and 30 books on Tuesday. What was the total?",
                new String[]{
                        "70",
                        "40",
                        "50",
                        "60"
                },
                "50",
                "Easy",
                "Total books = 20 + 30 = 50."
        );        addQuestion(
                "A company has 100 employees. 40 are developers. What percentage are developers?",
                new String[]{
                        "50%",
                        "30%",
                        "20%",
                        "40%"
                },
                "40%",
                "Easy",
                "40 out of 100 employees means 40%."
        );        addQuestion(
                "Sales were â¹5000 in January and â¹7000 in February. What was the increase?",
                new String[]{
                        "â¹2000",
                        "â¹2500",
                        "â¹1000",
                        "â¹1500"
                },
                "â¹2000",
                "Easy",
                "Increase = â¹7000 - â¹5000 = â¹2000."
        );        addQuestion(
                "A student scored 80, 70 and 90 in three tests. What is the average?",
                new String[]{
                        "90",
                        "75",
                        "85",
                        "80"
                },
                "80",
                "Easy",
                "Average = (80 + 70 + 90) / 3 = 80."
        );        addQuestion(
                "A website received 100 visitors on Monday and 150 on Tuesday. How many more visitors came on Tuesday?",
                new String[]{
                        "50",
                        "75",
                        "40",
                        "25"
                },
                "50",
                "Easy",
                "Difference = 150 - 100 = 50 visitors."
        );        addQuestion(
                "A store sold 40 items in January and 60 in February. What was the total number sold?",
                new String[]{
                        "80",
                        "100",
                        "120",
                        "90"
                },
                "100",
                "Easy",
                "Total = 40 + 60 = 100."
        );        addQuestion(
                "A company earned â¹10,000 in April and â¹12,000 in May. What was the percentage increase?",
                new String[]{
                        "15%",
                        "20%",
                        "10%",
                        "25%"
                },
                "20%",
                "Medium",
                "Increase = â¹2,000. Percentage increase = 2,000/10,000 Ã 100 = 20%."
        );        addQuestion(
                "A class has 50 students, of whom 30 are girls. What percentage are girls?",
                new String[]{
                        "70%",
                        "60%",
                        "40%",
                        "50%"
                },
                "60%",
                "Easy",
                "30/50 Ã 100 = 60%."
        );        addQuestion(
                "A shop sold 25, 35 and 40 products over three days. What was the total?",
                new String[]{
                        "90",
                        "95",
                        "100",
                        "105"
                },
                "100",
                "Easy",
                "25 + 35 + 40 = 100."
        );        addQuestion(
                "A student scored 60 out of 80 marks. What percentage did the student score?",
                new String[]{
                        "70%",
                        "65%",
                        "75%",
                        "80%"
                },
                "75%",
                "Easy",
                "60/80 Ã 100 = 75%."
        );        addQuestion(
                "A company had 200 customers in January and 250 in February. What was the increase in customers?",
                new String[]{
                        "40",
                        "25",
                        "50",
                        "75"
                },
                "50",
                "Easy",
                "Increase = 250 - 200 = 50."
        );        addQuestion(
                "A library had 500 books and purchased 100 more. What is the new total?",
                new String[]{
                        "700",
                        "650",
                        "600",
                        "550"
                },
                "600",
                "Easy",
                "500 + 100 = 600."
        );        addQuestion(
                "A company has 80 employees. 20 work in HR. What percentage work in HR?",
                new String[]{
                        "30%",
                        "20%",
                        "25%",
                        "35%"
                },
                "25%",
                "Easy",
                "20/80 Ã 100 = 25%."
        );        addQuestion(
                "A website received 200 visitors on Monday, 300 on Tuesday and 500 on Wednesday. What was the total?",
                new String[]{
                        "1100",
                        "900",
                        "1000",
                        "800"
                },
                "1000",
                "Easy",
                "200 + 300 + 500 = 1000."
        );        addQuestion(
                "A student scored 70 in English, 80 in Mathematics and 90 in Science. What is the average?",
                new String[]{
                        "80",
                        "75",
                        "85",
                        "90"
                },
                "80",
                "Easy",
                "Average = (70 + 80 + 90) / 3 = 80."
        );        addQuestion(
                "A product's sales increased from 400 units to 500 units. What was the increase in units?",
                new String[]{
                        "125",
                        "75",
                        "50",
                        "100"
                },
                "100",
                "Easy",
                "Increase = 500 - 400 = 100 units."
        );        addQuestion(
                "A company sold 120 laptops in one month and 180 in the next. What was the total sales?",
                new String[]{
                        "250",
                        "320",
                        "280",
                        "300"
                },
                "300",
                "Easy",
                "120 + 180 = 300."
        );        addQuestion(
                "A survey received 200 responses. 120 respondents selected Option A. What percentage selected Option A?",
                new String[]{
                        "70%",
                        "60%",
                        "50%",
                        "80%"
                },
                "60%",
                "Easy",
                "120/200 Ã 100 = 60%."
        );        addQuestion(
                "A store's sales were â¹8,000 in June and â¹10,000 in July. What was the difference?",
                new String[]{
                        "â¹2,000",
                        "â¹1,500",
                        "â¹1,000",
                        "â¹2,500"
                },
                "â¹2,000",
                "Easy",
                "Difference = â¹10,000 - â¹8,000 = â¹2,000."
        );        addQuestion(
                "A company has 500 employees. 125 work in the technical department. What percentage work in technical?",
                new String[]{
                        "20%",
                        "35%",
                        "25%",
                        "30%"
                },
                "25%",
                "Medium",
                "125/500 Ã 100 = 25%."
        );
    }

    /*
     * ---------------------------------------------------------
     * HELPER METHOD FOR ADDING QUESTIONS
     * ---------------------------------------------------------
     */

    private void addQuestion(
            String question,
            String[] options,
            String correctAnswer,
            String difficulty,
            String explanation
    ) {

        questionBank.add(
                new Question(
                        question,
                        options,
                        correctAnswer,
                        difficulty,
                        explanation
                )
        );
    }

    @Override
    protected void onDestroy() {

        if (countDownTimer != null) {

            countDownTimer.cancel();
            countDownTimer = null;
        }

        if (databaseHelper != null) {

            databaseHelper.close();
            databaseHelper = null;
        }

        super.onDestroy();
    }

    /*
     * ---------------------------------------------------------
     * QUESTION MODEL
     * ---------------------------------------------------------
     */

    private static class Question {

        String question;
        String[] options;
        String correctAnswer;
        String difficulty;
        String explanation;

        Question(
                String question,
                String[] options,
                String correctAnswer,
                String difficulty,
                String explanation
        ) {

            this.question = question;

            this.options = options;

            this.correctAnswer =
                    correctAnswer;

            this.difficulty =
                    difficulty;

            this.explanation =
                    explanation;
        }
    }
}