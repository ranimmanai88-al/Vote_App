package com.example.vote_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private static final String TAG = "LoginActivity";
    private EditText etUsername, etPassword;
    private Button btnLogin;
    private TextView tvForgotPassword, tvSignUp;
    private DatabaseHelper databaseHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        Log.d(TAG, "onCreate started");

        // Plein écran
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_login);
        Log.d(TAG, "ContentView set");

        databaseHelper = new DatabaseHelper(this);
        initViews();
        setupLoginButton();
        setupLinks();

        Log.d(TAG, "onCreate completed");
    }

    private void initViews() {
        etUsername = findViewById(R.id.et_username);
        etPassword = findViewById(R.id.et_password);
        btnLogin = findViewById(R.id.btn_login);
        tvForgotPassword = findViewById(R.id.tv_forgot_password);
        tvSignUp = findViewById(R.id.tv_signup);
        Log.d(TAG, "Views initialized");
    }

    private void setupLoginButton() {
        btnLogin.setOnClickListener(v -> {
            Log.d(TAG, "Login button clicked");
            String username = etUsername.getText().toString().trim();
            String password = etPassword.getText().toString().trim();

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(LoginActivity.this, "Please fill all fields", Toast.LENGTH_SHORT).show();
                Log.d(TAG, "Empty fields detected");
            } else {
                Log.d(TAG, "Attempting login for user: " + username);

                // Vérifier les identifiants dans la base de données
                boolean isValidUser = databaseHelper.checkUser(username, password);
                Log.d(TAG, "User validation result: " + isValidUser);

                if (isValidUser) {
                    // Récupérer les informations de l'utilisateur
                    User user = databaseHelper.getUserInfo(username);

                    if (user != null) {
                        Log.d(TAG, "User info retrieved: " + user.getUsername());
                        Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                        Log.d(TAG, "Starting HomeActivity");

                        // Rediriger vers HomeActivity avec les informations utilisateur
                        Intent intent = new Intent(LoginActivity.this, HomeActivity.class);
                        intent.putExtra("USERNAME", user.getUsername());
                        intent.putExtra("EMAIL", user.getEmail());
                        intent.putExtra("FULLNAME", user.getFullname());

                        try {
                            startActivity(intent);
                            finish();
                            Log.d(TAG, "HomeActivity started successfully");
                        } catch (Exception e) {
                            Log.e(TAG, "Error starting HomeActivity: " + e.getMessage());
                            e.printStackTrace();
                            Toast.makeText(this, "Error starting application", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(this, "Error retrieving user data", Toast.LENGTH_SHORT).show();
                        Log.e(TAG, "User object is null");
                    }
                } else {
                    Toast.makeText(this, "Invalid username or password", Toast.LENGTH_SHORT).show();
                    Log.d(TAG, "Invalid credentials");
                }
            }
        });
    }

    private void setupLinks() {
        tvSignUp.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, SignUpActivity.class);
            startActivity(intent);
        });

        tvForgotPassword.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, ForgotPasswordActivity.class);
            startActivity(intent);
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