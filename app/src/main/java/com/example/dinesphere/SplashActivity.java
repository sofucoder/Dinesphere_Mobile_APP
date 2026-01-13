package com.example.dinesphere;

import android.animation.AnimatorSet;
import android.animation.ArgbEvaluator;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import com.google.firebase.FirebaseApp;

public class SplashActivity extends AppCompatActivity {

    private Handler handler = new Handler(Looper.getMainLooper());
    private CardView card1, card2, card3;
    private int currentCard = 0;
    private boolean activityLeft = false;
    private boolean hasRunOnce = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FirebaseApp.initializeApp(this);
        setContentView(R.layout.activity_splash);

        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);

        View logo = findViewById(R.id.logoImageView);
        // REMOVED: Secret long-press entrance for security

        if (isLoggedIn) {
            logo.setVisibility(View.VISIBLE);
            logo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));
            handler.postDelayed(() -> {
                if (!activityLeft) {
                    startActivity(new Intent(SplashActivity.this, MainActivity.class));
                    finish();
                }
            }, 3000); // 3-second delay for all users
        } else {
            handler.postDelayed(this::startAnimations, 200);
        }
    }

    private void startAnimations() {
        View logo = findViewById(R.id.logoImageView);
        logo.setVisibility(View.VISIBLE);
        logo.startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));
        handler.postDelayed(this::startTypewriterSequence, 1000);

        findViewById(R.id.getStartedButton).setOnClickListener(v -> {
            activityLeft = true;
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        });
    }
    
    private void startTypewriterSequence(){
        if(activityLeft) return;
        Typewriter welcomeText1 = findViewById(R.id.welcomeText1);
        Typewriter welcomeText2 = findViewById(R.id.welcomeText2);
        welcomeText1.setText("");
        welcomeText2.setText("");
        welcomeText1.animateText("Welcome to ");
        welcomeText1.setOnAnimationCompleteListener(() -> {
            if(activityLeft) return;
            welcomeText2.animateText("DineSphere");
            welcomeText2.setOnAnimationCompleteListener(() -> {
                if (!hasRunOnce) {
                    findViewById(R.id.welcomeMotto).setVisibility(View.VISIBLE);
                    findViewById(R.id.welcomeMotto).startAnimation(AnimationUtils.loadAnimation(this, R.anim.pulsate));
                    card1 = findViewById(R.id.card1); card2 = findViewById(R.id.card2); card3 = findViewById(R.id.card3);
                    card1.setVisibility(View.VISIBLE); card2.setVisibility(View.VISIBLE); card3.setVisibility(View.VISIBLE);
                    startCardAnimationLoop();
                    handler.postDelayed(() -> {
                        if(activityLeft) return;
                        findViewById(R.id.getStartedButton).setVisibility(View.VISIBLE);
                        findViewById(R.id.getStartedButton).startAnimation(AnimationUtils.loadAnimation(this, R.anim.slide_up));
                    }, 1000);
                    hasRunOnce = true;
                }
                handler.postDelayed(this::startTypewriterSequence, 8000);
            });
        });
    }

    private void startCardAnimationLoop() {
        Runnable cardAnimator = new Runnable() {
            @Override
            public void run() {
                if (activityLeft) return;
                CardView activeCard = null;
                View[] otherCards = new View[2];
                TextView[] activeTexts = new TextView[2];
                switch (currentCard) {
                    case 0: activeCard = card1; otherCards[0] = card2; otherCards[1] = card3; activeTexts[0] = findViewById(R.id.card1_title); activeTexts[1] = findViewById(R.id.card1_desc); break;
                    case 1: activeCard = card2; otherCards[0] = card1; otherCards[1] = card3; activeTexts[0] = findViewById(R.id.card2_title); activeTexts[1] = findViewById(R.id.card2_desc); break;
                    case 2: activeCard = card3; otherCards[0] = card1; otherCards[1] = card2; activeTexts[0] = findViewById(R.id.card3_title); activeTexts[1] = findViewById(R.id.card3_desc); break;
                }
                if (activeCard != null) {
                    animateCard(activeCard, otherCards, activeTexts, () -> {
                        currentCard = (currentCard + 1) % 3;
                        handler.postDelayed(this, 300);
                    });
                }
            }
        };
        handler.post(cardAnimator);
    }

    private void animateCard(CardView activeCard, View[] otherCards, TextView[] activeTexts, Runnable onComplete) {
        int colorTransparent = ContextCompat.getColor(this, R.color.card_bg_transparent);
        int colorGold = ContextCompat.getColor(this, R.color.brand_gold);
        ObjectAnimator scaleXUp = ObjectAnimator.ofFloat(activeCard, "scaleX", 1.0f, 1.1f);
        ObjectAnimator scaleYUp = ObjectAnimator.ofFloat(activeCard, "scaleY", 1.0f, 1.1f);
        ValueAnimator bgColorUp = ValueAnimator.ofObject(new ArgbEvaluator(), colorTransparent, colorGold);
        bgColorUp.addUpdateListener(animator -> activeCard.setCardBackgroundColor((int) animator.getAnimatedValue()));
        AnimatorSet scaleUpSet = new AnimatorSet();
        scaleUpSet.play(scaleXUp).with(scaleYUp).with(bgColorUp);
        scaleUpSet.setDuration(600);
        ObjectAnimator scaleXDown = ObjectAnimator.ofFloat(activeCard, "scaleX", 1.1f, 1.0f);
        ObjectAnimator scaleYDown = ObjectAnimator.ofFloat(activeCard, "scaleY", 1.1f, 1.0f);
        ValueAnimator bgColorDown = ValueAnimator.ofObject(new ArgbEvaluator(), colorGold, colorTransparent);
        bgColorDown.addUpdateListener(animator -> activeCard.setCardBackgroundColor((int) animator.getAnimatedValue()));
        AnimatorSet scaleDownSet = new AnimatorSet();
        scaleDownSet.play(scaleXDown).with(scaleYDown).with(bgColorDown);
        scaleDownSet.setDuration(600);
        scaleDownSet.setStartDelay(5000);
        AnimatorSet finalSet = new AnimatorSet();
        finalSet.play(scaleUpSet).before(scaleDownSet);
        finalSet.addListener(new android.animation.AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(android.animation.Animator animation) {
                if (onComplete != null) onComplete.run();
            }
        });
        finalSet.start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        activityLeft = true;
        handler.removeCallbacksAndMessages(null);
    }
}
