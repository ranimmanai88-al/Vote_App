package com.example.vote_app;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class ProfileFragment extends Fragment {

    private TextView tvVoterId, tvFullName, tvEmail, tvVotingZone, tvVerificationStatus, tvRegistrationDate;
    private DatabaseHelper databaseHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        // Inflater le layout du profil
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        databaseHelper = new DatabaseHelper(getContext());
        initViews(view);
        loadUserProfile();

        return view;
    }

    private void initViews(View view) {
        tvVoterId = view.findViewById(R.id.tv_voter_id);
        tvFullName = view.findViewById(R.id.tv_full_name);
        tvEmail = view.findViewById(R.id.tv_email);
        tvVotingZone = view.findViewById(R.id.tv_voting_zone);
        tvVerificationStatus = view.findViewById(R.id.tv_verification_status);
        tvRegistrationDate = view.findViewById(R.id.tv_registration_date);
    }

    private void loadUserProfile() {
        // Récupérer l'email de l'utilisateur connecté depuis HomeActivity
        if (getActivity() != null) {
            String email = ((HomeActivity) getActivity()).getUserEmail();

            if (email != null) {
                // Récupérer les données du voter depuis la base de données
                Voter voter = databaseHelper.getVoterByEmail(email);

                if (voter != null) {
                    // Afficher les données dans les TextViews
                    tvVoterId.setText(voter.getVoterId());
                    tvFullName.setText(voter.getFullName());
                    tvEmail.setText(voter.getEmail());
                    tvVotingZone.setText(voter.getVotingZone());
                    tvVerificationStatus.setText(voter.getVerificationStatus());
                    tvRegistrationDate.setText(voter.getRegistrationDate());

                    // Changer la couleur selon le statut de vérification
                    setVerificationStatusColor(voter.getVerificationStatus());
                } else {
                    Toast.makeText(getContext(), "User data not found", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(getContext(), "Email not available", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void setVerificationStatusColor(String status) {
        int color;
        switch (status) {
            case "Verified":
                color = getResources().getColor(android.R.color.holo_green_dark);
                break;
            case "Pending":
                color = getResources().getColor(android.R.color.holo_orange_dark);
                break;
            case "Rejected":
                color = getResources().getColor(android.R.color.holo_red_dark);
                break;
            default:
                color = getResources().getColor(android.R.color.darker_gray);
        }
        tvVerificationStatus.setTextColor(color);
    }
}