package com.m92.keyboard;

import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.inputmethodservice.InputMethodService;
import android.media.AudioManager;
import android.os.Vibrator;
import android.os.VibrationEffect;
import android.os.Build;
import android.view.MotionEvent;
import java.util.HashMap;
import java.util.Map;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.FrameLayout;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class M92KeyboardService extends InputMethodService {
    private FrameLayout mainContentArea;
    private LinearLayout topToolbar, translateBar;
    private FrameLayout btnSettings, btnCalc, btnGif, btnEmoji, btnClipboard;
    private TextView btnTranslate, btnLangEn, btnLangAr, tvTransInput, tvTransSource, tvTransTarget;

    private boolean isArabic = true, isShifted = false, isSymbols = false, isTranslateMode = false, transArToEn = true;
    private boolean showNumberRow = false, isDecorateMode = false, soundEnabled = true, showPhrasesTab = false;
    private int kbHeightDp = 245, oneHandMode = 0;
    private String currentScreen = "KEYBOARD", calcExpr = "";
    private TextView tvCalcDisplay;
    private Handler repeatHandler = new Handler(Looper.getMainLooper());
    private boolean isDeleting = false;
    private long lastSpaceTime = 0;
    private float spaceDownX = 0;
    private boolean spaceMoved = false;
    private StringBuilder currentWord = new StringBuilder();
    private Map<String, String> shortcuts = new HashMap<String, String>() {{
        put("سلم", "السلام عليكم ورحمة الله وبركاته");
        put("جزاك", "جزاك الله خيراً");
        put("انشاء", "إن شاء الله");
        put("ماشاء", "ما شاء الله تبارك الله");
        put("صباح", "صباح الخير والسعادة");
        put("مساء", "مساء النور والسرور");
    }};
    private StringBuilder transBuffer = new StringBuilder();

    private List<String> clipItems = new ArrayList<>(Arrays.asList("Hydrogen", "Ai_MAJED@yahoo.com", "https://chat.deepse...ii306cmn442hycf", "tvsky2026@gmail.com", "Tv123123#"));
    private List<String> phraseItems = new ArrayList<>(Arrays.asList("السلام عليكم ورحمة الله وبركاته", "جزاك الله خيراً", "في الطريق إليك الآن", "شكراً جزيلاً لك"));

    private final String[][][] AR_KEYS = {
        {{"ض","١"}, {"ص","٢"}, {"ث","٣"}, {"ق","٤"}, {"ف","٥"}, {"غ","٦"}, {"ع","٧"}, {"ه","٨"}, {"خ","٩"}, {"ح","."}, {"ج","@"}},
        {{"ش",""}, {"س",""}, {"ي",""}, {"ب",""}, {"ل","لا"}, {"ا","أ"}, {"ت",""}, {"ن",""}, {"م",""}, {"ك","گ"}, {"ط",""}},
        {{"ذ",""}, {"ء",""}, {"ؤ",""}, {"ر",""}, {"ى","ئ"}, {"ة",""}, {"و",""}, {"ز",""}, {"ظ",""}, {"د",""}, {"DEL",""}}
    };
    private final String[][][] EN_KEYS = {
        {{"q","1"}, {"w","2"}, {"e","3"}, {"r","4"}, {"t","5"}, {"y","6"}, {"u","7"}, {"i","8"}, {"o","9"}, {"p","0"}},
        {{"a",""}, {"s",""}, {"d",""}, {"f",""}, {"g",""}, {"h",""}, {"j",""}, {"k",""}, {"l",""}},
        {{"SHIFT",""}, {"z",""}, {"x",""}, {"c",""}, {"v",""}, {"b",""}, {"n",""}, {"m",""}, {"DEL",""}}
    };
    private final String[][][] FR_KEYS = {
        {{"a","1"}, {"z","2"}, {"e","3"}, {"r","4"}, {"t","5"}, {"y","6"}, {"u","7"}, {"i","8"}, {"o","9"}, {"p","0"}},
        {{"q","é"}, {"s","è"}, {"d","ê"}, {"f","à"}, {"g","ç"}, {"h",""}, {"j",""}, {"k",""}, {"l",""}, {"m",""}},
        {{"SHIFT",""}, {"w",""}, {"x",""}, {"c",""}, {"v",""}, {"b",""}, {"n",""}, {"'",""}, {"DEL",""}}
    };

    private final String[][][] SYM_KEYS = {
        {{"1",""}, {"2",""}, {"3",""}, {"4",""}, {"5",""}, {"6",""}, {"7",""}, {"8",""}, {"9",""}, {"0",""}},
        {{"@",""}, {"#",""}, {"$",""}, {"_",""}, {"&",""}, {"-",""}, {"+",""}, {"(",""}, {")",""}, {"/",""}},
        {{"*",""}, {"\"",""}, {"'",""}, {":",""}, {";",""}, {"!",""}, {"؟",""}, {"%",""}, {"DEL",""}}
    };

    @Override
    public View onCreateInputView() {
        View root = getLayoutInflater().inflate(R.layout.keyboard_view, null);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        mainContentArea = root.findViewById(R.id.main_content_area);
        topToolbar = root.findViewById(R.id.top_toolbar);
        translateBar = root.findViewById(R.id.translate_bar);
        btnSettings = root.findViewById(R.id.btn_settings);
        btnCalc = root.findViewById(R.id.btn_calc);
        btnGif = root.findViewById(R.id.btn_gif);
        btnEmoji = root.findViewById(R.id.btn_emoji);
        btnTranslate = root.findViewById(R.id.btn_translate);
        btnClipboard = root.findViewById(R.id.btn_clipboard);
        btnLangEn = root.findViewById(R.id.btn_lang_en);
        btnLangAr = root.findViewById(R.id.btn_lang_ar);
        tvTransInput = root.findViewById(R.id.tv_trans_input);
        tvTransSource = root.findViewById(R.id.tv_trans_source);
        tvTransTarget = root.findViewById(R.id.tv_trans_target);

        root.findViewById(R.id.btn_close_trans).setOnClickListener(v -> {
            isTranslateMode = false; translateBar.setVisibility(View.GONE); transBuffer.setLength(0); tvTransInput.setText(""); showKeyboardScreen();
        });
        tvTransSource.setOnClickListener(v -> {
            srcLangIdx = (srcLangIdx + 1) % TRANS_LANG_NAMES.length;
            if (srcLangIdx == tgtLangIdx) srcLangIdx = (srcLangIdx + 1) % TRANS_LANG_NAMES.length;
            tvTransSource.setText("▾ " + TRANS_LANG_NAMES[srcLangIdx]);
            tvTransInput.setHint(srcLangIdx == 0 ? "اكتب النص هنا" : "Type text here...");
        });
        tvTransTarget.setOnClickListener(v -> {
            tgtLangIdx = (tgtLangIdx + 1) % TRANS_LANG_NAMES.length;
            if (tgtLangIdx == srcLangIdx) tgtLangIdx = (tgtLangIdx + 1) % TRANS_LANG_NAMES.length;
            tvTransTarget.setText("▾ " + TRANS_LANG_NAMES[tgtLangIdx]);
        });
        root.findViewById(R.id.btn_swap_trans).setOnClickListener(v -> {
            int tmp = srcLangIdx; srcLangIdx = tgtLangIdx; tgtLangIdx = tmp;
            tvTransSource.setText("▾ " + TRANS_LANG_NAMES[srcLangIdx]);
            tvTransTarget.setText("▾ " + TRANS_LANG_NAMES[tgtLangIdx]);
            tvTransInput.setHint(srcLangIdx == 0 ? "اكتب النص هنا" : "Type text here...");
        });
        root.findViewById(R.id.btn_apply_trans).setOnClickListener(v -> executeTranslation());

        btnSettings.setOnClickListener(v -> toggleScreen("SETTINGS"));
        btnCalc.setOnClickListener(v -> toggleScreen("CALC"));
        btnGif.setOnClickListener(v -> toggleScreen("GIF"));
        btnEmoji.setOnClickListener(v -> toggleScreen("EMOJI"));
        btnClipboard.setOnClickListener(v -> toggleScreen("CLIPBOARD"));
        btnTranslate.setOnClickListener(v -> {
            isTranslateMode = !isTranslateMode;
            translateBar.setVisibility(isTranslateMode ? View.VISIBLE : View.GONE);
            btnTranslate.setBackgroundResource(isTranslateMode ? R.drawable.key_normal : 0);
            btnTranslate.setTextColor(isTranslateMode ? Color.parseColor(KeyboardSettingsEngine.getAccentColor()) : Color.WHITE);
            showKeyboardScreen();
        });
        btnLangAr.setOnClickListener(v -> { isArabic = true; isSymbols = false; showKeyboardScreen(); });
        btnLangEn.setOnClickListener(v -> { isArabic = false; isSymbols = false; showKeyboardScreen(); });

        showKeyboardScreen();
        return root;
    }

    private void executeTranslation() {
        final String srcText = transBuffer.toString().trim();
        if (srcText.isEmpty()) return;
        tvTransInput.setText("جاري الترجمة...");
        new Thread(() -> {
            final String translated = TextTools.translateText(srcText, TRANS_LANG_CODES[srcLangIdx], TRANS_LANG_CODES[tgtLangIdx]);
            new Handler(Looper.getMainLooper()).post(() -> {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null) ic.commitText(translated, 1);
                transBuffer.setLength(0); tvTransInput.setText("");
            });
        }).start();
    }

    private void toggleScreen(String target) {
        if (currentScreen.equals(target)) { showKeyboardScreen(); return; }
        currentScreen = target;
        updateToolbarState();
        if (target.equals("SETTINGS")) showSettingsScreen();
        else if (target.equals("CALC")) showCalculatorScreen();
        else if (target.equals("CLIPBOARD")) showClipboardScreen();
        else if (target.equals("EMOJI")) showEmojiScreen();
        else if (target.equals("GIF")) showGifScreen();
        else if (target.equals("CURSOR")) showCursorControlScreen();
    }

    private void updateToolbarState() {
        boolean hideTop = !KeyboardSettingsEngine.showTopToolbar || currentScreen.equals("CALC") || currentScreen.equals("CLIPBOARD") || currentScreen.equals("EMOJI") || currentScreen.equals("GIF");
        topToolbar.setVisibility(hideTop ? View.GONE : View.VISIBLE);
        btnSettings.setBackgroundResource(currentScreen.equals("SETTINGS") ? R.drawable.active_circle : 0);
        btnLangAr.setBackgroundResource(isArabic && currentScreen.equals("KEYBOARD") ? R.drawable.active_circle : 0);
        btnLangAr.setTextColor(isArabic ? Color.parseColor(KeyboardSettingsEngine.getAccentColor()) : Color.WHITE);
        btnLangEn.setBackgroundResource(!isArabic && currentScreen.equals("KEYBOARD") ? R.drawable.active_circle : 0);
        btnLangEn.setTextColor(!isArabic ? Color.parseColor(KeyboardSettingsEngine.getAccentColor()) : Color.WHITE);
        LinearLayout.LayoutParams areaLp = (LinearLayout.LayoutParams) mainContentArea.getLayoutParams();
        areaLp.height = dp(kbHeightDp);
        mainContentArea.setLayoutParams(areaLp);
    }

    private void showKeyboardScreen() {
        currentScreen = "KEYBOARD";
        updateToolbarState();
        mainContentArea.removeAllViews();
        LinearLayout container = new LinearLayout(this);
        container.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        container.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        container.setOrientation(LinearLayout.VERTICAL);
        if (oneHandMode == 1) container.setPadding(dp(55), 0, 0, 0);
        else if (oneHandMode == 2) container.setPadding(0, 0, dp(55), 0);

        if (showNumberRow) {
            LinearLayout numRow = new LinearLayout(this);
            numRow.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 0.85f));
            String[] nums = isArabic ? new String[]{"١","٢","٣","٤","٥","٦","٧","٨","٩","٠"} : new String[]{"1","2","3","4","5","6","7","8","9","0"};
            for (String n : nums) numRow.addView(buildKey(n, ""));
            container.addView(numRow);
        }

        container.setBackgroundColor(Color.parseColor(KeyboardSettingsEngine.getBgColor()));
        if (KeyboardSettingsEngine.isFloatingMode) {
            container.setPadding(dp(18), dp(6), dp(18), dp(18));
        }

        // شريط التصحيح والترشيح الذكي
        if (KeyboardSettingsEngine.suggestionsEnabled && !isSymbols) {
            LinearLayout sugBar = new LinearLayout(this);
            sugBar.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(32)));
            sugBar.setBackgroundResource(R.drawable.toolbar_pill);
            sugBar.setOrientation(LinearLayout.HORIZONTAL);
            List<String> sugs = KeyboardSettingsEngine.getSuggestions(transBuffer.toString(), isArabic);
            for (final String s : sugs) {
                TextView stv = new TextView(this);
                stv.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1.0f));
                stv.setGravity(Gravity.CENTER);
                stv.setText(s);
                stv.setTextColor(Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
                stv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
                stv.setSingleLine(true);
                stv.setOnClickListener(v -> { playKeyClick(); typeText(s + " "); });
                sugBar.addView(stv);
            }
            if (!KeyboardSettingsEngine.showTopToolbar) {
                TextView restoreBtn = new TextView(this);
                restoreBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(36), -1));
                restoreBtn.setGravity(Gravity.CENTER);
                restoreBtn.setText("⚙");
                restoreBtn.setTextColor(Color.WHITE);
                restoreBtn.setOnClickListener(v -> { KeyboardSettingsEngine.showTopToolbar = true; toggleScreen("SETTINGS"); });
                sugBar.addView(restoreBtn);
            }
            container.addView(sugBar);
        }

        String[][][] layout = isSymbols ? SYM_KEYS : (isArabic ? AR_KEYS : (KeyboardSettingsEngine.frenchAzertyMode ? FR_KEYS : EN_KEYS));
        for (int r = 0; r < layout.length; r++) {
            LinearLayout rowLayout = new LinearLayout(this);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, 0, 1.0f);
            rp.setMargins(0, 2, 0, 2);
            rowLayout.setLayoutParams(rp);
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);
            if (!isArabic && !isSymbols && r == 1) rowLayout.setPadding(dp(14), 0, dp(14), 0);
            for (String[] key : layout[r]) {
                String main = (!isArabic && !isSymbols && key[0].length() == 1 && isShifted) ? key[0].toUpperCase() : key[0];
                rowLayout.addView(buildKey(main, key[1]));
            }
            container.addView(rowLayout);
        }

        LinearLayout bottomRow = new LinearLayout(this);
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(-1, 0, 1.08f);
        bp.setMargins(0, 3, 0, 1);
        bottomRow.setLayoutParams(bp);
        bottomRow.setOrientation(LinearLayout.HORIZONTAL);
        bottomRow.addView(buildBottomSpecial(isArabic ? "@؟!" : "@?!", "", 1.05f, "#18B6C8", v -> { isSymbols = !isSymbols; showKeyboardScreen(); }));
        bottomRow.addView(buildBottomSpecial(isSymbols ? (isArabic ? "أبج" : "ABC") : "123", isArabic ? "✎ ☺" : "☺", 1.15f, "#18B6C8", v -> { isSymbols = !isSymbols; showKeyboardScreen(); }));
        bottomRow.addView(buildBottomSpecial(isArabic ? "،" : ",", "-", 0.85f, "#FFFFFF", v -> typeText(isArabic ? "،" : ",")));
        bottomRow.addView(buildSpaceKey());
        bottomRow.addView(buildBottomSpecial(".", isArabic ? "؟!  ◌" : "!@", 0.95f, "#FFFFFF", v -> typeText(".")));
        bottomRow.addView(buildEnterKey());
        container.addView(bottomRow);
        mainContentArea.addView(container);
    }

    private View buildKey(final String main, final String sub) {
        boolean isSpecial = main.equals("DEL") || main.equals("SHIFT");
        FrameLayout frame = new FrameLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, isSpecial ? 1.48f : 1.0f);
        lp.setMargins(2, 1, 2, 1);
        frame.setLayoutParams(lp);
        frame.setBackgroundResource(isSpecial ? R.drawable.key_pill : R.drawable.key_normal);

        if (main.equals("DEL")) {
            ImageView iv = new ImageView(this);
            iv.setLayoutParams(new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));
            iv.setImageResource(R.drawable.ic_backspace);
            frame.addView(iv);
        } else {
            TextView tv = new TextView(this);
            tv.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
            tv.setGravity(Gravity.CENTER);
            tv.setText(main.equals("SHIFT") ? (isShifted ? "⬆" : "⇧") : main);
            tv.setTextColor(main.equals("SHIFT") ? Color.parseColor(KeyboardSettingsEngine.getAccentColor()) : Color.WHITE);
            tv.setTypeface(KeyboardSettingsEngine.getCurrentTypeface());
            tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, main.equals("SHIFT") ? 21 : KeyboardSettingsEngine.keyTextSizeSp);
            frame.addView(tv);
        }

        if (!sub.isEmpty()) {
            TextView tvSub = new TextView(this);
            FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END);
            sp.setMargins(0, 1, 4, 0);
            tvSub.setLayoutParams(sp);
            tvSub.setText(sub);
            tvSub.setTextColor(Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
            tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            frame.addView(tvSub);
        }

        if (main.equals("DEL")) {
            frame.setOnTouchListener((v, event) -> {
                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    playKeyClick();
                    backspace();
                    isDeleting = true;
                    repeatHandler.postDelayed(new Runnable() {
                        @Override
                        public void run() {
                            if (isDeleting) {
                                backspace();
                                repeatHandler.postDelayed(this, 55);
                            }
                        }
                    }, 380);
                } else if (event.getAction() == MotionEvent.ACTION_UP || event.getAction() == MotionEvent.ACTION_CANCEL) {
                    isDeleting = false;
                }
                return true;
            });
        } else {
            frame.setOnClickListener(v -> {
                playKeyClick();
                if (main.equals("SHIFT")) { isShifted = !isShifted; showKeyboardScreen(); }
                else { typeText(main); if (isShifted) { isShifted = false; showKeyboardScreen(); } }
            });
        }
        if (!sub.isEmpty()) frame.setOnLongClickListener(v -> { playKeyClick(); typeText(sub); return true; });
        return frame;
    }

    private View buildSpaceKey() {
        FrameLayout frame = new FrameLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 3.15f);
        lp.setMargins(2, 1, 2, 1);
        frame.setLayoutParams(lp);
        frame.setBackgroundResource(R.drawable.key_pill);
        LinearLayout inner = new LinearLayout(this);
        inner.setLayoutParams(new FrameLayout.LayoutParams(-2, -2, Gravity.CENTER));
        ImageView mic = new ImageView(this);
        mic.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(22)));
        mic.setImageResource(R.drawable.ic_mic);
        inner.addView(mic);
        TextView langTag = new TextView(this);
        langTag.setText(isArabic ? " ع" : " En");
        langTag.setTextColor(Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
        langTag.setTextSize(TypedValue.COMPLEX_UNIT_SP, 10);
        inner.addView(langTag);
        frame.addView(inner);
        frame.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                spaceDownX = event.getX();
                spaceMoved = false;
            } else if (event.getAction() == MotionEvent.ACTION_MOVE) {
                float dx = event.getX() - spaceDownX;
                if (Math.abs(dx) > dp(14)) {
                    spaceMoved = true;
                    spaceDownX = event.getX();
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) {
                        int key = dx > 0 ? KeyEvent.KEYCODE_DPAD_RIGHT : KeyEvent.KEYCODE_DPAD_LEFT;
                        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, key));
                        ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, key));
                    }
                }
            } else if (event.getAction() == MotionEvent.ACTION_UP && !spaceMoved) {
                playKeyClick();
                long now = System.currentTimeMillis();
                InputConnection ic = getCurrentInputConnection();
                String w = currentWord.toString();
                if (!w.isEmpty() && shortcuts.containsKey(w) && ic != null) {
                    ic.deleteSurroundingText(w.length(), 0);
                    ic.commitText(shortcuts.get(w) + " ", 1);
                    currentWord.setLength(0);
                } else if (now - lastSpaceTime < 320 && ic != null && !isTranslateMode) {
                    ic.deleteSurroundingText(1, 0);
                    ic.commitText(". ", 1);
                    currentWord.setLength(0);
                } else {
                    typeText(" ");
                    currentWord.setLength(0);
                }
                lastSpaceTime = now;
            }
            return false;
        });
        return frame;
    }

    private View buildEnterKey() {
        FrameLayout frame = new FrameLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1.48f);
        lp.setMargins(2, 1, 2, 1);
        frame.setLayoutParams(lp);
        frame.setBackgroundResource(R.drawable.key_pill);
        ImageView iv = new ImageView(this);
        iv.setLayoutParams(new FrameLayout.LayoutParams(dp(24), dp(24), Gravity.CENTER));
        iv.setImageResource(isTranslateMode ? R.drawable.ic_check_cyan : R.drawable.ic_enter);
        frame.addView(iv);
        frame.setOnClickListener(v -> {
            playKeyClick();
            if (isTranslateMode) executeTranslation();
            else {
                InputConnection ic = getCurrentInputConnection();
                if (ic != null) {
                    ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
                    ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER));
                }
            }
        });
        return frame;
    }

    private View buildBottomSpecial(String label, String sub, float weight, String colorHex, View.OnClickListener listener) {
        FrameLayout frame = new FrameLayout(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, weight);
        lp.setMargins(2, 1, 2, 1);
        frame.setLayoutParams(lp);
        frame.setBackgroundResource(R.drawable.key_pill);
        TextView tv = new TextView(this);
        tv.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        tv.setGravity(Gravity.CENTER);
        tv.setText(label);
        tv.setTextColor(Color.parseColor(colorHex));
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);
        tv.setTypeface(null, Typeface.BOLD);
        frame.addView(tv);
        if (!sub.isEmpty()) {
            TextView tvSub = new TextView(this);
            FrameLayout.LayoutParams sp = new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            sp.setMargins(0, 1, 0, 0);
            tvSub.setLayoutParams(sp);
            tvSub.setText(sub);
            tvSub.setTextColor(Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
            tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 9.5f);
            frame.addView(tvSub);
        }
        frame.setOnClickListener(v -> { playKeyClick(); listener.onClick(v); });
        return frame;
    }

    private void showCursorControlScreen() {
        mainContentArea.removeAllViews();
        LinearLayout root = new LinearLayout(this);
        root.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(8), dp(8), dp(8), dp(8));
        String[][] controls = {{"تحديد الكل", "▲", "نسخ"}, {"◄", "⌨", "►"}, {"قص", "▼", "لصق"}};
        for (String[] row : controls) {
            LinearLayout r = new LinearLayout(this);
            r.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1.0f));
            for (final String cmd : row) {
                TextView btn = new TextView(this);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -1, 1.0f);
                lp.setMargins(4, 4, 4, 4);
                btn.setLayoutParams(lp);
                btn.setBackgroundResource(R.drawable.key_normal);
                btn.setGravity(Gravity.CENTER);
                btn.setText(cmd);
                btn.setTextColor(cmd.equals("⌨") ? Color.parseColor(KeyboardSettingsEngine.getAccentColor()) : Color.WHITE);
                btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
                btn.setOnClickListener(v -> {
                    InputConnection ic = getCurrentInputConnection();
                    if (cmd.equals("⌨")) showKeyboardScreen();
                    else if (ic != null) {
                        if (cmd.equals("◄")) ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_LEFT));
                        else if (cmd.equals("►")) ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_RIGHT));
                        else if (cmd.equals("▲")) ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_UP));
                        else if (cmd.equals("▼")) ic.sendKeyEvent(new KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_DPAD_DOWN));
                        else if (cmd.equals("تحديد الكل")) ic.performContextMenuAction(android.R.id.selectAll);
                        else if (cmd.equals("نسخ")) ic.performContextMenuAction(android.R.id.copy);
                        else if (cmd.equals("قص")) ic.performContextMenuAction(android.R.id.cut);
                        else if (cmd.equals("لصق")) ic.performContextMenuAction(android.R.id.paste);
                    }
                });
                r.addView(btn);
            }
            root.addView(r);
        }
        mainContentArea.addView(root);
    }

    private void showCalculatorScreen() {
        mainContentArea.removeAllViews();
        LinearLayout root = new LinearLayout(this);
        root.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        root.setOrientation(LinearLayout.VERTICAL);

        FrameLayout displayBox = new FrameLayout(this);
        LinearLayout.LayoutParams dpBox = new LinearLayout.LayoutParams(-1, dp(52));
        dpBox.setMargins(2, 2, 2, 4);
        displayBox.setLayoutParams(dpBox);
        displayBox.setBackgroundResource(R.drawable.toolbar_pill);

        TextView btnBackKb = new TextView(this);
        btnBackKb.setLayoutParams(new FrameLayout.LayoutParams(dp(46), -1, Gravity.START | Gravity.CENTER_VERTICAL));
        btnBackKb.setGravity(Gravity.CENTER);
        btnBackKb.setText("⌨");
        btnBackKb.setTextColor(Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
        btnBackKb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20);
        btnBackKb.setOnClickListener(v -> showKeyboardScreen());
        displayBox.addView(btnBackKb);

        tvCalcDisplay = new TextView(this);
        FrameLayout.LayoutParams dispLp = new FrameLayout.LayoutParams(-1, -1);
        dispLp.setMargins(dp(48), 0, dp(16), 0);
        tvCalcDisplay.setLayoutParams(dispLp);
        tvCalcDisplay.setGravity(Gravity.CENTER_VERTICAL | Gravity.END);
        tvCalcDisplay.setText(calcExpr.isEmpty() ? "0" : calcExpr);
        tvCalcDisplay.setTextColor(Color.WHITE);
        tvCalcDisplay.setTextSize(TypedValue.COMPLEX_UNIT_SP, 22);
        displayBox.addView(tvCalcDisplay);
        root.addView(displayBox);

        String[][] rows = {{"7","8","9","÷","C"}, {"4","5","6","×","⌫"}, {"1","2","3","-","%"}, {"00","0",".","+","="}};
        for (String[] r : rows) {
            LinearLayout rowL = new LinearLayout(this);
            rowL.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1.0f));
            for (String btnTxt : r) {
                TextView b = new TextView(this);
                LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, -1, 1.0f);
                blp.setMargins(2, 2, 2, 2);
                b.setLayoutParams(blp);
                b.setBackgroundResource(R.drawable.key_normal);
                b.setGravity(Gravity.CENTER);
                b.setText(btnTxt);
                b.setTextColor(Color.WHITE);
                b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 21);
                b.setOnClickListener(v -> handleCalcInput(btnTxt));
                rowL.addView(b);
            }
            root.addView(rowL);
        }
        mainContentArea.addView(root);
    }

    private void handleCalcInput(String key) {
        if (key.equals("C")) calcExpr = "";
        else if (key.equals("⌫")) { if (!calcExpr.isEmpty()) calcExpr = calcExpr.substring(0, calcExpr.length() - 1); }
        else if (key.equals("=")) {
            try {
                String exp = calcExpr.replace("×", "*").replace("÷", "/");
                double res = evalSimple(exp);
                calcExpr = (res == (long) res) ? String.valueOf((long) res) : String.valueOf(res);
                typeText(calcExpr);
            } catch (Exception e) { calcExpr = "خطأ"; }
        } else { if (calcExpr.equals("خطأ")) calcExpr = ""; calcExpr += key; }
        tvCalcDisplay.setText(calcExpr.isEmpty() ? "0" : calcExpr);
    }

    private double evalSimple(final String str) {
        return new Object() {
            int pos = -1, ch;
            void nextChar() { ch = (++pos < str.length()) ? str.charAt(pos) : -1; }
            boolean eat(int c) { while (ch == ' ') nextChar(); if (ch == c) { nextChar(); return true; } return false; }
            double parse() { nextChar(); return parseExpr(); }
            double parseExpr() { double x = parseTerm(); for (;;) { if (eat('+')) x += parseTerm(); else if (eat('-')) x -= parseTerm(); else return x; } }
            double parseTerm() { double x = parseFactor(); for (;;) { if (eat('*')) x *= parseFactor(); else if (eat('/')) x /= parseFactor(); else if (eat('%')) x %= parseFactor(); else return x; } }
            double parseFactor() {
                if (eat('+')) return parseFactor();
                if (eat('-')) return -parseFactor();
                int start = this.pos;
                if ((ch >= '0' && ch <= '9') || ch == '.') { while ((ch >= '0' && ch <= '9') || ch == '.') nextChar(); return Double.parseDouble(str.substring(start, this.pos)); }
                return 0;
            }
        }.parse();
    }

    private void showClipboardScreen() {
        mainContentArea.removeAllViews();
        LinearLayout root = new LinearLayout(this);
        root.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout tabs = new LinearLayout(this);
        tabs.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(42)));
        tabs.setBackgroundResource(R.drawable.toolbar_pill);
        TextView tabPhrases = new TextView(this);
        tabPhrases.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1.2f));
        tabPhrases.setGravity(Gravity.CENTER);
        tabPhrases.setText("الجمل المستخدمة");
        tabPhrases.setTextColor(showPhrasesTab ? Color.WHITE : Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
        tabPhrases.setOnClickListener(v -> { showPhrasesTab = true; showClipboardScreen(); });

        TextView tabClip = new TextView(this);
        tabClip.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1.0f));
        tabClip.setGravity(Gravity.CENTER);
        tabClip.setText("الحافظة");
        tabClip.setTextColor(!showPhrasesTab ? Color.WHITE : Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
        tabClip.setOnClickListener(v -> { showPhrasesTab = false; showClipboardScreen(); });
        tabs.addView(tabPhrases); tabs.addView(tabClip);
        root.addView(tabs);

        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
            CharSequence latest = cm.getPrimaryClip().getItemAt(0).getText();
            if (latest != null && !clipItems.contains(latest.toString())) clipItems.add(0, latest.toString());
        }

        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        final List<String> activeList = showPhrasesTab ? phraseItems : clipItems;
        for (final String item : activeList) {
            LinearLayout row = new LinearLayout(this);
            row.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(42)));
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(12), 0, dp(12), 0);
            TextView pin = new TextView(this);
            pin.setText("⋮   📌"); pin.setTextColor(Color.WHITE);
            row.addView(pin);
            TextView tv = new TextView(this);
            tv.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1.0f));
            tv.setGravity(Gravity.CENTER); tv.setText(item); tv.setTextColor(Color.WHITE); tv.setSingleLine(true);
            row.addView(tv);
            row.setOnClickListener(v -> typeText(item));
            list.addView(row);
        }
        scroll.addView(list); root.addView(scroll);

        LinearLayout bottomBar = new LinearLayout(this);
        bottomBar.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(42)));
        bottomBar.setBackgroundColor(Color.parseColor("#0B4F5C"));
        String[] icons = {"🗑", "⚙", "🔒", "+", "⌨"};
        for (int i = 0; i < icons.length; i++) {
            final int idx = i;
            TextView b = new TextView(this);
            b.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1.0f));
            b.setGravity(Gravity.CENTER); b.setText(icons[i]); b.setTextColor(Color.WHITE); b.setTextSize(TypedValue.COMPLEX_UNIT_SP, 19);
            b.setOnClickListener(v -> {
                if (idx == 4) showKeyboardScreen();
                else if (idx == 0) { activeList.clear(); showClipboardScreen(); }
                else if (idx == 3 && cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                    CharSequence t = cm.getPrimaryClip().getItemAt(0).getText();
                    if (t != null) { activeList.add(0, t.toString()); showClipboardScreen(); }
                }
            });
            bottomBar.addView(b);
        }
        root.addView(bottomBar); mainContentArea.addView(root);
    }

    private void showEmojiScreen() {
        mainContentArea.removeAllViews();
        LinearLayout root = new LinearLayout(this);
        root.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        root.setOrientation(LinearLayout.VERTICAL);
        String[] emojis = {"😆","😅","😄","😃","🤣","😂","😁","😀","😙","🥰","😘","😍","😎","😛","😊","😉","🤔","🤩","🤗","🥹","🥲","🙂","😚","☺️","😐","🤨","🫥","🫤","🫣","🤭","🫡","🫠"};
        GridLayout grid = new GridLayout(this);
        grid.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1.0f));
        grid.setColumnCount(8);
        for (String em : emojis) {
            TextView tv = new TextView(this);
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0; glp.height = dp(48); glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
            tv.setLayoutParams(glp); tv.setGravity(Gravity.CENTER); tv.setText(em); tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
            tv.setOnClickListener(v -> typeText(em));
            grid.addView(tv);
        }
        root.addView(grid);
        LinearLayout nav = new LinearLayout(this);
        nav.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(42)));
        nav.setBackgroundColor(Color.parseColor("#212121"));
        String[] cats = {"⚙", "💡", "🍔", "🐝", "🤍", "🙂", "🕒", "🔍", "⌫", "⌨"};
        for (int i = 0; i < cats.length; i++) {
            final int idx = i;
            TextView c = new TextView(this);
            c.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1.0f));
            c.setGravity(Gravity.CENTER); c.setText(cats[i]); c.setTextColor(idx == 5 ? Color.WHITE : Color.LTGRAY);
            c.setOnClickListener(v -> { if (idx == 9) showKeyboardScreen(); else if (idx == 8) backspace(); });
            nav.addView(c);
        }
        root.addView(nav); mainContentArea.addView(root);
    }

    private void showGifScreen() {
        mainContentArea.removeAllViews();
        LinearLayout root = new LinearLayout(this);
        root.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        root.setOrientation(LinearLayout.VERTICAL);
        LinearLayout top = new LinearLayout(this);
        top.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(42)));
        top.setBackgroundResource(R.drawable.toolbar_pill);
        TextView t1 = new TextView(this); t1.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1f)); t1.setGravity(Gravity.CENTER); t1.setText("عام"); t1.setTextColor(Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
        TextView t2 = new TextView(this); t2.setLayoutParams(new LinearLayout.LayoutParams(0, -1, 1f)); t2.setGravity(Gravity.CENTER); t2.setText("مؤخراً"); t2.setTextColor(Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
        TextView t3 = new TextView(this); t3.setLayoutParams(new LinearLayout.LayoutParams(dp(44), -1)); t3.setGravity(Gravity.CENTER); t3.setText("✕"); t3.setTextColor(Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
        t3.setOnClickListener(v -> showKeyboardScreen());
        top.addView(t1); top.addView(t2); top.addView(t3); root.addView(top);
        TextView body = new TextView(this); body.setLayoutParams(new LinearLayout.LayoutParams(-1, 0, 1f)); body.setGravity(Gravity.CENTER); body.setText("مكتبة الملصقات و GIF"); body.setTextColor(Color.GRAY);
        root.addView(body); mainContentArea.addView(root);
    }

    private void showSettingsScreen() {
        mainContentArea.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        scroll.setLayoutParams(new FrameLayout.LayoutParams(-1, -1));
        GridLayout grid = new GridLayout(this);
        grid.setLayoutParams(new FrameLayout.LayoutParams(-1, -2));
        grid.setColumnCount(4);

        String[][] items = {
            {"الخط", "الخط"}, {"الحافظة", "📋"}, {"الجمل المستخدمة", "📝"}, {"شكل لوحة المفاتيح", "🎨"},
            {"صوت لوحة المفاتيح", "🎵"}, {"اللغات ولوحة المفاتيح", "🌐"}, {"كيبورد متحرك", "⌨"}, {"حاسبة", "🧮"},
            {"مؤشر الكتابة", "‹⌄›"}, {"صف الارقام العلوية", "123"}, {"حجم لوحة المفاتيح", "↕"}, {"إضاءة لوحة المفاتيح", "🌙"},
            {"طريقة اليد الواحدة", "📱"}, {"التصحيح و الترشيح", "A✓"}, {"شريط الأدوات", "➕"}, {"تخصيص شريط الادوات", "⊞"},
            {"أداة المؤشر", "◂I▸"}, {"الكتابة بالتمرير", "〰"}, {"لوحة مفاتيح إنجليزية/فرنسية", "Fr⇄En"}, {"انسخ للترجمة", "a文"},
            {"حجم الخط", "A↕"}, {"الكتابة بحرف كبير", "Aa"}, {"زخرفة", "عـ"}, {"ترجمة", "a→أ"}
        };

        for (final String[] it : items) {
            LinearLayout cell = new LinearLayout(this);
            GridLayout.LayoutParams glp = new GridLayout.LayoutParams();
            glp.width = 0; glp.height = dp(82); glp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f); glp.setMargins(3, 3, 3, 3);
            cell.setLayoutParams(glp); cell.setOrientation(LinearLayout.VERTICAL); cell.setGravity(Gravity.CENTER);

            TextView iconBox = new TextView(this);
            iconBox.setLayoutParams(new LinearLayout.LayoutParams(dp(46), dp(46)));
            iconBox.setBackgroundResource(R.drawable.key_normal);
            iconBox.setGravity(Gravity.CENTER);
            iconBox.setText(it[1]);
            iconBox.setTextColor(Color.parseColor(KeyboardSettingsEngine.getAccentColor()));
            iconBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 16);

            TextView title = new TextView(this);
            title.setGravity(Gravity.CENTER);
            title.setText(it[0]);
            title.setTextColor(Color.WHITE);
            title.setTextSize(TypedValue.COMPLEX_UNIT_SP, 11);
            title.setMaxLines(2);

            cell.addView(iconBox); cell.addView(title);
            cell.setOnClickListener(v -> {
                playKeyClick();
                String name = it[0];
                if (name.equals("الخط")) {
                    KeyboardSettingsEngine.fontStyleIndex = (KeyboardSettingsEngine.fontStyleIndex + 1) % 5;
                    String[] fNames = {"عادي", "عريض", "مائل", "آلة كاتبة", "رسمي"};
                    Toast.makeText(this, "الخط: " + fNames[KeyboardSettingsEngine.fontStyleIndex], Toast.LENGTH_SHORT).show();
                    showKeyboardScreen();
                } else if (name.equals("الحافظة")) { showPhrasesTab = false; toggleScreen("CLIPBOARD"); }
                else if (name.equals("الجمل المستخدمة")) { showPhrasesTab = true; toggleScreen("CLIPBOARD"); }
                else if (name.equals("شكل لوحة المفاتيح")) {
                    KeyboardSettingsEngine.themeIndex = (KeyboardSettingsEngine.themeIndex + 1) % 5;
                    String[] tNames = {"سماوي داكن", "ذهبي ليلي", "أزرق ملكي", "بنفسجي", "أخضر زمردي"};
                    Toast.makeText(this, "الثيم: " + tNames[KeyboardSettingsEngine.themeIndex], Toast.LENGTH_SHORT).show();
                    showKeyboardScreen();
                } else if (name.equals("صوت لوحة المفاتيح")) {
                    soundEnabled = !soundEnabled;
                    Toast.makeText(this, soundEnabled ? "الصوت: مفعل" : "الصوت: صامت", Toast.LENGTH_SHORT).show();
                } else if (name.equals("اللغات ولوحة المفاتيح")) {
                    isArabic = !isArabic; isSymbols = false; showKeyboardScreen();
                } else if (name.equals("كيبورد متحرك")) {
                    KeyboardSettingsEngine.isFloatingMode = !KeyboardSettingsEngine.isFloatingMode;
                    Toast.makeText(this, KeyboardSettingsEngine.isFloatingMode ? "تم تفعيل الكيبورد المتحرك" : "الوضع الثابت", Toast.LENGTH_SHORT).show();
                    showKeyboardScreen();
                } else if (name.equals("حاسبة")) { toggleScreen("CALC"); }
                else if (name.equals("مؤشر الكتابة") || name.equals("أداة المؤشر")) { toggleScreen("CURSOR"); }
                else if (name.equals("صف الارقام العلوية")) {
                    showNumberRow = !showNumberRow; showKeyboardScreen();
                } else if (name.equals("حجم لوحة المفاتيح")) {
                    kbHeightDp = (kbHeightDp == 245) ? 285 : (kbHeightDp == 285 ? 215 : 245);
                    showKeyboardScreen();
                } else if (name.equals("إضاءة لوحة المفاتيح")) {
                    KeyboardSettingsEngine.dimLighting = !KeyboardSettingsEngine.dimLighting;
                    Toast.makeText(this, KeyboardSettingsEngine.dimLighting ? "وضع الإضاءة الليلية الداكنة" : "الإضاءة القياسية", Toast.LENGTH_SHORT).show();
                    showKeyboardScreen();
                } else if (name.equals("طريقة اليد الواحدة")) {
                    oneHandMode = (oneHandMode + 1) % 3; showKeyboardScreen();
                } else if (name.equals("التصحيح و الترشيح")) {
                    KeyboardSettingsEngine.suggestionsEnabled = !KeyboardSettingsEngine.suggestionsEnabled;
                    Toast.makeText(this, KeyboardSettingsEngine.suggestionsEnabled ? "تفعيل شريط الاقتراحات" : "إيقاف الاقتراحات", Toast.LENGTH_SHORT).show();
                    showKeyboardScreen();
                } else if (name.equals("شريط الأدوات")) {
                    KeyboardSettingsEngine.showTopToolbar = !KeyboardSettingsEngine.showTopToolbar;
                    showKeyboardScreen();
                } else if (name.equals("تخصيص شريط الادوات")) {
                    btnGif.setVisibility(btnGif.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                    btnCalc.setVisibility(btnCalc.getVisibility() == View.VISIBLE ? View.GONE : View.VISIBLE);
                    Toast.makeText(this, "تم تبديل اختصارات الشريط العلوي", Toast.LENGTH_SHORT).show();
                } else if (name.equals("الكتابة بالتمرير")) {
                    KeyboardSettingsEngine.glideTypingEnabled = !KeyboardSettingsEngine.glideTypingEnabled;
                    Toast.makeText(this, KeyboardSettingsEngine.glideTypingEnabled ? "الكتابة بالتمرير: مفعلة" : "الكتابة بالتمرير: متوقفة", Toast.LENGTH_SHORT).show();
                } else if (name.equals("لوحة مفاتيح إنجليزية/فرنسية")) {
                    KeyboardSettingsEngine.frenchAzertyMode = !KeyboardSettingsEngine.frenchAzertyMode;
                    isArabic = false; isSymbols = false;
                    Toast.makeText(this, KeyboardSettingsEngine.frenchAzertyMode ? "تخطيط فرنسي AZERTY" : "تخطيط إنجليزي QWERTY", Toast.LENGTH_SHORT).show();
                    showKeyboardScreen();
                } else if (name.equals("انسخ للترجمة")) {
                    KeyboardSettingsEngine.copyToTranslateEnabled = !KeyboardSettingsEngine.copyToTranslateEnabled;
                    if (KeyboardSettingsEngine.copyToTranslateEnabled) {
                        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                        if (cm != null && cm.hasPrimaryClip() && cm.getPrimaryClip().getItemCount() > 0) {
                            CharSequence t = cm.getPrimaryClip().getItemAt(0).getText();
                            if (t != null) {
                                transBuffer.setLength(0); transBuffer.append(t.toString());
                                tvTransInput.setText(transBuffer.toString());
                                isTranslateMode = true; translateBar.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                    showKeyboardScreen();
                } else if (name.equals("حجم الخط")) {
                    KeyboardSettingsEngine.keyTextSizeSp = (KeyboardSettingsEngine.keyTextSizeSp == 23f) ? 26f : (KeyboardSettingsEngine.keyTextSizeSp == 26f ? 19f : 23f);
                    showKeyboardScreen();
                } else if (name.equals("الكتابة بحرف كبير")) {
                    isArabic = false; isShifted = !isShifted; showKeyboardScreen();
                } else if (name.equals("زخرفة")) {
                    isDecorateMode = !isDecorateMode;
                    Toast.makeText(this, isDecorateMode ? "الزخرفة: مفعلة" : "الزخرفة: متوقفة", Toast.LENGTH_SHORT).show();
                    showKeyboardScreen();
                } else if (name.equals("ترجمة")) {
                    isTranslateMode = true; translateBar.setVisibility(View.VISIBLE); showKeyboardScreen();
                }
            });
            grid.addView(cell);
        }
        scroll.addView(grid);
        mainContentArea.addView(scroll);
    }

    private void playKeyClick() {
        try {
            Vibrator vib = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
            if (vib != null && vib.hasVibrator()) {
                if (Build.VERSION.SDK_INT >= 26) vib.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE));
                else vib.vibrate(18);
            }
        } catch (Exception ignored) {}
        if (!soundEnabled) return;
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        if (am != null) am.playSoundEffect(AudioManager.FX_KEY_CLICK, 0.5f);
    }
    private void typeText(String text) {
        if (!text.equals(" ") && text.length() == 1) currentWord.append(text);
        else currentWord.setLength(0);
        String finalStr = isDecorateMode ? TextTools.decorate(text) : text;
        if (isTranslateMode) { transBuffer.append(finalStr); tvTransInput.setText(transBuffer.toString()); }
        else { InputConnection ic = getCurrentInputConnection(); if (ic != null) ic.commitText(finalStr, 1); }
    }
    private void backspace() {
        if (currentWord.length() > 0) currentWord.deleteCharAt(currentWord.length() - 1);
        if (isTranslateMode) { if (transBuffer.length() > 0) { transBuffer.deleteCharAt(transBuffer.length() - 1); tvTransInput.setText(transBuffer.toString()); } }
        else { InputConnection ic = getCurrentInputConnection(); if (ic != null) ic.deleteSurroundingText(1, 0); }
    }
    private int dp(int val) { return (int) (val * getResources().getDisplayMetrics().density); }
}
