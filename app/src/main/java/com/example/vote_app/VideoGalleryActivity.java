package com.example.vote_app;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.WindowManager;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.viewpager2.widget.ViewPager2;
import java.util.ArrayList;
import java.util.List;

public class VideoGalleryActivity extends AppCompatActivity {

    private ViewPager2 viewPagerVideos;
    private LinearLayout indicatorLayout;
    private TextView tvVideoTitle;
    private ImageView ivArrowNext;
    private List<View> indicators = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // videos MP4 en plein écran
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);

        setContentView(R.layout.activity_video_gallery);

        initViews();
        setupViewPager();
        createIndicators(6);
        setCurrentIndicator(0);
    }

    private void initViews() {
        viewPagerVideos = findViewById(R.id.viewPagerVideos);
        indicatorLayout = findViewById(R.id.indicatorLayout);
        tvVideoTitle = findViewById(R.id.tv_video_title);
        ivArrowNext = findViewById(R.id.iv_arrow_next);

        // Cacher la flèche au début
        ivArrowNext.setVisibility(View.GONE);

        // Configurer le clic de la flèche pour aller vers Login
        ivArrowNext.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                // Rediriger vers l'activité de login
                Intent intent = new Intent(VideoGalleryActivity.this, LoginActivity.class);
                startActivity(intent);
                finish(); // Fermer la galerie vidéo
            }
        });
    }

    private void setupViewPager() {
        // Vérifie que ces ressources existent dans res/raw/
        int[] videoResources = {
                R.raw.video_intro,
                R.raw.video_programme,
                R.raw.video_valeurs,
                R.raw.video_projets,
                R.raw.video_temoignages,
                R.raw.video_action
        };

        // Vérification du nombre de vidéos
        int videoCount = videoResources.length;
        VideoItem[] videoItems = new VideoItem[videoCount];

        for (int i = 0; i < videoCount; i++) {
            videoItems[i] = new VideoItem(videoResources[i], "");
        }

        VideoAdapter adapter = new VideoAdapter(videoItems);
        viewPagerVideos.setAdapter(adapter);

        viewPagerVideos.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                setCurrentIndicator(position);

                // Afficher la flèche seulement sur la dernière vidéo
                if (position == videoItems.length - 1) {
                    ivArrowNext.setVisibility(View.VISIBLE);
                } else {
                    ivArrowNext.setVisibility(View.GONE);
                }
            }
        });
    }

    private void createIndicators(int count) {
        indicators.clear();
        indicatorLayout.removeAllViews();

        for (int i = 0; i < count; i++) {
            View indicator = new View(this);
            int size = getResources().getDimensionPixelSize(R.dimen.indicator_size);
            int margin = getResources().getDimensionPixelSize(R.dimen.indicator_margin);

            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(size, size);
            params.setMargins(margin, 0, margin, 0);
            indicator.setLayoutParams(params);

            GradientDrawable drawable = new GradientDrawable();
            drawable.setShape(GradientDrawable.OVAL);
            drawable.setColor(ContextCompat.getColor(this, R.color.indicator_inactive));
            indicator.setBackground(drawable);

            indicatorLayout.addView(indicator);
            indicators.add(indicator);
        }
    }

    private void setCurrentIndicator(int position) {
        for (int i = 0; i < indicators.size(); i++) {
            View indicator = indicators.get(i);
            GradientDrawable drawable = (GradientDrawable) indicator.getBackground();

            if (i == position) {
                drawable.setColor(ContextCompat.getColor(this, R.color.indicator_active));
            } else {
                drawable.setColor(ContextCompat.getColor(this, R.color.indicator_inactive));
            }
        }
    }
}