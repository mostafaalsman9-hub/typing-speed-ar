package com.mostafa.typingspeed;

import android.app.Activity;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.*;
import java.util.Locale;
import java.util.Random;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    static final String[] SENTENCES = {
        "The quick brown fox jumps over the lazy dog.",
        "Practice makes perfect, so keep typing every day.",
        "Learning a new skill takes patience and time.",
        "A good student reads a little every single day.",
        "The sun rises in the east and sets in the west.",
        "Knowledge is power, but only when we use it well.",
        "Small steps each day lead to big results later.",
        "Typing fast is easy when you do not look at the keys."
    };
    final Random rnd = new Random();
    TextView target, result;
    EditText input;
    String cur = "";
    long startMs;
    boolean running, done;
    SharedPreferences sp;
    boolean busy;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("Typing Speed", "سرعة الكتابة"));
        sp = getSharedPreferences("ty", MODE_PRIVATE);
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(16));
        sv.addView(root);
        TextView hint = new TextView(this);
        hint.setText(t("Type this sentence. The timer starts with your first key.", "اكتب الجملة دي. الوقت بيبدأ من أول حرف."));
        root.addView(hint, new LinearLayout.LayoutParams(-1, -2));
        target = new TextView(this);
        target.setTextSize(22);
        target.setPadding(0, dp(12), 0, dp(12));
        target.setTextDirection(View.TEXT_DIRECTION_LTR);
        root.addView(target, new LinearLayout.LayoutParams(-1, -2));
        input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        input.setTextDirection(View.TEXT_DIRECTION_LTR);
        input.setMinLines(2);
        input.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {}
            public void afterTextChanged(Editable e) { changed(e.toString()); }
        });
        root.addView(input, new LinearLayout.LayoutParams(-1, -2));
        result = new TextView(this);
        result.setTextSize(20);
        result.setPadding(0, dp(12), 0, dp(12));
        root.addView(result, new LinearLayout.LayoutParams(-1, -2));
        Button nw = new Button(this);
        nw.setText(t("New sentence", "جملة جديدة"));
        nw.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { next(); } });
        root.addView(nw, new LinearLayout.LayoutParams(-1, -2));
        setContentView(sv);
        next();
    }

    void next() {
        String s;
        do { s = SENTENCES[rnd.nextInt(SENTENCES.length)]; } while (s.equals(cur));
        cur = s;
        target.setText(cur);
        busy = true;
        input.setText("");
        input.setEnabled(true);
        busy = false;
        running = false;
        done = false;
        int best = sp.getInt("best", 0);
        result.setText(t("Best: ", "الأفضل: ") + (best == 0 ? "-" : best + " WPM"));
        input.requestFocus();
    }

    void changed(String s) {
        if (busy || done) return;
        if (!running && s.length() > 0) { running = true; startMs = System.currentTimeMillis(); }
        if (s.length() >= cur.length()) finish(s);
    }

    void finish(String s) {
        done = true;
        running = false;
        double secs = Math.max(1, System.currentTimeMillis() - startMs) / 1000.0;
        int ok = 0;
        for (int i = 0; i < cur.length(); i++) if (i < s.length() && s.charAt(i) == cur.charAt(i)) ok++;
        int acc = (int) Math.round(100.0 * ok / cur.length());
        int wpm = (int) Math.round((cur.length() / 5.0) / (secs / 60.0) * acc / 100.0);
        int best = sp.getInt("best", 0);
        String extra = "";
        if (wpm > best) { sp.edit().putInt("best", wpm).apply(); extra = "\n" + t("New best!", "رقم قياسي جديد!"); }
        input.setEnabled(false);
        result.setText(wpm + " WPM\n" + t("Accuracy: ", "الدقة: ") + acc + "%\n" + t("Time: ", "الوقت: ") + String.format(Locale.US, "%.1f", secs) + " s" + extra);
    }
}
