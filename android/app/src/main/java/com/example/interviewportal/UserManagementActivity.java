package com.example.interviewportal;

import android.app.AlertDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.graphics.Typeface;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class UserManagementActivity extends AppCompatActivity {

    private InterviewAceDatabaseHelper databaseHelper;
    private LinearLayout usersContainer;
    private TextView tvUserCount;
    private Button btnUserManagementBack;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_user_management);

        databaseHelper = new InterviewAceDatabaseHelper(this);

        usersContainer = findViewById(R.id.usersContainer);
        tvUserCount = findViewById(R.id.tvUserCount);
        btnUserManagementBack = findViewById(R.id.btnUserManagementBack);

        btnUserManagementBack.setOnClickListener(v -> finish());

        loadUsers();
    }

    private void loadUsers() {

        usersContainer.removeAllViews();

        Cursor cursor = databaseHelper.getAllUsers();

        if (cursor == null) {
            tvUserCount.setText("Total Users: 0");
            showEmptyMessage();
            return;
        }

        int userCount = cursor.getCount();

        tvUserCount.setText("Total Users: " + userCount);

        if (userCount == 0) {
            showEmptyMessage();
            cursor.close();
            return;
        }

        int idIndex = cursor.getColumnIndex("id");
        int nameIndex = cursor.getColumnIndex("name");
        int emailIndex = cursor.getColumnIndex("email");
        int educationIndex = cursor.getColumnIndex("education");
        int streamIndex = cursor.getColumnIndex("stream");
        int skillsIndex = cursor.getColumnIndex("skills");
        int levelIndex = cursor.getColumnIndex("level");
        int registeredDateIndex = cursor.getColumnIndex("registered_date");

        while (cursor.moveToNext()) {

            String id = getCursorValue(cursor, idIndex);
            String name = getCursorValue(cursor, nameIndex);
            String email = getCursorValue(cursor, emailIndex);
            String education = getCursorValue(cursor, educationIndex);
            String stream = getCursorValue(cursor, streamIndex);
            String skills = getCursorValue(cursor, skillsIndex);
            String level = getCursorValue(cursor, levelIndex);
            String registeredDate = getCursorValue(
                    cursor,
                    registeredDateIndex
            );

            addUserCard(
                    id,
                    name,
                    email,
                    education,
                    stream,
                    skills,
                    level,
                    registeredDate
            );
        }

        cursor.close();
    }

    private String getCursorValue(
            Cursor cursor,
            int columnIndex
    ) {

        if (columnIndex == -1) {
            return "Not available";
        }

        if (cursor.isNull(columnIndex)) {
            return "Not provided";
        }

        String value = cursor.getString(columnIndex);

        if (value == null || value.trim().isEmpty()) {
            return "Not provided";
        }

        return value;
    }

    private void showEmptyMessage() {

        TextView emptyMessage = new TextView(this);

        emptyMessage.setText(
                "No registered users found.\n\n" +
                "Register a user from the main application first."
        );

        emptyMessage.setTextSize(16);
        emptyMessage.setPadding(30, 40, 30, 40);

        usersContainer.addView(emptyMessage);
    }

    private void addUserCard(
            String id,
            String name,
            String email,
            String education,
            String stream,
            String skills,
            String level,
            String registeredDate
    ) {

        LinearLayout card = new LinearLayout(this);

        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(25, 25, 25, 25);

        LinearLayout.LayoutParams cardParams =
                new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT,
                        LinearLayout.LayoutParams.WRAP_CONTENT
                );

        cardParams.setMargins(0, 0, 0, 20);

        card.setLayoutParams(cardParams);

        TextView nameView = new TextView(this);

        nameView.setText("Name: " + name);
        nameView.setTextSize(19);
        nameView.setTypeface(null, Typeface.BOLD);
        nameView.setPadding(0, 0, 0, 12);

        TextView detailsView = new TextView(this);

        String details =
                "Email: " + email + "\n\n" +
                "Education: " + education + "\n" +
                "Stream: " + stream + "\n" +
                "Skills: " + skills + "\n" +
                "Level: " + level + "\n" +
                "Registered: " + registeredDate;

        detailsView.setText(details);
        detailsView.setTextSize(15);
        detailsView.setPadding(0, 0, 0, 15);

        Button deleteButton = new Button(this);

        deleteButton.setText("DELETE USER");

        deleteButton.setOnClickListener(v ->
                showDeleteConfirmation(
                        id,
                        name,
                        email
                )
        );

        card.addView(nameView);
        card.addView(detailsView);
        card.addView(deleteButton);

        usersContainer.addView(card);
    }

    private void showDeleteConfirmation(
            String userId,
            String userName,
            String userEmail
    ) {

        new AlertDialog.Builder(this)
                .setTitle("Delete User")
                .setMessage(
                        "Are you sure you want to delete this user?\n\n" +
                        "Name: " + userName + "\n" +
                        "Email: " + userEmail
                )
                .setPositiveButton(
                        "DELETE",
                        (dialog, which) -> deleteUser(userId)
                )
                .setNegativeButton("CANCEL", null)
                .show();
    }

    private void deleteUser(String userId) {

        try {

            long id = Long.parseLong(userId);

            int result = databaseHelper.deleteUser((int) id);
            

            if (result > 0) {

                new AlertDialog.Builder(this)
                        .setTitle("Success")
                        .setMessage("User deleted successfully.")
                        .setPositiveButton(
                                "OK",
                                (dialog, which) -> loadUsers()
                        )
                        .show();

            } else {

                new AlertDialog.Builder(this)
                        .setTitle("Error")
                        .setMessage("Unable to delete the user.")
                        .setPositiveButton("OK", null)
                        .show();
            }

        } catch (NumberFormatException e) {

            new AlertDialog.Builder(this)
                    .setTitle("Error")
                    .setMessage("Invalid user ID.")
                    .setPositiveButton("OK", null)
                    .show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}