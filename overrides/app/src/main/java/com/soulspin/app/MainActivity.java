package com.soulspin.app;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.SharedPreferences;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.Button;
import android.widget.TextView;
import java.util.Random;

public class MainActivity extends Activity {
    private MediaPlayer player;
    private boolean soundOn = false;
    private boolean spinning = false;
    private final Random random = new Random();
    private SharedPreferences preferences;
    private TextView quote;
    private TextView attribution;
    private TextView status;
    private Button spinButton;
    private Button favoriteButton;
    private TextView[] reels;
    private String currentQuote;
    private String currentAttribution = "A SoulSpin reflection";

    private final String[] symbols = {"☼", "✧", "☾", "✺", "◈", "ॐ", "❋", "✦"};
    private final String[][] reflections = {
        {"Within stillness, a new way of seeing begins.", "A SoulSpin reflection"},
        {"You do not have to see the whole path to take one gentle step.", "A SoulSpin reflection"},
        {"Let wonder be the doorway, and kindness the way through.", "A SoulSpin reflection"},
        {"Like the stars, you can shine without asking the night for permission.", "A SoulSpin reflection"},
        {"Return to this moment. It is where your life is unfolding.", "A SoulSpin reflection"},
        {"The roots of peace grow quietly beneath the surface.", "A SoulSpin reflection"},
        {"Listen closely: even silence can make room for insight.", "A SoulSpin reflection"},
        {"What you nurture within yourself has room to grow.", "A SoulSpin reflection"},
        {"A calm mind can notice paths that hurry overlooks.", "A SoulSpin reflection"},
        {"You can begin again without carrying yesterday's weight.", "A SoulSpin reflection"},
        {"Make space for gratitude, and notice what is already here.", "A SoulSpin reflection"},
        {"Your next small act of kindness can change the shape of a day.", "A SoulSpin reflection"},
        {"Growth is often quiet before it becomes visible.", "A SoulSpin reflection"},
        {"Let your choices be guided by the person you hope to become.", "A SoulSpin reflection"}
    };

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.activity_main);
        preferences = getSharedPreferences("soulspin_preferences", MODE_PRIVATE);
        quote = findViewById(R.id.quote);
        attribution = findViewById(R.id.attribution);
        status = findViewById(R.id.status);
        spinButton = findViewById(R.id.spin);
        favoriteButton = findViewById(R.id.favorite);
        Button sound = findViewById(R.id.sound);
        reels = new TextView[] {
            findViewById(R.id.reel1),
            findViewById(R.id.reel2),
            findViewById(R.id.reel3)
        };

        currentQuote = preferences.getString("last_quote", reflections[0][0]);
        currentAttribution = preferences.getString("last_attribution", reflections[0][1]);
        showReflection(currentQuote, currentAttribution);
        updateFavoriteButton();

        spinButton.setOnClickListener(v -> spinForWisdom());
        favoriteButton.setOnClickListener(v -> toggleFavorite());
        sound.setOnClickListener(v -> {
            if (!soundOn) startSound();
            else stopSound();
            sound.setText(soundOn ? "♫  Ambient sound is on · Tap to stop" : "♫  Start ambient sound");
        });
    }

    private void spinForWisdom() {
        if (spinning) return;
        spinning = true;
        spinButton.setEnabled(false);
        status.setText("LET YOUR THOUGHTS SETTLE...");
        final AnimatorSet all = new AnimatorSet();
        AnimatorSet[] reelAnimations = new AnimatorSet[reels.length];

        for (int i = 0; i < reels.length; i++) {
            final TextView reel = reels[i];
            ValueAnimator flicker = ValueAnimator.ofInt(0, 18 + i * 5);
            flicker.setDuration(1450L + i * 300L);
            flicker.addUpdateListener(a -> reel.setText(symbols[random.nextInt(symbols.length)]));
            ObjectAnimator turn = ObjectAnimator.ofFloat(reel, "rotationY", 0f, 720f + i * 180f);
            turn.setDuration(1450L + i * 300L);
            turn.setInterpolator(new DecelerateInterpolator());
            AnimatorSet pair = new AnimatorSet();
            pair.playTogether(flicker, turn);
            reelAnimations[i] = pair;
        }

        all.playTogether(reelAnimations);
        all.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                for (TextView reel : reels) {
                    reel.setText(symbols[random.nextInt(symbols.length)]);
                    reel.setRotationY(0f);
                }
                int index = random.nextInt(reflections.length);
                currentQuote = reflections[index][0];
                currentAttribution = reflections[index][1];
                preferences.edit()
                    .putString("last_quote", currentQuote)
                    .putString("last_attribution", currentAttribution)
                    .apply();
                showReflection(currentQuote, currentAttribution);
                status.setText("A REFLECTION FOR THIS MOMENT");
                updateFavoriteButton();
                spinning = false;
                spinButton.setEnabled(true);
            }
        });
        all.start();
    }

    private void showReflection(String message, String source) {
        quote.setAlpha(0.2f);
        quote.setText(message);
        attribution.setText("— " + source);
        quote.animate().alpha(1f).setDuration(550L).start();
    }

    private void toggleFavorite() {
        String saved = preferences.getString("favorite_quote", null);
        if (currentQuote.equals(saved)) {
            preferences.edit().remove("favorite_quote").remove("favorite_attribution").apply();
            status.setText("REFLECTION REMOVED FROM FAVORITES");
        } else {
            preferences.edit()
                .putString("favorite_quote", currentQuote)
                .putString("favorite_attribution", currentAttribution)
                .apply();
            status.setText("REFLECTION SAVED TO THIS DEVICE");
        }
        updateFavoriteButton();
    }

    private void updateFavoriteButton() {
        String saved = preferences.getString("favorite_quote", null);
        favoriteButton.setText(currentQuote != null && currentQuote.equals(saved)
            ? "★  Saved reflection · Tap to remove"
            : "☆  Save this reflection");
    }

    private void startSound() {
        try {
            if (player == null) {
                player = MediaPlayer.create(this, R.raw.ambient_loop);
                if (player == null) return;
                player.setLooping(true);
            }
            player.start();
            soundOn = true;
        } catch (Exception e) {
            soundOn = false;
        }
    }

    private void stopSound() {
        if (player != null && player.isPlaying()) player.pause();
        soundOn = false;
    }

    @Override protected void onPause() {
        super.onPause();
        if (player != null && player.isPlaying()) player.pause();
        soundOn = false;
        Button sound = findViewById(R.id.sound);
        if (sound != null) sound.setText("♫  Start ambient sound");
    }

    @Override protected void onDestroy() {
        if (player != null) {
            player.release();
            player = null;
        }
        super.onDestroy();
    }
}