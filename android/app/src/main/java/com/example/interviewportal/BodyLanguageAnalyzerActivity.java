package com.example.interviewportal;

import android.Manifest;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.SurfaceTexture;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraCaptureSession;
import android.hardware.camera2.CameraCharacteristics;
import android.hardware.camera2.CameraDevice;
import android.hardware.camera2.CameraManager;
import android.hardware.camera2.CaptureRequest;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.Surface;
import android.view.TextureView;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.util.Collections;

public class BodyLanguageAnalyzerActivity extends AppCompatActivity {

    private static final int CAMERA_PERMISSION_REQUEST = 2001;
    private static final int ANALYSIS_TIME_SECONDS = 40;

    private TextureView bodyCameraPreview;

    private TextView tvBodyAnalysisTimer;
    private TextView tvBodyAnalysisStatus;

    private TextView tvBodyLanguageScore;
    private TextView tvEyeContactFeedback;
    private TextView tvPostureFeedback;
    private TextView tvFaceVisibilityFeedback;
    private TextView tvBodyLanguageSummary;
    private TextView tvBodyLanguageSuggestions;

    private Button btnStartBodyAnalysis;
    private Button btnStopBodyAnalysis;
    private Button btnBodyLanguageBack;

    private LinearLayout bodyAnalysisResultSection;

    private CameraDevice cameraDevice;
    private CameraCaptureSession cameraCaptureSession;
    private CaptureRequest.Builder captureRequestBuilder;

    private CountDownTimer analysisTimer;

    private boolean analysisRunning = false;
    private boolean analysisFinished = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(R.layout.activity_body_language);

        initializeViews();
        setupButtons();

        bodyCameraPreview.setSurfaceTextureListener(
                new TextureView.SurfaceTextureListener() {

                    @Override
                    public void onSurfaceTextureAvailable(
                            @NonNull SurfaceTexture surface,
                            int width,
                            int height) {

                        openCamera();
                    }

                    @Override
                    public void onSurfaceTextureSizeChanged(
                            @NonNull SurfaceTexture surface,
                            int width,
                            int height) {
                    }

                    @Override
                    public boolean onSurfaceTextureDestroyed(
                            @NonNull SurfaceTexture surface) {

                        return true;
                    }

                    @Override
                    public void onSurfaceTextureUpdated(
                            @NonNull SurfaceTexture surface) {
                    }
                }
        );
    }

    private void initializeViews() {

        bodyCameraPreview =
                findViewById(R.id.bodyCameraPreview);

        tvBodyAnalysisTimer =
                findViewById(R.id.tvBodyAnalysisTimer);

        tvBodyAnalysisStatus =
                findViewById(R.id.tvBodyAnalysisStatus);

        btnStartBodyAnalysis =
                findViewById(R.id.btnStartBodyAnalysis);

        btnStopBodyAnalysis =
                findViewById(R.id.btnStopBodyAnalysis);

        btnBodyLanguageBack =
                findViewById(R.id.btnBodyLanguageBack);

        bodyAnalysisResultSection =
                findViewById(R.id.bodyAnalysisResultSection);

        tvBodyLanguageScore =
                findViewById(R.id.tvBodyLanguageScore);

        tvEyeContactFeedback =
                findViewById(R.id.tvEyeContactFeedback);

        tvPostureFeedback =
                findViewById(R.id.tvPostureFeedback);

        tvFaceVisibilityFeedback =
                findViewById(R.id.tvFaceVisibilityFeedback);

        tvBodyLanguageSummary =
                findViewById(R.id.tvBodyLanguageSummary);

        tvBodyLanguageSuggestions =
                findViewById(R.id.tvBodyLanguageSuggestions);
    }

    private void setupButtons() {

        btnStartBodyAnalysis.setOnClickListener(v ->
                startBodyAnalysis()
        );

        btnStopBodyAnalysis.setOnClickListener(v ->
                stopBodyAnalysis()
        );

        btnBodyLanguageBack.setOnClickListener(v ->
                finish()
        );
    }

    private void startBodyAnalysis() {

        if (analysisRunning) {
            return;
        }

        analysisRunning = true;
        analysisFinished = false;

        bodyAnalysisResultSection.setVisibility(
                LinearLayout.GONE
        );

        btnStartBodyAnalysis.setEnabled(false);
        btnStopBodyAnalysis.setEnabled(true);

        tvBodyAnalysisStatus.setText(
                "Analysis running..."
        );

        startAnalysisTimer();
    }

    private void startAnalysisTimer() {

        cancelAnalysisTimer();

        analysisTimer = new CountDownTimer(
                ANALYSIS_TIME_SECONDS * 1000L,
                1000
        ) {

            @Override
            public void onTick(long millisUntilFinished) {

                long seconds =
                        (millisUntilFinished + 999) / 1000;

                tvBodyAnalysisTimer.setText(
                        seconds + "s"
                );
            }

            @Override
            public void onFinish() {

                tvBodyAnalysisTimer.setText("0s");

                if (analysisRunning) {

                    finishBodyAnalysis(
                            "Time completed."
                    );
                }
            }
        };

        analysisTimer.start();
    }

    private void stopBodyAnalysis() {

        if (!analysisRunning) {
            return;
        }

        finishBodyAnalysis(
                "Analysis stopped by user."
        );
    }

    private void finishBodyAnalysis(String status) {

        if (analysisFinished) {
            return;
        }

        analysisFinished = true;
        analysisRunning = false;

        cancelAnalysisTimer();

        btnStartBodyAnalysis.setEnabled(true);
        btnStopBodyAnalysis.setEnabled(false);

        tvBodyAnalysisTimer.setText("0s");

        tvBodyAnalysisStatus.setText(status);

        generateDemoAnalysis();

        bodyAnalysisResultSection.setVisibility(
                LinearLayout.VISIBLE
        );
    }

    private void generateDemoAnalysis() {

        /*
         * This is intentionally a demo/rule-based analyzer.
         *
         * A real AI body-language analyzer would process
         * camera frames using computer vision / ML.
         *
         * No claim is made that these values are actual
         * measurements from the camera.
         */

        int eyeContactScore = 82;
        int postureScore = 78;
        int faceVisibilityScore = 88;

        int overallScore =
                (eyeContactScore
                        + postureScore
                        + faceVisibilityScore) / 3;

        tvBodyLanguageScore.setText(
                "Overall Score: "
                        + overallScore
                        + "/100"
        );

        tvEyeContactFeedback.setText(
                "Eye Contact: Good\n"
                        + "Try to maintain natural eye contact "
                        + "while answering."
        );

        tvPostureFeedback.setText(
                "Posture: Good\n"
                        + "Keep your shoulders relaxed and "
                        + "maintain an upright posture."
        );

        tvFaceVisibilityFeedback.setText(
                "Face Visibility: Good\n"
                        + "Keep your face clearly visible "
                        + "during the interview."
        );

        tvBodyLanguageSummary.setText(
                "Summary\n\n"
                        + "Your demo analysis indicates a "
                        + "generally confident interview posture. "
                        + "Focus on maintaining natural eye contact "
                        + "and relaxed posture."
        );

        tvBodyLanguageSuggestions.setText(
                "Personalized Suggestions\n\n"
                        + "• Maintain natural eye contact.\n"
                        + "• Avoid looking away repeatedly.\n"
                        + "• Sit or stand upright.\n"
                        + "• Keep your shoulders relaxed.\n"
                        + "• Avoid excessive movements.\n"
                        + "• Practice speaking confidently.\n"
                        + "• Use natural facial expressions."
        );

        saveBodyLanguageAttempt(
                overallScore,
                eyeContactScore,
                postureScore,
                faceVisibilityScore
        );
    }

    private void saveBodyLanguageAttempt(
            int overallScore,
            int eyeContactScore,
            int postureScore,
            int faceVisibilityScore
    ) {

        SharedPreferences prefs =
                getSharedPreferences(
                        "InterviewAceProfile",
                        MODE_PRIVATE
                );

        int previousAttempts =
                prefs.getInt(
                        "body_language_attempts",
                        0
                );

        int previousTotalScore =
                prefs.getInt(
                        "body_language_total_score",
                        0
                );

        int newAttempts =
                previousAttempts + 1;

        int newTotalScore =
                previousTotalScore + overallScore;

        prefs.edit()
                .putInt(
                        "body_language_attempts",
                        newAttempts
                )
                .putInt(
                        "body_language_total_score",
                        newTotalScore
                )
                .putInt(
                        "last_body_language_score",
                        overallScore
                )
                .putInt(
                        "last_eye_contact_score",
                        eyeContactScore
                )
                .putInt(
                        "last_posture_score",
                        postureScore
                )
                .putInt(
                        "last_face_visibility_score",
                        faceVisibilityScore
                )
                .apply();
    }

    private void openCamera() {

        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.CAMERA
        ) != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(
                    this,
                    new String[]{
                            Manifest.permission.CAMERA
                    },
                    CAMERA_PERMISSION_REQUEST
            );

            return;
        }

        CameraManager cameraManager =
                (CameraManager) getSystemService(
                        Context.CAMERA_SERVICE
                );

        try {

            String frontCameraId = null;

            for (String cameraId :
                    cameraManager.getCameraIdList()) {

                CameraCharacteristics characteristics =
                        cameraManager.getCameraCharacteristics(
                                cameraId
                        );

                Integer lensFacing =
                        characteristics.get(
                                CameraCharacteristics.LENS_FACING
                        );

                if (lensFacing != null
                        && lensFacing
                        == CameraCharacteristics.LENS_FACING_FRONT) {

                    frontCameraId = cameraId;
                    break;
                }
            }

            if (frontCameraId == null) {

                Toast.makeText(
                        this,
                        "Front camera not available.",
                        Toast.LENGTH_SHORT
                ).show();

                return;
            }

            cameraManager.openCamera(
                    frontCameraId,
                    new CameraDevice.StateCallback() {

                        @Override
                        public void onOpened(
                                @NonNull CameraDevice camera) {

                            cameraDevice = camera;

                            startCameraPreview();
                        }

                        @Override
                        public void onDisconnected(
                                @NonNull CameraDevice camera) {

                            camera.close();
                            cameraDevice = null;
                        }

                        @Override
                        public void onError(
                                @NonNull CameraDevice camera,
                                int error) {

                            camera.close();
                            cameraDevice = null;

                            Toast.makeText(
                                    BodyLanguageAnalyzerActivity.this,
                                    "Camera error.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    },
                    null
            );

        } catch (CameraAccessException e) {

            Toast.makeText(
                    this,
                    "Unable to access camera.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void startCameraPreview() {

        if (cameraDevice == null
                || !bodyCameraPreview.isAvailable()) {

            return;
        }

        SurfaceTexture texture =
                bodyCameraPreview.getSurfaceTexture();

        if (texture == null) {
            return;
        }

        texture.setDefaultBufferSize(
                bodyCameraPreview.getWidth(),
                bodyCameraPreview.getHeight()
        );

        Surface surface =
                new Surface(texture);

        try {

            captureRequestBuilder =
                    cameraDevice.createCaptureRequest(
                            CameraDevice.TEMPLATE_PREVIEW
                    );

            captureRequestBuilder.addTarget(surface);

            cameraDevice.createCaptureSession(
                    Collections.singletonList(surface),
                    new CameraCaptureSession.StateCallback() {

                        @Override
                        public void onConfigured(
                                @NonNull CameraCaptureSession session) {

                            if (cameraDevice == null) {
                                return;
                            }

                            cameraCaptureSession = session;

                            captureRequestBuilder.set(
                                    CaptureRequest.CONTROL_AF_MODE,
                                    CaptureRequest.CONTROL_AF_MODE_CONTINUOUS_PICTURE
                            );

                            try {

                                cameraCaptureSession.setRepeatingRequest(
                                        captureRequestBuilder.build(),
                                        null,
                                        null
                                );

                            } catch (CameraAccessException e) {

                                Toast.makeText(
                                        BodyLanguageAnalyzerActivity.this,
                                        "Unable to start camera preview.",
                                        Toast.LENGTH_SHORT
                                ).show();
                            }
                        }

                        @Override
                        public void onConfigureFailed(
                                @NonNull CameraCaptureSession session) {

                            Toast.makeText(
                                    BodyLanguageAnalyzerActivity.this,
                                    "Camera preview failed.",
                                    Toast.LENGTH_SHORT
                            ).show();
                        }
                    },
                    null
            );

        } catch (CameraAccessException e) {

            Toast.makeText(
                    this,
                    "Unable to create camera preview.",
                    Toast.LENGTH_SHORT
            ).show();
        }
    }

    private void cancelAnalysisTimer() {

        if (analysisTimer != null) {

            analysisTimer.cancel();
            analysisTimer = null;
        }
    }

    private void closeCamera() {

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
    }

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            @NonNull String[] permissions,
            @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode
                == CAMERA_PERMISSION_REQUEST) {

            if (grantResults.length > 0
                    && grantResults[0]
                    == PackageManager.PERMISSION_GRANTED) {

                openCamera();

            } else {

                Toast.makeText(
                        this,
                        "Camera permission is required for body language analysis.",
                        Toast.LENGTH_LONG
                ).show();
            }
        }
    }

    @Override
    protected void onPause() {

        super.onPause();

        if (analysisRunning) {
            stopBodyAnalysis();
        }

        closeCamera();
    }

    @Override
    protected void onDestroy() {

        cancelAnalysisTimer();
        closeCamera();

        super.onDestroy();
    }
}