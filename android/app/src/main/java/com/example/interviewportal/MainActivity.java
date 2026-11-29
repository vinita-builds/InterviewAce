package com.example.interviewportal;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.media.MediaRecorder;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Environment;
import android.text.TextUtils;
import android.view.Surface;
import android.view.TextureView;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_CODE = 1001;
    private static final int QUESTION_TIME_SECONDS = 40;
    private static final String PREF_NAME = "InterviewAceProfile";

    private SharedPreferences preferences;
    private InterviewAceDatabaseHelper databaseHelper;

    private EditText etUsername;
    private EditText etLoginPassword;
    private Button btnLogin;
    private Button btnRegister;

    private View sectionLogin;
    private View sectionDashboard;
    private View videoInterviewSection;
    private View sectionResult;
    private View sectionHistory;

    private TextView tvWelcome;
    private Button btnStartHR;
    private Button btnStartTech;
    private Button btnViewHistory;
    private Button btnStartAptitude;
    private Button btnStartCommunication;
    private Button btnResumeAnalyzer;
    private Button btnBodyLanguageAnalyzer;
    private Button btnViewProgress;
    private Button btnLogout;

    private TextView tvVideoInterviewTitle;
    private TextView tvInterviewBadge;
    private TextView tvVideoQuestion;
    private TextView tvQuestion;
    private TextView tvQuestionTimer;
    private TextView tvRecordingStatus;
    private TextureView cameraPreview;
    private Button btnStartRecording;
    private Button btnStopRecording;
    private Button btnNextQuestion;

    private TextView tvScore;
    private TextView tvFeedback;
    private Button btnBackToDashboard;

    private TextView tvHistoryData;
    private Button btnHistoryBack;

    private String currentUser = "";
    private String currentCategory = "";
    private int currentQuestionIndex = 0;
    private int answeredQuestions = 0;
    private int timedOutQuestions = 0;

    private CountDownTimer questionTimer;

    private CameraDevice cameraDevice;
    private CameraCaptureSession cameraCaptureSession;
    private MediaRecorder mediaRecorder;
    private String cameraId;
    private String currentVideoPath = "";
    private boolean isRecording = false;

    private final ArrayList<String> recordedVideoPaths =
            new ArrayList<>();

    private final ArrayList<String> activeInterviewQuestions =
            new ArrayList<>();

    private final String[] hrQuestions = {
            "Tell me about yourself and your academic background.",
            "What are your greatest strengths and weaknesses?",
            "Why should we select you for this position?",
            "How do you handle pressure or difficult situations?",
            "Where do you see yourself in the next five years?"
    };

    private final String[] technicalQuestions = {
            "Explain the main concepts of Object-Oriented Programming.",
            "What is the difference between SQL and NoSQL databases?",
            "Explain the difference between an Array and a Linked List.",
            "What is the difference between a process and a thread?",
            "Explain how memory allocation works in Java."
    };

    /*
     * Communication Practice
     * - 20 questions are available.
     * - 5 different questions are randomly selected for each session.
     * - No timer is used in this module.
     */
    private final String[] communicationQuestions = {
            "An interviewer asks: Tell me about yourself. What is the best approach?",
            "You do not understand an interviewer's question. What should you do?",
            "How should you explain a technical topic to a non-technical person?",
            "A teammate disagrees with your idea. How should you respond?",
            "You need a few seconds to think before answering an interview question. What should you do?",
            "How should you respond when an interviewer gives you constructive feedback?",
            "What is the best way to show that you are actively listening during an interview?",
            "How should you answer if you do not know the answer to a technical question?",
            "What should you do if you realize that your answer is becoming too long?",
            "How can you make your interview answers easier to understand?",
            "A team member is not contributing to a group task. How should you communicate with them?",
            "How should you disagree with a senior or interviewer professionally?",
            "What is an appropriate way to ask an interviewer to repeat a question?",
            "How should you communicate a mistake that you made during a project?",
            "What should you do if you accidentally interrupt another person while they are speaking?",
            "How can you show confidence without sounding overconfident during an interview?",
            "How should you respond when an interviewer asks an unexpected question?",
            "What is the best way to explain your project to someone who has no technical background?",
            "How should you handle a misunderstanding with a teammate?",
            "How can you end an interview conversation in a professional and positive way?"
    };

    private final String[][] communicationOptions = {
            {
                    "Give a very long answer without structure.",
                    "Talk about unrelated personal information.",
                    "Say only your name.",
                    "Give a clear and structured introduction."
            },
            {
                    "Ignore the question.",
                    "Give a random answer.",
                    "Change the topic.",
                    "Politely ask the interviewer to clarify the question."
            },
            {
                    "Use simple language and a relevant example.",
                    "Speak very quickly.",
                    "Use as many technical terms as possible.",
                    "Avoid explaining the topic."
            },
            {
                    "Ignore your teammate.",
                    "Argue immediately.",
                    "Listen respectfully and discuss the issue calmly.",
                    "End the discussion without listening."
            },
            {
                    "Remain completely silent.",
                    "Change the subject.",
                    "Take a short moment to organize your thoughts.",
                    "Start speaking without thinking."
            },
            {
                    "Ignore the feedback.",
                    "Listen carefully, understand the feedback, and respond professionally.",
                    "Argue against all feedback immediately.",
                    "End the conversation."
            },
            {
                    "Listen carefully and respond to what the interviewer actually asked.",
                    "Prepare an unrelated answer.",
                    "Interrupt frequently.",
                    "Look away and wait for the question to finish."
            },
            {
                    "Remain silent for the entire interview.",
                    "Change the subject.",
                    "Be honest, explain what you know, and say how you would learn or find the answer.",
                    "Invent an answer."
            },
            {
                    "Start discussing an unrelated topic.",
                    "Stop answering completely.",
                    "Briefly organize the main points and give a focused answer.",
                    "Continue speaking without considering the question."
            },
            {
                    "Use complicated words unnecessarily.",
                    "Use a clear structure, simple language, and relevant examples.",
                    "Avoid giving examples.",
                    "Speak as quickly as possible."
            },
            {
                    "Blame the team member immediately.",
                    "Complain about them without speaking to them.",
                    "Ignore the situation.",
                    "Speak to the team member respectfully and understand the reason for the problem."
            },
            {
                    "Dismiss the other person's opinion.",
                    "Raise your voice.",
                    "Explain your viewpoint politely and support it with clear reasons.",
                    "Refuse to discuss the issue."
            },
            {
                    "Pretend that you understood it.",
                    "Politely ask them to repeat or rephrase the question.",
                    "Ignore the interviewer.",
                    "Give a random answer."
            },
            {
                    "Avoid discussing it.",
                    "Hide the mistake.",
                    "Blame someone else.",
                    "Accept responsibility, explain what you learned, and describe how you improved."
            },
            {
                    "Apologize briefly and allow the person to finish speaking.",
                    "End the conversation.",
                    "Continue interrupting.",
                    "Ignore the interruption."
            },
            {
                    "Speak clearly, maintain appropriate eye contact, and support your answers with examples.",
                    "Claim that you know everything.",
                    "Avoid answering questions.",
                    "Talk continuously without listening."
            },
            {
                    "Panic and change the topic.",
                    "Refuse to answer.",
                    "Give an unrelated answer immediately.",
                    "Pause briefly, understand the question, and answer calmly."
            },
            {
                    "Give no explanation.",
                    "Explain the purpose, your role, the main work, and the result in simple terms.",
                    "Read every line of the project code.",
                    "Use only technical jargon."
            },
            {
                    "Listen to the other person, clarify the issue, and discuss a solution calmly.",
                    "Blame them immediately.",
                    "Stop communicating.",
                    "Assume they are wrong."
            },
            {
                    "End the conversation abruptly.",
                    "Thank the interviewer, show appreciation for the opportunity, and close politely.",
                    "Ask unrelated personal questions.",
                    "Leave without saying anything."
            }
    };

    private final int[] communicationCorrectAnswers = {
            3, 3, 0, 2, 2,
            1, 0, 2, 2, 1,
            3, 2, 1, 3, 0,
            0, 3, 1, 0, 1
    };

    private final ArrayList<Integer> activeCommunicationQuestionIndexes =
            new ArrayList<>();

    private int communicationQuestionIndex = 0;
    private int communicationScore = 0;
    private int communicationAnswered = 0;
    private int communicationTimedOut = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_main);

        preferences = getSharedPreferences(
                PREF_NAME,
                MODE_PRIVATE
        );

        databaseHelper = new InterviewAceDatabaseHelper(this);

        initializeViews();
        setupButtons();
        setupCameraPreview();
        checkExistingSession();
    }

    private void initializeViews() {

        sectionLogin = findViewById(R.id.sectionLogin);
        sectionDashboard = findViewById(R.id.sectionDashboard);
        videoInterviewSection = findViewById(R.id.videoInterviewSection);
        sectionResult = findViewById(R.id.sectionResult);
        sectionHistory = findViewById(R.id.sectionHistory);

        etUsername = findViewById(R.id.etUsername);
        etLoginPassword = findViewById(R.id.etLoginPassword);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);

        tvWelcome = findViewById(R.id.tvWelcome);
        btnStartHR = findViewById(R.id.btnStartHR);
        btnStartTech = findViewById(R.id.btnStartTech);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnStartAptitude = findViewById(R.id.btnStartAptitude);
        btnStartCommunication = findViewById(R.id.btnStartCommunication);
        btnResumeAnalyzer = findViewById(R.id.btnResumeAnalyzer);
        btnBodyLanguageAnalyzer =
                findViewById(R.id.btnBodyLanguageAnalyzer);
        btnViewProgress = findViewById(R.id.btnViewProgress);
        btnLogout = findViewById(R.id.btnLogout);

        tvVideoInterviewTitle =
                findViewById(R.id.tvVideoInterviewTitle);

        tvInterviewBadge =
                findViewById(R.id.tvInterviewBadge);

        tvVideoQuestion =
                findViewById(R.id.tvVideoQuestion);

        tvQuestion =
                findViewById(R.id.tvQuestion);

        tvQuestionTimer =
                findViewById(R.id.tvQuestionTimer);

        tvRecordingStatus =
                findViewById(R.id.tvRecordingStatus);

        cameraPreview =
                findViewById(R.id.cameraPreview);

        btnStartRecording =
                findViewById(R.id.btnStartRecording);

        btnStopRecording =
                findViewById(R.id.btnStopRecording);

        btnNextQuestion =
                findViewById(R.id.btnNextQuestion);

        tvScore =
                findViewById(R.id.tvScore);

        tvFeedback =
                findViewById(R.id.tvFeedback);

        btnBackToDashboard =
                findViewById(R.id.btnBackToDashboard);

        tvHistoryData =
                findViewById(R.id.tvHistoryData);

        btnHistoryBack =
                findViewById(R.id.btnHistoryBack);
    }

    private void setupButtons() {

        if (btnLogin != null) {
            btnLogin.setOnClickListener(view -> loginUser());
        }

        if (btnRegister != null) {
            btnRegister.setOnClickListener(view -> openRegistration());
        }

        Button btnAdminLogin = findViewById(R.id.btnAdminLogin);

        if (btnAdminLogin != null) {
            btnAdminLogin.setOnClickListener(v -> {
                Intent intent = new Intent(
                        MainActivity.this,
                        AdminLoginActivity.class
                );

                startActivity(intent);
            });
        }

        if (btnStartHR != null) {
            btnStartHR.setOnClickListener(
                    view -> startVideoInterview("HR")
            );
        }

        if (btnStartTech != null) {
            btnStartTech.setOnClickListener(
                    view -> startVideoInterview("Technical")
            );
        }

        if (btnViewHistory != null) {
            btnViewHistory.setOnClickListener(
                    view -> showHistory()
            );
        }

        if (btnResumeAnalyzer != null) {
            btnResumeAnalyzer.setOnClickListener(v -> {
                Intent intent = new Intent(
                        MainActivity.this,
                        ResumeAnalyzerActivity.class
                );

                startActivity(intent);
            });
        }

        if (btnBodyLanguageAnalyzer != null) {
            btnBodyLanguageAnalyzer.setOnClickListener(v -> {
                Intent intent = new Intent(
                        MainActivity.this,
                        BodyLanguageAnalyzerActivity.class
                );

                startActivity(intent);
            });
        }

        if (btnViewProgress != null) {
            btnViewProgress.setOnClickListener(v -> {
                Intent intent = new Intent(
                        MainActivity.this,
                        ProgressActivity.class
                );

                startActivity(intent);
            });
        }

        if (btnStartAptitude != null) {
            btnStartAptitude.setOnClickListener(v -> {
                Intent intent = new Intent(
                        MainActivity.this,
                        AptitudeActivity.class
                );

                showAptitudeCategoryDialog(intent);
            });
        }

        if (btnStartCommunication != null) {
            btnStartCommunication.setOnClickListener(
                    v -> startCommunicationPractice()
            );
        }

        if (btnStartRecording != null) {
            btnStartRecording.setOnClickListener(
                    view -> startRecording()
            );
        }

        if (btnStopRecording != null) {
            btnStopRecording.setOnClickListener(
                    view -> stopRecording()
            );
        }

        if (btnNextQuestion != null) {
            btnNextQuestion.setOnClickListener(
                    view -> goToNextQuestion()
            );
        }

        if (btnBackToDashboard != null) {
            btnBackToDashboard.setOnClickListener(
                    view -> showDashboard()
            );
        }

        if (btnHistoryBack != null) {
            btnHistoryBack.setOnClickListener(
                    view -> showDashboard()
            );
        }

        if (btnLogout != null) {
            btnLogout.setOnClickListener(
                    view -> logoutUser()
            );
        }
    }

    private void showAptitudeCategoryDialog(Intent intent) {

        String[] categories = {
                "Quantitative Aptitude",
                "Logical Reasoning",
                "Verbal Ability",
                "Data Interpretation"
        };

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Choose Aptitude Category")
                .setItems(
                        categories,
                        (dialog, which) -> {
                            intent.putExtra(
                                    "category",
                                    categories[which]
                            );

                            startActivity(intent);
                        }
                )
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void checkExistingSession() {

        preferences.edit()
                .putBoolean("is_logged_in", false)
                .remove("user_role")
                .apply();

        currentUser = "";
        showLogin();
    }

    private void loginUser() {

        String email = etUsername.getText()
                .toString()
                .trim();

        String password = "";

        if (etLoginPassword != null) {
            password = etLoginPassword.getText().toString();
        }

        if (TextUtils.isEmpty(email)) {
            etUsername.setError("Enter your registered email");
            etUsername.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(password)) {
            if (etLoginPassword != null) {
                etLoginPassword.setError("Enter your password");
                etLoginPassword.requestFocus();
            }

            return;
        }

        boolean registered = preferences.getBoolean(
                "profile_registered",
                false
        );

        if (!registered) {
            Toast.makeText(
                    this,
                    "No account found. Please register first.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        String savedEmail = preferences.getString(
                "profile_email",
                ""
        );

        String savedPassword = preferences.getString(
                "profile_password",
                ""
        );

        if (!email.equalsIgnoreCase(savedEmail)) {
            etUsername.setError(
                    "Email does not match the registered account"
            );

            return;
        }

        if (!password.equals(savedPassword)) {
            if (etLoginPassword != null) {
                etLoginPassword.setError("Incorrect password");
            }

            return;
        }

        currentUser = preferences.getString(
                "profile_name",
                "Student"
        );

        preferences.edit()
                .putBoolean("is_logged_in", true)
                .putString("user_role", "USER")
                .apply();

        Toast.makeText(
                this,
                "Login successful!",
                Toast.LENGTH_SHORT
        ).show();

        showDashboard();
    }

    private void openRegistration() {

        Intent intent = new Intent(
                MainActivity.this,
                RegisterActivity.class
        );

        startActivity(intent);
    }

    private void logoutUser() {

        cancelQuestionTimer();

        if (isRecording) {
            finishRecording(false);
        }

        closeCamera();

        preferences.edit()
                .putBoolean("is_logged_in", false)
                .remove("user_role")
                .apply();

        currentUser = "";
        currentCategory = "";
        currentQuestionIndex = 0;
        answeredQuestions = 0;
        timedOutQuestions = 0;

        Toast.makeText(
                this,
                "Logged out successfully.",
                Toast.LENGTH_SHORT
        ).show();

        showLogin();
    }

    private void showLogin() {

        hideAllSections();

        if (sectionLogin != null) {
            sectionLogin.setVisibility(View.VISIBLE);
        }

        if (etUsername != null) {
            etUsername.setText("");
        }

        if (etLoginPassword != null) {
            etLoginPassword.setText("");
        }
    }

    private void showDashboard() {

        cancelQuestionTimer();

        if (isRecording) {
            finishRecording(false);
        }

        closeCamera();
        hideAllSections();

        if (sectionDashboard != null) {
            sectionDashboard.setVisibility(View.VISIBLE);
        }

        if (currentUser.isEmpty()) {
            currentUser = preferences.getString(
                    "profile_name",
                    "Student"
            );
        }

        String name = preferences.getString(
                "profile_name",
                currentUser
        );

        if (tvWelcome != null) {
            tvWelcome.setText(
                    "Welcome, " + name + " 👋"
            );
        }
    }

    private void startVideoInterview(String category) {

        currentCategory = category;
        currentQuestionIndex = 0;
        answeredQuestions = 0;
        timedOutQuestions = 0;

        recordedVideoPaths.clear();

        loadInterviewQuestions(category);

        if (activeInterviewQuestions.isEmpty()) {
            Toast.makeText(
                    this,
                    "No interview questions available.",
                    Toast.LENGTH_LONG
            ).show();

            return;
        }

        Collections.shuffle(activeInterviewQuestions);

        if (category.equalsIgnoreCase("HR")) {
            tvVideoInterviewTitle.setText("HR Interview");
            tvInterviewBadge.setText("HR");
        } else {
            tvVideoInterviewTitle.setText("Technical Interview");
            tvInterviewBadge.setText("TECHNICAL");
        }

        hideAllSections();

        videoInterviewSection.setVisibility(View.VISIBLE);

        showCurrentQuestion();
        checkPermissionsAndOpenCamera();
    }

    private void loadInterviewQuestions(String category) {

        activeInterviewQuestions.clear();

        boolean loadedFromDatabase =
                loadDatabaseInterviewQuestions(category);

        if (!loadedFromDatabase) {
            loadDefaultInterviewQuestions(category);
        }
    }

    private boolean loadDatabaseInterviewQuestions(String category) {

        if (databaseHelper == null) {
            return false;
        }

        Cursor cursor = null;

        try {
            cursor = databaseHelper.getQuestionsByCategory(category);

            if (cursor == null) {
                return false;
            }

            int questionIndex = cursor.getColumnIndex("question");

            if (questionIndex == -1) {
                return false;
            }

            while (cursor.moveToNext()) {
                String question = cursor.getString(questionIndex);

                if (!TextUtils.isEmpty(question)) {
                    activeInterviewQuestions.add(question.trim());
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            activeInterviewQuestions.clear();
            return false;

        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        return !activeInterviewQuestions.isEmpty();
    }

    private void loadDefaultInterviewQuestions(String category) {

        if (category.equalsIgnoreCase("HR")) {
            activeInterviewQuestions.addAll(
                    Arrays.asList(hrQuestions)
            );
        } else {
            activeInterviewQuestions.addAll(
                    Arrays.asList(technicalQuestions)
            );
        }
    }

    private void showCurrentQuestion() {

        cancelQuestionTimer();

        int totalQuestions = activeInterviewQuestions.size();

        if (totalQuestions == 0) {
            return;
        }

        String question = getCurrentQuestion();

        tvVideoQuestion.setText(
                "Question " +
                        (currentQuestionIndex + 1) +
                        " of " +
                        totalQuestions
        );

        tvQuestion.setText(question);
        tvQuestionTimer.setText("00:40");

        tvRecordingStatus.setText(
                "Camera ready. Press START RECORDING when ready."
        );

        btnStartRecording.setVisibility(View.VISIBLE);
        btnStartRecording.setEnabled(true);
        btnStopRecording.setEnabled(false);

        btnNextQuestion.setVisibility(View.GONE);
        btnNextQuestion.setEnabled(false);
    }

    private String getCurrentQuestion() {

        if (activeInterviewQuestions.isEmpty()) {
            return "No question available.";
        }

        if (currentQuestionIndex < 0 ||
                currentQuestionIndex >= activeInterviewQuestions.size()) {
            return "No question available.";
        }

        return activeInterviewQuestions.get(currentQuestionIndex);
    }

    private void checkPermissionsAndOpenCamera() {

        boolean cameraGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED;

        boolean audioGranted =
                ContextCompat.checkSelfPermission(
                        this,
                        Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED;

        if (cameraGranted && audioGranted) {
            openCamera();
        } else {
            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.CAMERA,
                            Manifest.permission.RECORD_AUDIO
                    },
                    CAMERA_PERMISSION_CODE
            );
        }
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults
    ) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode == CAMERA_PERMISSION_CODE) {

            boolean granted = true;

            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    granted = false;
                    break;
                }
            }

            if (granted) {
                openCamera();
            } else {
                Toast.makeText(
                        this,
                        "Camera and microphone permissions are required.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    private void setupCameraPreview() {

        if (cameraPreview == null) {
            return;
        }

        cameraPreview.setSurfaceTextureListener(
                new TextureView.SurfaceTextureListener() {

                    @Override
                    public void onSurfaceTextureAvailable(
                            @NonNull SurfaceTexture surface,
                            int width,
                            int height
                    ) {
                        if (!currentCategory.isEmpty()) {
                            openCamera();
                        }
                    }

                    @Override
                    public void onSurfaceTextureSizeChanged(
                            @NonNull SurfaceTexture surface,
                            int width,
                            int height
                    ) {
                    }

                    @Override
                    public boolean onSurfaceTextureDestroyed(
                            @NonNull SurfaceTexture surface
                    ) {
                        closeCamera();
                        return true;
                    }

                    @Override
                    public void onSurfaceTextureUpdated(
                            @NonNull SurfaceTexture surface
                    ) {
                    }
                }
        );
    }

    private void openCamera() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        if (cameraPreview == null ||
                !cameraPreview.isAvailable()) {
            return;
        }

        CameraManager cameraManager =
                (CameraManager) getSystemService(
                        Context.CAMERA_SERVICE
                );

        if (cameraManager == null) {
            return;
        }

        if (cameraDevice != null) {
            return;
        }

        try {

            String frontCameraId = null;
            String[] cameraIds = cameraManager.getCameraIdList();

            if (cameraIds.length == 0) {
                Toast.makeText(
                        this,
                        "No camera found.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            for (String id : cameraIds) {

                CameraCharacteristics characteristics =
                        cameraManager.getCameraCharacteristics(id);

                Integer facing = characteristics.get(
                        CameraCharacteristics.LENS_FACING
                );

                if (facing != null &&
                        facing == CameraCharacteristics.LENS_FACING_FRONT) {

                    frontCameraId = id;
                    break;
                }
            }

            if (frontCameraId == null) {
                Toast.makeText(
                        this,
                        "Front camera not found.",
                        Toast.LENGTH_LONG
                ).show();

                return;
            }

            cameraId = frontCameraId;

            cameraManager.openCamera(
                    cameraId,
                    new CameraDevice.StateCallback() {

                        @Override
                        public void onOpened(
                                @NonNull CameraDevice camera
                        ) {
                            cameraDevice = camera;
                            startCameraPreview();
                        }

                        @Override
                        public void onDisconnected(
                                @NonNull CameraDevice camera
                        ) {
                            camera.close();
                            cameraDevice = null;
                        }

                        @Override
                        public void onError(
                                @NonNull CameraDevice camera,
                                int error
                        ) {
                            camera.close();
                            cameraDevice = null;

                            Toast.makeText(
                                    MainActivity.this,
                                    "Camera error.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    },
                    null
            );

        } catch (Exception e) {
            e.printStackTrace();

            Toast.makeText(
                    this,
                    "Unable to access front camera.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void startCameraPreview() {

        if (cameraDevice == null ||
                cameraPreview == null ||
                !cameraPreview.isAvailable()) {
            return;
        }

        try {

            SurfaceTexture texture = cameraPreview.getSurfaceTexture();

            if (texture == null) {
                return;
            }

            texture.setDefaultBufferSize(
                    cameraPreview.getWidth(),
                    cameraPreview.getHeight()
            );

            Surface surface = new Surface(texture);

            cameraDevice.createCaptureSession(
                    Collections.singletonList(surface),
                    new CameraCaptureSession.StateCallback() {

                        @Override
                        public void onConfigured(
                                @NonNull CameraCaptureSession session
                        ) {

                            cameraCaptureSession = session;

                            try {

                                CaptureRequest.Builder builder =
                                        cameraDevice.createCaptureRequest(
                                                CameraDevice.TEMPLATE_PREVIEW
                                        );

                                builder.addTarget(surface);

                                session.setRepeatingRequest(
                                        builder.build(),
                                        null,
                                        null
                                );

                            } catch (Exception e) {
                                e.printStackTrace();
                            }
                        }

                        @Override
                        public void onConfigureFailed(
                                @NonNull CameraCaptureSession session
                        ) {
                            Toast.makeText(
                                    MainActivity.this,
                                    "Unable to start camera preview.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    },
                    null
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startRecording() {

        if (cameraDevice == null) {
            Toast.makeText(
                    this,
                    "Camera is not ready.",
                    Toast.LENGTH_SHORT
            ).show();

            return;
        }

        if (isRecording) {
            return;
        }

        try {

            File directory = getExternalFilesDir(
                    Environment.DIRECTORY_MOVIES
            );

            if (directory == null) {
                Toast.makeText(
                        this,
                        "Unable to access video storage.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            if (!directory.exists()) {
                directory.mkdirs();
            }

            String timestamp = new SimpleDateFormat(
                    "yyyyMMdd_HHmmss",
                    Locale.getDefault()
            ).format(new Date());

            File video = new File(
                    directory,
                    "InterviewAce_" + timestamp + ".mp4"
            );

            currentVideoPath = video.getAbsolutePath();

            mediaRecorder = new MediaRecorder();

            mediaRecorder.setVideoSource(
                    MediaRecorder.VideoSource.SURFACE
            );

            mediaRecorder.setAudioSource(
                    MediaRecorder.AudioSource.MIC
            );

            mediaRecorder.setOutputFormat(
                    MediaRecorder.OutputFormat.MPEG_4
            );

            mediaRecorder.setOutputFile(currentVideoPath);

            mediaRecorder.setVideoEncodingBitRate(3_000_000);
            mediaRecorder.setVideoFrameRate(30);
            mediaRecorder.setVideoSize(1280, 720);

            mediaRecorder.setVideoEncoder(
                    MediaRecorder.VideoEncoder.H264
            );

            mediaRecorder.setAudioEncoder(
                    MediaRecorder.AudioEncoder.AAC
            );

            mediaRecorder.prepare();

            SurfaceTexture texture = cameraPreview.getSurfaceTexture();

            if (texture == null) {
                releaseMediaRecorder();
                return;
            }

            texture.setDefaultBufferSize(
                    cameraPreview.getWidth(),
                    cameraPreview.getHeight()
            );

            Surface previewSurface = new Surface(texture);
            Surface recorderSurface = mediaRecorder.getSurface();

            cameraDevice.createCaptureSession(
                    Arrays.asList(
                            previewSurface,
                            recorderSurface
                    ),
                    new CameraCaptureSession.StateCallback() {

                        @Override
                        public void onConfigured(
                                @NonNull CameraCaptureSession session
                        ) {

                            cameraCaptureSession = session;

                            try {

                                CaptureRequest.Builder builder =
                                        cameraDevice.createCaptureRequest(
                                                CameraDevice.TEMPLATE_RECORD
                                        );

                                builder.addTarget(previewSurface);
                                builder.addTarget(recorderSurface);

                                session.setRepeatingRequest(
                                        builder.build(),
                                        null,
                                        null
                                );

                                mediaRecorder.start();
                                isRecording = true;

                                btnStartRecording.setEnabled(false);
                                btnStopRecording.setEnabled(true);

                                tvRecordingStatus.setText(
                                        "● Recording... Speak clearly."
                                );

                                startQuestionTimer();

                            } catch (Exception e) {

                                e.printStackTrace();
                                releaseMediaRecorder();

                                Toast.makeText(
                                        MainActivity.this,
                                        "Unable to start recording.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }

                        @Override
                        public void onConfigureFailed(
                                @NonNull CameraCaptureSession session
                        ) {

                            Toast.makeText(
                                    MainActivity.this,
                                    "Recording session failed.",
                                    Toast.LENGTH_SHORT
                            ).show();

                            releaseMediaRecorder();
                        }
                    },
                    null
            );

        } catch (Exception e) {

            e.printStackTrace();
            releaseMediaRecorder();

            Toast.makeText(
                    this,
                    "Unable to start recording.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void startQuestionTimer() {

        cancelQuestionTimer();

        questionTimer = new CountDownTimer(
                QUESTION_TIME_SECONDS * 1000L,
                1000
        ) {

            @Override
            public void onTick(long remaining) {

                long seconds = remaining / 1000;

                tvQuestionTimer.setText(
                        String.format(
                                Locale.getDefault(),
                                "00:%02d",
                                seconds
                        )
                );
            }

            @Override
            public void onFinish() {

                tvQuestionTimer.setText("00:00");

                timedOutQuestions++;

                tvRecordingStatus.setText(
                        "Time is over. Answer recorded."
                );

                finishRecording(true);
            }
        };

        questionTimer.start();
    }

    private void cancelQuestionTimer() {

        if (questionTimer != null) {
            questionTimer.cancel();
            questionTimer = null;
        }
    }

    private void stopRecording() {

        if (!isRecording) {
            return;
        }

        cancelQuestionTimer();
        finishRecording(false);
    }

    private void finishRecording(boolean timedOut) {

        if (!isRecording) {
            prepareNextQuestion();
            return;
        }

        isRecording = false;

        try {

            if (mediaRecorder != null) {
                mediaRecorder.stop();

                if (!currentVideoPath.isEmpty()) {
                    recordedVideoPaths.add(currentVideoPath);
                }
            }

        } catch (Exception e) {
            e.printStackTrace();

        } finally {
            releaseMediaRecorder();
        }

        answeredQuestions++;

        btnStartRecording.setEnabled(false);
        btnStopRecording.setEnabled(false);

        btnNextQuestion.setVisibility(View.VISIBLE);
        btnNextQuestion.setEnabled(true);

        if (!timedOut) {
            tvRecordingStatus.setText(
                    "Recording stopped successfully."
            );
        }
    }

    private void prepareNextQuestion() {

        int totalQuestions = activeInterviewQuestions.size();

        if (totalQuestions == 0) {
            return;
        }

        if (currentQuestionIndex >= totalQuestions - 1) {
            submitCompleteInterview();
            return;
        }

        currentQuestionIndex++;

        showCurrentQuestion();

        if (cameraDevice == null) {
            openCamera();
        }
    }

    private void goToNextQuestion() {

        if (isRecording) {
            stopRecording();
            return;
        }

        prepareNextQuestion();
    }

    private void submitCompleteInterview() {

        cancelQuestionTimer();
        closeCamera();

        int score;

        if (timedOutQuestions >= 3) {
            score = 50;
        } else if (timedOutQuestions == 2) {
            score = 60;
        } else if (timedOutQuestions == 1) {
            score = 70;
        } else {
            score = 80;
        }

        saveInterviewResult(currentCategory, score);
        showResult(score);
    }

    private void showResult(int score) {

        hideAllSections();

        sectionResult.setVisibility(View.VISIBLE);

        tvScore.setText(score + "%");

        if (score >= 80) {

            tvFeedback.setText(
                    "Excellent performance!\n\n" +
                            "Strengths:\n" +
                            "• Good interview participation\n" +
                            "• Most questions completed\n\n" +
                            "Keep practising communication and technical explanations."
            );

        } else if (score >= 60) {

            tvFeedback.setText(
                    "Good attempt!\n\n" +
                            "Work on:\n" +
                            "• Answer structure\n" +
                            "• Communication\n" +
                            "• Time management"
            );

        } else {

            tvFeedback.setText(
                    "Keep practising!\n\n" +
                            "Focus on confidence, communication and completing answers within the given time."
            );
        }
    }

    private void saveInterviewResult(String category, int score) {

        String oldHistory = preferences.getString(
                "history",
                ""
        );

        String timestamp = new SimpleDateFormat(
                "dd MMM yyyy, hh:mm a",
                Locale.getDefault()
        ).format(new Date());

        String record = category +
                " Interview | Score: " +
                score +
                "% | " +
                timestamp;

        String updatedHistory;

        if (oldHistory.isEmpty()) {
            updatedHistory = record;
        } else {
            updatedHistory = record + "\n\n" + oldHistory;
        }

        preferences.edit()
                .putString("history", updatedHistory)
                .putInt("last_score", score)
                .apply();

        if (databaseHelper != null) {

            String userEmail = preferences.getString(
                    "profile_email",
                    currentUser
            );

            int totalQuestions = activeInterviewQuestions.size();

            databaseHelper.saveInterviewAttempt(
                    userEmail,
                    category,
                    score,
                    totalQuestions,
                    0,
                    0,
                    0,
                    timedOutQuestions,
                    timestamp
            );
        }
    }

    private void showHistory() {

        hideAllSections();

        sectionHistory.setVisibility(View.VISIBLE);

        String history = preferences.getString(
                "history",
                ""
        );

        if (history.isEmpty()) {
            tvHistoryData.setText(
                    "No interview attempts yet."
            );
        } else {
            tvHistoryData.setText(history);
        }
    }

    private void showProgress() {

        cancelQuestionTimer();

        if (isRecording) {
            finishRecording(false);
        }

        closeCamera();

        String history = preferences.getString(
                "history",
                ""
        );

        if (history.isEmpty()) {

            new androidx.appcompat.app.AlertDialog.Builder(this)
                    .setTitle("Progress & Performance")
                    .setMessage(
                            "No interview attempts yet.\n\n" +
                                    "Start an HR or Technical Interview to begin tracking your performance."
                    )
                    .setPositiveButton(
                            "Start Practising",
                            (dialog, which) -> {
                                dialog.dismiss();
                                showDashboard();
                            }
                    )
                    .show();

            return;
        }

        int totalAttempts = countHistoryOccurrences(
                history,
                " | Score:"
        );

        int totalScore = calculateTotalScores(history);

        int averageScore = 0;

        if (totalAttempts > 0) {
            averageScore = totalScore / totalAttempts;
        }

        int hrAttempts = countHistoryOccurrences(
                history,
                "HR Interview"
        );

        int technicalAttempts = countHistoryOccurrences(
                history,
                "Technical Interview"
        );

        int aptitudeAttempts = preferences.getInt(
                "aptitude_attempts",
                0
        );

        int communicationAttempts = preferences.getInt(
                "communication_attempts",
                0
        );

        int bodyLanguageAttempts = preferences.getInt(
                "body_language_attempts",
                0
        );

        String performanceLevel;

        if (averageScore >= 80) {
            performanceLevel = "Excellent";
        } else if (averageScore >= 60) {
            performanceLevel = "Good";
        } else {
            performanceLevel = "Needs Improvement";
        }

        String strengths;
        String improvements;

        if (averageScore >= 80) {

            strengths =
                    "• Strong interview participation\n" +
                            "• Good completion rate\n" +
                            "• Consistent practice";

            improvements =
                    "• Continue improving answer quality\n" +
                            "• Practise advanced technical questions\n" +
                            "• Maintain communication confidence";

        } else if (averageScore >= 60) {

            strengths =
                    "• Regular interview participation\n" +
                            "• Basic interview confidence\n" +
                            "• Good potential for improvement";

            improvements =
                    "• Improve answer structure\n" +
                            "• Practise communication regularly\n" +
                            "• Manage the 40-second answer limit";

        } else {

            strengths =
                    "• You have started practising\n" +
                            "• You are building interview experience";

            improvements =
                    "• Practise more frequently\n" +
                            "• Improve answer structure\n" +
                            "• Work on communication confidence\n" +
                            "• Focus on completing answers within time";
        }

        String recommendations;

        if (averageScore >= 80) {

            recommendations =
                    "1. Try advanced technical questions.\n" +
                            "2. Continue HR interview practice.\n" +
                            "3. Review your previous answers.\n" +
                            "4. Use the Resume Analyzer before applying for jobs.";

        } else if (averageScore >= 60) {

            recommendations =
                    "1. Practise HR interviews regularly.\n" +
                            "2. Strengthen technical fundamentals.\n" +
                            "3. Complete Communication Practice.\n" +
                            "4. Review your weak areas after every attempt.";

        } else {

            recommendations =
                    "1. Start with basic interview questions.\n" +
                            "2. Practise communication every day.\n" +
                            "3. Focus on short and structured answers.\n" +
                            "4. Repeat interviews to build confidence.";
        }

        String progressMessage =
                "Overall Performance: " +
                        performanceLevel +
                        "\n\n" +

                        "Average Interview Score: " +
                        averageScore +
                        "%\n\n" +

                        "Interview Attempts: " +
                        totalAttempts +
                        "\n\n" +

                        "HR Interviews: " +
                        hrAttempts +
                        "\n" +

                        "Technical Interviews: " +
                        technicalAttempts +
                        "\n\n" +

                        "Aptitude Attempts: " +
                        aptitudeAttempts +
                        "\n" +

                        "Communication Practice: " +
                        communicationAttempts +
                        "\n" +

                        "Body Language Sessions: " +
                        bodyLanguageAttempts +
                        "\n\n" +

                        "STRENGTHS\n" +
                        strengths +
                        "\n\n" +

                        "AREAS TO IMPROVE\n" +
                        improvements +
                        "\n\n" +

                        "PERSONALIZED RECOMMENDATIONS\n" +
                        recommendations;

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Progress & Performance")
                .setMessage(progressMessage)
                .setPositiveButton(
                        "Back to Dashboard",
                        (dialog, which) -> {
                            dialog.dismiss();
                            showDashboard();
                        }
                )
                .show();
    }

    private int countHistoryOccurrences(
            String text,
            String searchText
    ) {

        if (TextUtils.isEmpty(text) ||
                TextUtils.isEmpty(searchText)) {
            return 0;
        }

        int count = 0;
        int index = 0;

        while ((index = text.indexOf(searchText, index)) != -1) {
            count++;
            index += searchText.length();
        }

        return count;
    }

    private int calculateTotalScores(String history) {

        if (TextUtils.isEmpty(history)) {
            return 0;
        }

        int total = 0;

        String[] records = history.split("\\n\\n");

        for (String record : records) {

            int scorePosition = record.indexOf("Score:");

            if (scorePosition == -1) {
                continue;
            }

            String scoreText = record.substring(
                    scorePosition + "Score:".length()
            ).trim();

            int percentPosition = scoreText.indexOf("%");

            if (percentPosition != -1) {
                scoreText = scoreText.substring(
                        0,
                        percentPosition
                ).trim();
            }

            try {
                total += Integer.parseInt(scoreText);
            } catch (NumberFormatException ignored) {
            }
        }

        return total;
    }

    private void startCommunicationPractice() {

        communicationQuestionIndex = 0;
        communicationScore = 0;
        communicationAnswered = 0;
        communicationTimedOut = 0;

        activeCommunicationQuestionIndexes.clear();

        ArrayList<Integer> allIndexes = new ArrayList<>();

        for (int i = 0; i < communicationQuestions.length; i++) {
            allIndexes.add(i);
        }

        Collections.shuffle(allIndexes);

        int questionsForSession = Math.min(5, allIndexes.size());

        activeCommunicationQuestionIndexes.addAll(
                allIndexes.subList(0, questionsForSession)
        );

        showCommunicationQuestion();
    }

    private void showCommunicationQuestion() {

        if (communicationQuestionIndex >=
                activeCommunicationQuestionIndexes.size()) {

            showCommunicationResult();
            return;
        }

        int actualQuestionIndex =
                activeCommunicationQuestionIndexes.get(
                        communicationQuestionIndex
                );

        final androidx.appcompat.app.AlertDialog dialog =
                new androidx.appcompat.app.AlertDialog.Builder(this)
                        .create();

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);

        int padding = (int) (
                20 *
                        getResources()
                                .getDisplayMetrics()
                                .density
        );

        layout.setPadding(
                padding,
                padding,
                padding,
                padding
        );

        TextView questionNumber = new TextView(this);

        questionNumber.setText(
                "Communication Practice • Question " +
                        (communicationQuestionIndex + 1) +
                        " of " +
                        activeCommunicationQuestionIndexes.size()
        );

        questionNumber.setTextSize(14);

        questionNumber.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.ia_primary
                )
        );

        TextView question = new TextView(this);

        question.setText(
                communicationQuestions[actualQuestionIndex]
        );

        question.setTextSize(17);

        question.setTextColor(
                ContextCompat.getColor(
                        this,
                        R.color.ia_text_primary
                )
        );

        question.setPadding(0, 15, 0, 15);

        RadioGroup radioGroup = new RadioGroup(this);
        radioGroup.setOrientation(RadioGroup.VERTICAL);

        String[] options =
                communicationOptions[actualQuestionIndex];

        for (int i = 0; i < options.length; i++) {

            RadioButton radioButton = new RadioButton(this);

            radioButton.setText(options[i]);
            radioButton.setTextSize(15);
            radioButton.setPadding(0, 8, 0, 8);
            radioButton.setId(View.generateViewId());

            radioGroup.addView(radioButton);
        }

        Button submitButton = new Button(this);
        submitButton.setText("Submit Answer");

        Button nextButton = new Button(this);
        nextButton.setText("Next Question");
        nextButton.setEnabled(false);

        layout.addView(questionNumber);
        layout.addView(question);
        layout.addView(radioGroup);
        layout.addView(submitButton);
        layout.addView(nextButton);

        dialog.setView(layout);
        dialog.setCanceledOnTouchOutside(false);
        dialog.setCancelable(false);

        final boolean[] submitted = {false};

        submitButton.setOnClickListener(v -> {

            if (submitted[0]) {
                return;
            }

            int selectedId = radioGroup.getCheckedRadioButtonId();

            if (selectedId == -1) {
                Toast.makeText(
                        MainActivity.this,
                        "Please select an answer.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            submitted[0] = true;
            communicationAnswered++;

            int selectedIndex = -1;

            for (int i = 0; i < radioGroup.getChildCount(); i++) {

                View child = radioGroup.getChildAt(i);

                if (child.getId() == selectedId) {
                    selectedIndex = i;
                    break;
                }
            }

            if (selectedIndex ==
                    communicationCorrectAnswers[
                            actualQuestionIndex
                    ]) {

                communicationScore++;

                Toast.makeText(
                        MainActivity.this,
                        "Correct! Good communication choice.",
                        Toast.LENGTH_SHORT
                ).show();

            } else {

                Toast.makeText(
                        MainActivity.this,
                        "Review this communication principle.",
                        Toast.LENGTH_SHORT
                ).show();
            }

            submitButton.setEnabled(false);
            nextButton.setEnabled(true);
        });

        nextButton.setOnClickListener(v -> {

            communicationQuestionIndex++;

            dialog.dismiss();

            showCommunicationQuestion();
        });

        dialog.show();
    }

    private void showCommunicationResult() {


        int total = activeCommunicationQuestionIndexes.size();

        int percentage = (communicationScore * 100) / total;

        String feedback;

        if (percentage >= 80) {

            feedback =
                    "Excellent communication skills!\n\n" +
                            "Strengths:\n" +
                            "• Clear and structured responses\n" +
                            "• Good listening approach\n" +
                            "• Professional communication\n\n" +
                            "Keep practising to maintain your confidence.";

        } else if (percentage >= 60) {

            feedback =
                    "Good communication performance!\n\n" +
                            "Areas to improve:\n" +
                            "• Organize your answers clearly\n" +
                            "• Listen carefully before responding\n" +
                            "• Use simple and relevant examples\n" +
                            "• Practise answering within the time limit.";

        } else {

            feedback =
                    "Keep practising your communication skills.\n\n" +
                            "Focus on:\n" +
                            "• Clear speaking\n" +
                            "• Answer structure\n" +
                            "• Active listening\n" +
                            "• Confidence\n" +
                            "• Time management.";
        }

        saveCommunicationAttempt(percentage);

        String resultMessage =
                "Score: " +
                        communicationScore +
                        "/" +
                        total +
                        "\n\nPercentage: " +
                        percentage +
                        "%" +
                        "\n\nAnswered: " +
                        communicationAnswered +
                        "\nTimed Out: " +
                        communicationTimedOut +
                        "\n\n" +
                        feedback;

        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Communication Practice Result")
                .setMessage(resultMessage)
                .setPositiveButton(
                        "Back to Dashboard",
                        (dialog, which) -> {
                            dialog.dismiss();
                            showDashboard();
                        }
                )
                .setNeutralButton(
                        "Practice Again",
                        (dialog, which) -> {
                            dialog.dismiss();
                            startCommunicationPractice();
                        }
                )
                .show();
    }

    private void saveCommunicationAttempt(int percentage) {

        int attempts = preferences.getInt(
                "communication_attempts",
                0
        );

        preferences.edit()
                .putInt(
                        "communication_attempts",
                        attempts + 1
                )
                .putInt(
                        "last_communication_score",
                        percentage
                )
                .apply();
    }

    private void hideAllSections() {

        if (sectionLogin != null) {
            sectionLogin.setVisibility(View.GONE);
        }

        if (sectionDashboard != null) {
            sectionDashboard.setVisibility(View.GONE);
        }

        if (videoInterviewSection != null) {
            videoInterviewSection.setVisibility(View.GONE);
        }

        if (sectionResult != null) {
            sectionResult.setVisibility(View.GONE);
        }

        if (sectionHistory != null) {
            sectionHistory.setVisibility(View.GONE);
        }
    }

    private void releaseMediaRecorder() {

        if (mediaRecorder != null) {

            try {
                mediaRecorder.reset();
            } catch (Exception ignored) {
            }

            try {
                mediaRecorder.release();
            } catch (Exception ignored) {
            }

            mediaRecorder = null;
        }

        currentVideoPath = "";
    }

    private void closeCamera() {

        cancelQuestionTimer();

        if (cameraCaptureSession != null) {

            try {
                cameraCaptureSession.close();
            } catch (Exception ignored) {
            }

            cameraCaptureSession = null;
        }

        if (cameraDevice != null) {

            try {
                cameraDevice.close();
            } catch (Exception ignored) {
            }

            cameraDevice = null;
        }

        releaseMediaRecorder();
        isRecording = false;
    }

    @Override
    public void onBackPressed() {

        if (sectionDashboard != null &&
                sectionDashboard.getVisibility() == View.VISIBLE) {

            logoutUser();

        } else if (videoInterviewSection != null &&
                videoInterviewSection.getVisibility() == View.VISIBLE) {

            showDashboard();

        } else if (sectionResult != null &&
                sectionResult.getVisibility() == View.VISIBLE) {

            showDashboard();

        } else if (sectionHistory != null &&
                sectionHistory.getVisibility() == View.VISIBLE) {

            showDashboard();

        } else {

            super.onBackPressed();
        }
    }

    @Override
    protected void onPause() {

        super.onPause();

        if (isRecording) {

            try {
                finishRecording(false);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onDestroy() {

        cancelQuestionTimer();
        closeCamera();

        if (databaseHelper != null) {
            databaseHelper.close();
            databaseHelper = null;
        }

        super.onDestroy();
    }
}