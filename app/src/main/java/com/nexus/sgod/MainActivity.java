
package com.nexus.sgod;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.animation.AlphaAnimation;
import android.view.animation.ScaleAnimation;
import android.widget.*;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {

    private final int BG = Color.rgb(8, 2, 5);
    private final int RED = Color.rgb(255, 0, 25);
    private final int DARK_RED = Color.rgb(75, 0, 5);
    private final int WHITE = Color.WHITE;
    private final int GREY = Color.rgb(175, 175, 185);
    private final int GREEN = Color.rgb(0, 255, 80);

    private TextView periodText;
    private TextView timerText;
    private TextView predictionText;
    private TextView numberText;
    private TextView statusText;
    private TextView signalText;
    private TextView orb;

    private LinearLayout resultPanel;
    private LinearLayout mainLayout;

    private final Handler handler = new Handler();
    private final Random random = new Random();

    private boolean hidden = false;
    private boolean scanning = false;
    private long currentPeriod = -1;

    private int dp(float value) {
        return (int) (value * getResources()
                .getDisplayMetrics().density);
    }

    private GradientDrawable shape(
            int color, int stroke, int radius) {

        GradientDrawable d = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{color, DARK_RED, BG}
        );

        d.setCornerRadius(dp(radius));

        if (stroke != 0) {
            d.setStroke(dp(2), stroke);
        }

        return d;
    }

    private TextView makeText(
            String value, int size, int color) {

        TextView t = new TextView(this);

        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setGravity(Gravity.CENTER);
        t.setTypeface(Typeface.DEFAULT_BOLD);

        return t;
    }

    private LinearLayout vertical() {

        LinearLayout l = new LinearLayout(this);

        l.setOrientation(LinearLayout.VERTICAL);
        l.setGravity(Gravity.CENTER);

        return l;
    }

    private LinearLayout horizontal() {

        LinearLayout l = new LinearLayout(this);

        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);

        return l;
    }

    private LinearLayout.LayoutParams lp(
            int width, int height) {

        return new LinearLayout.LayoutParams(
                width < 0 ? width : dp(width),
                height < 0 ? height : dp(height)
        );
    }

    private void space(LinearLayout parent, int height) {

        View v = new View(this);

        parent.addView(v, lp(1, height));
    }

    private LinearLayout panel() {

        LinearLayout p = vertical();

        p.setPadding(dp(12), dp(12), dp(12), dp(12));
        p.setBackground(shape(
                Color.rgb(25, 2, 7), RED, 20
        ));

        return p;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);

        buildUI();

        handler.post(timerRunnable);
    }

    private void buildUI() {

        ScrollView scroll = new ScrollView(this);

        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);

        mainLayout = vertical();

        mainLayout.setPadding(
                dp(13), dp(18), dp(13), dp(20)
        );

        scroll.addView(mainLayout);

        setContentView(scroll);

        // HEADER

        TextView menu = makeText(
                "☰", 28, RED
        );

        menu.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);

        mainLayout.addView(menu, lp(-1, 42));

        space(mainLayout, 8);

        TextView crown = makeText(
                "♛", 48, RED
        );

        mainLayout.addView(crown);

        TextView title = makeText(
                "NEXUS × SGOD AI", 30, WHITE
        );

        title.setLetterSpacing(0.04f);
        mainLayout.addView(title);

        TextView subtitle = makeText(
                "PREMIUM PREDICTOR", 13, RED
        );

        mainLayout.addView(subtitle);

        space(mainLayout, 22);

        // AI ADMIN PANEL

        LinearLayout admin = horizontal();

        admin.setPadding(dp(12), dp(10), dp(12), dp(10));
        admin.setBackground(shape(
                Color.rgb(35, 0, 5), RED, 18
        ));

        TextView robot = makeText("🤖", 35, WHITE);

        admin.addView(robot, lp(65, 65));

        TextView adminTitle = makeText(
                "AI ADMIN PANEL", 23, WHITE
        );

        admin.addView(adminTitle, lp(-1, 65));

        mainLayout.addView(admin, lp(-1, 85));

        space(mainLayout, 12);

        // LIVE STATUS

        LinearLayout live = horizontal();

        live.setPadding(dp(8), dp(12), dp(8), dp(12));
        live.setBackground(shape(
                Color.rgb(25, 0, 4), RED, 15
        ));

        TextView locked = makeText(
                "🔒 MOD: LOCKED", 12, WHITE
        );

        TextView aiLive = makeText(
                "● AI LIVE", 14, RED
        );

        TextView ping = makeText(
                "PING: DEMO", 11, GREY
        );

        live.addView(locked, new LinearLayout.LayoutParams(
                0, dp(35), 1
        ));

        live.addView(aiLive, new LinearLayout.LayoutParams(
                0, dp(35), 1
        ));

        live.addView(ping, new LinearLayout.LayoutParams(
                0, dp(35), 1
        ));

        mainLayout.addView(live, lp(-1, 65));

        space(mainLayout, 18);

        // RESULT AREA

        resultPanel = vertical();

        resultPanel.setPadding(
                dp(10), dp(12), dp(10), dp(12)
        );

        resultPanel.setBackground(shape(
                Color.rgb(15, 0, 4), RED, 22
        ));

        mainLayout.addView(resultPanel, lp(-1, -2));

        LinearLayout cards = horizontal();

        // LEFT CARD

        LinearLayout left = vertical();

        left.setGravity(Gravity.CENTER);
        left.setPadding(dp(7), dp(12), dp(7), dp(12));

        left.setBackground(shape(
                Color.rgb(45, 0, 5), RED, 17
        ));

        TextView periodLabel = makeText(
                "PERIOD", 15, WHITE
        );

        left.addView(periodLabel);

        periodText = makeText(
                "LOADING...", 17, WHITE
        );

        left.addView(periodText);

        space(left, 20);

        TextView predictionLabel = makeText(
                "AI DEMO RESULT", 13, GREY
        );

        left.addView(predictionLabel);

        predictionText = makeText(
                "WAITING", 34, WHITE
        );

        left.addView(predictionText, lp(-1, 110));

        // RIGHT CARD

        LinearLayout right = vertical();

        right.setPadding(dp(5), dp(10), dp(5), dp(10));
        right.setBackground(shape(
                Color.rgb(35, 0, 5), RED, 17
        ));

        orb = makeText("?", 58, RED);

        GradientDrawable orbBg = new GradientDrawable();

        orbBg.setShape(GradientDrawable.OVAL);
        orbBg.setColor(Color.rgb(255, 225, 225));
        orbBg.setStroke(dp(5), RED);

        orb.setBackground(orbBg);

        right.addView(orb, lp(115, 115));

        space(right, 14);

        numberText = makeText(
                "DEMO NUMBER", 13, WHITE
        );

        right.addView(numberText);

        cards.addView(left, new LinearLayout.LayoutParams(
                0, dp(260), 1
        ));

        LinearLayout.LayoutParams rightParams =
                new LinearLayout.LayoutParams(
                        0, dp(260), 1
                );

        rightParams.setMargins(dp(8), 0, 0, 0);

        cards.addView(right, rightParams);

        resultPanel.addView(cards);

        space(resultPanel, 12);

        // SIGNAL STATUS

        LinearLayout signal = horizontal();

        signal.setBackground(shape(
                Color.rgb(35, 0, 5), RED, 14
        ));

        signal.setPadding(dp(8), dp(12), dp(8), dp(12));

        TextView bars = makeText(
                "▂ ▄ ▆ █", 22, RED
        );

        signalText = makeText(
                "SIGNAL READY", 14, WHITE
        );

        bars.setLayoutParams(new LinearLayout.LayoutParams(
                0, dp(40), 1
        ));

        signalText.setLayoutParams(
                new LinearLayout.LayoutParams(
                        0, dp(40), 2
                )
        );

        signal.addView(bars);
        signal.addView(signalText);

        resultPanel.addView(signal);

        space(mainLayout, 20);

        // TIMER

        LinearLayout timerPanel = vertical();

        timerPanel.setBackground(shape(
                Color.rgb(25, 0, 4), RED, 14
        ));

        timerPanel.setPadding(dp(10), dp(12), dp(10), dp(12));

        timerPanel.addView(
                makeText("LIVE PERIOD COUNTDOWN", 12, GREY)
        );

        timerText = makeText(
                "60 SEC", 28, WHITE
        );

        timerPanel.addView(timerText);

        mainLayout.addView(timerPanel, lp(-1, 85));

        space(mainLayout, 17);

        // BUTTONS

        LinearLayout buttons = horizontal();

        Button execute = new Button(this);

        execute.setText("⚡ EXECUTE");
        execute.setTextSize(16);
        execute.setTextColor(WHITE);
        execute.setAllCaps(false);
        execute.setBackground(shape(RED, WHITE, 20));

        buttons.addView(execute,
                new LinearLayout.LayoutParams(
                        0, dp(65), 1
                ));

        Button hide = new Button(this);

        hide.setText("◉ HIDE");
        hide.setTextSize(16);
        hide.setTextColor(WHITE);
        hide.setAllCaps(false);
        hide.setBackground(shape(
                Color.rgb(20, 20, 25), RED, 20
        ));

        LinearLayout.LayoutParams hideParams =
                new LinearLayout.LayoutParams(
                        0, dp(65), 1
                );

        hideParams.setMargins(dp(8), 0, 0, 0);

        buttons.addView(hide, hideParams);

        mainLayout.addView(buttons);

        space(mainLayout, 18);

        // FOOTER

        TextView footer = makeText(
                "ⓘ  FOR DEMONSTRATION ONLY\nNO REAL PREDICTIONS",
                11, GREY
        );

        footer.setBackground(shape(
                Color.rgb(20, 0, 5), RED, 12
        ));

        mainLayout.addView(footer, lp(-1, 65));

        // CLICK EVENTS

        execute.setOnClickListener(v -> executeDemo());

        hide.setOnClickListener(v -> {

            hidden = !hidden;

            resultPanel.setVisibility(
                    hidden ? View.GONE : View.VISIBLE
            );

            hide.setText(hidden ? "◉ SHOW" : "◉ HIDE");
        });
    }

    // LIVE COUNTDOWN

    private final Runnable timerRunnable = new Runnable() {

        @Override
        public void run() {

            long now = System.currentTimeMillis();

            long period = now / 60000L;

            long remaining = 60 - ((now / 1000L) % 60);

            if (period != currentPeriod) {

                currentPeriod = period;

                String id = new SimpleDateFormat(
                        "yyyyMMddHHmm",
                        Locale.US
                ).format(new Date());

                periodText.setText("#" + id);

                if (scanning) {
                    scanning = false;
                }

                predictionText.setText("WAITING");
                numberText.setText("DEMO NUMBER");
                orb.setText("?");
                statusTextReset();
            }

            timerText.setText(
                    String.format(
                            Locale.US, "%02d SEC", remaining
                    )
            );

            handler.postDelayed(this, 250);
        }
    };

    private void statusTextReset() {

        signalText.setText("SIGNAL READY");
    }

    // DEMO EXECUTION

    private void executeDemo() {

        if (scanning) return;

        scanning = true;

        predictionText.setText("SCANNING");
        numberText.setText("PLEASE WAIT");
        orb.setText("◌");

        signalText.setText("PROCESSING DEMO...");

        AlphaAnimation pulse = new AlphaAnimation(
                0.3f, 1.0f
        );

        pulse.setDuration(450);
        pulse.setRepeatCount(5);
        pulse.setRepeatMode(
                AlphaAnimation.REVERSE
        );

        orb.startAnimation(pulse);

        handler.postDelayed(() -> {

            if (!scanning) return;

            int number = random.nextInt(10);

            String size = number >= 5 ? "BIG" : "SMALL";

            predictionText.setText(size);
            predictionText.setTextColor(RED);

            numberText.setText("NUMBER: " + number);
            orb.setText(String.valueOf(number));

            signalText.setText("DEMO COMPLETE");

            ScaleAnimation scale = new ScaleAnimation(
                    0.5f, 1f, 0.5f, 1f,
                    ScaleAnimation.RELATIVE_TO_SELF, 0.5f,
                    ScaleAnimation.RELATIVE_TO_SELF, 0.5f
            );

            scale.setDuration(500);

            orb.startAnimation(scale);

            scanning = false;

        }, 2500);
    }

    @Override
    protected void onDestroy() {

        handler.removeCallbacks(timerRunnable);

        super.onDestroy();
    }
}
