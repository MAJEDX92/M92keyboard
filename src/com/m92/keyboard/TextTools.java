package com.m92.keyboard;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import org.json.JSONArray;

public class TextTools {

    // زخرفة النصوص العربية والإنجليزية
    public static String decorate(String input) {
        StringBuilder sb = new StringBuilder();
        String enNormal = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ";
        String enFancy  = "𝒶𝒷𝒸𝒹ℯ𝒻ℊ𝒽𝒾𝒿𝓀𝓁𝓂𝓃ℴ𝓅𝓆𝓇𝓈𝓉𝓊𝓋𝓌𝓍𝓎𝓏𝒜ℬ𝒞𝒟ℰℱ𝒢ℋℐ𝒥𝒦ℒℳ𝒩𝒪𝒫𝒬ℛ𝒮𝒯𝒰𝒱𝒲𝒳𝒴𝒵";
        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            int idx = enNormal.indexOf(c);
            if (idx >= 0 && idx < enFancy.length()) {
                sb.append(enFancy.charAt(idx));
            } else if (c >= 'ا' && c <= 'ي' && c != 'ا' && c != 'د' && c != 'ذ' && c != 'ر' && c != 'ز' && c != 'و') {
                sb.append(c).append("ـ");
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    // ترجمة فورية حقيقية عبر الشبكة
    public static String translateText(String text, String sl, String tl) {
        try {
            String urlStr = "https://translate.googleapis.com/translate_a/single?client=gtx&sl="
                + sl + "&tl=" + tl + "&dt=t&q=" + URLEncoder.encode(text, "UTF-8");
            HttpURLConnection conn = (HttpURLConnection) new URL(urlStr).openConnection();
            conn.setRequestProperty("User-Agent", "Mozilla/5.0");
            conn.setConnectTimeout(4000);
            conn.setReadTimeout(4000);
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "UTF-8"));
            StringBuilder res = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) res.append(line);
            br.close();
            JSONArray arr = new JSONArray(res.toString()).getJSONArray(0);
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < arr.length(); i++) {
                out.append(arr.getJSONArray(i).getString(0));
            }
            return out.toString();
        } catch (Exception e) {
            return text;
        }
    }
}
