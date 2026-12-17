package com.soulspin.app;

import android.app.Activity;
import android.os.Bundle;
import android.media.MediaPlayer;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;
import android.content.SharedPreferences;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG = 0xFF070B20, PANEL = 0xFF111B38, GOLD = 0xFFE7BE68;
    private static final int LAVENDER = 0xFF9C8CFF, AQUA = 0xFF66D9D0;
    private final String[][] wisdom = {
        {"Within stillness, a new way of seeing begins.", "SoulSpin"},
        {"You do not have to see the whole path to take one gentle step.", "SoulSpin"},
        {"Let wonder be the doorway, and kindness the way through.", "SoulSpin"},
        {"Like the stars, you can shine without asking the night for permission.", "SoulSpin"},
        {"Return to this moment. It is where your life is unfolding.", "SoulSpin"},
        {"The roots of peace grow quietly beneath the surface.", "SoulSpin"},
        {"Listen closely: even silence can make room for insight.", "SoulSpin"},
        {"Your attention is a garden. Give it something worth growing.", "SoulSpin"},
        {"A softer response can be a powerful act of courage.", "SoulSpin"},
        {"You are allowed to begin again, as many times as you need.", "SoulSpin"},
        {"Growth is often quiet before it becomes visible.", "SoulSpin"},
        {"Make room for what brings your spirit back to life.", "SoulSpin"},
        {"The present moment is not an obstacle; it is the place to begin.", "SoulSpin"},
        {"Choose the next kind thing, even if it is small.", "SoulSpin"},
        {"Let go of the need to bloom on someone else's schedule.", "SoulSpin"},
        {"A grateful heart can notice light in ordinary places.", "SoulSpin"},
        {"Rest is part of the journey, not a departure from it.", "SoulSpin"},
        {"Be curious about the person you are becoming.", "SoulSpin"},
        {"Peace grows when you give yourself permission to pause.", "SoulSpin"},
        {"Your worth is not measured by how much you accomplish.", "SoulSpin"},
        {"Every sunrise offers a quiet invitation to begin.", "SoulSpin"},
        {"Let your values be the compass when the road feels unclear.", "SoulSpin"},
        {"You can hold hope and uncertainty at the same time.", "SoulSpin"},
        {"Small moments of awareness can change the shape of a day.", "SoulSpin"},
        {"Let your next breath be a small beginning.", "SoulSpin"},
        {"Not every question needs an answer today.", "SoulSpin"},
        {"Make space for the quiet joy of simply being here.", "SoulSpin"},
        {"Your path can be meaningful even when it looks different from others.", "SoulSpin"},
        {"Patience is the kindness you offer a process still unfolding.", "SoulSpin"},
        {"Notice what nourishes you, then make room for more of it.", "SoulSpin"},
        {"You can move forward without carrying every yesterday with you.", "SoulSpin"},
        {"Stillness is not empty; it can be full of possibility.", "SoulSpin"},
        {"Let compassion be part of the way you speak to yourself.", "SoulSpin"},
        {"Some of the strongest roots grow where no one can see.", "SoulSpin"},
        {"Give your attention to what you wish to help grow.", "SoulSpin"},
        {"One peaceful moment can become the beginning of a gentler day.", "SoulSpin"},
        {"Release what is not yours to carry.", "SoulSpin"},
        {"Curiosity can turn an ordinary moment into discovery.", "SoulSpin"},
        {"Be present for the small things; they are your life, too.", "SoulSpin"},
        {"Your pace is allowed to be human.", "SoulSpin"},
        {"Let gratitude open a window, not close your eyes to difficulty.", "SoulSpin"},
        {"Strength can look like asking for help.", "SoulSpin"},
        {"Every pause gives you a chance to choose with care.", "SoulSpin"},
        {"Allow change to teach you without defining you.", "SoulSpin"},
        {"Speak to your own heart with the tenderness you offer a friend.", "SoulSpin"},
        {"Hope can be quiet and still be real.", "SoulSpin"},
        {"Begin where your feet are. This moment is enough to start.", "SoulSpin"},
        {"Let today be guided by meaning, not hurry.", "SoulSpin"}
    };
    private final String[] symbols = {"☼", "☾", "✦", "❋", "◇", "ॐ", "✧", "☯"};
    private SharedPreferences prefs;
    private LinearLayout root, content;
    private MediaPlayer player;
    private boolean soundOn = false;
    private int currentQuote = 0;
    private int selectedTheme = -1;
    private final String[] themes = {"Stillness", "Courage", "Gratitude", "Growth"};
    private TextView soundStatus;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        prefs = getSharedPreferences("soulspin", MODE_PRIVATE);
        showPage("home");
    }

    private GradientDrawable shape(int color, int stroke) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color); d.setCornerRadius(dp(20));
        if (stroke != 0) d.setStroke(dp(1), stroke);
        return d;
    }
    private int dp(float v) { return (int)(v * getResources().getDisplayMetrics().density + .5f); }
    private TextView text(String s, int size, int color, boolean bold) {
        TextView t = new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color);
        t.setGravity(Gravity.CENTER); t.setPadding(dp(6), dp(5), dp(6), dp(5));
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }
    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL); return l;
    }
    private LinearLayout row() {
        LinearLayout l = new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER); return l;
    }
    private void add(LinearLayout parent, View child, int h, int top) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, h < 0 ? h : dp(h));
        p.topMargin = dp(top); parent.addView(child, p);
    }
    private Button button(String label, boolean primary, Runnable action) {
        Button b = new Button(this); b.setText(label); b.setAllCaps(false);
        b.setTextSize(15); b.setTextColor(primary ? BG : 0xFFF4D58A);
        b.setBackground(shape(primary ? GOLD : 0xFF1A294B, primary ? 0 : 0xFF35476C));
        b.setOnClickListener(v -> action.run()); return b;
    }
    private void card(String heading, String body) {
        LinearLayout c = column(); c.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable panel = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF202D57, 0xFF111B38, 0xFF191A3B});
        panel.setCornerRadius(dp(22)); panel.setStroke(dp(1), 0x665D6AA0);
        c.setBackground(panel); c.setElevation(dp(3));
        add(c, text(heading, 14, GOLD, true), -2, 0);
        add(c, text(body, 16, 0xFFE8EDFA, false), -2, 4);
        add(content, c, -2, 12);
    }
    private void showPage(String page) {
        root = column();
        GradientDrawable cosmic = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF111B3D, BG, 0xFF17112F});
        root.setBackground(cosmic);
        ScrollView scroll = new ScrollView(this); scroll.setFillViewport(true);
        content = column(); content.setPadding(dp(20), dp(12), dp(20), dp(20));
        scroll.addView(content); root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        content.setAlpha(0f); content.setTranslationY(dp(10));
        content.animate().alpha(1f).translationY(0).setDuration(420).setInterpolator(new DecelerateInterpolator()).start();
        TextView brand = text("✦  S O U L S P I N  ✦", 25, GOLD, true);
        brand.setShadowLayer(dp(14), 0, 0, 0xAA9C8CFF);
        add(content, brand, -2, 16);
        add(content, text("A LITTLE SPACE BETWEEN THE STARS", 10, 0xFFC2C9EA, true), -2, 0);
        add(content, text("✧     ·     ☾     ·     ✧", 18, LAVENDER, false), -2, 4);
        if ("home".equals(page)) homePage();
        else if ("spin".equals(page)) spinPage();
        else if ("slots".equals(page)) slotsPage();
        else if ("saved".equals(page)) savedPage();
        else if ("library".equals(page)) libraryPage();
        else settingsPage();
        LinearLayout nav = row(); nav.setPadding(dp(6), dp(8), dp(6), dp(8)); nav.setBackgroundColor(0xFF0D1530);
        String[] labels = {"⌂\nHome", "🎰\nSlots", "✧\nWisdom", "♡\nSaved", "⚙\nSettings"};
        String[] keys = {"home", "slots", "spin", "saved", "settings"};
        for (int i=0;i<labels.length;i++) {
            final String key = keys[i];
            Button b = new Button(this); b.setText(labels[i]); b.setTextSize(11); b.setAllCaps(false);
            b.setTextColor(key.equals(page) ? GOLD : 0xFFB9C8E9);
            b.setBackgroundColor(0x00000000); b.setOnClickListener(v -> showPage(key));
            nav.addView(b, new LinearLayout.LayoutParams(0, dp(58), 1));
        }
        root.addView(nav); setContentView(root);
    }
    private int dailyIndex() {
        String day = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        return Math.abs(day.hashCode()) % wisdom.length;
    }
    private void homePage() {
        int i = dailyIndex();
        card("TODAY'S REFLECTION", "“" + wisdom[i][0] + "”\n\n— " + wisdom[i][1]);
        add(content, button("🎰  PLAY THE SLOT GAME", true, () -> showPage("slots")), 58, 18);
        add(content, button("✧  Explore SoulSpin Wisdom", false, () -> showPage("spin")), 52, 8);
        add(content, button("☼  Browse the wisdom library", false, () -> { selectedTheme = -1; showPage("library"); }), 50, 8);
        moodCheckIn();
        card("A MOMENT TO PAUSE", "Take one slow breath. Notice what is here without needing to change it. Carry one small intention into the rest of your day.");
        card("YOUR JOURNEY", "Discover a reflection, save words that resonate, and create a quiet moment whenever you need one.");
        add(content, button("♡  Save today's reflection", false, () -> {
            prefs.edit().putBoolean("saved_" + i, true).apply();
            Toast.makeText(this, "Reflection saved", Toast.LENGTH_SHORT).show();
        }), 50, 12);
        card("TODAY'S INTENTION", "Choose one gentle intention to carry with you today.");
        String dayKey = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        String intentionKey = "intention_" + dayKey;
        EditText intention = new EditText(this);
        intention.setTextColor(0xFFFFF4D6);
        intention.setHintTextColor(0xFF9EABC8);
        intention.setHint("Today, I want to...");
        intention.setText(prefs.getString(intentionKey, ""));
        intention.setTextSize(16);
        intention.setGravity(Gravity.TOP | Gravity.START);
        intention.setMinLines(2);
        intention.setMaxLines(3);
        intention.setPadding(dp(14), dp(12), dp(14), dp(12));
        intention.setBackground(shape(0xFF111B38, 0xFF45537A));
        add(content, intention, -2, 8);
        add(content, button("Save today's intention", false, () -> {
            prefs.edit().putString(intentionKey, intention.getText().toString().trim()).apply();
            Toast.makeText(this, "Today's intention saved", Toast.LENGTH_SHORT).show();
        }), 50, 8);
    }
    private void moodCheckIn() {
        String day = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        String key = "mood_" + day;
        String savedMood = prefs.getString(key, "");
        card("HOW ARE YOU ARRIVING TODAY?", "There is no right answer. Choose the feeling that best describes this moment.");
        String[] moods = {"Peaceful", "Hopeful", "Uncertain", "Overwhelmed"};
        String[] notes = {
            "Protect a little space for the calm you have found.",
            "Give your hope one small action to grow through today.",
            "You do not need the whole map. One gentle step is enough.",
            "Pause, breathe, and let the next thing be smaller."
        };
        for (int i = 0; i < moods.length; i++) {
            final int choice = i;
            boolean selected = moods[i].equals(savedMood);
            add(content, button((selected ? "✦  " : "") + moods[i], selected,
                    () -> {
                        prefs.edit().putString(key, moods[choice]).apply();
                        Toast.makeText(this, "Check-in saved", Toast.LENGTH_SHORT).show();
                        showPage("home");
                    }), 46, 6);
        }
        if (!savedMood.isEmpty()) {
            int index = Arrays.asList(moods).indexOf(savedMood);
            if (index >= 0) card("A THOUGHT FOR THIS MOMENT", notes[index]);
        }
    }
    private void spinPage() {
        card("THE WISDOM ORBIT", "Let the symbols settle. Your spin reveals a reflection for contemplation — no wagers, points, or pressure.");
        LinearLayout reels = row(); reels.setPadding(dp(6), dp(18), dp(6), dp(18));
        TextView[] cells = new TextView[3];
        for (int j=0;j<3;j++) {
            cells[j] = text("✧", 42, GOLD, true);
            GradientDrawable reelGlow = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{0xFF344574, 0xFF171F42});
            reelGlow.setCornerRadius(dp(18)); reelGlow.setStroke(dp(1), 0xAA9C8CFF); cells[j].setBackground(reelGlow);
            cells[j].setShadowLayer(dp(10), 0, 0, 0x889C8CFF);
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(94), 1); p.setMargins(dp(4),0,dp(4),0); reels.addView(cells[j],p);
        }
        add(content, reels, 112, 12);
        TextView quote = text("“" + wisdom[currentQuote][0] + "”", 20, 0xFFFFF4D6, false);
        add(content, quote, -2, 16);
        TextView attribution = text("— " + wisdom[currentQuote][1], 13, GOLD, false);
        add(content, attribution, -2, 4);
        Button spinButton = button("✧  SPIN FOR WISDOM  ✧", true, () -> {
            // The listener below runs the animated symbol sequence.
        });
        spinButton.setOnClickListener(v -> {
            final Random r = new Random();
            spinButton.setEnabled(false);
            spinButton.setText("✧  FINDING YOUR REFLECTION  ✧");
            final int[] ticks = {0};
            final Runnable[] roll = new Runnable[1];
            roll[0] = () -> {
                for (TextView cell : cells) {
                    cell.setText(symbols[r.nextInt(symbols.length)]);
                    cell.animate().scaleX(1.08f).scaleY(1.08f).setDuration(90)
                            .withEndAction(() -> cell.animate().scaleX(1f).scaleY(1f).setDuration(120).start()).start();
                }
                ticks[0]++;
                if (ticks[0] < 9) content.postDelayed(roll[0], 75 + ticks[0] * 22);
                else {
                    currentQuote = r.nextInt(wisdom.length);
                    quote.setText("“" + wisdom[currentQuote][0] + "”");
                    attribution.setText("— " + wisdom[currentQuote][1]);
                    quote.setAlpha(0f); quote.animate().alpha(1f).setDuration(420).start();
                    spinButton.setEnabled(true); spinButton.setText("✧  SPIN AGAIN  ✧");
                }
            };
            roll[0].run();
        });
        add(content, spinButton, 58, 20);
        add(content, button("♡  Save this reflection", false, () -> {
            prefs.edit().putBoolean("saved_" + currentQuote, true).apply();
            Toast.makeText(this, "Reflection saved", Toast.LENGTH_SHORT).show();
        }), 50, 10);
        add(content, button("↗  Share this reflection", false, () -> shareReflection(currentQuote)), 50, 8);
        card("A GENTLE REMINDER", "This is a mindfulness experience, not a prediction or a promise. Keep what feels meaningful and leave the rest.");
    }

    private void slotsPage() {
        card("SOULSPIN COSMIC REELS", "Five columns. Four rows. Twenty glowing symbols. Match symbols across a row from the left to collect virtual coins. No cash value, wagers, purchases, or prize redemption.");
        int startingCoins = prefs.getInt("slot_coins", 500);
        TextView balance = text("✦  " + startingCoins + " COSMIC COINS", 22, GOLD, true);
        add(content, balance, -2, 10);
        String today = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        boolean claimed = today.equals(prefs.getString("slot_daily_claim", ""));
        TextView status = text("Line up 3, 4, or 5 matching symbols from the left.", 13, 0xFFE8EDFA, false);
        final Button[] dailyRef = new Button[1];
        Button daily = button(claimed ? "✓  DAILY BONUS CLAIMED" : "✧  CLAIM DAILY GIFT  +100", !claimed, () -> {
            if (today.equals(prefs.getString("slot_daily_claim", ""))) return;
            int updated = prefs.getInt("slot_coins", 500) + 100;
            prefs.edit().putInt("slot_coins", updated).putString("slot_daily_claim", today).apply();
            balance.setText("✦  " + updated + " COSMIC COINS");
            dailyRef[0].setText("✓  DAILY BONUS CLAIMED");
            dailyRef[0].setEnabled(false);
            status.setText("A little cosmic gift has been added to your balance.");
        });
        dailyRef[0] = daily;
        add(content, daily, 50, 8);
        add(content, text("✦  THE CELESTIAL REEL CHAMBER  ✦", 12, AQUA, true), -2, 18);

        final String[] icons = {"☾", "☀", "✦", "◇", "❋", "☯", "ॐ", "✧"};
        final int rows = 4, cols = 5;
        final TextView[][] cells = new TextView[rows][cols];
        LinearLayout reelFrame = column();
        reelFrame.setPadding(dp(5), dp(8), dp(5), dp(8));
        GradientDrawable frame = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0xFF263866, 0xFF11172F, 0xFF30204F});
        frame.setCornerRadius(dp(22));
        frame.setStroke(dp(2), 0xAA9C8CFF);
        reelFrame.setBackground(frame);
        reelFrame.setElevation(dp(8));
        for (int r = 0; r < rows; r++) {
            LinearLayout reelRow = row();
            for (int c = 0; c < cols; c++) {
                TextView cell = text("✧", 23, GOLD, true);
                GradientDrawable tile = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                        new int[]{0xFF394C7A, 0xFF151D3D});
                tile.setCornerRadius(dp(11));
                tile.setStroke(dp(1), 0x889C8CFF);
                cell.setBackground(tile);
                cell.setShadowLayer(dp(7), 0, 0, 0xAA9C8CFF);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(49), 1);
                lp.setMargins(dp(2), dp(3), dp(2), dp(3));
                reelRow.addView(cell, lp);
                cells[r][c] = cell;
            }
            reelFrame.addView(reelRow, new LinearLayout.LayoutParams(-1, -2));
        }
        add(content, reelFrame, -2, 8);
        add(content, status, -2, 12);

        Button spin = button("✧  SPIN THE COSMOS  •  10 COINS  ✧", true, () -> {});
        spin.setOnClickListener(v -> {
            int coins = prefs.getInt("slot_coins", 500);
            if (coins < 10) {
                status.setText("Not enough coins. Your daily gift can help you play again.");
                return;
            }
            spin.setEnabled(false);
            int afterBet = coins - 10;
            prefs.edit().putInt("slot_coins", afterBet).apply();
            balance.setText("✦  " + afterBet + " COSMIC COINS");
            status.setText("The cosmic field is shifting...");
            final Random random = new Random();
            final int[][] result = new int[rows][cols];
            final int[] ticks = {0};
            final Runnable[] roll = new Runnable[1];
            roll[0] = () -> {
                for (int r = 0; r < rows; r++) {
                    for (int c = 0; c < cols; c++) {
                        cells[r][c].setText(icons[random.nextInt(icons.length)]);
                        cells[r][c].setAlpha(0.72f + random.nextFloat() * 0.28f);
                    }
                }
                ticks[0]++;
                if (ticks[0] < 15) {
                    content.postDelayed(roll[0], 65 + ticks[0] * 15);
                } else {
                    for (int r = 0; r < rows; r++) {
                        for (int c = 0; c < cols; c++) {
                            result[r][c] = random.nextInt(icons.length);
                            cells[r][c].setText(icons[result[r][c]]);
                            cells[r][c].setAlpha(1f);
                        }
                    }
                    int win = 0;
                    int winningCells = 0;
                    for (int r = 0; r < rows; r++) {
                        int symbol = result[r][0];
                        int streak = 1;
                        while (streak < cols && result[r][streak] == symbol) streak++;
                        if (streak >= 3) {
                            int lineWin = streak == 3 ? 15 : (streak == 4 ? 45 : 120);
                            win += lineWin;
                            winningCells += streak;
                            for (int c = 0; c < streak; c++) {
                                TextView cell = cells[r][c];
                                cell.setBackground(shape(0xFF57447B, GOLD));
                                cell.animate().scaleX(1.16f).scaleY(1.16f).alpha(0.65f)
                                        .setDuration(180).withEndAction(() ->
                                        cell.animate().scaleX(1f).scaleY(1f).alpha(1f)
                                                .setDuration(220).start()).start();
                            }
                        }
                    }
                    int total = prefs.getInt("slot_coins", 500) + win;
                    prefs.edit().putInt("slot_coins", total).apply();
                    balance.setText("✦  " + total + " COSMIC COINS");
                    if (win > 0) {
                        status.setText("✦  COSMIC ALIGNMENT!  " + winningCells
                                + " symbols connected. You earned " + win + " coins!");
                        TextView burst = text("✧  ✦  ✧  COSMIC WIN  ✧  ✦  ✧", 19, GOLD, true);
                        burst.setShadowLayer(dp(18), 0, 0, 0xFFFFB84D);
                        add(content, burst, -2, 8);
                        burst.setAlpha(0f);
                        burst.animate().alpha(1f).scaleX(1.08f).scaleY(1.08f)
                                .setDuration(500).start();
                    } else {
                        status.setText("The symbols drift apart. Take another spin when you're ready.");
                    }
                    spin.setEnabled(true);
                }
            };
            roll[0].run();
        });
        add(content, spin, 58, 14);
        card("COSMIC PAYLINES", "A line of 3 matching symbols from the left earns 15 coins. Four in a row earns 45. Five in a row earns 120. Multiple horizontal lines can win on one spin.");
        card("VIRTUAL REWARDS ONLY", "Coins are free virtual entertainment points. They cannot be purchased, transferred, exchanged for cash, or redeemed for prizes. The daily gift adds 100 coins.");
        card("A MOMENT OF WONDER", "Enjoy the light, symbols, and motion. SoulSpin is designed for entertainment and reflection, not prediction or financial reward.");
    }

    private void libraryPage() {
        add(content, text("THE WISDOM LIBRARY", 18, GOLD, true), -2, 16);
        add(content, text("Choose a theme for the kind of reflection you need today.", 14, 0xFFE8EDFA, false), -2, 4);
        LinearLayout themesRow = column();
        String[] labels = {"All reflections", "Stillness", "Courage", "Gratitude", "Growth"};
        for (int t = 0; t < labels.length; t++) {
            final int theme = t - 1;
            boolean active = selectedTheme == theme;
            add(themesRow, button((active ? "✦  " : "") + labels[t], active,
                    () -> { selectedTheme = theme; showPage("library"); }), 48, 6);
        }
        add(content, themesRow, -2, 8);
        int shown = 0;
        for (int i = 0; i < wisdom.length; i++) {
            if (selectedTheme >= 0 && i % themes.length != selectedTheme) continue;
            shown++;
            final int index = i;
            LinearLayout item = column();
            item.setPadding(dp(12), dp(10), dp(12), dp(10));
            item.setBackground(shape(PANEL, 0xFF35476C));
            add(item, text(themes[i % themes.length].toUpperCase(Locale.US), 11, AQUA, true), -2, 0);
            add(item, text("“" + wisdom[i][0] + "”", 16, 0xFFFFF4D6, false), -2, 4);
            LinearLayout actions = row();
            Button save = button(prefs.getBoolean("saved_" + i, false) ? "♥ Saved" : "♡ Save", false,
                    () -> { prefs.edit().putBoolean("saved_" + index, true).apply(); showPage("library"); });
            Button share = button("↗ Share", false, () -> shareReflection(index));
            actions.addView(save, new LinearLayout.LayoutParams(0, dp(44), 1));
            actions.addView(share, new LinearLayout.LayoutParams(0, dp(44), 1));
            add(item, actions, 48, 6);
            add(content, item, -2, 10);
        }
        if (shown == 0) card("NO REFLECTIONS", "Choose another theme to explore more wisdom.");
    }
    private void savedPage() {
        add(content, text("YOUR SAVED WISDOM", 16, GOLD, true), -2, 16);
        int count = 0;
        for (int i=0;i<wisdom.length;i++) if (prefs.getBoolean("saved_"+i, false)) {
            final int index=i; count++;
            LinearLayout c=column(); c.setPadding(dp(12),dp(8),dp(12),dp(8)); c.setBackground(shape(PANEL,0xFF29385D));
            add(c,text("“"+wisdom[i][0]+"”",16,0xFFFFF4D6,false),-2,0);
            add(c,button("Remove from saved",false,()->{prefs.edit().remove("saved_"+index).apply();showPage("saved");}),44,4);
            add(content,c,-2,10);
        }
        if (count==0) card("NOTHING SAVED YET", "When a reflection speaks to you, tap the heart to keep it here for another day.");
    }
    private void settingsPage() {
        card("AMBIENT SOUND", "A gentle looping soundscape inspired by the idea of resonance. It is an artistic ambience, not a measurement or reproduction of Earth's Schumann resonance.");
        soundStatus = text(soundOn ? "Ambient sound is on" : "Ambient sound is off", 14, GOLD, true);
        add(content,soundStatus,-2,8);
        add(content,button(soundOn ? "Turn sound off" : "Turn sound on",true,()->{
            if(soundOn) stopSound(); else startSound();
            showPage("settings");
        }),52,8);
        card("ABOUT SOULSPIN", "SoulSpin is a quiet space for spiritual reflection, symbolic discovery, and mindful pauses. The wisdom messages are original reflections created for this app.");
        add(content,button("Clear all saved reflections",false,()->{
            for(int i=0;i<wisdom.length;i++) prefs.edit().remove("saved_"+i).apply();
            Toast.makeText(this,"Saved reflections cleared",Toast.LENGTH_SHORT).show();
        }),50,12);
        add(content,text("Version 0.7.0  •  Made for moments of stillness",11,0xFF9EABC8,false),-2,20);
    }
    private void shareReflection(int index) {
        String message = "“" + wisdom[index][0] + "”\n\n— SoulSpin\n\nA moment for reflection.";
        Intent share = new Intent(Intent.ACTION_SEND);
        share.setType("text/plain");
        share.putExtra(Intent.EXTRA_SUBJECT, "A SoulSpin reflection");
        share.putExtra(Intent.EXTRA_TEXT, message);
        startActivity(Intent.createChooser(share, "Share a little wisdom"));
    }
    private void startSound() {
        try {
            if(player==null) { player=MediaPlayer.create(this,R.raw.ambient_loop); if(player==null)return; player.setLooping(true); }
            player.start(); soundOn=true;
            prefs.edit().putBoolean("ambient_enabled", true).apply();
        } catch(Exception e) { soundOn=false; Toast.makeText(this,"Audio could not be started",Toast.LENGTH_SHORT).show(); }
    }
    private void stopSound() {
        if(player!=null && player.isPlaying()) player.pause();
        soundOn=false;
        prefs.edit().putBoolean("ambient_enabled", false).apply();
    }
    @Override protected void onPause() { super.onPause(); if(player!=null && player.isPlaying()) player.pause(); soundOn=false; }
    @Override protected void onResume() {
        super.onResume();
        if (prefs != null && prefs.getBoolean("ambient_enabled", false)) {
            startSound();
            if (soundStatus != null) soundStatus.setText("Ambient sound is on");
        }
    }
    @Override protected void onDestroy() { if(player!=null){player.release();player=null;} super.onDestroy(); }
}
