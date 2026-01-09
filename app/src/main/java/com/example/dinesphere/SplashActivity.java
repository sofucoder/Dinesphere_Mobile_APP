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
import android.view.LayoutInflater;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import com.google.firebase.FirebaseApp;
import com.google.firebase.auth.FirebaseAuth;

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

        // --- CHECK LOGIN SESSION ---
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);

        if (isLoggedIn) {
            // FANCY: Stay on logo for 5 seconds if already logged in
            findViewById(R.id.logoImageView).setVisibility(View.VISIBLE);
            findViewById(R.id.logoImageView).startAnimation(AnimationUtils.loadAnimation(this, R.anim.fade_in));
            
            handler.postDelayed(() -> {
                if (!activityLeft) {
                    startActivity(new Intent(SplashActivity.this, MainActivity.class));
                    finish();
                }
            }, 5000);
        } else {
            // Normal animation sequence for new users
            handler.postDelayed(this::startAnimations, 200);
        }
    }

    private void startAnimations() {
        View logo = findViewById(R.id.logoImageView);
        Typewriter welcomeText1 = findViewById(R.id.welcomeText1);
        Typewriter welcomeText2 = findViewById(R.id.welcomeText2);
        TextView welcomeMotto = findViewById(R.id.welcomeMotto);
        card1 = findViewById(R.id.card1);
        card2 = findViewById(R.id.card2);
        card3 = findViewById(R.id.card3);
        Button getStartedButton = findViewById(R.id.getStartedButton);

        logo.setOnLongClickListener(v -> {
            showAdminLoginDialog();
            return true;
        });

        Animation fadeIn = AnimationUtils.loadAnimation(this, R.anim.fade_in);
        Animation slideUp = AnimationUtils.loadAnimation(this, R.anim.slide_up);
        Animation pulsate = AnimationUtils.loadAnimation(this, R.anim.pulsate);

        welcomeText1.setCharacterDelay(150);
        welcomeText2.setCharacterDelay(150);

        logo.setVisibility(View.VISIBLE);
        logo.startAnimation(fadeIn);

        handler.postDelayed(this::startTypewriterSequence, 1000);

        getStartedButton.setOnClickListener(v -> {
            activityLeft = true;
            startActivity(new Intent(SplashActivity.this, LoginActivity.class));
            finish();
        });
    }

    private void showAdminLoginDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, R.style.Theme_Dinesphere_Dialog);
        View dialogView = getLayoutInflater().inflate(R.layout.dialog_admin_login, null);
        builder.setView(dialogView);

        EditText pinEditText = dialogView.findViewById(R.id.adminPinEditText);
        final AlertDialog dialog = builder.create();

        dialogView.findViewById(R.id.btnVerifyPin).setOnClickListener(v -> {
            String pin = pinEditText.getText().toString();
            if ("1234".equals(pin)) { 
                activityLeft = true;
                dialog.dismiss();
                startActivity(new Intent(this, AdminDashboardActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Incorrect PIN", Toast.LENGTH_SHORT).show();
            }
        });

        dialog.show();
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

                    card1.setVisibility(View.VISIBLE);
                    card2.setVisibility(View.VISIBLE);
                    card3.setVisibility(View.VISIBLE);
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
        int colorTextDefault = ContextCompat.getColor(this, R.color.brand_gold); 
        int colorDescDefault = ContextCompat.getColor(this, R.color.card_text_secondary);
        int colorBlack = Color.BLACK;

        ObjectAnimator scaleXUp = ObjectAnimator.ofFloat(activeCard, "scaleX", 1.0f, 1.1f);
        ObjectAnimator scaleYUp = ObjectAnimator.ofFloat(activeCard, "scaleY", 1.0f, 1.1f);
        ValueAnimator bgColorUp = ValueAnimator.ofObject(new ArgbEvaluator(), colorTransparent, colorGold);
        bgColorUp.addUpdateListener(animator -> activeCard.setCardBackgroundColor((int) animator.getAnimatedValue()));
        
        ValueAnimator textColorUp1 = ValueAnimator.ofObject(new ArgbEvaluator(), colorTextDefault, colorBlack);
        textColorUp1.addUpdateListener(animator -> activeTexts[0].setTextColor((int) animator.getAnimatedValue()));
        ValueAnimator textColorUp2 = ValueAnimator.ofObject(new ArgbEvaluator(), colorDescDefault, colorBlack);
        textColorUp2.addUpdateListener(animator -> activeTexts[1].setTextColor((int) animator.getAnimatedValue()));

        AnimatorSet scaleUpSet = new AnimatorSet();
        scaleUpSet.play(scaleXUp).with(scaleYUp).with(bgColorUp).with(textColorUp1).with(textColorUp2);
        scaleUpSet.setDuration(600);

        ObjectAnimator scaleXDown = ObjectAnimator.ofFloat(activeCard, "scaleX", 1.1f, 1.0f);
        ObjectAnimator scaleYDown = ObjectAnimator.ofFloat(activeCard, "scaleY", 1.1f, 1.0f);
        ValueAnimator bgColorDown = ValueAnimator.ofObject(new ArgbEvaluator(), colorGold, colorTransparent);
        bgColorDown.addUpdateListener(animator -> activeCard.setCardBackgroundColor((int) animator.getAnimatedValue()));

        ValueAnimator textColorDown1 = ValueAnimator.ofObject(new ArgbEvaluator(), colorBlack, colorTextDefault);
        textColorDown1.addUpdateListener(animator -> activeTexts[0].setTextColor((int) animator.getAnimatedValue()));
        ValueAnimator textColorDown2 = ValueAnimator.ofObject(new ArgbEvaluator(), colorBlack, colorDescDefault);
        textColorDown2.addUpdateListener(animator -> activeTexts[1].setTextColor((int) animator.getAnimatedValue()));

        AnimatorSet scaleDownSet = new AnimatorSet();
        scaleDownSet.play(scaleXDown).with(scaleYDown).with(bgColorDown).with(textColorDown1).with(textColorDown2);
        scaleDownSet.setDuration(600);
        scaleDownSet.setStartDelay(5000);

        for (View otherCard : otherCards) {
            ObjectAnimator scaleDownX = ObjectAnimator.ofFloat(otherCard, "scaleX", 1.0f, 0.9f);
            scaleDownX.setDuration(600);
            scaleDownX.start();
            ObjectAnimator scaleDownY = ObjectAnimator.ofFloat(otherCard, "scaleY", 1.0f, 0.9f);
            scaleDownY.setDuration(600);
            scaleDownY.start();
            ObjectAnimator scaleUpX = ObjectAnimator.ofFloat(otherCard, "scaleX", 0.9f, 1.0f);
            scaleUpX.setDuration(600);
            scaleUpX.setStartDelay(5600); 
            scaleUpX.start();
            ObjectAnimator scaleUpY = ObjectAnimator.ofFloat(otherCard, "scaleY", 0.9f, 1.0f);
            scaleUpY.setDuration(600);
            scaleUpY.setStartDelay(5600);
            scaleUpY.start();
        }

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
