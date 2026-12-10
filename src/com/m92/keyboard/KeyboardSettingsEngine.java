package com.m92.keyboard;

import android.graphics.Color;
import android.graphics.Typeface;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class KeyboardSettingsEngine {
    public static int themeIndex = 0; // 0: سماوي، 1: ذهبي، 2: أزرق، 3: بنفسجي، 4: زمردي
    public static int fontStyleIndex = 0; // 0: عادي، 1: عريض، 2: مائل، 3: Monospace، 4: Serif
    public static float keyTextSizeSp = 23f;
    public static boolean isFloatingMode = false;
    public static boolean showTopToolbar = true;
    public static boolean suggestionsEnabled = true;
    public static boolean glideTypingEnabled = true;
    public static boolean frenchAzertyMode = false;
    public static boolean copyToTranslateEnabled = false;
    public static boolean dimLighting = false;

    public static String getAccentColor() {
        String[] accents = {"#18B6C8", "#F5B041", "#3498DB", "#AF7AC5", "#2ECC71"};
        return accents[themeIndex % accents.length];
    }

    public static String getBgColor() {
        if (dimLighting) return "#000000";
        String[] bgs = {"#0A0A0A", "#120F0A", "#080E17", "#110917", "#07140E"};
        return bgs[themeIndex % bgs.length];
    }

    public static Typeface getCurrentTypeface() {
        switch (fontStyleIndex) {
            case 1: return Typeface.DEFAULT_BOLD;
            case 2: return Typeface.create(Typeface.DEFAULT, Typeface.ITALIC);
            case 3: return Typeface.MONOSPACE;
            case 4: return Typeface.SERIF;
            default: return Typeface.DEFAULT;
        }
    }

    public static List<String> getSuggestions(String prefix, boolean isArabic) {
        List<String> arDict = Arrays.asList(
            "السلام عليكم", "ورحمة الله", "إن شاء الله", "ما شاء الله", "جزاك الله خيراً",
            "صباح الخير", "مساء النور", "كيف حالك", "الحمد لله", "تمام التمام",
            "في الطريق", "شكراً جزيلاً", "أهلاً وسهلاً", "بإذن الله", "الله يسعدك"
        );
        List<String> enDict = Arrays.asList(
            "Hello", "Thanks", "Please", "Welcome", "Good morning", "How are you",
            "On my way", "Okay", "Great", "Inshallah", "Congratulations"
        );
        List<String> src = isArabic ? arDict : enDict;
        if (prefix == null || prefix.trim().isEmpty()) {
            return src.subList(0, 5);
        }
        List<String> matches = new ArrayList<>();
        for (String w : src) {
            if (w.toLowerCase().contains(prefix.toLowerCase())) matches.add(w);
        }
        return matches.isEmpty() ? src.subList(0, 5) : matches;
    }
}
