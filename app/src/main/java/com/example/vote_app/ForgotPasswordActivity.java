package com.example.vote_app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class ForgotPasswordActivity extends AppCompatActivity {

    private EditText etEmail, etVerificationCode, etNewPassword, etConfirmPassword;
    private Button btnReset, btnBack, btnUpdatePassword, btnBackToEmail;
    private LinearLayout containerEmail, containerPassword;
    private TextView tvEmailDisplay;
    private DatabaseHelper databaseHelper;

    private String currentEmail;
    private String generatedResetCode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Plein écran
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_forgot_password);

        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupResetButton();
        setupBackButton();
        setupUpdatePasswordButton();
        setupBackToEmailButton();
    }

    private void initViews() {
        etEmail = findViewById(R.id.et_email);
        etVerificationCode = findViewById(R.id.et_verification_code);
        etNewPassword = findViewById(R.id.et_new_password);
        etConfirmPassword = findViewById(R.id.et_confirm_password);

        btnReset = findViewById(R.id.btn_reset);
        btnBack = findViewById(R.id.btn_back);
        btnUpdatePassword = findViewById(R.id.btn_update_password);
        btnBackToEmail = findViewById(R.id.btn_back_to_email);

        containerEmail = findViewById(R.id.container_email);
        containerPassword = findViewById(R.id.container_password);
        tvEmailDisplay = findViewById(R.id.tv_email_display);
    }

    private void setupResetButton() {
        btnReset.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();

            if (email.isEmpty()) {
                Toast.makeText(ForgotPasswordActivity.this, "Please enter your email", Toast.LENGTH_SHORT).show();
            } else if (!isValidEmail(email)) {
                Toast.makeText(ForgotPasswordActivity.this, "Please enter a valid email", Toast.LENGTH_SHORT).show();
            } else {
                // Vérifier si l'email existe dans la base de données
                boolean emailExists = databaseHelper.checkEmailExists(email);

                if (emailExists) {
                    // Désactiver le bouton pendant l'envoi
                    btnReset.setEnabled(false);
                    btnReset.setText("Sending...");

                    // Sauvegarder l'email courant
                    currentEmail = email;

                    // Générer un code de reset
                    generatedResetCode = generateResetCode();

                    // Afficher le code directement (solution temporaire)
                    showVerificationCode(email, generatedResetCode);

                } else {
                    Toast.makeText(this, "Email not found in our system", Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    private void showVerificationCode(String email, String code) {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Verification Code");
        builder.setMessage("Your reset code is: " + code + "\n\nPlease copy this code and continue.");
        builder.setPositiveButton("Continue", (dialog, which) -> {
            // Afficher la section de modification du mot de passe
            showPasswordResetSection(email);
        });
        builder.setCancelable(false);
        builder.show();

        // Réactiver le bouton
        btnReset.setEnabled(true);
        btnReset.setText("Send Reset Code");
    }

    private void showPasswordResetSection(String email) {
        // Mettre à jour l'affichage de l'email
        tvEmailDisplay.setText("For: " + email);

        // Afficher la section mot de passe et cacher la section email
        containerEmail.setVisibility(LinearLayout.GONE);
        containerPassword.setVisibility(LinearLayout.VISIBLE);

        // Vider les champs
        etVerificationCode.setText("");
        etNewPassword.setText("");
        etConfirmPassword.setText("");
    }

    private void setupUpdatePasswordButton() {
        btnUpdatePassword.setOnClickListener(v -> {
            String verificationCode = etVerificationCode.getText().toString().trim();
            String newPassword = etNewPassword.getText().toString().trim();
            String confirmPassword = etConfirmPassword.getText().toString().trim();

            // Validation
            if (verificationCode.isEmpty()) {
                Toast.makeText(this, "Please enter verification code", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPassword.isEmpty()) {
                Toast.makeText(this, "Please enter new password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (confirmPassword.isEmpty()) {
                Toast.makeText(this, "Please confirm your password", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!newPassword.equals(confirmPassword)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            if (newPassword.length() < 6) {
                Toast.makeText(this, "Password must be at least 6 characters", Toast.LENGTH_SHORT).show();
                return;
            }

            // Vérifier le code de vérification
            if (!verificationCode.equals(generatedResetCode)) {
                Toast.makeText(this, "Invalid verification code", Toast.LENGTH_SHORT).show();
                return;
            }

            // Mettre à jour le mot de passe dans la base de données
            boolean passwordUpdated = databaseHelper.updateUserPassword(currentEmail, newPassword);

            if (passwordUpdated) {
                Toast.makeText(this, "Password updated successfully!", Toast.LENGTH_SHORT).show();

                // Retourner à l'écran de login
                Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Failed to update password", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupBackToEmailButton() {
        btnBackToEmail.setOnClickListener(v -> {
            // Revenir à la section email
            containerPassword.setVisibility(LinearLayout.GONE);
            containerEmail.setVisibility(LinearLayout.VISIBLE);

            // Vider le champ email pour permettre une nouvelle tentative
            etEmail.setText("");
        });
    }

    private String generateResetCode() {
        java.util.Random random = new java.util.Random();
        return String.format("%06d", random.nextInt(1000000));
    }

    private boolean isValidEmail(String email) {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
    }

    private void setupBackButton() {
        btnBack.setOnClickListener(v -> {
            Intent intent = new Intent(ForgotPasswordActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (databaseHelper != null) {
            databaseHelper.close();
        }
    }
}