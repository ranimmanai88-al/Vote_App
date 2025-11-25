package com.example.vote_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.fragment.app.Fragment;
import com.google.android.material.navigation.NavigationView;

public class HomeActivity extends AppCompatActivity {

    private static final String TAG = "HomeActivity";
    private Toolbar toolbar;
    private DrawerLayout drawerLayout;
    private NavigationView navigationView;
    private TextView tvUsername, tvEmail;
    private TextView toolbarTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "HomeActivity onCreate started");

        setContentView(R.layout.activity_home);
        Log.d(TAG, "ContentView set");

        // Supprimer le titre par défaut
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        initViews();
        setupToolbar();
        setupNavigationDrawer();
        setupWelcomeMessage();
        setupBackPressedHandler();

        // Charger le fragment Home par défaut
        if (savedInstanceState == null) {
            showFragment(new HomeFragment(), "Dashboard");
        }

        Log.d(TAG, "HomeActivity onCreate completed");
    }

    private void setupBackPressedHandler() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(navigationView)) {
                    drawerLayout.closeDrawer(navigationView);
                } else {
                    moveTaskToBack(true);
                }
            }
        });
    }

    private void initViews() {
        toolbar = findViewById(R.id.toolbar);
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbarTitle = findViewById(R.id.toolbar_title);

        // Header views
        View headerView = navigationView.getHeaderView(0);
        tvUsername = headerView.findViewById(R.id.tv_username);
        tvEmail = headerView.findViewById(R.id.tv_email);

        Log.d(TAG, "Views initialized");
    }

    private void setupToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setHomeAsUpIndicator(R.drawable.ic_menu);
        }

        toolbar.setNavigationOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(navigationView)) {
                drawerLayout.closeDrawer(navigationView);
            } else {
                drawerLayout.openDrawer(navigationView);
            }
        });
        Log.d(TAG, "Toolbar setup completed");
    }

    private void setupNavigationDrawer() {
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            Log.d(TAG, "Navigation item clicked: " + id);

            if (id == R.id.nav_home) {
                showFragment(new HomeFragment(), "Dashboard");
            } else if (id == R.id.nav_election) {
                showFragment(new ElectionsFragment(), "Elections");
            } else if (id == R.id.nav_vote) {
                showFragment(new VotesFragment(), "Votes");
            } else if (id == R.id.nav_result) {
                showFragment(new ResultsFragment(), "Results");
            } else if (id == R.id.nav_profile) {
                showFragment(new ProfileFragment(), "My Profile");
            } else if (id == R.id.nav_logout) {
                performLogout();
            }

            drawerLayout.closeDrawer(navigationView);
            return true;
        });
        Log.d(TAG, "Navigation drawer setup completed");
    }

    private void showFragment(Fragment fragment, String title) {
        try {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();

            // Mettre à jour le titre de la toolbar
            toolbarTitle.setText(title);
            Log.d(TAG, "Fragment shown: " + title);
        } catch (Exception e) {
            Log.e(TAG, "Error showing fragment: " + e.getMessage());
            Toast.makeText(this, "Error loading content", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupWelcomeMessage() {
        Intent intent = getIntent();
        String username = intent.getStringExtra("USERNAME");
        String email = intent.getStringExtra("EMAIL");

        Log.d(TAG, "Received username: " + username + ", email: " + email);

        if (username != null && !username.isEmpty()) {
            tvUsername.setText("Hi " + username + "!");
            if (email != null && !email.isEmpty()) {
                tvEmail.setText(email);
            } else {
                tvEmail.setText("user@email.com");
            }
        } else {
            tvUsername.setText("Hi User!");
            tvEmail.setText("user@email.com");
        }
        Log.d(TAG, "Welcome message setup completed");
    }

    private void performLogout() {
        new androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Yes", (dialog, which) -> logout())
                .setNegativeButton("No", null)
                .show();
    }

    private void logout() {
        // Nettoyer les données de session si nécessaire
        clearUserData();

        // Rediriger vers LoginActivity
        Intent intent = new Intent(HomeActivity.this, LoginActivity.class);

        // Effacer toute la pile d'activités pour empêcher de revenir en arrière
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);
        finish();

        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        Log.d(TAG, "User logged out");
    }

    private void clearUserData() {
        // Exemple: Effacer les SharedPreferences
        // SharedPreferences preferences = getSharedPreferences("user_prefs", MODE_PRIVATE);
        // SharedPreferences.Editor editor = preferences.edit();
        // editor.clear();
        // editor.apply();
    }

    public String getUserEmail() {
        Intent intent = getIntent();
        return intent.getStringExtra("EMAIL");
    }

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "HomeActivity onStart");
    }

    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "HomeActivity onResume");
    }
}