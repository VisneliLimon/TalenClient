package com.talenclient.util;

public final class LangManager {
    private static String lang = "tr"; // "tr" or "en"

    private LangManager() {}

    public static String getLang() {
        return lang;
    }

    public static void setLang(String code) {
        if ("en".equalsIgnoreCase(code)) lang = "en";
        else lang = "tr";
    }

    public static void toggle() {
        lang = "tr".equals(lang) ? "en" : "tr";
    }

    public static boolean isEn() {
        return "en".equals(lang);
    }

    public static String t(String tr, String en) {
        return isEn() ? en : tr;
    }
}
