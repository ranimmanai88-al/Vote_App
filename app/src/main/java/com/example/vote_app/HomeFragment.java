package com.example.vote_app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    private static final String TAG = "HomeFragment";
    private View rootView;
    private TextView tvElectionCount, tvPendingVotes, tvWelcome;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        Log.d(TAG, "onCreateView started");

        rootView = inflater.inflate(R.layout.fragment_home, container, false);
        initViews();
        setupClickListeners();
        loadDashboardData();

        Log.d(TAG, "onCreateView completed");
        return rootView;
    }

    private void initViews() {

        tvWelcome = rootView.findViewById(R.id.tv_welcome);

        Log.d(TAG, "Views initialized");
    }

    private void setupClickListeners() {
        Log.d(TAG, "Setting up click listeners");

        // Section "How to Vote?"
        rootView.findViewById(R.id.card_how_to_vote).setOnClickListener(v -> {
            Log.d(TAG, "How to Vote card clicked");
            showHowToVoteDialog();
        });

        // Section "Voting Impact"
        rootView.findViewById(R.id.card_voting_impact).setOnClickListener(v -> {
            Log.d(TAG, "Voting Impact card clicked");
            showVotingImpactDialog();
        });

        // Section "Get Help"
        rootView.findViewById(R.id.card_get_help).setOnClickListener(v -> {
            Log.d(TAG, "Get Help card clicked");
            showSupportDialog();
        });



        Log.d(TAG, "Click listeners setup completed");
    }

    private void showFragment(Fragment fragment) {
        try {
            requireActivity().getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .addToBackStack(null)
                    .commit();
        } catch (Exception e) {
            Log.e(TAG, "Error showing fragment: " + e.getMessage());
        }
    }

    private void showHowToVoteDialog() {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("How to Vote?");
            builder.setMessage("STEP-BY-STEP VOTING GUIDE:\n\n" +
                    "1. REGISTRATION\n" +
                    "• Ensure you're registered with valid email\n\n" +

                    "2. PREPARATION\n" +
                    "• Research candidates and proposals\n\n" +

                    "3. VOTING PROCESS\n" +
                    "• Present your voter identification\n" +
                    "• Make your selections carefully\n" +
                    "• Confirm and submit your vote\n" +
                    "• Get voting confirmation\n\n" +

                    "4. AFTER VOTING\n" +
                    "• Track election results\n" +
                    "• Verify your vote was counted\n" );

            builder.setPositiveButton("Got it", null);
            builder.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing How to Vote dialog: " + e.getMessage());
        }
    }

    private void showVotingImpactDialog() {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("The Power of Your Vote");
            builder.setMessage("YOUR VOTE MAKES A DIFFERENCE:\n\n" +

                    "INDIVIDUAL IMPACT :\n\n" +
                    "• Your vote contributes to democratic legitimacy\n" +
                    "• Each vote can decide close elections\n\n" +

                    "COMMUNITY IMPACT :\n\n" +
                    "• Collective voting shapes community priorities\n" +
                    "• Higher turnout leads to more representative outcomes\n" +
                    "• Your vote amplifies your community's voice\n\n" +

                    "NATIONAL IMPACT : \n\n" +
                    "• Determines policy directions for years\n" +
                    "• Affects international relations\n" +
                    "• Shapes the judicial system and civil rights\n\n" +

                    "Remember :\n\n When you don't vote, you let others decide for you.");

            builder.setPositiveButton("Understand", null);
            builder.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing Voting Impact dialog: " + e.getMessage());
        }
    }

    private void showSupportDialog() {
        try {
            AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
            builder.setTitle("Need Help ? We're Here !");
            builder.setMessage("CONTACT SUPPORT:\n\n" +

                    "COMMON ISSUES WE SOLVE :\n\n" +
                    "• Registration problems\n" +
                    "• Voting technical difficulties\n" +
                    "• Account access issues\n" +
                    "• Election information questions\n\n" +

                    "SUPPORT CHANNELS :\n\n" +
                    "📧 Email: support@voteapp.com\n" +
                    "📞 Phone: + 216 71 555 555\n" +

                    "RESPONSE TIME :\n\n" +
                    "• Email: Within 24 hours\n" +
                    "• Phone: Immediate during business hours\n"
                    );

            builder.setPositiveButton("Contact", (dialog, which) -> {
                try {
                    Intent emailIntent = new Intent(Intent.ACTION_SEND);
                    emailIntent.setType("message/rfc822");
                    emailIntent.putExtra(Intent.EXTRA_EMAIL, new String[]{"support@voteapp.com"});
                    emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Vote App Support Request");
                    startActivity(Intent.createChooser(emailIntent, "Send email..."));
                } catch (Exception e) {
                    Log.e(TAG, "Error starting email intent: " + e.getMessage());
                }
            });

            builder.setNegativeButton("Later", null);
            builder.show();
        } catch (Exception e) {
            Log.e(TAG, "Error showing Support dialog: " + e.getMessage());
        }
    }

    private void loadDashboardData() {
        try {
            // Load dashboard data
            String email = ((HomeActivity) requireActivity()).getUserEmail();


            // Mettre à jour le message de bienvenue
            if (email != null && !email.isEmpty()) {
                tvWelcome.setText("Welcome " + "!");
            }

            Log.d(TAG, "Dashboard data loaded");
        } catch (Exception e) {
            Log.e(TAG, "Error loading dashboard data: " + e.getMessage());
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        Log.d(TAG, "HomeFragment onResume");
    }
}